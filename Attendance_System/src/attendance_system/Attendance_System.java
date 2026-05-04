/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMain.java to edit this template
 */
package attendance_system;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.ChoiceDialog;
import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;
import javafx.application.Platform;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.scene.control.TableCell;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;

/**
 * Main Attendance System Application
 * Manages navigation and delegates view creation to appropriate view classes
 */
public class Attendance_System extends Application {
    
    private BorderPane mainRoot;
    private HBox navigationBar;
    private HBox pageButtonsBox;
    private VBox contentArea;
    private HBox bottomBar;
    private Button addPageButtonField;
    private Button backBtnField;
    private Button exitBtnField;
    private double uiScale = 1.0;
    private DatabaseManager dbManager;
    private SimbalaySectionView simbalaySectionView;
    private List<String> pages;
    private String currentPage;
    
    private static final String SIMBALAY = "Simbalay";
    private static final String MINISTRY = "Ministry";
    private static final String MEMBERS = "Members";
    private static final String BIBLE_STUDY = "Bible Study";
    private static final String DISCIPLESHIP = "Discipleship";
    private static final String PRAYER_MEETING = "Prayer Meeting";
    
    private boolean usePremiumDashboard = true;

    @Override
    public void start(Stage primaryStage) {
        // ── Initialise SQLite church.db (creates schema on first run) ─────
        DatabaseConfig.init();

        if (usePremiumDashboard) {
            launchPremiumDashboard(primaryStage);
        } else {
            launchLegacyDashboard(primaryStage);
        }
    }

    private void launchLegacyDashboard(Stage primaryStage) {
        primaryStage.setTitle("Attendance System (Legacy)");
        
        // Initialize database manager
        dbManager = new DatabaseManager();
        simbalaySectionView = new SimbalaySectionView(dbManager);
        // allow simbalay section to request a main refresh when dialogs close
        simbalaySectionView.setOnMainRefresh(() -> {
            if (currentPage == null) return;
            if (currentPage.equals(MINISTRY)) {
                showPage(MINISTRY);
            } else if (currentPage.equals(MEMBERS)) {
                showPage(MEMBERS);
            }
        });
        
        // Initialize pages list with default pages
        pages = new ArrayList<>();
        // Show Members first, then Ministry (which contains Simbalay)
        pages.add(MEMBERS);
        pages.add(MINISTRY);
        pages.add(BIBLE_STUDY);
        pages.add(DISCIPLESHIP);
        pages.add(PRAYER_MEETING);
        currentPage = MEMBERS;
        
        // Main root layout
        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8f9fa;");
        
        // Create navigation bar at the top (pass primary stage for window controls)
        createNavigationBar(primaryStage);
        mainRoot.setTop(navigationBar);

        // Create content area wrapped in a ScrollPane (responsive center)
        contentArea = new VBox();
        contentArea.setPadding(new Insets(20));
        contentArea.setStyle("-fx-background-color: #f8f9fa;");
        VBox.setVgrow(contentArea, Priority.ALWAYS);
        ScrollPane centerScroll = new ScrollPane(contentArea);
        centerScroll.setFitToWidth(true);
        centerScroll.setFitToHeight(true);
        mainRoot.setCenter(centerScroll);

        // Bottom persistent bar with Back and Exit buttons
        bottomBar = new HBox(10);
        bottomBar.setPadding(new Insets(8));
        bottomBar.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #d0d6db; -fx-border-width: 1 0 0 0;");
        bottomBar.setAlignment(Pos.CENTER_RIGHT);
        bottomBar.setMinHeight(48);

        backBtnField = new Button("Back");
        backBtnField.setOnAction(e -> showPage(MINISTRY));
        backBtnField.setStyle("-fx-padding: 6 12; -fx-cursor: hand;");

        exitBtnField = new Button("Exit");
        exitBtnField.setOnAction(e -> Platform.exit());
        exitBtnField.setStyle("-fx-padding: 6 12; -fx-cursor: hand; -fx-background-color: #e74c3c; -fx-text-fill: white;");

        HBox spacerBottom = new HBox();
        HBox.setHgrow(spacerBottom, Priority.ALWAYS);
        bottomBar.getChildren().addAll(spacerBottom, backBtnField, exitBtnField);
        mainRoot.setBottom(bottomBar);
        
        // Show initial page (Members)
        showPage(MEMBERS);
        
        // Use a size that fits most laptop screens
        Scene scene = new Scene(mainRoot, 1000, 650);
        primaryStage.setScene(scene);
        // try load app icon
        loadAppIcon(primaryStage);
        // Bind responsive scaling so UI elements grow/shrink with window size
        bindResponsiveScaling(scene, mainRoot, 1000, 650);
        primaryStage.show();
    }

    private void launchPremiumDashboard(Stage primaryStage) {
        primaryStage.setTitle("ChurchOS — Church Management System");

        // Build the premium sidebar dashboard
        dbManager = new DatabaseManager();
        ChurchDashboardUI dashboard = new ChurchDashboardUI(dbManager);
        BorderPane dashRoot = dashboard.buildRoot();

        Scene scene = new Scene(dashRoot, 1100, 700);

        // Load the premium CSS stylesheet (must be in same package as this class)
        java.net.URL cssUrl = getClass().getResource("church_style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setScene(scene);
        // try load app icon
        loadAppIcon(primaryStage);
        // Make premium dashboard responsive too
        bindResponsiveScaling(scene, dashRoot, 1100, 700);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    /**
     * Bind responsive scaling to the given root so the UI scales with scene size.
     * baseW/baseH are the design-time dimensions used as the 1.0 scale reference.
     */
    private void bindResponsiveScaling(Scene scene, javafx.scene.Parent root, double baseW, double baseH) {
        javafx.beans.value.ChangeListener<Number> listener = (obs, oldV, newV) -> {
            double sx = scene.getWidth() / baseW;
            double sy = scene.getHeight() / baseH;
            double scale = Math.min(sx, sy);
            if (scale < 0.8) scale = 0.8; // don't shrink too far
            if (scale > 1.8) scale = 1.8; // cap growth for usability
            uiScale = scale;
            // apply targeted style updates on FX thread
            Platform.runLater(() -> {
                // recreate nav buttons with new uiScale
                refreshNavigationBar();
                // update add page button style
                if (addPageButtonField != null) {
                    int fs = Math.max(10, (int)Math.round(16 * uiScale));
                    int pv = Math.max(6, (int)Math.round(8 * uiScale));
                    int ph = Math.max(8, (int)Math.round(12 * uiScale));
                    addPageButtonField.setStyle(String.format("-fx-font-size: %dpx; -fx-padding: %dpx %dpx; -fx-background-color: #27ae60; -fx-text-fill: white; -fx-border-radius: 6; -fx-cursor: hand;", fs, pv, ph));
                }
                if (backBtnField != null) {
                    int fsb = Math.max(10, (int)Math.round(12 * uiScale));
                    int pvb = Math.max(4, (int)Math.round(6 * uiScale));
                    int phb = Math.max(6, (int)Math.round(10 * uiScale));
                    backBtnField.setStyle(String.format("-fx-font-size: %dpx; -fx-padding: %dpx %dpx; -fx-cursor: hand;", fsb, pvb, phb));
                }
                if (exitBtnField != null) {
                    int fse = Math.max(10, (int)Math.round(12 * uiScale));
                    int pve = Math.max(4, (int)Math.round(6 * uiScale));
                    int phe = Math.max(6, (int)Math.round(10 * uiScale));
                    exitBtnField.setStyle(String.format("-fx-font-size: %dpx; -fx-padding: %dpx %dpx; -fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;", fse, pve, phe));
                }
                // adjust content padding
                if (contentArea != null) {
                    contentArea.setPadding(new Insets(20 * uiScale));
                }
                // bottom bar height
                if (bottomBar != null) {
                    bottomBar.setMinHeight(48 * uiScale);
                }
                // ensure window controls and add button have minimum visibility
                if (addPageButtonField != null) addPageButtonField.setMinWidth(36 * uiScale);
                // update window control buttons (last child of navigationBar)
                if (navigationBar != null && navigationBar.getChildren().size() > 0) {
                    javafx.scene.Node last = navigationBar.getChildren().get(navigationBar.getChildren().size() - 1);
                    if (last instanceof HBox) {
                        HBox wc = (HBox) last;
                        for (javafx.scene.Node n : wc.getChildren()) {
                            if (n instanceof Button) {
                                Button b = (Button) n;
                                int fsz = Math.max(10, (int)Math.round(12 * uiScale));
                                int pad = Math.max(4, (int)Math.round(6 * uiScale));
                                if ("✕".equals(b.getText())) {
                                    b.setStyle(String.format("-fx-font-size: %dpx; -fx-padding: %dpx; -fx-background-color: #e74c3c; -fx-text-fill: white;", fsz, pad));
                                } else {
                                    b.setStyle(String.format("-fx-font-size: %dpx; -fx-padding: %dpx; -fx-background-color: transparent; -fx-text-fill: white;", fsz, pad));
                                }
                            }
                        }
                    }
                }
            });
        };
        scene.widthProperty().addListener(listener);
        scene.heightProperty().addListener(listener);
        // initial apply
        listener.changed(null, null, null);
    }

    /**
     * Load application icon from classpath or project root (logo.png).
     */
    private void loadAppIcon(Stage stage) {
        try {
            java.io.InputStream is = null;
            // try classpath locations
            is = getClass().getResourceAsStream("/attendance_system/logo.png");
            if (is == null) is = getClass().getResourceAsStream("logo.png");
            // try workspace root
            if (is == null) {
                java.io.File f = new java.io.File("logo.png");
                if (f.exists()) is = new java.io.FileInputStream(f);
            }
            if (is != null) {
                Image img = new Image(is);
                stage.getIcons().add(img);
            }
        } catch (Exception ex) {
            System.err.println("Failed to load app icon: " + ex.getMessage());
        }
    }

    /**
     * Create the Ministry landing page with cards for each ministry.
     */
    private VBox createMinistryLanding() {
        VBox wrapper = new VBox(16);
        wrapper.setPadding(new Insets(20));
        Label title = new Label("Ministry");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: 800; -fx-text-fill: #2c3e50;");

        FlowPane flow = new FlowPane();
        flow.setHgap(20);
        flow.setVgap(20);
        flow.setPadding(new Insets(10));
        flow.setPrefWrapLength(900);
        flow.setAlignment(Pos.CENTER_LEFT);

        // Define ministries
        String[] ministries = new String[] {"Simbalay", "Bible Study", "Discipleship", "Music Team", "Ushers", "FCM"};
        String[] colors = new String[]{
            "linear-gradient(to right, #2c3e50, #4b79a1)",
            "linear-gradient(to right, #cb2d3e, #ef473a)",
            "linear-gradient(to right, #f2994a, #f2c94c)",
            "linear-gradient(to right, #834d9b, #d04ed6)",};
        int colorIndex = 0;
        for (String m : ministries) {
            StackPane card = new StackPane();
            card.setPrefSize(260, 120);
            String gradient = colors[colorIndex % colors.length];
            colorIndex++;
            card.setStyle("-fx-background-color: " + gradient + "; -fx-background-radius: 16; -fx-cursor: hand; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 10, 0, 0, 5);");
            Label lbl = new Label(m);
            lbl.setStyle("-fx-font-size: 20px; -fx-font-weight: 700; -fx-text-fill: white; -fx-effect: dropshadow(two-pass-box, rgba(0,0,0,0.4), 2, 0, 1, 1);");
            card.getChildren().add(lbl);

            card.setOnMouseEntered(e -> {
                card.setScaleX(1.03);
                card.setScaleY(1.03);
            });
            card.setOnMouseExited(e -> {
                card.setScaleX(1.0);
                card.setScaleY(1.0);
            });

            card.setOnMouseClicked(e -> {
                // open the corresponding view inside the main content area
                contentArea.getChildren().clear();
                refreshNavigationBar();
                if ("Simbalay".equalsIgnoreCase(m)) {
                    contentArea.getChildren().add(simbalaySectionView.createView(this::addNewLocation));
                } else if ("Bible Study".equalsIgnoreCase(m)) {
                    contentArea.getChildren().add(createBibleStudySectionView());
                } else if ("Discipleship".equalsIgnoreCase(m)) {
                    contentArea.getChildren().add(createDiscipleshipSectionView());
                } else if ("Music Team".equalsIgnoreCase(m)) {
                    contentArea.getChildren().add(createMinistryMembersView("Music Team"));
                } else if ("Ushers".equalsIgnoreCase(m)) {
                    contentArea.getChildren().add(createMinistryMembersView("Ushers"));
                } else if ("FCM".equalsIgnoreCase(m)) {
                    contentArea.getChildren().add(createMinistryMembersView("FCM"));
                }
            });

            flow.getChildren().add(card);
        }

        wrapper.getChildren().addAll(title, flow);
        return wrapper;
    }

    /**
     * Simple placeholder section for ministries without detailed views yet.
     */
    private VBox createPlaceholderSection(String name) {
        VBox box = new VBox(12);
        box.setPadding(new Insets(20));
        Label ttl = new Label(name);
        ttl.setStyle("-fx-font-size: 28px; -fx-font-weight: 700; -fx-text-fill: #2c3e50;");
        Label info = new Label("This section for '" + name + "' is not implemented yet. Use Members for full CRUD or request a custom view.");
        info.setWrapText(true);
        box.getChildren().addAll(ttl, info);

        // Add a back button to go back to Ministry landing
        Button back = new Button("Back to Ministry");
        back.setOnAction(e -> showPage(MINISTRY));
        box.getChildren().add(back);
        return box;
    }
    
    /**
     * Creates the navigation bar with page buttons and add page button
     */
    private void createNavigationBar(Stage primaryStage) {
        navigationBar = new HBox(10);
        navigationBar.setPadding(new Insets(12));
        navigationBar.setStyle("-fx-background-color: #2c3e50; -fx-border-color: #34495e; -fx-border-width: 0 0 2 0;");
        navigationBar.setAlignment(Pos.CENTER_LEFT);

        // pageButtonsBox holds page buttons and will be placed inside a horizontal ScrollPane
        pageButtonsBox = new HBox(8);
        pageButtonsBox.setAlignment(Pos.CENTER_LEFT);

        for (String page : pages) {
            Button pageButton = createPageButton(page);
            pageButtonsBox.getChildren().add(pageButton);
        }

        ScrollPane leftScroll = new ScrollPane(pageButtonsBox);
        leftScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        leftScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        leftScroll.setFitToHeight(true);
        leftScroll.setPrefViewportHeight(48);
        leftScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0; -fx-border-color: transparent;");

        // spacer pushes the add button to the right
        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Window control buttons (minimize / maximize / close) kept visible on the right
        HBox windowControls = new HBox(6);
        Button minBtn = new Button("▁");
        Button maxBtn = new Button("▢");
        Button closeBtn = new Button("✕");
        minBtn.setOnAction(e -> primaryStage.setIconified(true));
        maxBtn.setOnAction(e -> primaryStage.setMaximized(!primaryStage.isMaximized()));
        closeBtn.setOnAction(e -> primaryStage.close());
        // basic styles — will be updated via bindResponsiveScaling
        minBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: white;");
        maxBtn.setStyle("-fx-font-size: 12px; -fx-background-color: transparent; -fx-text-fill: white;");
        closeBtn.setStyle("-fx-font-size: 12px; -fx-background-color: #e74c3c; -fx-text-fill: white;");
        windowControls.getChildren().addAll(minBtn, maxBtn, closeBtn);

        // Add button for adding new pages (kept visible)
        addPageButtonField = new Button("+");
        addPageButtonField.setOnAction(e -> addNewPage());

        navigationBar.getChildren().addAll(leftScroll, spacer, addPageButtonField, windowControls);
    }
    
    /**
     * Creates a button for a specific page
     */
    private Button createPageButton(String pageName) {
        Button button = new Button(pageName);
        // compute scaled sizes
        int baseFont = 14;
        int basePadV = 8;
        int basePadH = 16;
        double fs = Math.max(10, Math.round(baseFont * uiScale));
        int pv = Math.max(4, (int)Math.round(basePadV * uiScale));
        int ph = Math.max(6, (int)Math.round(basePadH * uiScale));
        String baseBg = "#34495e";
        String highlightBg = "#3498db";
        String hoverBg = "#495a6d";
        String styleBase = String.format("-fx-font-size: %dpx; -fx-padding: %dpx %dpx; -fx-background-color: %s; -fx-text-fill: white; -fx-border-radius: 6; -fx-cursor: hand;", (int)fs, pv, ph, baseBg);
        String styleHighlight = String.format("-fx-font-size: %dpx; -fx-padding: %dpx %dpx; -fx-background-color: %s; -fx-text-fill: white; -fx-border-radius: 6; -fx-cursor: hand;", (int)fs, pv, ph, highlightBg);
        String styleHover = String.format("-fx-font-size: %dpx; -fx-padding: %dpx %dpx; -fx-background-color: %s; -fx-text-fill: white; -fx-border-radius: 6; -fx-cursor: hand;", (int)fs, pv, ph, hoverBg);

        // Highlight current page
        if (pageName.equals(currentPage)) {
            button.setStyle(styleHighlight);
        } else {
            button.setStyle(styleBase);
        }

        button.setOnMouseEntered(e -> { if (!pageName.equals(currentPage)) button.setStyle(styleHover); });
        button.setOnMouseExited(e -> { if (!pageName.equals(currentPage)) button.setStyle(styleBase); });
        
        button.setOnAction(e -> showPage(pageName));
        
        return button;
    }
    
    /**
     * Shows the specified page
     */
    private void showPage(String pageName) {
        currentPage = pageName;
        contentArea.getChildren().clear();
        
        // Refresh navigation bar to highlight current page
        refreshNavigationBar();
        
        // Show appropriate content
        if (pageName.equals(MINISTRY)) {
            contentArea.getChildren().add(createMinistryLanding());
        } else if (pageName.equals(SIMBALAY)) {
            // legacy: direct simbalay view
            contentArea.getChildren().add(simbalaySectionView.createView(this::addNewLocation));
        } else if (pageName.equals(BIBLE_STUDY)) {
            contentArea.getChildren().add(createBibleStudySectionView());
        } else if (pageName.equals(DISCIPLESHIP)) {
            contentArea.getChildren().add(createDiscipleshipSectionView());
        } else if (pageName.equals(PRAYER_MEETING)) {
            contentArea.getChildren().add(createPrayerMeetingSectionView());
        } else if (pageName.equals(MEMBERS)) {
            contentArea.getChildren().add(createMembersSectionView());
        }
    }
    
    /**
     * Refreshes the navigation bar to update button highlighting
     */
    private void refreshNavigationBar() {
        // update the pageButtonsBox contents so the scroll area keeps its size
        if (pageButtonsBox == null) return;
        pageButtonsBox.getChildren().clear();
        for (String page : pages) {
            Button pageButton = createPageButton(page);
            pageButtonsBox.getChildren().add(pageButton);
        }
    }
    
    /**
     * Creates the Bible Study section view
     */
    private VBox createBibleStudySectionView() {
        VBox sectionView = new VBox(20);
        sectionView.setPadding(new Insets(30));
        sectionView.setAlignment(Pos.TOP_CENTER);
        
        Label titleLabel = new Label("Bible Study");
        titleLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label contentLabel = new Label("Bible Study Attendance Records");
        contentLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #7f8c8d;");
        
        Button addButton = new Button("Add Attendance Record");
        addButton.setStyle("-fx-font-size: 14px; -fx-padding: 10px 20px; -fx-background-color: #3498db; -fx-text-fill: white; -fx-border-radius: 5; -fx-cursor: hand;");
        addButton.setOnAction(e -> System.out.println("Adding new Bible Study attendance record..."));
        
        sectionView.getChildren().addAll(titleLabel, contentLabel, addButton);
        return sectionView;
    }
    
    /**
     * Creates the Discipleship section view
     */
    private VBox createDiscipleshipSectionView() {
        VBox sectionView = new VBox(20);
        sectionView.setPadding(new Insets(30));
        sectionView.setAlignment(Pos.TOP_CENTER);
        
        Label titleLabel = new Label("Discipleship");
        titleLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label contentLabel = new Label("Discipleship Program Attendance");
        contentLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #7f8c8d;");
        
        Button addButton = new Button("Add Attendance Record");
        addButton.setStyle("-fx-font-size: 14px; -fx-padding: 10px 20px; -fx-background-color: #9b59b6; -fx-text-fill: white; -fx-border-radius: 5; -fx-cursor: hand;");
        addButton.setOnAction(e -> System.out.println("Adding new Discipleship attendance record..."));
        
        sectionView.getChildren().addAll(titleLabel, contentLabel, addButton);
        return sectionView;
    }
    
    /**
     * Creates the Prayer Meeting section view
     */
    private VBox createPrayerMeetingSectionView() {
        VBox sectionView = new VBox(20);
        sectionView.setPadding(new Insets(30));
        sectionView.setAlignment(Pos.TOP_CENTER);
        
        Label titleLabel = new Label("Prayer Meeting");
        titleLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label contentLabel = new Label("Prayer Meeting Attendance Records");
        contentLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #7f8c8d;");
        
        Button addButton = new Button("Add Attendance Record");
        addButton.setStyle("-fx-font-size: 14px; -fx-padding: 10px 20px; -fx-background-color: #e74c3c; -fx-text-fill: white; -fx-border-radius: 5; -fx-cursor: hand;");
        addButton.setOnAction(e -> System.out.println("Adding new Prayer Meeting attendance record..."));
        
        sectionView.getChildren().addAll(titleLabel, contentLabel, addButton);
        return sectionView;
    }

    /**
     * Creates the Church Members page with full CRUD and age column computed by SQL
     */
    private VBox createMembersSectionView() {
        VBox section = new VBox(12);
        section.setPadding(new Insets(20));

        Label title = new Label("Church Members");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: 700; -fx-text-fill: #2c3e50;");

        Button addBtn = new Button("Add Member");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-cursor: hand; -fx-padding: 8 12;");

        TableView<Member> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(420);

        TableColumn<Member, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("name"));
        nameCol.setMinWidth(180);

        TableColumn<Member, String> birthCol = new TableColumn<>("Birthdate");
        birthCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("birthdate"));
        birthCol.setMinWidth(150);

        TableColumn<Member, Number> ageCol = new TableColumn<>("Age");
        ageCol.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getAge()));

        TableColumn<Member, String> baptismCol = new TableColumn<>("Baptism Day");
        baptismCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("baptismDay"));
        baptismCol.setMinWidth(150);

        TableColumn<Member, String> membershipCol = new TableColumn<>("Membership Date");
        membershipCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("membershipDate"));
        membershipCol.setMinWidth(150);

        TableColumn<Member, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDepartment() == null ? "" : c.getValue().getDepartment()));

        TableColumn<Member, String> locCol = new TableColumn<>("Location");
        locCol.setCellValueFactory(c -> {
            Integer locId = c.getValue().getLocationId();
            if (locId == null) return new javafx.beans.property.SimpleStringProperty("None");
            // resolve name
            String name = "";
            try {
                // naive lookup: iterate locations
                for (String loc : dbManager.getAllLocationNames()) {
                    if (dbManager.getLocationId(loc) == locId) { name = loc; break; }
                }
            } catch (Exception ex) {
                name = "";
            }
            return new javafx.beans.property.SimpleStringProperty(name.isEmpty() ? "None" : name);
        });

        TableColumn<Member, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(param -> new TableCell<Member, Void>() {
            private final HBox box = new HBox(6);
            private final Button edit = new Button("Edit");
            private final Button del = new Button("Delete");
            private final Button transfer = new Button("Transfer");
            {
                edit.setStyle("-fx-cursor: hand; -fx-background-color: #f39c12; -fx-text-fill: white;");
                del.setStyle("-fx-cursor: hand; -fx-background-color: #c0392b; -fx-text-fill: white;");
                transfer.setStyle("-fx-cursor: hand; -fx-background-color: #2980b9; -fx-text-fill: white;");
                box.getChildren().addAll(edit, del);
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Member m = getTableView().getItems().get(getIndex());
                edit.setOnAction(e -> openEditMemberDialog(m, table));
                transfer.setOnAction(e -> {
                    java.util.List<String> locs = dbManager.getAllLocationNames();
                    ChoiceDialog<String> cd = new ChoiceDialog<>(locs.isEmpty() ? "None" : locs.get(0), locs);
                    cd.getItems().add(0, "None");
                    cd.setTitle("Transfer Member");
                    cd.setHeaderText("Transfer " + m.getName());
                    cd.setContentText("Destination:");
                    java.util.Optional<String> res = cd.showAndWait();
                    if (res.isPresent()) {
                        String dest = res.get();
                        Integer destId = null;
                        if (!"None".equals(dest)) destId = dbManager.getLocationId(dest);
                        if (dbManager.transferMember(m.getId(), destId)) {
                            table.setItems(FXCollections.observableArrayList(dbManager.getAllMembers()));
                            if (currentPage.equals(MINISTRY)) showPage(MINISTRY);
                        } else {
                            Alert a = new Alert(Alert.AlertType.ERROR);
                            a.setTitle("Transfer Failed");
                            a.setHeaderText(null);
                            a.setContentText("Could not transfer member. See console for details.");
                            a.showAndWait();
                        }
                    }
                });
                del.setOnAction(e -> {
                    Alert confirm = new Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
                    confirm.setTitle("Delete Member");
                    confirm.setHeaderText(null);
                    confirm.setContentText("Delete " + m.getName() + "?");
                    if (confirm.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
                        dbManager.deleteMember(m.getId());
                        table.setItems(FXCollections.observableArrayList(dbManager.getAllMembers()));
                        if (currentPage.equals(MINISTRY)) showPage(MINISTRY);
                    }
                });
                // ensure transfer button shown too
                if (!box.getChildren().contains(transfer)) box.getChildren().add(1, transfer);
                setGraphic(box);
            }
        });

        table.getColumns().addAll(nameCol, birthCol, ageCol, baptismCol, membershipCol, deptCol, locCol, actionsCol);

        // load data
        table.setItems(FXCollections.observableArrayList(dbManager.getAllMembers()));
        table.getSortOrder().add(nameCol);

        addBtn.setOnAction(e -> openAddMemberDialog(table, null));

        HBox header = new HBox(10);
        header.getChildren().addAll(title, new HBox(), addBtn);
        HBox.setHgrow(header.getChildren().get(1), Priority.ALWAYS);

        section.getChildren().addAll(header, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        return section;
    }

    /**
     * Create a members page for a specific ministry. For 'FCM' this filters department=FCM.
     */
    private VBox createMinistryMembersView(String ministry) {
        VBox section = new VBox(12);
        section.setPadding(new Insets(20));

        Label title = new Label(ministry + " Members");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: 700; -fx-text-fill: #2c3e50;");

        Button addBtn = new Button("Add Member");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-cursor: hand; -fx-padding: 8 12;");

        TableView<Member> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(420);

        TableColumn<Member, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("name"));
        nameCol.setMinWidth(180);

        TableColumn<Member, String> birthCol = new TableColumn<>("Birthdate");
        birthCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("birthdate"));
        birthCol.setMinWidth(150);

        TableColumn<Member, Number> ageCol = new TableColumn<>("Age");
        ageCol.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getAge()));

        TableColumn<Member, String> baptismCol = new TableColumn<>("Baptism Day");
        baptismCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("baptismDay"));
        baptismCol.setMinWidth(150);

        TableColumn<Member, String> membershipCol = new TableColumn<>("Membership Date");
        membershipCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("membershipDate"));
        membershipCol.setMinWidth(150);

        TableColumn<Member, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDepartment() == null ? "" : c.getValue().getDepartment()));

        TableColumn<Member, String> locCol = new TableColumn<>("Location");
        locCol.setCellValueFactory(c -> {
            Integer locId = c.getValue().getLocationId();
            if (locId == null) return new javafx.beans.property.SimpleStringProperty("None");
            String name = "";
            try {
                for (String loc : dbManager.getAllLocationNames()) {
                    if (dbManager.getLocationId(loc) == locId) { name = loc; break; }
                }
            } catch (Exception ex) {
                name = "";
            }
            return new javafx.beans.property.SimpleStringProperty(name.isEmpty() ? "None" : name);
        });

        TableColumn<Member, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(param -> new TableCell<Member, Void>() {
            private final HBox box = new HBox(6);
            private final Button edit = new Button("Edit");
            private final Button del = new Button("Delete");
            private final Button transfer = new Button("Transfer");
            {
                edit.setStyle("-fx-cursor: hand; -fx-background-color: #f39c12; -fx-text-fill: white;");
                del.setStyle("-fx-cursor: hand; -fx-background-color: #c0392b; -fx-text-fill: white;");
                transfer.setStyle("-fx-cursor: hand; -fx-background-color: #2980b9; -fx-text-fill: white;");
                box.getChildren().addAll(edit, del);
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Member m = getTableView().getItems().get(getIndex());
                edit.setOnAction(e -> openEditMemberDialog(m, table));
                transfer.setOnAction(e -> {
                    java.util.List<String> locs = dbManager.getAllLocationNames();
                    ChoiceDialog<String> cd = new ChoiceDialog<>(locs.isEmpty() ? "None" : locs.get(0), locs);
                    cd.getItems().add(0, "None");
                    cd.setTitle("Transfer Member");
                    cd.setHeaderText("Transfer " + m.getName());
                    cd.setContentText("Destination:");
                    java.util.Optional<String> res = cd.showAndWait();
                    if (res.isPresent()) {
                        String dest = res.get();
                        Integer destId = null;
                        if (!"None".equals(dest)) destId = dbManager.getLocationId(dest);
                        if (dbManager.transferMember(m.getId(), destId)) {
                            table.setItems(FXCollections.observableArrayList(dbManager.getAllMembers()));
                            if (currentPage.equals(MINISTRY)) showPage(MINISTRY);
                        } else {
                            Alert a = new Alert(Alert.AlertType.ERROR);
                            a.setTitle("Transfer Failed");
                            a.setHeaderText(null);
                            a.setContentText("Could not transfer member. See console for details.");
                            a.showAndWait();
                        }
                    }
                });
                del.setOnAction(e -> {
                    Alert confirm = new Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
                    confirm.setTitle("Delete Member");
                    confirm.setHeaderText(null);
                    confirm.setContentText("Delete " + m.getName() + "?");
                    if (confirm.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
                        dbManager.deleteMember(m.getId());
                        table.setItems(FXCollections.observableArrayList(dbManager.getAllMembers()));
                        if (currentPage.equals(MINISTRY)) showPage(MINISTRY);
                    }
                });
                if (!box.getChildren().contains(transfer)) box.getChildren().add(1, transfer);
                setGraphic(box);
            }
        });

        table.getColumns().addAll(nameCol, birthCol, ageCol, baptismCol, membershipCol, deptCol, locCol, actionsCol);

        // load data depending on ministry
        java.util.List<Member> all = dbManager.getAllMembers();
        java.util.List<Member> initial;
        if ("FCM".equalsIgnoreCase(ministry)) {
            initial = all.stream().filter(m -> m.getDepartment() != null && m.getDepartment().equalsIgnoreCase("FCM")).sorted((a,b)->a.getName().compareToIgnoreCase(b.getName())).collect(java.util.stream.Collectors.toList());
        } else {
            // default: show all members for ministries without a dedicated field
            initial = all;
        }

        table.setItems(FXCollections.observableArrayList(initial));
        table.getSortOrder().add(nameCol);

        String defaultDept = "FCM".equalsIgnoreCase(ministry) ? "FCM" : null;
        addBtn.setOnAction(e -> openAddMemberDialog(table, defaultDept));

        HBox header = new HBox(10);
        header.getChildren().addAll(title, new HBox(), addBtn);
        HBox.setHgrow(header.getChildren().get(1), Priority.ALWAYS);

        section.getChildren().addAll(header, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        return section;
    }

    private void openAddMemberDialog(TableView<Member> table, String defaultDepartment) {
        javafx.scene.control.Dialog<Void> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Add New Member");
        VBox content = new VBox(8);
        content.setPadding(new Insets(12));
        TextField nameField = new TextField(); nameField.setPromptText("Name");
        DateInput birthInput = new DateInput();
        DateInput bapInput = new DateInput();
        DateInput memInput = new DateInput();
        ComboBox<String> deptBox = new ComboBox<>(FXCollections.observableArrayList("UFM","UFW","UFY","FCM"));
        deptBox.setPromptText("Department");
        if (defaultDepartment != null && deptBox.getItems().contains(defaultDepartment)) {
            deptBox.setValue(defaultDepartment);
        }

        ComboBox<String> locBox = new ComboBox<>();
        locBox.getItems().add("None");
        locBox.getItems().addAll(dbManager.getAllLocationNames());
        locBox.setValue("None");

        content.getChildren().addAll(new Label("Name"), nameField,
            new Label("Birthdate (type year or use arrows for month)"), birthInput.node(),
            new Label("Baptism Day (type year or use arrows for month)"), bapInput.node(),
            new Label("Membership Date (type year or use arrows for month)"), memInput.node(),
            new Label("Department"), deptBox, new Label("Location (Optional)"), locBox);

        dialog.getDialogPane().setContent(content);
        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        Button saveBtn = (Button) dialog.getDialogPane().lookupButton(save);
        saveBtn.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            String name = nameField.getText().trim();
            String birth = birthInput.getFormatted();
            String bap = bapInput.getFormatted();
            String mem = memInput.getFormatted();
            String dept = deptBox.getValue();
            String loc = locBox.getValue();
            String locParam = "None".equals(loc) ? null : loc;
            if (name.isEmpty() || dept == null) {
                javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
                a.setTitle("Validation");
                a.setHeaderText(null);
                a.setContentText("Name and Department are required.");
                a.showAndWait();
                ev.consume();
                return;
            }
            boolean ok = dbManager.addMember(locParam, name, birth, bap, mem, dept);
            if (!ok) {
                javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                a.setTitle("Database Error");
                a.setHeaderText(null);
                a.setContentText("Failed to add member.");
                a.showAndWait();
                ev.consume();
                return;
            }
            table.setItems(FXCollections.observableArrayList(dbManager.getAllMembers()));
            if (currentPage.equals(MINISTRY)) showPage(MINISTRY);
        });

        dialog.showAndWait();
    }

    private void openEditMemberDialog(Member member, TableView<Member> table) {
        javafx.scene.control.Dialog<Void> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Edit Member");
        VBox content = new VBox(8);
        content.setPadding(new Insets(12));
        
        TextField nameField = new TextField(member.getName());
        DateInput birthInput = new DateInput();
        DateInput bapInput = new DateInput();
        DateInput memInput = new DateInput();
        if (member.getBirthdate() != null && !member.getBirthdate().isEmpty()) birthInput.setFromString(member.getBirthdate());
        if (member.getBaptismDay() != null && !member.getBaptismDay().isEmpty()) bapInput.setFromString(member.getBaptismDay());
        if (member.getMembershipDate() != null && !member.getMembershipDate().isEmpty()) memInput.setFromString(member.getMembershipDate());
        ComboBox<String> deptBox = new ComboBox<>(FXCollections.observableArrayList("UFM","UFW","UFY","FCM"));
        deptBox.setValue(member.getDepartment());

        ComboBox<String> locBox = new ComboBox<>();
        locBox.getItems().add("None");
        locBox.getItems().addAll(dbManager.getAllLocationNames());
        String currentLoc = member.getLocationId() == null ? "None" : null;
        if (currentLoc == null) {
            for (String s : dbManager.getAllLocationNames()) if (dbManager.getLocationId(s) == member.getLocationId()) currentLoc = s;
        }
        locBox.setValue(currentLoc == null ? "None" : currentLoc);

        content.getChildren().addAll(new Label("Name"), nameField,
            new Label("Birthdate (type year or use arrows for month)"), birthInput.node(),
            new Label("Baptism Day (type year or use arrows for month)"), bapInput.node(),
            new Label("Membership Date (type year or use arrows for month)"), memInput.node(),
            new Label("Department"), deptBox, new Label("Location (Optional)"), locBox);

        dialog.getDialogPane().setContent(content);
        ButtonType save = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        Button saveBtn = (Button) dialog.getDialogPane().lookupButton(save);
        saveBtn.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            String name = nameField.getText().trim();
            String birth = birthInput.getFormatted();
            String bap = bapInput.getFormatted();
            String mem = memInput.getFormatted();
            String dept = deptBox.getValue();
            String loc = locBox.getValue();
            Integer locId = null;
            if (!"None".equals(loc)) locId = dbManager.getLocationId(loc);
            if (name.isEmpty() || dept == null) {
                javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
                a.setTitle("Validation");
                a.setHeaderText(null);
                a.setContentText("Name and Department are required.");
                a.showAndWait();
                ev.consume();
                return;
            }
            boolean ok = dbManager.updateMemberWithLocation(member.getId(), locId, name, birth, bap, mem, dept);
            if (!ok) {
                javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                a.setTitle("Database Error");
                a.setHeaderText(null);
                a.setContentText("Failed to update member.");
                a.showAndWait();
                ev.consume();
                return;
            }
                        table.setItems(FXCollections.observableArrayList(dbManager.getAllMembers()));
                        if (currentPage.equals(MINISTRY)) showPage(MINISTRY);
        });

        dialog.showAndWait();
    }
    
    /**
     * Adds a new page to the system
     */
    private void addNewPage() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add New Page");
        dialog.setHeaderText("Create a New Attendance Page");
        dialog.setContentText("Enter page name:");
        
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            String newPageName = result.get().trim();
            if (!pages.contains(newPageName)) {
                pages.add(newPageName);
                dbManager.addLocation(newPageName, newPageName.substring(0, 1));
                refreshNavigationBar();
                showPage(newPageName);
            }
        }
    }
    
    /**
     * Adds a new location to 
     */
    private void addNewLocation() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add New Location");
        dialog.setHeaderText("Add New Simbalay Location");
        dialog.setContentText("Enter location name:");
        
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            String locationName = result.get().trim();
            if (dbManager.addLocation(locationName)) {
                // Refresh the Simbalay page to show the new location
                showPage(MINISTRY);
            }
        }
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

        private static final String[] MONTHS = java.time.format.TextStyle.FULL_STANDALONE == null
            ? new String[]{"January"} : new String[]{/*dummy*/};

        DateInput() {
            // initialize with current month/year/day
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
            node.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            // allow arrow keys and page up/down to change year quickly
            yearField.setOnKeyPressed(evt -> {
                String txt = yearField.getText().trim();
                int y = parseYearOrNow();
                switch (evt.getCode()) {
                    case UP: y += 1; yearField.setText(String.valueOf(y)); adjustDayMax(); break;
                    case DOWN: y -= 1; yearField.setText(String.valueOf(y)); adjustDayMax(); break;
                    case PAGE_UP: y += 10; yearField.setText(String.valueOf(y)); adjustDayMax(); break;
                    case PAGE_DOWN: y -= 10; yearField.setText(String.valueOf(y)); adjustDayMax(); break;
                    default: break;
                }
            });
            // mouse wheel over year field to increment/decrement
            yearField.setOnScroll(ev -> {
                int y = parseYearOrNow();
                if (ev.getDeltaY() > 0) y++; else y--;
                yearField.setText(String.valueOf(y)); adjustDayMax();
            });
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
            try { year = Integer.parseInt(ytxt); } catch (NumberFormatException e) { throw new java.time.format.DateTimeParseException("Invalid year", ytxt, 0); }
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
            if (parsed == null) return; // leave defaults
            month = parsed.getMonthValue();
            daySpinner.getValueFactory().setValue(parsed.getDayOfMonth());
            monthLabel.setText(parsed.getMonth().name().substring(0,1).toUpperCase() + parsed.getMonth().name().substring(1).toLowerCase());
            yearField.setText(String.valueOf(parsed.getYear()));
            adjustDayMax();
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
    
}
