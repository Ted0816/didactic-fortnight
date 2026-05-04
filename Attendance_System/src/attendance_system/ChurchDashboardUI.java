package attendance_system;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * ChurchDashboardUI — Premium sidebar-based UI for the Church Management System.
 *
 * Provides:
 *  - buildRoot()        → returns the full BorderPane layout to set as Scene root
 *  - showMinistryGrid() → View A: gradient ministry cards
 *  - showMusicTeam()    → View B: drill-down roster TableView
 *
 * Usage in Attendance_System.java:
 *   ChurchDashboardUI dash = new ChurchDashboardUI(dbManager);
 *   Scene scene = new Scene(dash.buildRoot(), 1100, 700);
 *   scene.getStylesheets().add(getClass().getResource("church_style.css").toExternalForm());
 *   primaryStage.setScene(scene);
 */
public class ChurchDashboardUI {

    // ── Colour constants (match CSS) ─────────────────────────────────────────
    private static final String SIDEBAR_BG  = "#1E293B";
    private static final String ACCENT      = "#6366F1";
    private static final String BG_MAIN     = "#F3F4F6";
    private static final String TEXT_DARK   = "#111827";
    private static final String TEXT_MUTED  = "#6B7280";

    // ── Ministry card gradient definitions ───────────────────────────────────
    private static final String[][] MINISTRIES = {
        {"Simbalay",     "linear-gradient(to right, #2c3e50, #4b79a1)", "⛪", "42"},
        {"Bible Study",  "linear-gradient(to right, #cb2d3e, #ef473a)", "📖", "31"},
        {"Discipleship", "linear-gradient(to right, #f2994a, #f2c94c)", "🌱", "28"},
        {"Music Team",   "linear-gradient(to right, #834d9b, #d04ed6)", "🎵", "19"},
        {"Ushers",       "linear-gradient(to right, #2c3e50, #4b79a1)", "🤝", "24"},
        {"FCM",          "linear-gradient(to right, #cb2d3e, #ef473a)", "👨‍👩‍👧", "36"},
    };

    // ── Sample roster (Music Team) ───────────────────────────────────────────
    private static final String[][] ROSTER = {
        {"Rafael Pascual",  "Mar 12, 1992", "Jun 04, 2015", "Jan 08, 2016", "#6366F1", "RP"},
        {"Grace Lim",       "Jul 28, 1988", "Apr 17, 2010", "Sep 01, 2010", "#EC4899", "GL"},
        {"Miguel Ramos",    "Nov 05, 1995", "Dec 25, 2018", "Jan 15, 2019", "#10B981", "MR"},
        {"Sofia Cruz",      "Feb 20, 1997", "Mar 30, 2020", "Apr 12, 2020", "#F59E0B", "SC"},
        {"Joshua Bautista", "Aug 14, 1993", "Aug 14, 2013", "Sep 02, 2013", "#3B82F6", "JB"},
        {"Aria Torres",     "May 09, 1999", "May 10, 2022", "Jun 01, 2022", "#EF4444", "AT"},
        {"Daniel Flores",   "Jan 30, 1991", "Jul 04, 2014", "Aug 18, 2014", "#8B5CF6", "DF"},
    };

    // ── State ────────────────────────────────────────────────────────────────
    private final DatabaseManager dbManager;
    private BorderPane root;
    private StackPane centerPane;
    private Label headerTitle;
    private Label breadcrumb;
    private Button[] navButtons;
    private String activeNav = "Ministries";

    public ChurchDashboardUI(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  PUBLIC API
    // ═══════════════════════════════════════════════════════════════════════

    /** Build and return the complete layout root. */
    public BorderPane buildRoot() {
        root = new BorderPane();
        root.setLeft(buildSidebar());
        root.setCenter(buildCenter());
        showMinistryGrid();
        return root;
    }

    /** View A — Ministry gradient card grid. */
    public void showMinistryGrid() {
        setHeader("Ministries", "Home  ›  Ministries");
        centerPane.getChildren().setAll(buildMinistryGrid());
    }

    /** View B — Music Team drill-down roster. */
    public void showMusicTeam() {
        setHeader("Music Team", "Ministries  ›  Music Team");
        centerPane.getChildren().setAll(buildDrillDown("Music Team",
                "linear-gradient(to right, #834d9b, #d04ed6)", "🎵", "19",
                "Ptr. Grace Lim"));
    }

    /** View C — Simbalay section view. */
    public void showSimbalay() {
        setHeader("Simbalay", "Ministries  ›  Simbalay");
        SimbalaySectionView ssv = new SimbalaySectionView(dbManager);
        ssv.setOnMainRefresh(this::showSimbalay);
        centerPane.getChildren().setAll(ssv.createView(this::addNewLocation));
    }

    /** Members page with live-search data table. */
    public void showMembers() {
        setHeader("Members", "Home  ›  Members");
        MembersView mv = new MembersView();
        centerPane.getChildren().setAll(mv.buildView());
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  SIDEBAR
    // ═══════════════════════════════════════════════════════════════════════

    private VBox buildSidebar() {
        VBox sb = new VBox();
        sb.setPrefWidth(250);
        sb.setMinWidth(250);
        sb.setMaxWidth(250);
        sb.getStyleClass().add("sidebar");

        // Brand
        HBox brand = new HBox(10);
        brand.getStyleClass().add("sidebar-brand");
        brand.setAlignment(Pos.CENTER_LEFT);
        // Church logo — loads from package resources; falls back to text icon
        StackPane iconBox = new StackPane();
        iconBox.getStyleClass().add("brand-icon");
        java.io.InputStream logoStream =
            getClass().getResourceAsStream("church_logo.png");
        if (logoStream != null) {
            ImageView logoImg = new ImageView(new Image(logoStream));
            logoImg.setFitWidth(34); logoImg.setFitHeight(34);
            logoImg.setPreserveRatio(true);
            iconBox.setStyle("-fx-background-color:transparent;");
            iconBox.getChildren().add(logoImg);
        } else {
            Label icon = new Label("✦");
            icon.setStyle("-fx-font-size:16px;-fx-text-fill:white;");
            iconBox.getChildren().add(icon);
        }
        VBox brandText = new VBox(1);
        Label brandName = new Label("ChurchOS");
        brandName.getStyleClass().add("brand-name");
        Label brandSub = new Label("Management System");
        brandSub.getStyleClass().add("brand-sub");
        brandText.getChildren().addAll(brandName, brandSub);
        brand.getChildren().addAll(iconBox, brandText);

        // Section label
        Label sectionLabel = new Label("MAIN MENU");
        sectionLabel.getStyleClass().add("sidebar-section-label");

        // Nav items
        String[][] navItems = {
            {"Dashboard",          "⊞"},
            {"Members",            "👥"},
            {"Ministries",         "🏛"},
            {"Attendance Reports", "☑"},
            {"Settings",           "⚙"},
        };
        navButtons = new Button[navItems.length];
        VBox navBox = new VBox(2);
        navBox.setPadding(new Insets(0, 8, 0, 8));
        for (int i = 0; i < navItems.length; i++) {
            final String name = navItems[i][0];
            final String ico  = navItems[i][1];
            Button btn = buildNavButton(ico, name);
            if (name.equals(activeNav)) btn.getStyleClass().add("nav-active");
            btn.setOnAction(e -> {
                setActiveNav(name);
                switch (name) {
                    case "Ministries" -> showMinistryGrid();
                    case "Members"   -> showMembers();
                    default -> { /* other views */ }
                }
            });
            navButtons[i] = btn;
            navBox.getChildren().add(btn);
        }

        // System section
        Label sysLabel = new Label("SYSTEM");
        sysLabel.getStyleClass().add("sidebar-section-label");
        sysLabel.setPadding(new Insets(12, 16, 5, 16));

        // Spacer
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // User footer
        HBox userRow = buildUserFooter();

        sb.getChildren().addAll(brand, sectionLabel, navBox, sysLabel, spacer, userRow);
        return sb;
    }

    private Button buildNavButton(String icon, String label) {
        Button btn = new Button(icon + "  " + label);
        btn.getStyleClass().add("nav-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        return btn;
    }

    private void setActiveNav(String name) {
        activeNav = name;
        if (navButtons == null) return;
        String[] names = {"Dashboard","Members","Ministries","Attendance Reports","Settings"};
        for (int i = 0; i < navButtons.length; i++) {
            navButtons[i].getStyleClass().remove("nav-active");
            if (names[i].equals(name)) navButtons[i].getStyleClass().add("nav-active");
        }
    }

    private HBox buildUserFooter() {
        HBox row = new HBox(10);
        row.getStyleClass().add("user-footer");
        row.setAlignment(Pos.CENTER_LEFT);
        StackPane ava = new StackPane();
        ava.getStyleClass().add("user-avatar");
        ava.setPrefSize(34, 34);
        ava.setMaxSize(34, 34);
        Label initials = new Label("AP");
        initials.setStyle("-fx-font-size:12px;-fx-font-weight:700;-fx-text-fill:white;");
        ava.getChildren().add(initials);
        VBox info = new VBox(1);
        Label uname = new Label("Admin Pastor");
        uname.setStyle("-fx-font-size:12.5px;-fx-font-weight:600;-fx-text-fill:#E2E8F0;");
        Label urole = new Label("System Administrator");
        urole.setStyle("-fx-font-size:10.5px;-fx-text-fill:#64748B;");
        info.getChildren().addAll(uname, urole);
        row.getChildren().addAll(ava, info);
        return row;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  CENTER (HEADER + SCROLLABLE CONTENT)
    // ═══════════════════════════════════════════════════════════════════════

    private VBox buildCenter() {
        VBox center = new VBox();
        center.getStyleClass().add("center-area");

        // Header
        HBox header = new HBox(16);
        header.getStyleClass().add("top-header");
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBlock = new VBox(2);
        breadcrumb = new Label("Home  ›  Ministries");
        breadcrumb.getStyleClass().add("breadcrumb");
        headerTitle = new Label("Ministries");
        headerTitle.getStyleClass().add("header-title");
        titleBlock.getChildren().addAll(breadcrumb, headerTitle);

        Region hSpacer = new Region();
        HBox.setHgrow(hSpacer, Priority.ALWAYS);

        // Search bar
        HBox searchBar = new HBox(8);
        searchBar.getStyleClass().add("search-bar");
        searchBar.setAlignment(Pos.CENTER_LEFT);
        Label searchIco = new Label("🔍");
        searchIco.setStyle("-fx-font-size:13px;");
        TextField searchField = new TextField();
        searchField.setPromptText("Search…");
        searchField.getStyleClass().add("search-input");
        searchField.setPrefWidth(180);
        Label shortcut = new Label("Ctrl+K");
        shortcut.getStyleClass().add("search-shortcut");
        searchBar.getChildren().addAll(searchIco, searchField, shortcut);

        // Add New button
        Button addBtn = new Button("+ Add New");
        addBtn.getStyleClass().add("btn-primary");

        header.getChildren().addAll(titleBlock, hSpacer, searchBar, addBtn);

        // Scrollable content wrapper
        centerPane = new StackPane();
        centerPane.getStyleClass().add("content-pane");
        ScrollPane scroll = new ScrollPane(centerPane);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(false);
        scroll.getStyleClass().add("content-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        center.getChildren().addAll(header, scroll);
        return center;
    }

    private void setHeader(String title, String bc) {
        if (headerTitle != null) headerTitle.setText(title);
        if (breadcrumb  != null) breadcrumb.setText(bc);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  VIEW A — Ministry Grid
    // ═══════════════════════════════════════════════════════════════════════

    private VBox buildMinistryGrid() {
        VBox wrapper = new VBox(20);
        wrapper.setPadding(new Insets(28));
        wrapper.setAlignment(Pos.TOP_LEFT);

        Label sub = new Label("Select a ministry to manage its members, attendance, and events.");
        sub.getStyleClass().add("grid-subtitle");

        FlowPane flow = new FlowPane();
        flow.setHgap(20);
        flow.setVgap(20);
        flow.setPadding(new Insets(4));

        for (String[] m : MINISTRIES) {
            String count = String.valueOf(dbManager.getDynamicCount(m[0]));
            flow.getChildren().add(buildMinistryCard(m[0], m[1], m[2], count));
        }

        wrapper.getChildren().addAll(sub, flow);
        return wrapper;
    }

    private StackPane buildMinistryCard(String name, String gradient, String emoji, String count) {
        StackPane card = new StackPane();
        card.setPrefSize(272, 158);
        card.getStyleClass().add("ministry-card");
        card.setStyle("-fx-background-color: " + gradient + ";");

        VBox inner = new VBox(10);
        inner.setPadding(new Insets(20));
        inner.setAlignment(Pos.TOP_LEFT);
        StackPane.setAlignment(inner, Pos.TOP_LEFT);

        // Top row: emoji + member count badge
        HBox top = new HBox();
        top.setAlignment(Pos.CENTER_LEFT);
        Label emojiLbl = new Label(emoji);
        emojiLbl.setStyle("-fx-font-size:26px;");
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        Label badge = new Label(count + " members");
        badge.getStyleClass().add("card-badge");
        top.getChildren().addAll(emojiLbl, topSpacer, badge);

        Label cardName = new Label(name);
        cardName.getStyleClass().add("card-name");

        inner.getChildren().addAll(top, cardName);

        // Arrow hint (bottom-right)
        Label arrow = new Label("→");
        arrow.getStyleClass().add("card-arrow");
        StackPane.setAlignment(arrow, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(arrow, new Insets(0, 18, 14, 0));

        card.getChildren().addAll(inner, arrow);

        // Hover scale
        card.setOnMouseEntered(e -> {
            card.setScaleX(1.04);
            card.setScaleY(1.04);
        });
        card.setOnMouseExited(e -> {
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });
        card.setOnMouseClicked(e -> {
            if ("Music Team".equals(name)) {
                setActiveNav("Ministries");
                showMusicTeam();
            } else if ("Simbalay".equals(name)) {
                setActiveNav("Ministries");
                showSimbalay();
            }
        });
        card.setStyle(card.getStyle() +
            "-fx-background-radius:16;" +
            "-fx-cursor:hand;" +
            "-fx-effect:dropshadow(three-pass-box,rgba(0,0,0,0.2),10,0,0,5);");
        return card;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  VIEW B — Drill-Down (Ministry Detail + Roster Table)
    // ═══════════════════════════════════════════════════════════════════════

    private VBox buildDrillDown(String name, String gradient, String emoji,
                                String count, String leader) {
        VBox wrapper = new VBox(0);
        wrapper.setPadding(new Insets(28, 28, 28, 28));

        // ── Banner ──────────────────────────────────────────────────────────
        HBox banner = new HBox(16);
        banner.getStyleClass().add("drill-banner");
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setStyle("-fx-background-color:" + gradient +
            ";-fx-background-radius:14;" +
            "-fx-padding:22 26;" +
            "-fx-effect:dropshadow(three-pass-box,rgba(0,0,0,0.2),10,0,0,5);");

        Label eLabel = new Label(emoji);
        eLabel.setStyle("-fx-font-size:34px;");

        VBox bannerInfo = new VBox(3);
        Label bannerName = new Label(name);
        bannerName.setStyle("-fx-font-size:22px;-fx-font-weight:700;-fx-text-fill:white;");
        Label bannerMeta = new Label(count + " members  ·  Led by " + leader);
        bannerMeta.setStyle("-fx-font-size:12.5px;-fx-text-fill:rgba(255,255,255,0.72);");
        bannerInfo.getChildren().addAll(bannerName, bannerMeta);

        Region bannerSpacer = new Region();
        HBox.setHgrow(bannerSpacer, Priority.ALWAYS);

        Button backBtn = new Button("← Back to Ministries");
        backBtn.getStyleClass().add("btn-back");
        backBtn.setOnAction(e -> showMinistryGrid());

        banner.getChildren().addAll(eLabel, bannerInfo, bannerSpacer, backBtn);

        // ── Tab Bar ──────────────────────────────────────────────────────────
        HBox tabBar = new HBox(0);
        tabBar.getStyleClass().add("tab-bar");

        StackPane[] tabPanels = new StackPane[3];
        tabPanels[0] = new StackPane(buildRosterTable());
        tabPanels[1] = new StackPane(buildPlaceholderPanel("Ministry details & settings coming soon."));
        tabPanels[2] = new StackPane(buildPlaceholderPanel("Events calendar coming soon."));
        for (StackPane p : tabPanels) {
            p.setAlignment(Pos.TOP_LEFT);
            p.setVisible(false);
            p.setManaged(false);
        }
        tabPanels[0].setVisible(true);
        tabPanels[0].setManaged(true);

        String[] tabNames = {"Roster", "Details", "Calendar / Events"};
        ToggleGroup tg = new ToggleGroup();
        for (int i = 0; i < tabNames.length; i++) {
            final int idx = i;
            ToggleButton tb = new ToggleButton(tabNames[i]);
            tb.setToggleGroup(tg);
            tb.getStyleClass().add("tab-btn");
            if (i == 0) { tb.setSelected(true); tb.getStyleClass().add("tab-active"); }
            tb.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                if (isSelected) {
                    tb.getStyleClass().add("tab-active");
                    for (int j = 0; j < tabPanels.length; j++) {
                        tabPanels[j].setVisible(j == idx);
                        tabPanels[j].setManaged(j == idx);
                    }
                } else {
                    tb.getStyleClass().remove("tab-active");
                }
            });
            tabBar.getChildren().add(tb);
        }

        // ── Panel container ─────────────────────────────────────────────────
        VBox panelContainer = new VBox();
        panelContainer.getChildren().addAll(tabPanels);
        VBox.setMargin(panelContainer, new Insets(0));

        wrapper.getChildren().addAll(banner, tabBar, panelContainer);
        return wrapper;
    }

    // ── Roster Table ─────────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private VBox buildRosterTable() {
        VBox box = new VBox();
        box.setPadding(new Insets(20, 0, 0, 0));

        TableView<RosterRow> table = new TableView<>();
        table.getStyleClass().add("roster-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(420);
        table.setPlaceholder(new Label("No members found."));

        // Name column with avatar
        TableColumn<RosterRow, RosterRow> nameCol = new TableColumn<>("NAME");
        nameCol.setCellValueFactory(cd ->
            new javafx.beans.property.SimpleObjectProperty<>(cd.getValue()));
        nameCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(RosterRow r, boolean empty) {
                super.updateItem(r, empty);
                if (empty || r == null) { setGraphic(null); return; }
                HBox cell = new HBox(10);
                cell.setAlignment(Pos.CENTER_LEFT);
                // Avatar circle
                StackPane ava = new StackPane();
                ava.setPrefSize(32, 32);
                ava.setMaxSize(32, 32);
                ava.setStyle("-fx-background-color:" + r.avatarColor +
                    ";-fx-background-radius:99;");
                Label ini = new Label(r.initials);
                ini.setStyle("-fx-font-size:11px;-fx-font-weight:700;-fx-text-fill:white;");
                ava.getChildren().add(ini);
                Label nameLbl = new Label(r.name);
                nameLbl.getStyleClass().add("member-name");
                cell.getChildren().addAll(ava, nameLbl);
                setGraphic(cell);
            }
        });
        nameCol.setMinWidth(200);

        TableColumn<RosterRow, String> birthCol    = dateCol("BIRTHDATE",       r -> r.birthdate);
        TableColumn<RosterRow, String> baptismCol  = dateCol("BAPTISM DAY",     r -> r.baptismDay);
        TableColumn<RosterRow, String> memberCol   = dateCol("MEMBERSHIP DATE", r -> r.membershipDate);

        // Actions column
        TableColumn<RosterRow, Void> actionsCol = new TableColumn<>("ACTIONS");
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final HBox box2 = new HBox(4);
            private final Button edit = iconBtn("✎", "btn-edit");
            private final Button xfer = iconBtn("⇄", "btn-transfer");
            private final Button del  = iconBtn("🗑", "btn-delete");
            { box2.getChildren().addAll(edit, xfer, del); box2.setAlignment(Pos.CENTER_LEFT); }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box2);
            }
        });
        actionsCol.setMaxWidth(120);
        actionsCol.setMinWidth(100);

        table.getColumns().addAll(nameCol, birthCol, baptismCol, memberCol, actionsCol);

        // Populate with sample data
        for (String[] r : ROSTER) {
            table.getItems().add(new RosterRow(r[0], r[1], r[2], r[3], r[4], r[5]));
        }

        box.getChildren().add(table);
        VBox.setVgrow(table, Priority.ALWAYS);
        return box;
    }

    private TableColumn<RosterRow, String> dateCol(String header,
            java.util.function.Function<RosterRow, String> getter) {
        TableColumn<RosterRow, String> col = new TableColumn<>(header);
        col.setCellValueFactory(cd ->
            new javafx.beans.property.SimpleStringProperty(getter.apply(cd.getValue())));
        col.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                setText(empty ? null : s);
                getStyleClass().add("date-cell");
            }
        });
        col.setMinWidth(130);
        return col;
    }

    private Button iconBtn(String text, String styleClass) {
        Button b = new Button(text);
        b.getStyleClass().addAll("action-btn", styleClass);
        return b;
    }

    // ── Placeholder panel ────────────────────────────────────────────────────
    private VBox buildPlaceholderPanel(String msg) {
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPrefHeight(320);
        Label lbl = new Label(msg);
        lbl.getStyleClass().add("placeholder-text");
        box.getChildren().add(lbl);
        return box;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  Inner model for table rows (not persisted — UI-only sample data)
    // ═══════════════════════════════════════════════════════════════════════
    public static class RosterRow {
        public final String name, birthdate, baptismDay, membershipDate, avatarColor, initials;
        public RosterRow(String name, String birthdate, String baptismDay,
                         String membershipDate, String avatarColor, String initials) {
            this.name = name; this.birthdate = birthdate;
            this.baptismDay = baptismDay; this.membershipDate = membershipDate;
            this.avatarColor = avatarColor; this.initials = initials;
        }
    }

    /**
     * Adds a new Simbalay location
     */
    private void addNewLocation() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add New Location");
        dialog.setHeaderText("Add New Simbalay Location");
        dialog.setContentText("Enter location name:");
        
        java.util.Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            String locationName = result.get().trim();
            if (dbManager.addLocation(locationName)) {
                showSimbalay();
            } else {
                Alert a = new Alert(Alert.AlertType.ERROR);
                a.setTitle("Add Failed");
                a.setHeaderText(null);
                a.setContentText("Failed to add location. It might already exist.");
                a.showAndWait();
            }
        }
    }
}
