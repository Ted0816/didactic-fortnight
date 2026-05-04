package attendance_system;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * MembersView — Premium JavaFX Members table for ChurchOS.
 *
 * Features:
 *  - Formatted date columns  : "April 14, 2010"
 *  - Dynamic age column      : calculated via Member.getAge()
 *  - Coloured department badge cells (UFM / UFW / UFY / FCM)
 *  - No vertical grid lines  : horizontal-only row separators
 *  - Sticky header with muted uppercase labels
 *  - Live search filtering
 */
public class MembersView {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("MMMM d, yyyy");

    // ── Department badge colours ─────────────────────────────────────────
    private static final String UFM_BG  = "#DBEAFE"; // soft blue
    private static final String UFM_FG  = "#1D4ED8";
    private static final String UFW_BG  = "#FCE7F3"; // soft pink
    private static final String UFW_FG  = "#9D174D";
    private static final String UFY_BG  = "#D1FAE5"; // soft green
    private static final String UFY_FG  = "#065F46";
    private static final String FCM_BG  = "#FEF3C7"; // soft amber
    private static final String FCM_FG  = "#92400E";

    private final ObservableList<Member> masterList =
            FXCollections.observableArrayList();

    /**
     * FilteredList that wraps masterList — its predicate is updated by the
     * live-search field in buildToolbar(), so both methods can share state.
     */
    private final FilteredList<Member> filteredList =
            new FilteredList<>(masterList, m -> true);

    // ── Public entry point ───────────────────────────────────────────────

    /**
     * Builds and returns the full Members content pane.
     * Drop this into your BorderPane center (inside a ScrollPane if needed).
     * Data is loaded live from church.db via MemberRepository.
     */
    public VBox buildView() {
        // ── Load real data from SQLite ───────────────────────────────────
        masterList.setAll(MemberRepository.loadMembers());

        VBox root = new VBox(0);
        root.setStyle("-fx-background-color:#F3F4F6;");

        // ── Toolbar (search + add button) ────────────────────────────────
        HBox toolbar = buildToolbar();

        // ── Table card ───────────────────────────────────────────────────
        VBox card = new VBox();
        card.setStyle(
            "-fx-background-color:white;" +
            "-fx-background-radius:16;" +
            "-fx-effect:dropshadow(three-pass-box,rgba(0,0,0,0.07),12,0,0,4);");
        VBox.setMargin(card, new Insets(0, 28, 28, 28));
        VBox.setVgrow(card, Priority.ALWAYS);

        TableView<Member> table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        card.getChildren().add(table);

        root.getChildren().addAll(toolbar, card);
        return root;
    }

    /** Reloads all members from the database into the master list. */
    private void refreshTable() {
        masterList.setAll(MemberRepository.loadMembers());
    }

    // ── Toolbar ──────────────────────────────────────────────────────────

    private HBox buildToolbar() {
        HBox bar = new HBox(12);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(24, 28, 16, 28));

        // Search
        HBox searchWrap = new HBox(8);
        searchWrap.setAlignment(Pos.CENTER_LEFT);
        searchWrap.setStyle(
            "-fx-background-color:#F3F4F6;" +
            "-fx-border-color:#E5E7EB;" +
            "-fx-border-radius:8;" +
            "-fx-background-radius:8;" +
            "-fx-padding:7 12;");
        Label searchIco = new Label("🔍");
        searchIco.setStyle("-fx-font-size:13px;");
        TextField searchField = new TextField();
        searchField.setPromptText("Search members…");
        searchField.setPrefWidth(220);
        searchField.setStyle(
            "-fx-background-color:transparent;" +
            "-fx-border-color:transparent;" +
            "-fx-font-size:13px;");
        searchWrap.getChildren().addAll(searchIco, searchField);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Add Member button
        Button addBtn = new Button("+ Add Member");
        addBtn.setStyle(
            "-fx-background-color:#6366F1;" +
            "-fx-text-fill:white;" +
            "-fx-font-size:13px;" +
            "-fx-font-weight:600;" +
            "-fx-background-radius:8;" +
            "-fx-padding:9 18;" +
            "-fx-cursor:hand;" +
            "-fx-effect:dropshadow(three-pass-box,rgba(99,102,241,0.35),8,0,0,2);");
        addBtn.setOnMouseEntered(e -> addBtn.setStyle(
            "-fx-background-color:#4F46E5;" +
            "-fx-text-fill:white;" +
            "-fx-font-size:13px;" +
            "-fx-font-weight:600;" +
            "-fx-background-radius:8;" +
            "-fx-padding:9 18;" +
            "-fx-cursor:hand;" +
            "-fx-effect:dropshadow(three-pass-box,rgba(99,102,241,0.5),12,0,0,4);"));
        addBtn.setOnMouseExited(e -> addBtn.setStyle(
            "-fx-background-color:#6366F1;" +
            "-fx-text-fill:white;" +
            "-fx-font-size:13px;" +
            "-fx-font-weight:600;" +
            "-fx-background-radius:8;" +
            "-fx-padding:9 18;" +
            "-fx-cursor:hand;" +
            "-fx-effect:dropshadow(three-pass-box,rgba(99,102,241,0.35),8,0,0,2);"));
        // ── Open the Add Member dialog on click ──────────────────────────
        addBtn.setOnAction(e -> openAddMemberDialog());

        bar.getChildren().addAll(searchWrap, spacer, addBtn);

        // Wire live search — update FilteredList predicate
        searchField.textProperty().addListener((obs, old, text) -> {
            String lower = (text == null) ? "" : text.toLowerCase();
            filteredList.setPredicate(m ->
                lower.isEmpty()
                || m.getName().toLowerCase().contains(lower)
                || (m.getDepartment() != null
                    && m.getDepartment().toLowerCase().contains(lower))
            );
        });

        return bar;
    }

    // ── Table ────────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private TableView<Member> buildTable() {
        // Use the shared filteredList field so the search bar can update it
        TableView<Member> table = new TableView<>(filteredList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle(
            "-fx-background-color:white;" +
            "-fx-border-color:transparent;" +
            "-fx-table-cell-border-color:transparent;" +
            "-fx-focus-color:transparent;" +
            "-fx-faint-focus-color:transparent;");
        table.getStylesheets().add(tableCSS());
        table.setPlaceholder(new Label("No members found."));

        // ── Name column ──────────────────────────────────────────────────
        TableColumn<Member, String> nameCol = new TableColumn<>("NAME");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); setText(null); return; }
                HBox cell = new HBox(10);
                cell.setAlignment(Pos.CENTER_LEFT);
                // Coloured initial avatar
                StackPane ava = new StackPane();
                ava.setPrefSize(32, 32); ava.setMaxSize(32, 32);
                String col2 = avatarColor(s);
                ava.setStyle("-fx-background-color:" + col2 + ";-fx-background-radius:99;");
                Label ini = new Label(initials(s));
                ini.setStyle("-fx-font-size:11px;-fx-font-weight:700;-fx-text-fill:white;");
                ava.getChildren().add(ini);
                Label lbl = new Label(s);
                lbl.setStyle("-fx-font-size:13.5px;-fx-font-weight:600;-fx-text-fill:#111827;");
                cell.getChildren().addAll(ava, lbl);
                setGraphic(cell); setText(null);
            }
        });
        nameCol.setMinWidth(180);

        // ── Department badge column ──────────────────────────────────────
        TableColumn<Member, String> deptCol = new TableColumn<>("DEPARTMENT");
        deptCol.setCellValueFactory(new PropertyValueFactory<>("department"));
        deptCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String dept, boolean empty) {
                super.updateItem(dept, empty);
                if (empty || dept == null) { setGraphic(null); return; }
                Label badge = new Label(dept);
                String[] colors = badgeColors(dept);
                badge.setStyle(
                    "-fx-background-color:" + colors[0] + ";" +
                    "-fx-text-fill:" + colors[1] + ";" +
                    "-fx-font-size:11.5px;" +
                    "-fx-font-weight:700;" +
                    "-fx-background-radius:12;" +
                    "-fx-padding:3 10 3 10;");
                setGraphic(badge); setText(null);
            }
        });
        deptCol.setMinWidth(120);

        // ── Date of Birth ────────────────────────────────────────────────
        TableColumn<Member, LocalDate> dobCol = new TableColumn<>("DATE OF BIRTH");
        dobCol.setCellValueFactory(cd ->
            new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().getDateOfBirthLocal()));
        dobCol.setCellFactory(col -> dateCell());
        dobCol.setMinWidth(140);

        // ── Age (dynamic) ────────────────────────────────────────────────
        TableColumn<Member, Number> ageCol = new TableColumn<>("AGE");
        ageCol.setCellValueFactory(cd ->
            new javafx.beans.property.SimpleIntegerProperty(cd.getValue().getAge()));
        ageCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Number n, boolean empty) {
                super.updateItem(n, empty);
                if (empty || n == null) { setText(null); return; }
                setText(n.intValue() + " yrs");
                setStyle("-fx-font-size:13px;-fx-text-fill:#374151;-fx-alignment:CENTER-LEFT;");
            }
        });
        ageCol.setMaxWidth(80);

        // ── Baptism Date ─────────────────────────────────────────────────
        TableColumn<Member, LocalDate> baptismCol = new TableColumn<>("BAPTISM DATE");
        baptismCol.setCellValueFactory(cd ->
            new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().getBaptismLocalDate()));
        baptismCol.setCellFactory(col -> dateCell());
        baptismCol.setMinWidth(140);

        // ── Membership Date ──────────────────────────────────────────────
        TableColumn<Member, LocalDate> memberCol = new TableColumn<>("MEMBERSHIP DATE");
        memberCol.setCellValueFactory(cd ->
            new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().getMembershipLocalDate()));
        memberCol.setCellFactory(col -> dateCell());
        memberCol.setMinWidth(150);

        // ── Actions ──────────────────────────────────────────────────────
        TableColumn<Member, Void> actCol = new TableColumn<>("ACTIONS");
        actCol.setCellFactory(col -> new TableCell<>() {
            private final HBox box = new HBox(4);
            private final Button edit = iconBtn("✎", "#6366F1", "#EEF2FF");
            private final Button del  = iconBtn("🗑", "#EF4444", "#FEF2F2");
            { box.getChildren().addAll(edit, del); box.setAlignment(Pos.CENTER_LEFT); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
                // Edit handler — opens pre-filled dialog
                edit.setOnAction(e -> {
                    Member m = getTableView().getItems().get(getIndex());
                    openEditMemberDialog(m);
                });
                // Delete handler — removes from DB then refreshes list
                del.setOnAction(e -> {
                    Member m = getTableView().getItems().get(getIndex());
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                        "Delete " + m.getName() + "?", ButtonType.OK, ButtonType.CANCEL);
                    confirm.showAndWait().ifPresent(bt -> {
                        if (bt == ButtonType.OK) {
                            MemberRepository.deleteMember(m.getId());
                            refreshTable();
                        }
                    });
                });
            }
        });
        actCol.setMaxWidth(100);

        table.getColumns().addAll(nameCol, deptCol, dobCol, ageCol, baptismCol, memberCol, actCol);
        return table;
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    /** Formatted date cell: "April 14, 2010" */
    private TableCell<Member, LocalDate> dateCell() {
        return new TableCell<>() {
            @Override protected void updateItem(LocalDate d, boolean empty) {
                super.updateItem(d, empty);
                if (empty || d == null) { setText(null); return; }
                setText(d.format(FMT));
                setStyle("-fx-font-size:13px;-fx-text-fill:#6B7280;-fx-alignment:CENTER-LEFT;");
            }
        };
    }

    /** Icon action button with hover colours injected inline. */
    private Button iconBtn(String icon, String hoverFg, String hoverBg) {
        Button b = new Button(icon);
        String base = "-fx-background-color:transparent;-fx-border-color:transparent;" +
                      "-fx-background-radius:6;-fx-padding:5 7;-fx-font-size:14px;" +
                      "-fx-cursor:hand;-fx-text-fill:#9CA3AF;";
        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(base +
            "-fx-background-color:" + hoverBg + ";-fx-text-fill:" + hoverFg + ";"));
        b.setOnMouseExited(e -> b.setStyle(base));
        return b;
    }

    /** Deterministic avatar colour from name hash. */
    private String avatarColor(String name) {
        String[] palette = {"#6366F1","#EC4899","#10B981","#F59E0B","#3B82F6","#EF4444","#8B5CF6","#14B8A6"};
        return palette[Math.abs(name.hashCode()) % palette.length];
    }

    /** Two-letter initials from full name. */
    private String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return (parts[0].charAt(0) + "" + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    /** Badge background / foreground colours per department. */
    private String[] badgeColors(String dept) {
        switch (dept) {
            case "UFM": return new String[]{UFM_BG, UFM_FG};
            case "UFW": return new String[]{UFW_BG, UFW_FG};
            case "UFY": return new String[]{UFY_BG, UFY_FG};
            default:    return new String[]{FCM_BG, FCM_FG};
        }
    }

    // ── Inline CSS (no-vertical-lines, sticky header) ────────────────────

    private String tableCSS() {
        // Data-URI stylesheet embedded as a string so no external file is needed
        String css =
            ".table-view { -fx-background-color:white; -fx-border-color:transparent; }" +
            ".table-view .column-header-background { -fx-background-color:white;" +
            "  -fx-border-color:transparent transparent #E5E7EB transparent;" +
            "  -fx-border-width:0 0 1 0; }" +
            ".table-view .column-header { -fx-background-color:transparent; -fx-border-color:transparent; }" +
            ".table-view .column-header .label { -fx-font-size:10.5px; -fx-font-weight:700;" +
            "  -fx-text-fill:#9CA3AF; -fx-padding:0 4; }" +
            ".table-view .filler { -fx-background-color:white; }" +
            ".table-row-cell { -fx-background-color:white;" +
            "  -fx-border-color:transparent transparent #F3F4F6 transparent;" +
            "  -fx-border-width:0 0 1 0; -fx-cell-size:52px; }" +
            ".table-row-cell:odd  { -fx-background-color:white; }" +
            ".table-row-cell:hover { -fx-background-color:#F8FAFF; }" +
            ".table-row-cell:selected { -fx-background-color:#EEF2FF; }" +
            ".table-cell { -fx-border-color:transparent; -fx-padding:0 16; -fx-alignment:CENTER-LEFT; }" +
            ".scroll-bar:vertical .thumb { -fx-background-color:#D1D5DB; -fx-background-radius:99; }" +
            ".scroll-bar:vertical .track, .scroll-bar:vertical .track-background," +
            ".scroll-bar:vertical .increment-button, .scroll-bar:vertical .decrement-button { -fx-background-color:transparent; -fx-pref-height:0; }";

        // Convert to data URI
        try {
            String encoded = java.util.Base64.getEncoder()
                .encodeToString(css.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return "data:text/css;base64," + encoded;
        } catch (Exception ex) {
            return "";
        }
    }

    // ── Add Member dialog ─────────────────────────────────────────────────

    /**
     * Opens a modal dialog for entering a new member's details.
     * On Save, persists to SQLite via MemberRepository.saveMember() and
     * refreshes the table.
     */
    private void openAddMemberDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Add New Member");
        dialog.setHeaderText("Enter member details");

        // ── Form fields ──────────────────────────────────────────────────
        TextField nameField = new TextField();
        nameField.setPromptText("Full name");

        DatePicker dobPicker        = new DatePicker();
        DatePicker baptismPicker    = new DatePicker();
        DatePicker membershipPicker = new DatePicker();
        dobPicker.setPromptText("Date of Birth");
        baptismPicker.setPromptText("Baptism Date");
        membershipPicker.setPromptText("Membership Date");

        ComboBox<String> deptBox = new ComboBox<>(
            FXCollections.observableArrayList("UFM", "UFW", "UFY"));
        deptBox.setPromptText("Department");

        // ── Layout ───────────────────────────────────────────────────────
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.add(new Label("Name:"),            0, 0); grid.add(nameField,        1, 0);
        grid.add(new Label("Date of Birth:"),   0, 1); grid.add(dobPicker,        1, 1);
        grid.add(new Label("Baptism Date:"),    0, 2); grid.add(baptismPicker,    1, 2);
        grid.add(new Label("Membership Date:"), 0, 3); grid.add(membershipPicker, 1, 3);
        grid.add(new Label("Department:"),      0, 4); grid.add(deptBox,          1, 4);
        dialog.getDialogPane().setContent(grid);

        // ── Buttons ──────────────────────────────────────────────────────
        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        // Validation on Save click
        Button saveBtn = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveBtn.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            String name = nameField.getText().trim();
            String dept = deptBox.getValue();
            if (name.isEmpty() || dept == null) {
                Alert warn = new Alert(Alert.AlertType.WARNING,
                    "Name and Department are required.", ButtonType.OK);
                warn.setHeaderText(null);
                warn.showAndWait();
                ev.consume(); // keep dialog open
                return;
            }
            Member m = new Member(
                name,
                dobPicker.getValue(),
                baptismPicker.getValue(),
                membershipPicker.getValue(),
                dept
            );
            if (!MemberRepository.saveMember(m)) {
                Alert err = new Alert(Alert.AlertType.ERROR,
                    "Failed to save member. Check the console for details.",
                    ButtonType.OK);
                err.setHeaderText(null);
                err.showAndWait();
                ev.consume();
                return;
            }
            refreshTable();
        });

        dialog.showAndWait();
    }

    // ── Edit Member dialog ────────────────────────────────────────────────

    /**
     * Opens a modal dialog pre-filled with {@code member}'s current data.
     * On Update, persists changes to SQLite and refreshes the table.
     */
    private void openEditMemberDialog(Member member) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Edit Member");
        dialog.setHeaderText("Update member details");

        // ── Form fields pre-filled ───────────────────────────────────────
        TextField nameField = new TextField(member.getName());

        DatePicker dobPicker        = new DatePicker(member.getDateOfBirthLocal());
        DatePicker baptismPicker    = new DatePicker(member.getBaptismLocalDate());
        DatePicker membershipPicker = new DatePicker(member.getMembershipLocalDate());

        ComboBox<String> deptBox = new ComboBox<>(
            FXCollections.observableArrayList("UFM", "UFW", "UFY"));
        deptBox.setValue(member.getDepartment());

        // ── Layout ───────────────────────────────────────────────────────
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.add(new Label("Name:"),            0, 0); grid.add(nameField,        1, 0);
        grid.add(new Label("Date of Birth:"),   0, 1); grid.add(dobPicker,        1, 1);
        grid.add(new Label("Baptism Date:"),    0, 2); grid.add(baptismPicker,    1, 2);
        grid.add(new Label("Membership Date:"), 0, 3); grid.add(membershipPicker, 1, 3);
        grid.add(new Label("Department:"),      0, 4); grid.add(deptBox,          1, 4);
        dialog.getDialogPane().setContent(grid);

        // ── Buttons ──────────────────────────────────────────────────────
        ButtonType updateType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateType, ButtonType.CANCEL);

        Button updateBtn = (Button) dialog.getDialogPane().lookupButton(updateType);
        updateBtn.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            String name = nameField.getText().trim();
            String dept = deptBox.getValue();
            if (name.isEmpty() || dept == null) {
                Alert warn = new Alert(Alert.AlertType.WARNING,
                    "Name and Department are required.", ButtonType.OK);
                warn.setHeaderText(null);
                warn.showAndWait();
                ev.consume();
                return;
            }
            member.setName(name);
            member.setDateOfBirth(dobPicker.getValue());
            member.setBaptismDate(baptismPicker.getValue());
            member.setMembershipDate(membershipPicker.getValue());
            member.setDepartment(dept);
            if (!MemberRepository.updateMember(member)) {
                Alert err = new Alert(Alert.AlertType.ERROR,
                    "Failed to update member. Check the console for details.",
                    ButtonType.OK);
                err.setHeaderText(null);
                err.showAndWait();
                ev.consume();
                return;
            }
            refreshTable();
        });

        dialog.showAndWait();
    }
}
