package attendance_system;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.Node;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javafx.scene.layout.TilePane;

/**
 * Creates the Simbalay section view with location boxes and member tables
 */
public class SimbalaySectionView {
    private DatabaseManager dbManager;
    private Runnable onMainRefresh;
    private static final String[] GRADIENTS = new String[] {
        // Theme gradients: blue, red, yellow, violet; fallback cyan
        "linear-gradient(to right, #2c3e50, #4b79a1)",
        "linear-gradient(to right, #cb2d3e, #ef473a)",
        "linear-gradient(to right, #f2994a, #f2c94c)",
        "linear-gradient(to right, #834d9b, #d04ed6)",
        "linear-gradient(to right, #00c6ff, #0072ff)"
    };
    
    public SimbalaySectionView(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public void setOnMainRefresh(Runnable r) {
        this.onMainRefresh = r;
    }

    /**
     * Create the landing-style large department card with logo and hover effects
     */
    private VBox createLandingDepartmentCard(String department, String color, String locationName, Dialog<Void> parentDialog, VBox parentContent) {
        VBox card = new VBox();
        card.setPrefWidth(260);
        card.setPrefHeight(120);
        card.setMaxWidth(260);
        card.setMaxHeight(120);
        card.setPadding(new Insets(10));
        card.setAlignment(Pos.CENTER);

        // map department to gradient background
        String bg = switch (department) {
            case "UFM" -> "linear-gradient(to right, #2c3e50, #4b79a1)";
            case "UFW" -> "linear-gradient(to right, #cb2d3e, #ef473a)";
            case "UFY" -> "linear-gradient(to right, #f2994a, #f2c94c)";
            case "FCM" -> "linear-gradient(to right, #834d9b, #d04ed6)";
            default -> "linear-gradient(to right, #00c6ff, #0072ff)";
        };

        String baseStyle = "-fx-background-color: " + bg + "; -fx-background-radius: 20; -fx-cursor: hand; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.18), 12, 0, 0, 6);";
        card.setStyle(baseStyle);

        // Centered VBox with department name and count
        VBox inner = new VBox(6);
        inner.setAlignment(Pos.CENTER);

        Label deptLabel = new Label(department.equals("ALL") ? "ALL" : department);
        deptLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: 700; -fx-text-fill: #FFFFFF;");

        // fetch count: for ALL use location count, else count for this department at this location
        int count = 0;
        try {
            if ("ALL".equals(department)) {
                count = dbManager.getMemberCountForLocation(locationName);
            } else {
                java.util.List<Member> list = dbManager.getMembersByLocationAndDepartment(locationName, department);
                if (list != null) count = list.size();
            }
        } catch (Exception ex) {
            count = 0;
        }

        Label countLabel = new Label(String.valueOf(count));
        countLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: 400; -fx-text-fill: #FFFFFF;");

        inner.getChildren().addAll(deptLabel, countLabel);
        card.getChildren().add(inner);

        // Hover and click
        card.setOnMouseEntered(e -> {
            card.setScaleX(1.03);
            card.setScaleY(1.03);
            card.setStyle(baseStyle + " -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.26), 20, 0, 0, 10);");
            card.setCursor(javafx.scene.Cursor.HAND);
        });
        card.setOnMouseExited(e -> {
            card.setScaleX(1.0);
            card.setScaleY(1.0);
            card.setStyle(baseStyle);
            card.setCursor(javafx.scene.Cursor.DEFAULT);
        });

        card.setOnMouseClicked(e -> showDepartmentPage(department, locationName, parentDialog, parentContent));

        return card;
    }

    /**
     * Shows the department page with header (back button) and member list/grid
     */
    private void showDepartmentPage(String department, String locationName, Dialog<Void> parentDialog, VBox parentContent) {
        parentContent.getChildren().clear();

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        Button backBtn = new Button("←");
        backBtn.setTooltip(new Tooltip("Back"));
        backBtn.setStyle("-fx-background-color: transparent; -fx-font-size: 16px; -fx-cursor: hand;");
        backBtn.setOnAction(e -> refreshDepartmentView(parentDialog, locationName, parentContent));

        Label title = new Label(department.equals("ALL") ? "All Members - " + locationName : department + " - " + locationName);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: 700; -fx-text-fill: #2c3e50;");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(backBtn, title, spacer);

        // Fetch members
        java.util.List<Member> members;
        if (department.equals("ALL")) {
            members = dbManager.getMembersByLocation(locationName); // already sorted by SQL
        } else {
            members = dbManager.getMembersByLocationAndDepartment(locationName, department);
        }

        // Create content area
        VBox listArea = new VBox(10);
        listArea.setPadding(new Insets(10));

        if (department.equals("ALL")) {
            TableView<Member> table = new TableView<>();
            table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            TableColumn<Member, String> nameCol = new TableColumn<>("Name");
            nameCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("name"));
            nameCol.setSortType(TableColumn.SortType.ASCENDING);

            table.getColumns().add(nameCol);
            table.setItems(FXCollections.observableArrayList(members));
            table.getSortOrder().add(nameCol);
            table.sort();

            listArea.getChildren().add(table);
            VBox.setVgrow(table, Priority.ALWAYS);
        } else {
            TableView<Member> table = new TableView<>();
            table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            TableColumn<Member, String> nameCol = new TableColumn<>("Name");
            nameCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("name"));
            nameCol.setSortType(TableColumn.SortType.ASCENDING);

            TableColumn<Member, String> birthCol = new TableColumn<>("Birthdate");
            birthCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("birthdate"));
            birthCol.setMinWidth(150);

            TableColumn<Member, String> baptismCol = new TableColumn<>("Baptism Day");
            baptismCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("baptismDay"));
            baptismCol.setMinWidth(150);

            TableColumn<Member, String> membershipCol = new TableColumn<>("Membership Date");
            membershipCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("membershipDate"));
            membershipCol.setMinWidth(150);

            TableColumn<Member, Void> actionsCol = new TableColumn<>("Actions");
            actionsCol.setCellFactory(param -> new TableCell<Member, Void>() {
                private final HBox box = new HBox(8);
                private final Button edit = new Button("✎");
                private final Button del = new Button("✕");
                private final Button transfer = new Button("⇄");
                {
                    edit.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 14px;");
                    del.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-text-fill: #c0392b; -fx-font-size: 14px;");
                    transfer.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 14px; -fx-text-fill: #2980b9;");
                    box.getChildren().addAll(edit, transfer, del);
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        Member member = getTableView().getItems().get(getIndex());
                        edit.setOnAction(ev -> editMemberDialog(member, null, locationName, () -> showDepartmentPage(department, locationName, parentDialog, parentContent)));
                        transfer.setOnAction(ev -> {
                            java.util.List<String> locs = dbManager.getAllLocationNames();
                            ChoiceDialog<String> cd = new ChoiceDialog<>(locationName, locs);
                            cd.setTitle("Transfer Member");
                            cd.setHeaderText("Select destination Simbalay for " + member.getName());
                            cd.setContentText("Destination:");
                            cd.getItems().add(0, "None");
                            java.util.Optional<String> res = cd.showAndWait();
                            if (res.isPresent()) {
                                String dest = res.get();
                                Integer destId = null;
                                if (!"None".equals(dest)) destId = dbManager.getLocationId(dest);
                                if (dbManager.transferMember(member.getId(), destId)) {
                                    showDepartmentPage(department, locationName, parentDialog, parentContent);
                                    if (onMainRefresh != null) onMainRefresh.run();
                                } else {
                                    showErrorAlert("Transfer failed", "Could not transfer member. Check database.");
                                }
                            }
                        });
                        del.setOnAction(ev -> {
                            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                            confirm.setTitle("Delete Member");
                            confirm.setHeaderText(null);
                            confirm.setContentText("Delete " + member.getName() + "?");
                            if (confirm.showAndWait().get() == ButtonType.OK) {
                                dbManager.deleteMember(member.getId());
                                showDepartmentPage(department, locationName, parentDialog, parentContent);
                            }
                        });
                        setGraphic(box);
                    }
                }
            });

            table.getColumns().addAll(nameCol, birthCol, baptismCol, membershipCol, actionsCol);
            table.setItems(FXCollections.observableArrayList(members));
            table.getSortOrder().add(nameCol);
            table.sort();

            listArea.getChildren().add(table);
            VBox.setVgrow(table, Priority.ALWAYS);
        }

        parentContent.getChildren().addAll(header, listArea);
        VBox.setVgrow(listArea, Priority.ALWAYS);
    }
    
    public VBox createView(Runnable onAddLocation) {
        VBox sectionView = new VBox(20);
        sectionView.setPadding(new Insets(30));
        sectionView.setAlignment(Pos.TOP_CENTER);
        sectionView.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #f1f4f9);");
        
        Label titleLabel = new Label("Simbalay");
        titleLabel.setStyle("-fx-font-size: 42px; -fx-font-weight: bold; -fx-text-fill: #1a2a6c; -fx-font-family: 'Segoe UI', 'Helvetica Neue', Arial;");
        
        // Create the flow for location boxes so they wrap dynamically
        FlowPane flow = new FlowPane();
        flow.setHgap(20);
        flow.setVgap(20);
        flow.setAlignment(Pos.CENTER);
        flow.setPrefWrapLength(900);

        // Build boxes from DB locations
        java.util.List<String> locations = dbManager.getAllLocationNames();
        for (String loc : locations) {
            String gradient = GRADIENTS[Math.abs(loc.hashCode()) % GRADIENTS.length];
            flow.getChildren().add(createLocationBox(loc, gradient));
        }
        // add the add-location box at the end
        flow.getChildren().add(createAddLocationBox(onAddLocation));

        sectionView.getChildren().addAll(titleLabel, flow);
        return sectionView;
    }
    
    /**
     * Creates a location box that opens a member table when clicked
     */
    private StackPane createLocationBox(String locationName, String gradient) {
        StackPane box = new StackPane();
        box.setPrefWidth(260);
        box.setPrefHeight(120);
        box.setMaxWidth(260);
        box.setMaxHeight(120);

        String baseStyle = "-fx-background-color: " + (gradient == null ? GRADIENTS[Math.abs(locationName.hashCode()) % GRADIENTS.length] : gradient) + "; -fx-background-radius: 20; -fx-cursor: hand; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.18), 12, 0, 0, 6);";
        box.setStyle(baseStyle);

        HBox content = new HBox(14);
        content.setPadding(new Insets(10, 16, 10, 16));
        content.setAlignment(Pos.CENTER_LEFT);

        Label initial = new Label(locationName.substring(0, 1).toUpperCase());
        initial.setStyle("-fx-font-size: 44px; -fx-font-weight: 800; -fx-text-fill: white;");

        Label nameLabel = new Label(locationName);
        nameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: 700; -fx-text-fill: white;");

        int count = dbManager.getMemberCountForLocation(locationName);
        Label countLabel = new Label(String.valueOf(count));
        countLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: 400; -fx-text-fill: white;");

        VBox right = new VBox(6);
        right.setAlignment(Pos.CENTER_LEFT);
        right.getChildren().addAll(nameLabel, countLabel);

        content.getChildren().addAll(initial, right);
        box.getChildren().add(content);

        box.setOnMouseEntered(e -> {
            box.setScaleX(1.03);
            box.setScaleY(1.03);
            box.setStyle(baseStyle + " -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.26), 20, 0, 0, 10);");
        });
        box.setOnMouseExited(e -> {
            box.setScaleX(1.0);
            box.setScaleY(1.0);
            box.setStyle(baseStyle);
        });

        box.setOnMouseClicked(e -> openLocationMembers(locationName));

        // Context menu: Edit location name
        box.setOnContextMenuRequested(e -> {
            ContextMenu menu = new ContextMenu();
            MenuItem edit = new MenuItem("Edit Name");
            edit.setOnAction(ae -> {
                TextInputDialog td = new TextInputDialog(locationName);
                td.setTitle("Edit Simbalay Name");
                td.setHeaderText("Rename Simbalay");
                td.setContentText("New name:");
                java.util.Optional<String> res = td.showAndWait();
                if (res.isPresent()) {
                    String newName = res.get().trim();
                    if (!newName.isEmpty()) {
                        int id = dbManager.getLocationId(locationName);
                        if (id != -1) {
                            boolean ok = dbManager.updateLocationName(id, newName);
                            if (ok) {
                                if (onMainRefresh != null) onMainRefresh.run();
                            } else {
                                showErrorAlert("Rename Failed", "Could not rename Simbalay. Name may already exist.");
                            }
                        }
                    }
                }
            });

            MenuItem delete = new MenuItem("Delete Simbalay");
            delete.setOnAction(ae -> {
                ChoiceDialog<String> choice = new ChoiceDialog<>("Nullify members (set to None)", java.util.Arrays.asList("Nullify members (set to None)", "Delete members", "Reassign members to another Simbalay"));
                choice.setTitle("Delete Simbalay - Options");
                choice.setHeaderText("Choose what to do with members assigned to this Simbalay:");
                choice.setContentText("Action:");
                java.util.Optional<String> cres = choice.showAndWait();
                if (cres.isPresent()) {
                    String sel = cres.get();
                    int id = dbManager.getLocationId(locationName);
                    if (id == -1) {
                        showErrorAlert("Not found", "Simbalay not found in database.");
                        return;
                    }
                    boolean ok = false;
                    if (sel.startsWith("Nullify")) {
                        ok = dbManager.deleteLocation(id, 0, null);
                    } else if (sel.startsWith("Delete")) {
                        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                        confirm.setTitle("Confirm Delete Members");
                        confirm.setHeaderText("Permanently delete members?");
                        confirm.setContentText("This will permanently delete all members assigned to '" + locationName + "'. Continue?");
                        java.util.Optional<ButtonType> rc = confirm.showAndWait();
                        if (rc.isPresent() && rc.get() == ButtonType.OK) {
                            ok = dbManager.deleteLocation(id, 1, null);
                        }
                    } else if (sel.startsWith("Reassign")) {
                        java.util.List<String> locs = dbManager.getAllLocationNames();
                        locs.removeIf(s -> s.equalsIgnoreCase(locationName));
                        if (locs.isEmpty()) {
                            showErrorAlert("No destination", "No other Simbalay available to reassign members to.");
                        } else {
                            ChoiceDialog<String> cd = new ChoiceDialog<>(locs.get(0), locs);
                            cd.setTitle("Reassign Members");
                            cd.setHeaderText("Select destination Simbalay for members of '" + locationName + "'");
                            cd.setContentText("Destination:");
                            java.util.Optional<String> dest = cd.showAndWait();
                            if (dest.isPresent()) {
                                Integer destId = dbManager.getLocationId(dest.get());
                                if (destId != -1) {
                                    ok = dbManager.deleteLocation(id, 2, destId);
                                }
                            }
                        }
                    }

                    if (ok) {
                        showSuccessAlert("Deleted", "Simbalay '" + locationName + "' deleted.");
                        if (onMainRefresh != null) onMainRefresh.run();
                    } else {
                        // only show error if operation definitively failed (not cancelled)
                        // simple heuristic: if choice dialog was selected and ok==false, show generic failure
                        showErrorAlert("Delete Failed", "Could not delete Simbalay or operation was cancelled.");
                    }
                }
            });

            menu.getItems().addAll(edit, delete);
            menu.show(box, e.getScreenX(), e.getScreenY());
        });

        return box;
    }
    
    /**
     * Creates the add location button
     */
    private StackPane createAddLocationBox(Runnable onAddLocation) {
        StackPane box = new StackPane();
        box.setPrefSize(260, 120);
        String baseStyle = "-fx-background-color: #ffffff; -fx-border-color: #dcdde1; -fx-border-style: dashed; -fx-border-width: 2; -fx-border-radius: 25; -fx-background-radius: 25; -fx-cursor: hand;";
        box.setStyle(baseStyle);
        
        Label plusLabel = new Label("+");
        plusLabel.setStyle("-fx-font-size: 70px; -fx-text-fill: #dcdde1;");
        
        box.getChildren().add(plusLabel);
        
        // Mouse hover effect
        box.setOnMouseEntered(e -> {
            box.setStyle("-fx-background-color: #f9f9f9; -fx-border-color: #2a5298; -fx-border-style: dashed; -fx-border-width: 2; -fx-border-radius: 25; -fx-background-radius: 25; -fx-cursor: hand;");
            plusLabel.setStyle("-fx-font-size: 70px; -fx-text-fill: #2a5298;");
            box.setScaleX(1.05);
            box.setScaleY(1.05);
        });
        
        box.setOnMouseExited(e -> {
            box.setStyle(baseStyle);
            plusLabel.setStyle("-fx-font-size: 70px; -fx-text-fill: #dcdde1;");
            box.setScaleX(1.0);
            box.setScaleY(1.0);
        });
        
        box.setOnMouseClicked(e -> onAddLocation.run());
        
        return box;
    }
    
    /**
     * Opens a dialog showing members organized by department
     */
    private void openLocationMembers(String locationName) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(locationName + " - Members by Department");
        dialog.setHeaderText(null);
        
        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));
        mainContent.setStyle("-fx-background-color: #f8f9fa; -fx-font-family: 'Segoe UI', 'Helvetica Neue', Arial;");
        
        // Header with location name and add member button (kept small on landing page)
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        Label headerLabel = new Label(locationName + " Members");
        headerLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: 600; -fx-text-fill: #2c3e50;");

        Button addMemberBtn = new Button("➕");
        addMemberBtn.setTooltip(new Tooltip("Add Member"));
        addMemberBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-background-radius: 50; -fx-padding: 8; -fx-cursor: hand;");
        addMemberBtn.setOnAction(e -> addMemberDialog(locationName, null, () -> refreshDepartmentView(dialog, locationName, mainContent)));

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        headerBox.getChildren().addAll(headerLabel, spacer, addMemberBtn);
        
        // Get all members from database
        java.util.List<Member> allMembers = dbManager.getMembersByLocation(locationName);
        
        // Create 5 department cards (landing page) using FlowPane so cards wrap dynamically
        FlowPane cardsPane = new FlowPane();
        cardsPane.setHgap(20);
        cardsPane.setVgap(20);
        cardsPane.setAlignment(Pos.CENTER);
        cardsPane.setPrefWrapLength(760); // preferred wrap width so items flow to next row
        cardsPane.setStyle("-fx-padding: 20; -fx-alignment: center;");

        VBox ufmCard = createLandingDepartmentCard("UFM", "#3498db", locationName, dialog, mainContent);
        VBox ufwCard = createLandingDepartmentCard("UFW", "#e74c3c", locationName, dialog, mainContent);
        VBox ufyCard = createLandingDepartmentCard("UFY", "#f39c12", locationName, dialog, mainContent);
        VBox fcmCard = createLandingDepartmentCard("FCM", "#9b59b6", locationName, dialog, mainContent);
        VBox allCard = createLandingDepartmentCard("ALL", "#95a5a6", locationName, dialog, mainContent);

        cardsPane.getChildren().addAll(ufmCard, ufwCard, ufyCard, fcmCard, allCard);

        ScrollPane scrollPane = new ScrollPane(cardsPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-padding: 0;");
        
        mainContent.getChildren().addAll(headerBox, scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        dialog.getDialogPane().setContent(mainContent);
        // Resize to fit typical laptop screens comfortably
        dialog.getDialogPane().setPrefSize(1000, 640);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.setOnHidden(e -> {
            if (onMainRefresh != null) onMainRefresh.run();
        });

        dialog.showAndWait();
    }
    
    /**
     * Creates a department card showing members of that department
     */
    private VBox createDepartmentCard(String department, String color, java.util.List<Member> allMembers, String locationName, Dialog<Void> parentDialog, VBox parentContent) {
        // Deprecated for landing; kept if needed elsewhere. Creates detailed card used when listing within department page.
        VBox card = new VBox(10);
        card.setPrefSize(350, 350);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-border-color: " + color + "; -fx-border-width: 2; -fx-background-color: #ffffff; -fx-background-radius: 10; -fx-border-radius: 10;");

        // Header with department name
        Label deptLabel = new Label(department);
        deptLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        // Filter members by department and sort alphabetically
        java.util.List<Member> deptMembers = allMembers.stream()
            .filter(m -> m.getDepartment() != null && m.getDepartment().equals(department))
            .sorted((m1, m2) -> m1.getName().compareToIgnoreCase(m2.getName()))
            .collect(java.util.stream.Collectors.toList());

        // Create list view for members (full details)
        ListView<Member> memberListView = new ListView<>();
        memberListView.setPrefHeight(280);
        memberListView.setStyle("-fx-control-inner-background: #f9f9f9; -fx-padding: 5;");

        ObservableList<Member> observableMembers = FXCollections.observableArrayList(deptMembers);
        memberListView.setItems(observableMembers);
        memberListView.setCellFactory(param -> new ListCell<Member>() {
            @Override
            protected void updateItem(Member member, boolean empty) {
                super.updateItem(member, empty);
                if (empty || member == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox cellContent = new HBox(10);
                    cellContent.setAlignment(Pos.CENTER_LEFT);
                    cellContent.setPadding(new Insets(5));

                    // Member info
                    VBox memberInfo = new VBox(3);
                    Label nameLabel = new Label(member.getName());
                    nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
                    Label birthdateLabel = new Label("Birthdate: " + (member.getBirthdate() != null && !member.getBirthdate().isEmpty() ? member.getBirthdate() : "N/A"));
                    birthdateLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #7f8c8d;");
                    Label baptismLabel = new Label("Baptism: " + (member.getBaptismDay() != null && !member.getBaptismDay().isEmpty() ? member.getBaptismDay() : "N/A"));
                    baptismLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #7f8c8d;");
                    Label membershipLabel = new Label("Member: " + (member.getMembershipDate() != null && !member.getMembershipDate().isEmpty() ? member.getMembershipDate() : "N/A"));
                    membershipLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #7f8c8d;");

                    memberInfo.getChildren().addAll(nameLabel, birthdateLabel, baptismLabel, membershipLabel);

                    // Edit button with pencil icon
                    Button editBtn = new Button("✎");
                    editBtn.setStyle("-fx-font-size: 14px; -fx-padding: 4 8; -fx-background-color: transparent; -fx-cursor: hand;");
                    Tooltip editTooltip = new Tooltip("Edit");
                    Tooltip.install(editBtn, editTooltip);
                    editBtn.setOnAction(e -> editMemberDialog(member, null, locationName, () -> refreshDepartmentView(parentDialog, locationName, parentContent)));

                    // Delete button
                    Button deleteBtn = new Button("✕");
                    deleteBtn.setStyle("-fx-font-size: 14px; -fx-padding: 4 8; -fx-background-color: transparent; -fx-text-fill: #c0392b; -fx-cursor: hand;");
                    Tooltip deleteTooltip = new Tooltip("Delete");
                    Tooltip.install(deleteBtn, deleteTooltip);
                    deleteBtn.setOnAction(e -> {
                        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                        confirm.setTitle("Delete Member");
                        confirm.setHeaderText("Confirm Deletion");
                        confirm.setContentText("Are you sure you want to delete " + member.getName() + "?");
                        if (confirm.showAndWait().get() == ButtonType.OK) {
                            dbManager.deleteMember(member.getId());
                            refreshDepartmentView(parentDialog, locationName, parentContent);
                        }
                    });

                    VBox buttons = new VBox(5);
                    buttons.getChildren().addAll(editBtn, deleteBtn);

                    cellContent.getChildren().addAll(memberInfo, buttons);
                    HBox.setHgrow(memberInfo, Priority.ALWAYS);
                    setGraphic(cellContent);
                }
            }
        });

        card.getChildren().addAll(deptLabel, memberListView);
        return card;
    }
    
    /**
     * Creates the ALL card showing only member names sorted alphabetically
     */
    private VBox createAllCard(String department, String color, java.util.List<Member> allMembers, String locationName, Dialog<Void> parentDialog, VBox parentContent) {
        // Deprecated for landing; kept if needed. This shows names-only list.
        VBox card = new VBox(10);
        card.setPrefSize(350, 350);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-border-color: " + color + "; -fx-border-width: 2; -fx-background-color: #ffffff; -fx-background-radius: 10; -fx-border-radius: 10;");

        Label allLabel = new Label(department);
        allLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        java.util.List<Member> sortedMembers = allMembers.stream()
            .sorted((m1, m2) -> m1.getName().compareToIgnoreCase(m2.getName()))
            .collect(java.util.stream.Collectors.toList());

        ListView<Member> allListView = new ListView<>();
        allListView.setPrefHeight(280);
        allListView.setStyle("-fx-control-inner-background: #f9f9f9; -fx-padding: 5;");

        ObservableList<Member> observableMembers = FXCollections.observableArrayList(sortedMembers);
        allListView.setItems(observableMembers);
        allListView.setCellFactory(param -> new ListCell<Member>() {
            @Override
            protected void updateItem(Member member, boolean empty) {
                super.updateItem(member, empty);
                if (empty || member == null) {
                    setText(null);
                } else {
                    setText("• " + member.getName());
                    setStyle("-fx-font-size: 12px; -fx-padding: 5;");
                }
            }
        });

        card.getChildren().addAll(allLabel, allListView);
        return card;
    }
    
    /**
     * Refreshes the department view by closing and reopening
     */
    private void refreshDepartmentView(Dialog<Void> dialog, String locationName, VBox parentContent) {
        parentContent.getChildren().clear();

        // Rebuild the clean landing page (large department cards) so Back returns here
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        Label headerLabel = new Label(locationName + " Members");
        headerLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Button addMemberBtn = new Button("➕");
        addMemberBtn.setTooltip(new Tooltip("Add Member"));
        addMemberBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-background-radius: 50; -fx-padding: 8; -fx-cursor: hand;");
        addMemberBtn.setOnAction(e -> addMemberDialog(locationName, null, () -> refreshDepartmentView(dialog, locationName, parentContent)));

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        headerBox.getChildren().addAll(headerLabel, spacer, addMemberBtn);

        // Create landing cards (logos + names). Clicking navigates into department pages.
        TilePane cardsPane = new TilePane();
        cardsPane.setHgap(30);
        cardsPane.setVgap(30);
        cardsPane.setPrefColumns(3);
        cardsPane.setStyle("-fx-padding: 20; -fx-alignment: center;");

        VBox ufmCard = createLandingDepartmentCard("UFM", "#3498db", locationName, dialog, parentContent);
        VBox ufwCard = createLandingDepartmentCard("UFW", "#e74c3c", locationName, dialog, parentContent);
        VBox ufyCard = createLandingDepartmentCard("UFY", "#f39c12", locationName, dialog, parentContent);
        VBox fcmCard = createLandingDepartmentCard("FCM", "#9b59b6", locationName, dialog, parentContent);
        VBox allCard = createLandingDepartmentCard("ALL", "#95a5a6", locationName, dialog, parentContent);

        cardsPane.getChildren().addAll(ufmCard, ufwCard, ufyCard, fcmCard, allCard);

        ScrollPane scrollPane = new ScrollPane(cardsPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-padding: 0;");

        parentContent.getChildren().addAll(headerBox, scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
    }
    
    /**
     * Creates the member table with columns
     */
    private TableView<Member> createMemberTable(String locationName) {
        TableView<Member> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(300);
        table.setStyle("-fx-background-radius: 10; -fx-border-radius: 10; -fx-border-color: #dcdde1;");
        
        // Create columns
        TableColumn<Member, String> nameCol = new TableColumn<>("Member Name");
        nameCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("name"));
        
        TableColumn<Member, String> birthdateCol = new TableColumn<>("Birthdate");
        birthdateCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getBirthdate() != null && !cellData.getValue().getBirthdate().isEmpty() 
                    ? cellData.getValue().getBirthdate() 
                    : "N/A"
            )
        );
        
        TableColumn<Member, String> baptismCol = new TableColumn<>("Baptism Day");
        baptismCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getBaptismDay() != null && !cellData.getValue().getBaptismDay().isEmpty() 
                    ? cellData.getValue().getBaptismDay() 
                    : "N/A"
            )
        );
        
        TableColumn<Member, String> membershipCol = new TableColumn<>("Membership Date");
        membershipCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getMembershipDate() != null && !cellData.getValue().getMembershipDate().isEmpty() 
                    ? cellData.getValue().getMembershipDate() 
                    : "N/A"
            )
        );
        
        // Action column for edit button
        TableColumn<Member, Void> actionCol = new TableColumn<>("Edit");
        actionCol.setCellFactory(param -> new TableCell<Member, Void>() {
            private final Button editBtn = new Button("Edit");
            
            {
                editBtn.setStyle("-fx-padding: 6px 12px; -fx-font-size: 10px; -fx-background-color: #f39c12; -fx-text-fill: white; -fx-border-radius: 5; -fx-cursor: hand; -fx-font-weight: bold;");
                editBtn.setOnMouseEntered(e -> editBtn.setStyle("-fx-padding: 6px 12px; -fx-font-size: 10px; -fx-background-color: #e67e22; -fx-text-fill: white; -fx-border-radius: 5; -fx-cursor: hand; -fx-font-weight: bold;"));
                editBtn.setOnMouseExited(e -> editBtn.setStyle("-fx-padding: 6px 12px; -fx-font-size: 10px; -fx-background-color: #f39c12; -fx-text-fill: white; -fx-border-radius: 5; -fx-cursor: hand; -fx-font-weight: bold;"));
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableView().getItems().isEmpty()) {
                    setGraphic(null);
                } else {
                    Member member = getTableView().getItems().get(getIndex());
                    editBtn.setOnAction(event -> {
                        editMemberDialog(member, getTableView(), locationName, () -> loadMembersIntoTable(getTableView(), locationName));
                    });
                    setGraphic(editBtn);
                }
            }
        });
        
        table.getColumns().addAll(nameCol, birthdateCol, baptismCol, membershipCol, actionCol);
        
        return table;
    }
    
    /**
     * Loads members from database into the table
     */
    private void loadMembersIntoTable(TableView<Member> table, String locationName) {
        ObservableList<Member> members = FXCollections.observableArrayList(
            dbManager.getMembersByLocation(locationName)
        );
        table.setItems(members);
    }
    
    /**
     * Opens dialog to add a new member with text fields for dates and department dropdown
     */
    private void addMemberDialog(String locationName, TableView<Member> table, Runnable onRefresh) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Add New Member");
        dialog.setHeaderText("Add a new member to " + locationName);
        
        VBox content = new VBox(12);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: #f8f9fa;");
        
        // Member Name
        HBox nameBox = new HBox(10);
        nameBox.setAlignment(Pos.CENTER_LEFT);
        Label nameLabel = new Label("Member Name:");
        nameLabel.setPrefWidth(140);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");
        TextField nameField = new TextField();
        nameField.setPromptText("Enter member name");
        nameField.setPrefWidth(250);
        nameField.setStyle("-fx-padding: 8px; -fx-font-size: 11px;");
        nameBox.getChildren().addAll(nameLabel, nameField);
        
        // Department dropdown
        HBox deptBox = new HBox(10);
        deptBox.setAlignment(Pos.CENTER_LEFT);
        Label deptLabel = new Label("Department:");
        deptLabel.setPrefWidth(140);
        deptLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");
        ComboBox<String> deptCombo = new ComboBox<>();
        deptCombo.setItems(FXCollections.observableArrayList("UFM", "UFW", "UFY", "FCM"));
        deptCombo.setPrefWidth(250);
        deptCombo.setStyle("-fx-padding: 8px; -fx-font-size: 11px;");
        deptCombo.setPromptText("Select department");
        deptBox.getChildren().addAll(deptLabel, deptCombo);
        
        // Birthdate - text input
        HBox birthdateBox = new HBox(10);
        birthdateBox.setAlignment(Pos.CENTER_LEFT);
        Label birthdateLabel = new Label("Birthdate:");
        birthdateLabel.setPrefWidth(140);
        birthdateLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");
        TextField birthdateInput = new TextField();
        birthdateInput.setPromptText("e.g., August 16, 2005");
        birthdateInput.setPrefWidth(250);
        birthdateInput.setStyle("-fx-padding: 8px; -fx-font-size: 11px;");
        birthdateBox.getChildren().addAll(birthdateLabel, birthdateInput);
        
        // Baptism Day - text input
        HBox baptismBox = new HBox(10);
        baptismBox.setAlignment(Pos.CENTER_LEFT);
        Label baptismLabel = new Label("Baptism Day:");
        baptismLabel.setPrefWidth(140);
        baptismLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");
        TextField baptismInput = new TextField();
        baptismInput.setPromptText("e.g., August 16, 2005");
        baptismInput.setPrefWidth(250);
        baptismInput.setStyle("-fx-padding: 8px; -fx-font-size: 11px;");
        baptismBox.getChildren().addAll(baptismLabel, baptismInput);
        
        // Membership Date - text input
        HBox membershipBox = new HBox(10);
        membershipBox.setAlignment(Pos.CENTER_LEFT);
        Label membershipLabel = new Label("Membership Date:");
        membershipLabel.setPrefWidth(140);
        membershipLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");
        TextField membershipInput = new TextField();
        membershipInput.setPromptText("e.g., August 16, 2005");
        membershipInput.setPrefWidth(250);
        membershipInput.setStyle("-fx-padding: 8px; -fx-font-size: 11px;");
        membershipBox.getChildren().addAll(membershipLabel, membershipInput);
        
        content.getChildren().addAll(
            nameBox,
            deptBox,
            birthdateBox,
            baptismBox,
            membershipBox
        );
        
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefSize(550, 380);
        
        ButtonType saveType = new ButtonType("Save Member", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        // Inline error labels (kept visible so form values remain)
        Label nameError = new Label();
        nameError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 11px;");
        nameError.setVisible(false);
        Label deptError = new Label();
        deptError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 11px;");
        deptError.setVisible(false);
        Label dateError = new Label();
        dateError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 11px;");
        dateError.setVisible(false);

        content.getChildren().addAll(nameError, deptError, dateError);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            // clear previous errors
            nameError.setVisible(false);
            deptError.setVisible(false);
            dateError.setVisible(false);

            String name = nameField.getText().trim();
            String department = deptCombo.getValue();
            String birthdate = birthdateInput.getText().trim();
            String baptism = baptismInput.getText().trim();
            String membership = membershipInput.getText().trim();

            boolean hasError = false;
            if (name.isEmpty()) {
                nameError.setText("Name is required.");
                nameError.setVisible(true);
                hasError = true;
            }
            if (department == null) {
                deptError.setText("Please select a department.");
                deptError.setVisible(true);
                hasError = true;
            }

            // Validate dates format without clearing fields
            try {
                String validBirthdate = birthdate.isEmpty() ? "" : birthdate;
                String validBaptism = baptism.isEmpty() ? "" : baptism;
                String validMembership = membership.isEmpty() ? "" : membership;
                if (!hasError) {
                    if (dbManager.addMember(locationName, name, validBirthdate, validBaptism, validMembership, department)) {
                        showSuccessAlert("Success", "Member '" + name + "' has been added successfully!");
                        if (onRefresh != null) {
                            onRefresh.run();
                        } else if (table != null) {
                            loadMembersIntoTable(table, locationName);
                        }
                        // close dialog explicitly
                        dialog.close();
                    } else {
                        showErrorAlert("Database Error", "Failed to add member. Please check your database connection.");
                    }
                }
            } catch (DateTimeParseException ex) {
                dateError.setText("Invalid date format. Use: Month Day, Year (e.g., August 16, 2005)");
                dateError.setVisible(true);
                hasError = true;
            }

            if (hasError) {
                ev.consume(); // prevent dialog from closing
            }
        });

        dialog.showAndWait();
    }
    
    /**
     * Opens dialog to edit an existing member
     */
    private void editMemberDialog(Member member, TableView<Member> table, String locationName, Runnable onRefresh) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Edit Member");
        dialog.setHeaderText("Edit details for " + member.getName());
        
        VBox content = new VBox(12);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: #f8f9fa;");
        
        // Member Name
        HBox nameBox = new HBox(10);
        nameBox.setAlignment(Pos.CENTER_LEFT);
        Label nameLabel = new Label("Member Name:");
        nameLabel.setPrefWidth(140);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");
        TextField nameField = new TextField(member.getName());
        nameField.setPrefWidth(250);
        nameField.setStyle("-fx-padding: 8px; -fx-font-size: 11px;");
        nameBox.getChildren().addAll(nameLabel, nameField);
        
        // Department dropdown
        HBox deptBox = new HBox(10);
        deptBox.setAlignment(Pos.CENTER_LEFT);
        Label deptLabel = new Label("Department:");
        deptLabel.setPrefWidth(140);
        deptLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");
        ComboBox<String> deptCombo = new ComboBox<>();
        deptCombo.setItems(FXCollections.observableArrayList("UFM", "UFW", "UFY", "FCM"));
        deptCombo.setPrefWidth(250);
        deptCombo.setStyle("-fx-padding: 8px; -fx-font-size: 11px;");
        deptCombo.setPromptText("Select department");
        if (member.getDepartment() != null && !member.getDepartment().isEmpty()) {
            deptCombo.setValue(member.getDepartment());
        }
        deptBox.getChildren().addAll(deptLabel, deptCombo);
        
        // Birthdate - text input
        HBox birthdateBox = new HBox(10);
        birthdateBox.setAlignment(Pos.CENTER_LEFT);
        Label birthdateLabel = new Label("Birthdate:");
        birthdateLabel.setPrefWidth(140);
        birthdateLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");
        TextField birthdateInput = new TextField();
        birthdateInput.setPromptText("e.g., August 16, 2005");
        birthdateInput.setPrefWidth(250);
        birthdateInput.setStyle("-fx-padding: 8px; -fx-font-size: 11px;");
        if (member.getBirthdate() != null && !member.getBirthdate().isEmpty()) birthdateInput.setText(member.getBirthdate());
        birthdateBox.getChildren().addAll(birthdateLabel, birthdateInput);
        
        // Baptism Day - text input
        HBox baptismBox = new HBox(10);
        baptismBox.setAlignment(Pos.CENTER_LEFT);
        Label baptismLabel = new Label("Baptism Day:");
        baptismLabel.setPrefWidth(140);
        baptismLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");
        TextField baptismInput = new TextField();
        baptismInput.setPromptText("e.g., August 16, 2005");
        baptismInput.setPrefWidth(250);
        baptismInput.setStyle("-fx-padding: 8px; -fx-font-size: 11px;");
        if (member.getBaptismDay() != null && !member.getBaptismDay().isEmpty()) baptismInput.setText(member.getBaptismDay());
        baptismBox.getChildren().addAll(baptismLabel, baptismInput);
        
        // Membership Date - text input
        HBox membershipBox = new HBox(10);
        membershipBox.setAlignment(Pos.CENTER_LEFT);
        Label membershipLabel = new Label("Membership Date:");
        membershipLabel.setPrefWidth(140);
        membershipLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");
        TextField membershipInput = new TextField();
        membershipInput.setPromptText("e.g., August 16, 2005");
        membershipInput.setPrefWidth(250);
        membershipInput.setStyle("-fx-padding: 8px; -fx-font-size: 11px;");
        if (member.getMembershipDate() != null && !member.getMembershipDate().isEmpty()) membershipInput.setText(member.getMembershipDate());
        membershipBox.getChildren().addAll(membershipLabel, membershipInput);
        
        content.getChildren().addAll(
            nameBox,
            deptBox,
            birthdateBox,
            baptismBox,
            membershipBox
        );
        
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefSize(550, 380);
        
        ButtonType saveType = new ButtonType("Update Member", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        Label nameError = new Label();
        nameError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 11px;");
        nameError.setVisible(false);
        Label deptError = new Label();
        deptError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 11px;");
        deptError.setVisible(false);
        Label dateError = new Label();
        dateError.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 11px;");
        dateError.setVisible(false);

        content.getChildren().addAll(nameError, deptError, dateError);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            nameError.setVisible(false);
            deptError.setVisible(false);
            dateError.setVisible(false);

            String name = nameField.getText().trim();
            String department = deptCombo.getValue();
            String birthdate = birthdateInput.getText().trim();
            String baptism = baptismInput.getText().trim();
            String membership = membershipInput.getText().trim();

            boolean hasError = false;
            if (name.isEmpty()) {
                nameError.setText("Name is required.");
                nameError.setVisible(true);
                hasError = true;
            }
            if (department == null) {
                deptError.setText("Please select a department.");
                deptError.setVisible(true);
                hasError = true;
            }

            try {
                String validBirthdate = birthdate.isEmpty() ? "" : birthdate;
                String validBaptism = baptism.isEmpty() ? "" : baptism;
                String validMembership = membership.isEmpty() ? "" : membership;

                if (!hasError) {
                    if (dbManager.updateMember(member.getId(), name, validBirthdate, validBaptism, validMembership, department)) {
                        showSuccessAlert("Success", "Member details updated successfully!");
                        if (onRefresh != null) {
                            onRefresh.run();
                        } else if (table != null) {
                            loadMembersIntoTable(table, locationName);
                        }
                        dialog.close();
                    } else {
                        showErrorAlert("Database Error", "Failed to update member. Please try again.");
                    }
                }
            } catch (DateTimeParseException ex) {
                dateError.setText("Invalid date format. Use: Month Day, Year (e.g., August 16, 2005)");
                dateError.setVisible(true);
                hasError = true;
            }

            if (hasError) {
                ev.consume();
            }
        });

        dialog.showAndWait();
    }

    /**
     * Shows a success alert
     */
    private void showSuccessAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    /**
     * Shows a warning alert
     */
    private void showWarningAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Shows an error alert
     */
    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    /**
     * Formats date input for storage - accepts multiple formats and returns word-based format
     * Accepts: "August 16, 2005", "Aug 16, 2005", "8/16/2005", "08/16/2005", "2005-08-16"
     * Returns: "August 16, 2005"
     */
    private String formatDateForStorage(String dateStr) throws DateTimeParseException {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return "";
        }
        
        dateStr = dateStr.trim();
        LocalDate date = null;
        
        // Try various date formats
        DateTimeFormatter[] formatters = {
            DateTimeFormatter.ofPattern("MMMM d, yyyy"),      // August 16, 2005
            DateTimeFormatter.ofPattern("MMM d, yyyy"),       // Aug 16, 2005
            DateTimeFormatter.ofPattern("M/d/yyyy"),          // 8/16/2005
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),        // 08/16/2005
            DateTimeFormatter.ISO_LOCAL_DATE                  // 2005-08-16
        };
        
        for (DateTimeFormatter formatter : formatters) {
            try {
                date = LocalDate.parse(dateStr, formatter);
                break;
            } catch (DateTimeParseException e) {
                // Try next formatter
            }
        }
        
        if (date == null) {
            throw new DateTimeParseException("Unable to parse date: " + dateStr, dateStr, 0);
        }
        
        // Return in word-based format
        return date.format(DateTimeFormatter.ofPattern("MMMM d, yyyy"));
    }

    /**
     * Small reusable date input control: day spinner, month prev/next, year textfield.
     */
    private static class DateInput {
        private final Spinner<Integer> daySpinner = new Spinner<>(1,31,1);
        private final Label monthLabel = new Label();
        private final TextField yearField = new TextField();
        private final HBox node;
        private int month = 1; // 1-12

        DateInput() {
            java.time.LocalDate now = java.time.LocalDate.now();
            this.month = now.getMonthValue();
            daySpinner.getValueFactory().setValue(now.getDayOfMonth());
            monthLabel.setText(now.getMonth().name().substring(0,1).toUpperCase() + now.getMonth().name().substring(1).toLowerCase());
            monthLabel.setStyle("-fx-font-weight: bold; -fx-padding: 0 8; -fx-min-width: 90; -fx-alignment: center;");
            yearField.setPrefWidth(70);
            yearField.setText(String.valueOf(now.getYear()));

            Button prev = new Button("◀");
            Button next = new Button("▶");
            prev.setOnAction(e -> { changeMonth(-1); });
            next.setOnAction(e -> { changeMonth(1); });

            node = new HBox(6);
            node.getChildren().addAll(daySpinner, prev, monthLabel, next, yearField);
            node.setAlignment(Pos.CENTER_LEFT);
        }

        HBox node() { return node; }

        private void changeMonth(int delta) {
            month += delta;
            if (month < 1) month = 12;
            if (month > 12) month = 1;
            java.time.Month m = java.time.Month.of(month);
            monthLabel.setText(m.name().substring(0,1).toUpperCase() + m.name().substring(1).toLowerCase());
            adjustDayMax();
        }

        private void adjustDayMax() {
            int year = parseYearOrNow();
            int max = java.time.YearMonth.of(year, month).lengthOfMonth();
            SpinnerValueFactory.IntegerSpinnerValueFactory vf = (SpinnerValueFactory.IntegerSpinnerValueFactory) daySpinner.getValueFactory();
            vf.setMax(max);
            if (daySpinner.getValue() > max) daySpinner.getValueFactory().setValue(max);
        }

        private int parseYearOrNow() {
            try {
                return Integer.parseInt(yearField.getText().trim());
            } catch (Exception e) {
                return java.time.LocalDate.now().getYear();
            }
        }

        String getFormatted() {
            String ytxt = yearField.getText().trim();
            if (ytxt.isEmpty()) return "";
            int year;
            try { year = Integer.parseInt(ytxt); } catch (NumberFormatException e) { throw new DateTimeParseException("Invalid year", ytxt, 0); }
            int day = daySpinner.getValue();
            java.time.LocalDate date = java.time.LocalDate.of(year, month, day);
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy");
            return date.format(fmt);
        }

        void setFromString(String s) {
            if (s == null || s.trim().isEmpty()) return;
            java.time.LocalDate parsed = null;
            java.time.format.DateTimeFormatter[] fmt = new java.time.format.DateTimeFormatter[] {
                java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy"),
                java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy"),
                java.time.format.DateTimeFormatter.ofPattern("M/d/yyyy"),
                java.time.format.DateTimeFormatter.ofPattern("MM/dd/yyyy"),
                java.time.format.DateTimeFormatter.ISO_LOCAL_DATE
            };
            for (java.time.format.DateTimeFormatter f : fmt) {
                try { parsed = java.time.LocalDate.parse(s, f); break; } catch (Exception ex) { }
            }
            if (parsed == null) return;
            month = parsed.getMonthValue();
            daySpinner.getValueFactory().setValue(parsed.getDayOfMonth());
            monthLabel.setText(parsed.getMonth().name().substring(0,1).toUpperCase() + parsed.getMonth().name().substring(1).toLowerCase());
            yearField.setText(String.valueOf(parsed.getYear()));
            adjustDayMax();
        }
    }
}
