package com.example.firstassignment;

import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class POSSystem extends Application {

    // Maloti currency - local Lesotho currency
    private static final String CURRENCY = "M";

    // Light theme color scheme with transparency for logo
    private static final String WHITE_TRANSPARENT = "rgba(255, 255, 255, 0.85)";
    private static final String WARM_GOLD = "#D4AF37";
    private static final String SOFT_GOLD = "#C5A028";
    private static final String DARK_TEXT = "#2C3E50";
    private static final String LIGHT_GRAY = "#E9ECEF";
    private static final String MEDIUM_GRAY = "#ADB5BD";
    private static final String SUCCESS_GREEN = "#28A745";
    private static final String WARNING_ORANGE = "#FD7E14";
    private static final String ERROR_RED = "#DC3545";
    private static final String REMOVE_COLOR = "#FF6B6B";
    private static final String TIP_COLOR = "#17A2B8";

    // UI Components
    private final Label totalLabel = new Label(CURRENCY + "0.00");
    private final Label changeLabel = new Label(CURRENCY + "0.00");
    private final TextField cashField = new TextField();
    private final TextArea receiptArea = new TextArea();
    private final Label timeLabel = new Label();
    private final Label dateLabel = new Label();
    private final Label itemCountLabel = new Label("0 items");
    private final Label tipLabel = new Label(CURRENCY + "0.00");
    private final Label orderNumberLabel = new Label();
    private final TextField searchField = new TextField();
    private final StackPane photoFramePane = new StackPane();
    private final ArrayList<String> selectedItems = new ArrayList<>();

    // Store primary stage reference for exit button
    private Stage primaryStage;

    // Current logged in user
    private String currentUser = "";

    // For quantities
    private final Map<String, Integer> itemQuantities = new HashMap<>();

    private double totalAmount = 0.0;
    private double tipAmount = 0.0;
    private double grandTotal = 0.0;
    private int orderCounter = 1;

    // Menu prices
    private final double[] dinnerPrices = {12.99, 15.99, 18.99, 22.99};
    private final double[] dessertPrices = {5.99, 6.99, 7.99};
    private final double[] drinkPrices = {2.99, 3.99, 4.99, 1.99};

    // UI Element references
    private CheckBox steakCheck;
    private CheckBox salmonCheck;
    private CheckBox chickenCheck;
    private CheckBox pastaCheck;
    private RadioButton cakeRadio;
    private RadioButton iceCreamRadio;
    private RadioButton pieRadio;
    private RadioButton noDessertRadio;
    private MenuButton drinkMenu;
    private ToggleGroup dessertGroup;

    // Quantity toggle groups
    private ToggleGroup steakQtyGroup;
    private ToggleGroup salmonQtyGroup;
    private ToggleGroup chickenQtyGroup;
    private ToggleGroup pastaQtyGroup;
    private ToggleGroup cakeQtyGroup;
    private ToggleGroup iceCreamQtyGroup;
    private ToggleGroup pieQtyGroup;

    // Method to set current user from login screen
    public void setCurrentUser(String username) {
        this.currentUser = username;
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage; // Store reference for exit button
        primaryStage.setTitle("Motseoa Restaurant POS System");
        primaryStage.initStyle(StageStyle.DECORATED);

        BorderPane root = new BorderPane();
        setBackgroundImage(root);

        // Create main content
        VBox mainContent = createMainContent();
        root.setCenter(mainContent);

        // Create bottom button bar - PROMINENTLY PLACED AT BOTTOM
        HBox buttonBar = createButtonBar();
        root.setBottom(buttonBar);

        // Add margin to separate from content
        BorderPane.setMargin(buttonBar, new Insets(0, 20, 20, 20));

        Scene scene = new Scene(root, 1400, 950);
        primaryStage.setScene(scene);
        primaryStage.show();

        startTimeUpdates();
        updateOrderNumber();
    }

    private void setBackgroundImage(BorderPane root) {
        try {
            Image backgroundImage = new Image(Optional.ofNullable(getClass().getResourceAsStream("/logo.png"))
                    .orElseThrow(() -> new RuntimeException("Logo not found")));
            BackgroundImage background = new BackgroundImage(
                    backgroundImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(100, 100, true, true, true, true)
            );
            root.setBackground(new Background(background));
        } catch (Exception e) {
            root.setStyle("-fx-background-color: " + LIGHT_GRAY + ";");
        }
    }

    private VBox createMainContent() {
        VBox mainContent = new VBox(8);
        mainContent.setPadding(new Insets(15, 20, 5, 20));
        mainContent.setStyle(
                "-fx-background-color: " + WHITE_TRANSPARENT + ";" +
                        "-fx-border-color: " + WARM_GOLD + ";" +
                        "-fx-border-width: 3;" +
                        "-fx-border-radius: 25;" +
                        "-fx-background-radius: 25;"
        );

        HBox headerBox = createHeader();
        HBox searchBox = createSearchBar();
        HBox contentArea = createContentArea();

        mainContent.getChildren().addAll(headerBox, searchBox, contentArea);
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        return mainContent;
    }

    private HBox createContentArea() {
        HBox contentArea = new HBox(12);
        contentArea.setPadding(new Insets(5, 10, 5, 10));

        // Left side - Menu area with Specials
        VBox leftArea = new VBox(10);
        leftArea.setPrefWidth(850);

        // Specials panel
        VBox specialsPanel = createSpecialsPanel();
        specialsPanel.setPrefHeight(160);

        // Menu grid
        GridPane menuGrid = createMenuGrid();
        VBox.setVgrow(menuGrid, Priority.ALWAYS);

        leftArea.getChildren().addAll(specialsPanel, menuGrid);

        // Right side - Receipt area
        VBox receiptPanel = createReceiptPanel();
        receiptPanel.setPrefWidth(380);

        contentArea.getChildren().addAll(leftArea, receiptPanel);
        HBox.setHgrow(leftArea, Priority.ALWAYS);

        return contentArea;
    }

    private VBox createSpecialsPanel() {
        VBox specialsBox = new VBox(8);
        specialsBox.setPadding(new Insets(12));
        specialsBox.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #FFD700, #FFA500);" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: white;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 0, 3);"
        );

        HBox headerBox = new HBox(8);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label sparkleLabel = new Label("✨");
        sparkleLabel.setFont(Font.font(18));

        Label specialsTitle = new Label("TODAY'S SPECIALS");
        specialsTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        specialsTitle.setTextFill(Color.WHITE);

        headerBox.getChildren().addAll(sparkleLabel, specialsTitle);

        VBox specialItems = new VBox(6);

        // Special 1: Steak Combo
        HBox special1 = createSpecialItem(
                "STEAK COMBO",
                "Grilled Steak + Any Drink",
                dinnerPrices[0] + drinkPrices[0] - 5.00,
                dinnerPrices[0] + drinkPrices[0],
                "#E67E22"
        );
        Button addCombo1 = createSmallButton("#E67E22");
        addCombo1.setOnAction(e -> addSteakCombo());

        // Special 2: Dessert Special
        HBox special2 = createSpecialItem(
                "DESSERT SPECIAL",
                "Any Dessert + Coffee",
                dessertPrices[0] + drinkPrices[2] - 3.00,
                dessertPrices[0] + drinkPrices[2],
                "#9B59B6"
        );
        Button addCombo2 = createSmallButton("#9B59B6");
        addCombo2.setOnAction(e -> addDessertCombo());

        // Special 3: Family Meal
        HBox special3 = createSpecialItem(
                "FAMILY MEAL",
                "2x Pasta + 2x Drinks",
                (dinnerPrices[3] * 2) + (drinkPrices[0] * 2) - 15.00,
                (dinnerPrices[3] * 2) + (drinkPrices[0] * 2),
                "#3498DB"
        );
        Button addCombo3 = createSmallButton("#3498DB");
        addCombo3.setOnAction(e -> addFamilyCombo());

        HBox special1Box = new HBox(8);
        special1Box.setAlignment(Pos.CENTER_LEFT);
        special1Box.getChildren().addAll(special1, addCombo1);

        HBox special2Box = new HBox(8);
        special2Box.setAlignment(Pos.CENTER_LEFT);
        special2Box.getChildren().addAll(special2, addCombo2);

        HBox special3Box = new HBox(8);
        special3Box.setAlignment(Pos.CENTER_LEFT);
        special3Box.getChildren().addAll(special3, addCombo3);

        specialItems.getChildren().addAll(special1Box, special2Box, special3Box);
        specialsBox.getChildren().addAll(headerBox, specialItems);

        return specialsBox;
    }

    private HBox createSpecialItem(String name, String desc, double specialPrice, double originalPrice, String color) {
        HBox item = new HBox(12);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(4));
        item.setStyle("-fx-background-color: rgba(255,255,255,0.8); -fx-background-radius: 6; -fx-padding: 4 8;");

        VBox textBox = new VBox(2);
        Label nameLabel = new Label(name);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        nameLabel.setTextFill(Color.web(color));

        Label descLabel = new Label(desc);
        descLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 9));
        descLabel.setTextFill(Color.web(DARK_TEXT));

        textBox.getChildren().addAll(nameLabel, descLabel);

        VBox priceBox = new VBox(2);
        priceBox.setAlignment(Pos.CENTER_RIGHT);

        String specialStr = String.format("%.2f", specialPrice).replace(".", ",");
        Label specialPriceLabel = new Label(CURRENCY + specialStr);
        specialPriceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        specialPriceLabel.setTextFill(Color.web(SUCCESS_GREEN));

        String originalStr = String.format("%.2f", originalPrice).replace(".", ",");
        Label originalPriceLabel = new Label(CURRENCY + originalStr);
        originalPriceLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 8));
        originalPriceLabel.setTextFill(Color.web(MEDIUM_GRAY));
        originalPriceLabel.setStyle("-fx-strikethrough: true;");

        priceBox.getChildren().addAll(specialPriceLabel, originalPriceLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        item.getChildren().addAll(textBox, spacer, priceBox);
        return item;
    }

    private void addSteakCombo() {
        if (steakCheck != null) {
            String itemName = "Grilled Steak";
            int currentQty = itemQuantities.getOrDefault(itemName, 0);
            itemQuantities.put(itemName, currentQty + 1);

            if (!steakCheck.isSelected()) {
                steakCheck.setSelected(true);
            }
            totalAmount += dinnerPrices[0];
            selectedItems.add(itemName);
        }
        selectDrink("Soda");
        updateGrandTotal();
        refreshReceipt();
        updateItemCount();
        showAlert("Combo Added", "Steak Combo added!\nYou saved M5.00!");
        updatePhotoFrame("/images/steak.jpg", "Steak Combo");
    }

    private void addDessertCombo() {
        removeDessert();
        if (cakeRadio != null) {
            String itemName = "Chocolate Cake";
            int currentQty = itemQuantities.getOrDefault(itemName, 0);
            itemQuantities.put(itemName, currentQty + 1);

            cakeRadio.setSelected(true);
            totalAmount += dessertPrices[0];
            selectedItems.add(itemName);
        }
        selectDrink("Coffee");
        updateGrandTotal();
        refreshReceipt();
        updateItemCount();
        showAlert("Special Added", "Dessert Special added!\nYou saved M3.00!");
        updatePhotoFrame("/images/cake.jpg", "Dessert Special");
    }

    private void addFamilyCombo() {
        for (int i = 0; i < 2; i++) {
            if (pastaCheck != null) {
                String itemName = "Seafood Pasta";
                int currentQty = itemQuantities.getOrDefault(itemName, 0);
                itemQuantities.put(itemName, currentQty + 1);

                pastaCheck.setSelected(true);
                totalAmount += dinnerPrices[3];
                selectedItems.add(itemName);
            }
            selectDrink("Soda");
        }
        updateGrandTotal();
        refreshReceipt();
        updateItemCount();
        showAlert("Family Meal Added", "Family Meal added!\nYou saved M15.00!");
        updatePhotoFrame("/images/pasta.jpg", "Family Meal");
    }

    private HBox createSearchBar() {
        HBox searchBox = new HBox(8);
        searchBox.setPadding(new Insets(3, 20, 3, 20));
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label searchLabel = new Label("🔍");
        searchLabel.setFont(Font.font(16));

        searchField.setPromptText("Search menu items...");
        searchField.setPrefHeight(30);
        searchField.setStyle(
                "-fx-background-radius: 20;" +
                        "-fx-padding: 3 12;" +
                        "-fx-border-color: " + MEDIUM_GRAY + ";" +
                        "-fx-border-radius: 20;" +
                        "-fx-background-color: white;"
        );

        Button clearSearch = new Button("✕");
        clearSearch.setStyle(
                "-fx-background-color: " + MEDIUM_GRAY + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 15;" +
                        "-fx-padding: 3 8;" +
                        "-fx-cursor: hand;"
        );
        clearSearch.setOnAction(e -> {
            searchField.clear();
            filterMenuItems("");
        });

        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterMenuItems(newVal));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        searchBox.getChildren().addAll(searchLabel, searchField, clearSearch, spacer);
        return searchBox;
    }

    private void filterMenuItems(String searchText) {
        boolean showAll = searchText.isEmpty();
        String searchLower = searchText.toLowerCase();

        if (steakCheck != null) {
            boolean show = showAll || "steak".contains(searchLower) || "grilled".contains(searchLower);
            steakCheck.setVisible(show);
            steakCheck.setManaged(show);
        }

        if (salmonCheck != null) {
            boolean show = showAll || "salmon".contains(searchLower) || "fish".contains(searchLower);
            salmonCheck.setVisible(show);
            salmonCheck.setManaged(show);
        }

        if (chickenCheck != null) {
            boolean show = showAll || "chicken".contains(searchLower) || "roasted".contains(searchLower);
            chickenCheck.setVisible(show);
            chickenCheck.setManaged(show);
        }

        if (pastaCheck != null) {
            boolean show = showAll || "pasta".contains(searchLower) || "seafood".contains(searchLower);
            pastaCheck.setVisible(show);
            pastaCheck.setManaged(show);
        }

        if (cakeRadio != null) {
            boolean show = showAll || "cake".contains(searchLower) || "chocolate".contains(searchLower);
            cakeRadio.setVisible(show);
            cakeRadio.setManaged(show);
        }

        if (iceCreamRadio != null) {
            boolean show = showAll || "ice cream".contains(searchLower) || "ice".contains(searchLower);
            iceCreamRadio.setVisible(show);
            iceCreamRadio.setManaged(show);
        }

        if (pieRadio != null) {
            boolean show = showAll || "pie".contains(searchLower) || "apple".contains(searchLower);
            pieRadio.setVisible(show);
            pieRadio.setManaged(show);
        }

        if (noDessertRadio != null) {
            noDessertRadio.setVisible(true);
            noDessertRadio.setManaged(true);
        }
    }

    private HBox createHeader() {
        HBox header = new HBox(15);
        header.setPadding(new Insets(10, 20, 10, 20));
        header.setStyle(
                "-fx-background-color: linear-gradient(to right, rgba(255,255,255,0.9), rgba(233,236,239,0.9));" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + WARM_GOLD + ";" +
                        "-fx-border-width: 0 0 2 0;"
        );
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane logoContainer = createLogo();
        VBox titleBox = createTitleBox();

        // Server label for logged in user
        Label serverLabel = new Label("👤 SERVER: " + (currentUser.isEmpty() ? "Guest" : currentUser));
        serverLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        serverLabel.setTextFill(Color.web(SOFT_GOLD));
        serverLabel.setStyle(
                "-fx-background-color: rgba(212,175,55,0.1);" +
                        "-fx-padding: 5 12;" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: " + SOFT_GOLD + ";" +
                        "-fx-border-radius: 15;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        VBox timePanel = createTimePanel();

        header.getChildren().addAll(logoContainer, titleBox, serverLabel, spacer, timePanel);
        return header;
    }

    private StackPane createLogo() {
        StackPane logoContainer = new StackPane();
        try {
            Image logoImage = new Image(Optional.ofNullable(getClass().getResourceAsStream("/logo.png"))
                    .orElseThrow(() -> new RuntimeException("Logo not found")));
            ImageView logoView = new ImageView(logoImage);
            logoView.setFitHeight(55);
            logoView.setFitWidth(55);
            logoView.setPreserveRatio(true);

            DropShadow glow = new DropShadow();
            glow.setColor(Color.web(WARM_GOLD));
            glow.setRadius(12);
            logoView.setEffect(glow);

            logoContainer.getChildren().add(logoView);
        } catch (Exception e) {
            Label fallback = new Label("🇱🇸");
            fallback.setFont(Font.font("Arial", FontWeight.BOLD, 40));
            fallback.setTextFill(Color.web(WARM_GOLD));
            logoContainer.getChildren().add(fallback);
        }
        return logoContainer;
    }

    private VBox createTitleBox() {
        VBox titleBox = new VBox(2);
        Label nameLabel = new Label("MOTSEOA");
        nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 32));
        nameLabel.setTextFill(Color.web(DARK_TEXT));

        Label subLabel = new Label("FINE DINING & RESTAURANT");
        subLabel.setFont(Font.font("Arial", FontWeight.LIGHT, 11));
        subLabel.setTextFill(Color.web(MEDIUM_GRAY));

        titleBox.getChildren().addAll(nameLabel, subLabel);
        return titleBox;
    }

    private VBox createTimePanel() {
        VBox timePanel = new VBox(3);
        timePanel.setAlignment(Pos.CENTER_RIGHT);
        timePanel.setStyle(
                "-fx-background-color: rgba(233,236,239,0.9);" +
                        "-fx-padding: 5 10;" +
                        "-fx-background-radius: 8;"
        );

        dateLabel.setFont(Font.font("Arial", FontWeight.MEDIUM, 10));
        dateLabel.setTextFill(Color.web(DARK_TEXT));

        timeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        timeLabel.setTextFill(Color.web(WARM_GOLD));

        timePanel.getChildren().addAll(dateLabel, timeLabel);
        return timePanel;
    }

    private GridPane createMenuGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(8));

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(33.33);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(33.33);
        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(33.34);
        grid.getColumnConstraints().addAll(col1, col2, col3);

        VBox dinnerSection = createMenuSection(
                "DINNER",
                "#E67E22",
                createDinnerItems()
        );
        grid.add(dinnerSection, 0, 0);

        VBox dessertSection = createMenuSection(
                "DESSERT",
                "#9B59B6",
                createDessertItems()
        );
        grid.add(dessertSection, 1, 0);

        VBox drinksSection = createMenuSection(
                "BEVERAGES",
                "#3498DB",
                createDrinksItems()
        );
        grid.add(drinksSection, 2, 0);

        return grid;
    }

    private VBox createMenuSection(String title, String color, VBox items) {
        VBox section = new VBox(8);
        section.setPadding(new Insets(12));
        section.setStyle(
                "-fx-background-color: rgba(255,255,255,0.8);" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + color + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 12;"
        );

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        titleLabel.setTextFill(Color.web(color));
        titleLabel.setAlignment(Pos.CENTER);
        titleLabel.setMaxWidth(Double.MAX_VALUE);

        Region line = new Region();
        line.setStyle("-fx-background-color: " + color + "; -fx-opacity: 0.3;");
        line.setPrefHeight(1);

        section.getChildren().addAll(titleLabel, line, items);
        return section;
    }

    private VBox createDinnerItems() {
        VBox items = new VBox(8);

        steakCheck = createCheckBoxWithImage("Grilled Steak", dinnerPrices[0], "#E67E22", "/images/steak.jpg");
        HBox steakBox = createItemWithQuantity(steakCheck, "Grilled Steak", dinnerPrices[0], "#E67E22", "/images/steak.jpg");

        salmonCheck = createCheckBoxWithImage("Grilled Salmon", dinnerPrices[1], "#E67E22", "/images/salmon.jpg");
        HBox salmonBox = createItemWithQuantity(salmonCheck, "Grilled Salmon", dinnerPrices[1], "#E67E22", "/images/salmon.jpg");

        chickenCheck = createCheckBoxWithImage("Roasted Chicken", dinnerPrices[2], "#E67E22", "/images/chicken.jpg");
        HBox chickenBox = createItemWithQuantity(chickenCheck, "Roasted Chicken", dinnerPrices[2], "#E67E22", "/images/chicken.jpg");

        pastaCheck = createCheckBoxWithImage("Seafood Pasta", dinnerPrices[3], "#E67E22", "/images/pasta.jpg");
        HBox pastaBox = createItemWithQuantity(pastaCheck, "Seafood Pasta", dinnerPrices[3], "#E67E22", "/images/pasta.jpg");

        items.getChildren().addAll(steakBox, salmonBox, chickenBox, pastaBox);
        return items;
    }

    private HBox createItemWithQuantity(CheckBox checkBox, String itemName, double price, String color, String imagePath) {
        HBox container = new HBox(8);
        container.setAlignment(Pos.CENTER_LEFT);

        HBox checkBoxContainer = (HBox) checkBox.getGraphic();

        HBox qtyBox = new HBox(4);
        qtyBox.setAlignment(Pos.CENTER);
        qtyBox.setStyle(
                "-fx-background-color: rgba(255,255,255,0.9);" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + color + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-padding: 2;"
        );

        ToggleGroup qtyGroup = new ToggleGroup();

        RadioButton qty1 = new RadioButton("1");
        qty1.setToggleGroup(qtyGroup);
        qty1.setSelected(true);
        qty1.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 10px;");

        RadioButton qty2 = new RadioButton("2");
        qty2.setToggleGroup(qtyGroup);
        qty2.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 10px;");

        RadioButton qty3 = new RadioButton("3");
        qty3.setToggleGroup(qtyGroup);
        qty3.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 10px;");

        qtyBox.getChildren().addAll(qty1, qty2, qty3);

        switch(itemName) {
            case "Grilled Steak":
                steakQtyGroup = qtyGroup;
                break;
            case "Grilled Salmon":
                salmonQtyGroup = qtyGroup;
                break;
            case "Roasted Chicken":
                chickenQtyGroup = qtyGroup;
                break;
            case "Seafood Pasta":
                pastaQtyGroup = qtyGroup;
                break;
        }

        checkBox.setOnAction(e -> {
            if (checkBox.isSelected()) {
                int qty = getSelectedQuantity(qtyGroup);
                String key = itemName;
                int currentQty = itemQuantities.getOrDefault(key, 0);
                itemQuantities.put(key, currentQty + qty);

                for (int i = 0; i < qty; i++) {
                    selectedItems.add(itemName);
                }
                totalAmount += price * qty;
            } else {
                String key = itemName;
                int qty = itemQuantities.getOrDefault(key, 0);
                itemQuantities.remove(key);

                for (int i = 0; i < qty; i++) {
                    selectedItems.remove(itemName);
                }
                totalAmount -= price * qty;
            }
            updateGrandTotal();
            refreshReceipt();
            updateItemCount();
            if (checkBox.isSelected()) updatePhotoFrame(imagePath, itemName);
        });

        container.getChildren().addAll(checkBoxContainer, qtyBox);
        checkBox.setGraphic(container);

        return new HBox(checkBox);
    }

    private int getSelectedQuantity(ToggleGroup group) {
        RadioButton selected = (RadioButton) group.getSelectedToggle();
        if (selected != null) {
            if (selected.getText().equals("2")) return 2;
            if (selected.getText().equals("3")) return 3;
        }
        return 1;
    }

    private VBox createDessertItems() {
        VBox items = new VBox(8);
        dessertGroup = new ToggleGroup();

        cakeRadio = createRadioButtonWithImage("Chocolate Cake", dessertPrices[0], "#9B59B6", "/images/cake.jpg");
        HBox cakeBox = createDessertWithQuantity(cakeRadio, "Chocolate Cake", dessertPrices[0], "#9B59B6", "/images/cake.jpg");

        iceCreamRadio = createRadioButtonWithImage("Ice Cream", dessertPrices[1], "#9B59B6", "/images/icecream.jpg");
        HBox iceCreamBox = createDessertWithQuantity(iceCreamRadio, "Ice Cream", dessertPrices[1], "#9B59B6", "/images/icecream.jpg");

        pieRadio = createRadioButtonWithImage("Apple Pie", dessertPrices[2], "#9B59B6", "/images/pie.jpg");
        HBox pieBox = createDessertWithQuantity(pieRadio, "Apple Pie", dessertPrices[2], "#9B59B6", "/images/pie.jpg");

        noDessertRadio = new RadioButton("No Dessert");
        noDessertRadio.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        noDessertRadio.setTextFill(Color.web(MEDIUM_GRAY));
        noDessertRadio.setSelected(true);
        noDessertRadio.setStyle("-fx-padding: 3;");

        cakeRadio.setToggleGroup(dessertGroup);
        iceCreamRadio.setToggleGroup(dessertGroup);
        pieRadio.setToggleGroup(dessertGroup);
        noDessertRadio.setToggleGroup(dessertGroup);

        items.getChildren().addAll(cakeBox, iceCreamBox, pieBox, noDessertRadio);
        return items;
    }

    private HBox createDessertWithQuantity(RadioButton radioButton, String itemName, double price, String color, String imagePath) {
        HBox container = new HBox(8);
        container.setAlignment(Pos.CENTER_LEFT);

        HBox radioContainer = (HBox) radioButton.getGraphic();

        HBox qtyBox = new HBox(4);
        qtyBox.setAlignment(Pos.CENTER);
        qtyBox.setStyle(
                "-fx-background-color: rgba(255,255,255,0.9);" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + color + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-padding: 2;"
        );

        ToggleGroup qtyGroup = new ToggleGroup();

        RadioButton qty1 = new RadioButton("1");
        qty1.setToggleGroup(qtyGroup);
        qty1.setSelected(true);
        qty1.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 10px;");

        RadioButton qty2 = new RadioButton("2");
        qty2.setToggleGroup(qtyGroup);
        qty2.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 10px;");

        RadioButton qty3 = new RadioButton("3");
        qty3.setToggleGroup(qtyGroup);
        qty3.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-font-size: 10px;");

        qtyBox.getChildren().addAll(qty1, qty2, qty3);

        switch(itemName) {
            case "Chocolate Cake":
                cakeQtyGroup = qtyGroup;
                break;
            case "Ice Cream":
                iceCreamQtyGroup = qtyGroup;
                break;
            case "Apple Pie":
                pieQtyGroup = qtyGroup;
                break;
        }

        radioButton.setOnAction(e -> {
            removeDessert();
            int qty = getSelectedQuantity(qtyGroup);
            String key = itemName;
            itemQuantities.put(key, qty);

            for (int i = 0; i < qty; i++) {
                selectedItems.add(itemName);
            }
            totalAmount += price * qty;

            updateGrandTotal();
            refreshReceipt();
            updateItemCount();
            updatePhotoFrame(imagePath, itemName);
        });

        container.getChildren().addAll(radioContainer, qtyBox);
        radioButton.setGraphic(container);

        return new HBox(radioButton);
    }

    private VBox createDrinksItems() {
        VBox items = new VBox(8);

        drinkMenu = new MenuButton("Select Beverage");
        drinkMenu.setStyle(
                "-fx-background-color: #3498DB;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 11px;" +
                        "-fx-padding: 6 10;" +
                        "-fx-background-radius: 8;"
        );
        drinkMenu.setMaxWidth(Double.MAX_VALUE);

        MenuItem sodaItem = createMenuItemWithImage("Premium Soda", drinkPrices[0], "/images/soda.jpg");
        MenuItem juiceItem = createMenuItemWithImage("Fresh Juice", drinkPrices[1], "/images/juice.jpg");
        MenuItem coffeeItem = createMenuItemWithImage("Gourmet Coffee", drinkPrices[2], "/images/coffee.jpg");
        MenuItem waterItem = createMenuItemWithImage("Spring Water", drinkPrices[3], "/images/water.jpg");
        MenuItem noDrinkItem = new MenuItem("No Beverage");
        noDrinkItem.setStyle("-fx-text-fill: gray;");

        sodaItem.setOnAction(e -> {
            updateDrink("Soda", drinkPrices[0]);
            drinkMenu.setText("Soda - " + CURRENCY + String.format("%.2f", drinkPrices[0]).replace(".", ","));
            updatePhotoFrame("/images/soda.jpg", "Premium Soda");
        });

        juiceItem.setOnAction(e -> {
            updateDrink("Fresh Juice", drinkPrices[1]);
            drinkMenu.setText("Juice - " + CURRENCY + String.format("%.2f", drinkPrices[1]).replace(".", ","));
            updatePhotoFrame("/images/juice.jpg", "Fresh Juice");
        });

        coffeeItem.setOnAction(e -> {
            updateDrink("Coffee", drinkPrices[2]);
            drinkMenu.setText("Coffee - " + CURRENCY + String.format("%.2f", drinkPrices[2]).replace(".", ","));
            updatePhotoFrame("/images/coffee.jpg", "Gourmet Coffee");
        });

        waterItem.setOnAction(e -> {
            updateDrink("Water", drinkPrices[3]);
            drinkMenu.setText("Water - " + CURRENCY + String.format("%.2f", drinkPrices[3]).replace(".", ","));
            updatePhotoFrame("/images/water.jpg", "Spring Water");
        });

        noDrinkItem.setOnAction(e -> {
            removeDrink();
            drinkMenu.setText("Select Beverage");
            updatePhotoFrame(null, "No Beverage");
        });

        drinkMenu.getItems().addAll(sodaItem, juiceItem, coffeeItem, waterItem, new SeparatorMenuItem(), noDrinkItem);
        items.getChildren().add(drinkMenu);

        return items;
    }

    private CheckBox createCheckBoxWithImage(String text, double price, String color, String imagePath) {
        HBox container = new HBox(12);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setStyle(
                "-fx-background-color: rgba(233,236,239,0.7);" +
                        "-fx-padding: 5 8;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: " + color + "40;" +
                        "-fx-border-radius: 6;" +
                        "-fx-border-width: 1;" +
                        "-fx-cursor: hand;"
        );

        ImageView imageView = createImageView(imagePath, 35);
        String priceStr = String.format("%.2f", price).replace(".", ",");
        Label textLabel = new Label(text + " - " + CURRENCY + priceStr);
        textLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        textLabel.setTextFill(Color.web(DARK_TEXT));

        if (imageView != null) {
            container.getChildren().addAll(imageView, textLabel);
        } else {
            container.getChildren().add(textLabel);
        }

        container.setOnMouseClicked(e -> updatePhotoFrame(imagePath, text));
        addContainerHoverEffect(container, color);

        CheckBox checkBox = new CheckBox();
        checkBox.setGraphic(container);
        checkBox.setStyle("-fx-padding: 2;");

        return checkBox;
    }

    private RadioButton createRadioButtonWithImage(String text, double price, String color, String imagePath) {
        HBox container = new HBox(12);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setStyle(
                "-fx-background-color: rgba(233,236,239,0.7);" +
                        "-fx-padding: 5 8;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: " + color + "40;" +
                        "-fx-border-radius: 6;" +
                        "-fx-border-width: 1;" +
                        "-fx-cursor: hand;"
        );

        ImageView imageView = createImageView(imagePath, 35);
        String priceStr = String.format("%.2f", price).replace(".", ",");
        Label textLabel = new Label(text + " - " + CURRENCY + priceStr);
        textLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        textLabel.setTextFill(Color.web(DARK_TEXT));

        if (imageView != null) {
            container.getChildren().addAll(imageView, textLabel);
        } else {
            container.getChildren().add(textLabel);
        }

        container.setOnMouseClicked(e -> updatePhotoFrame(imagePath, text));
        addContainerHoverEffect(container, color);

        RadioButton radioButton = new RadioButton();
        radioButton.setGraphic(container);
        radioButton.setStyle("-fx-padding: 2;");

        return radioButton;
    }

    private ImageView createImageView(String imagePath, int size) {
        try {
            Image image = new Image(Optional.ofNullable(getClass().getResourceAsStream(imagePath))
                    .orElseThrow(() -> new RuntimeException("Image not found: " + imagePath)));
            ImageView imageView = new ImageView(image);
            imageView.setFitHeight(size);
            imageView.setFitWidth(size);
            imageView.setPreserveRatio(true);
            imageView.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 1);");
            return imageView;
        } catch (Exception e) {
            return null;
        }
    }

    private void addContainerHoverEffect(HBox container, String color) {
        container.setOnMouseEntered(e ->
                container.setStyle("-fx-background-color: " + color + "30; -fx-padding: 5 8; " +
                        "-fx-background-radius: 6; -fx-border-color: " + color + "; " +
                        "-fx-border-radius: 6; -fx-border-width: 1; -fx-cursor: hand;")
        );
        container.setOnMouseExited(e ->
                container.setStyle("-fx-background-color: rgba(233,236,239,0.7); -fx-padding: 5 8; " +
                        "-fx-background-radius: 6; -fx-border-color: " + color + "40; " +
                        "-fx-border-radius: 6; -fx-border-width: 1; -fx-cursor: hand;")
        );
    }

    private MenuItem createMenuItemWithImage(String text, double price, String imagePath) {
        HBox container = new HBox(6);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setPadding(new Insets(3, 6, 3, 6));
        container.setPrefWidth(160);
        container.setStyle("-fx-background-color: white; -fx-cursor: hand;");

        ImageView imageView = createImageView(imagePath, 18);
        if (imageView != null) {
            container.getChildren().add(imageView);
        }

        String priceStr = String.format("%.2f", price).replace(".", ",");
        Label textLabel = new Label(text + " - " + CURRENCY + priceStr);
        textLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 10));
        container.getChildren().add(textLabel);

        container.setOnMouseClicked(e -> updatePhotoFrame(imagePath, text));

        CustomMenuItem menuItem = new CustomMenuItem(container);
        menuItem.setHideOnClick(true);
        return menuItem;
    }

    private VBox createReceiptPanel() {
        VBox panel = new VBox(6);
        panel.setPadding(new Insets(12));
        panel.setPrefWidth(380);
        panel.setMaxHeight(550);
        panel.setStyle(
                "-fx-background-color: rgba(255,255,255,0.9);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: " + WARM_GOLD + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;"
        );

        HBox orderHeader = createOrderHeader();

        itemCountLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        itemCountLabel.setStyle(
                "-fx-background-color: rgba(212,175,55,0.1);" +
                        "-fx-padding: 4;" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: " + SOFT_GOLD + ";" +
                        "-fx-border-radius: 15;"
        );

        VBox photoSection = createPhotoSection();

        receiptArea.setPrefHeight(100);
        receiptArea.setEditable(false);
        receiptArea.setStyle(
                "-fx-control-inner-background: rgba(233,236,239,0.7);" +
                        "-fx-font-family: 'Monospaced';" +
                        "-fx-font-size: 10;" +
                        "-fx-text-fill: " + DARK_TEXT + ";" +
                        "-fx-background-radius: 8;"
        );

        VBox tipBox = createTipSection();
        VBox paymentBox = createPaymentSection();

        cashField.textProperty().addListener((obs, oldVal, newVal) -> calculateChange());

        panel.getChildren().addAll(orderHeader, itemCountLabel, photoSection,
                receiptArea, tipBox, paymentBox);

        return panel;
    }

    private HBox createOrderHeader() {
        HBox orderHeader = new HBox(6);
        orderHeader.setAlignment(Pos.CENTER);

        Label title = new Label("ORDER SUMMARY");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        title.setTextFill(Color.web(WARM_GOLD));

        orderNumberLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        orderNumberLabel.setTextFill(Color.web(SOFT_GOLD));
        orderNumberLabel.setStyle(
                "-fx-background-color: rgba(212,175,55,0.1);" +
                        "-fx-padding: 3 10;" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: " + SOFT_GOLD + ";" +
                        "-fx-border-radius: 15;"
        );

        orderHeader.getChildren().addAll(title, orderNumberLabel);
        return orderHeader;
    }

    private VBox createPhotoSection() {
        VBox photoSection = new VBox(4);
        photoSection.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: " + WARM_GOLD + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;" +
                        "-fx-padding: 4;"
        );

        Label photoTitle = new Label("ITEM PREVIEW");
        photoTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 11));
        photoTitle.setTextFill(Color.web(WARM_GOLD));

        photoFramePane.setPrefSize(340, 90);
        photoFramePane.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: " + SOFT_GOLD + ";" +
                        "-fx-border-width: 3;" +
                        "-fx-border-radius: 6;"
        );

        Label defaultPhotoLabel = new Label("Click any menu item\nto see photo");
        defaultPhotoLabel.setFont(Font.font("Arial", FontWeight.LIGHT, 10));
        defaultPhotoLabel.setTextFill(Color.web(MEDIUM_GRAY));
        defaultPhotoLabel.setWrapText(true);
        defaultPhotoLabel.setAlignment(Pos.CENTER);
        photoFramePane.getChildren().add(defaultPhotoLabel);

        photoSection.getChildren().addAll(photoTitle, photoFramePane);
        return photoSection;
    }

    private VBox createTipSection() {
        VBox tipBox = new VBox(4);
        tipBox.setStyle(
                "-fx-background-color: rgba(233,236,239,0.7);" +
                        "-fx-padding: 6;" +
                        "-fx-background-radius: 6;"
        );

        Label tipTitle = new Label("ADD TIP");
        tipTitle.setFont(Font.font("Arial", FontWeight.BOLD, 11));

        HBox tipButtons = new HBox(4);
        tipButtons.setAlignment(Pos.CENTER);

        Button tipTen = createTipButton("10%", 0.10);
        Button tipFifteen = createTipButton("15%", 0.15);
        Button tipTwenty = createTipButton("20%", 0.20);
        Button tipCustom = createTipButton("Custom", -1);

        tipTen.setPrefHeight(24);
        tipFifteen.setPrefHeight(24);
        tipTwenty.setPrefHeight(24);
        tipCustom.setPrefHeight(24);

        tipButtons.getChildren().addAll(tipTen, tipFifteen, tipTwenty, tipCustom);

        HBox tipDisplay = new HBox(4);
        tipDisplay.setAlignment(Pos.CENTER_LEFT);
        Label tipLabelText = new Label("Tip Amount:");
        tipLabelText.setFont(Font.font("Arial", FontWeight.BOLD, 10));

        tipLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        tipDisplay.getChildren().addAll(tipLabelText, spacer, tipLabel);

        tipBox.getChildren().addAll(tipTitle, tipButtons, tipDisplay);
        return tipBox;
    }

    private VBox createPaymentSection() {
        VBox paymentBox = new VBox(5);
        paymentBox.setStyle(
                "-fx-background-color: rgba(233,236,239,0.7);" +
                        "-fx-padding: 6;" +
                        "-fx-background-radius: 6;"
        );

        HBox subtotalRow = createSubtotalRow();
        HBox tipRow = createTipRow();
        Separator thinLine = new Separator();
        thinLine.setStyle("-fx-background-color: " + MEDIUM_GRAY + "; -fx-padding: 0;");
        HBox grandTotalRow = createGrandTotalRow();
        HBox cashRow = createCashRow();
        HBox changeRow = createChangeRow();

        paymentBox.getChildren().addAll(subtotalRow, tipRow, thinLine,
                grandTotalRow, cashRow, changeRow);
        return paymentBox;
    }

    private HBox createSubtotalRow() {
        HBox row = new HBox(5);
        row.setAlignment(Pos.CENTER_LEFT);
        Label text = new Label("SUBTOTAL:");
        text.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        text.setTextFill(Color.web(DARK_TEXT));
        Label value = new Label();
        value.setFont(Font.font("Arial", FontWeight.NORMAL, 10));
        value.setTextFill(Color.web(DARK_TEXT));
        value.textProperty().bind(totalLabel.textProperty());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        row.getChildren().addAll(text, spacer, value);
        return row;
    }

    private HBox createTipRow() {
        HBox row = new HBox(5);
        row.setAlignment(Pos.CENTER_LEFT);
        Label text = new Label("TIP:");
        text.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        text.setTextFill(Color.web(DARK_TEXT));
        Label value = new Label();
        value.setFont(Font.font("Arial", FontWeight.NORMAL, 10));
        value.setTextFill(Color.web(TIP_COLOR));
        value.textProperty().bind(tipLabel.textProperty());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        row.getChildren().addAll(text, spacer, value);
        return row;
    }

    private HBox createGrandTotalRow() {
        HBox row = new HBox(5);
        row.setAlignment(Pos.CENTER_LEFT);
        Label text = new Label("TOTAL:");
        text.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        text.setTextFill(Color.web(DARK_TEXT));

        totalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        totalLabel.setTextFill(Color.web(SUCCESS_GREEN));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        row.getChildren().addAll(text, spacer, totalLabel);
        return row;
    }

    private HBox createCashRow() {
        HBox row = new HBox(5);
        row.setAlignment(Pos.CENTER_LEFT);
        Label text = new Label("CASH:");
        text.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        text.setTextFill(Color.web(DARK_TEXT));
        cashField.setPromptText("Amount");
        cashField.setPrefWidth(100);
        cashField.setStyle(
                "-fx-padding: 4;" +
                        "-fx-background-radius: 5;" +
                        "-fx-font-size: 10px;"
        );
        row.getChildren().addAll(text, cashField);
        return row;
    }

    private HBox createChangeRow() {
        HBox row = new HBox(5);
        row.setAlignment(Pos.CENTER_LEFT);
        Label text = new Label("CHANGE:");
        text.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        text.setTextFill(Color.web(DARK_TEXT));
        changeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        changeLabel.setTextFill(Color.web(ERROR_RED));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        row.getChildren().addAll(text, spacer, changeLabel);
        return row;
    }

    private void updatePhotoFrame(String imagePath, String itemName) {
        photoFramePane.getChildren().clear();

        if (imagePath == null) {
            Label noImageLabel = new Label(itemName);
            noImageLabel.setFont(Font.font("Arial", 10));
            noImageLabel.setTextFill(Color.web(MEDIUM_GRAY));
            noImageLabel.setAlignment(Pos.CENTER);
            noImageLabel.setWrapText(true);
            photoFramePane.getChildren().add(noImageLabel);
            return;
        }

        try {
            Image image = new Image(Optional.ofNullable(getClass().getResourceAsStream(imagePath))
                    .orElseThrow(() -> new RuntimeException("Image not found: " + imagePath)));
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(300);
            imageView.setFitHeight(80);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);

            imageView.setStyle(
                    "-fx-effect: dropshadow(gaussian, rgba(212,175,55,0.4), 8, 0, 0, 2);" +
                            "-fx-border-color: " + WARM_GOLD + ";" +
                            "-fx-border-width: 2;" +
                            "-fx-border-radius: 4;"
            );

            StackPane imageContainer = new StackPane();
            imageContainer.getChildren().add(imageView);

            Label caption = new Label(itemName);
            caption.setFont(Font.font("Arial", FontWeight.BOLD, 8));
            caption.setTextFill(Color.WHITE);
            caption.setStyle(
                    "-fx-background-color: rgba(212,175,55,0.8);" +
                            "-fx-background-radius: 3;" +
                            "-fx-padding: 1 4;"
            );
            caption.setTranslateY(35);

            imageContainer.getChildren().add(caption);
            photoFramePane.getChildren().add(imageContainer);

        } catch (Exception e) {
            Label errorLabel = new Label(itemName);
            errorLabel.setFont(Font.font("Arial", 9));
            errorLabel.setTextFill(Color.web(ERROR_RED));
            errorLabel.setAlignment(Pos.CENTER);
            photoFramePane.getChildren().add(errorLabel);
        }
    }

    private Button createTipButton(String text, double percentage) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 9));
        btn.setStyle(
                "-fx-background-color: " + TIP_COLOR + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 4 8;" +
                        "-fx-background-radius: 12;" +
                        "-fx-cursor: hand;"
        );
        btn.setOnAction(e -> handleTipAction(percentage));
        return btn;
    }

    private void handleTipAction(double percentage) {
        if (percentage > 0) {
            tipAmount = totalAmount * percentage;
            updateGrandTotal();
            showAlert("Tip Added", String.format("Added %d%% tip: " + CURRENCY + "%.2f",
                    (int)(percentage * 100), tipAmount));
        } else {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Custom Tip");
            dialog.setHeaderText("Enter tip amount");
            dialog.setContentText("Amount (" + CURRENCY + "):");

            dialog.showAndWait().ifPresent(input -> {
                try {
                    double customTip = Double.parseDouble(input.replace(",", "."));
                    tipAmount = customTip;
                    updateGrandTotal();
                } catch (NumberFormatException ex) {
                    showError("Please enter a valid number!");
                }
            });
        }
    }

    private Button createSmallButton(String color) {
        Button btn = new Button("ADD");
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 9));
        btn.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 3 8;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );
        return btn;
    }

    private void selectDrink(String drinkName) {
        removeDrink();
        switch(drinkName) {
            case "Soda":
                updateDrink("Soda", drinkPrices[0]);
                if (drinkMenu != null) {
                    drinkMenu.setText("Soda - " + CURRENCY +
                            String.format("%.2f", drinkPrices[0]).replace(".", ","));
                }
                break;
            case "Coffee":
                updateDrink("Coffee", drinkPrices[2]);
                if (drinkMenu != null) {
                    drinkMenu.setText("Coffee - " + CURRENCY +
                            String.format("%.2f", drinkPrices[2]).replace(".", ","));
                }
                break;
            default:
                break;
        }
    }

    private HBox createButtonBar() {
        HBox bar = new HBox(20);
        bar.setPadding(new Insets(15, 20, 15, 20));
        bar.setAlignment(Pos.CENTER);
        bar.setStyle(
                "-fx-background-color: rgba(255,255,255,0.98);" +
                        "-fx-background-radius: 50;" +
                        "-fx-border-color: " + WARM_GOLD + ";" +
                        "-fx-border-radius: 50;" +
                        "-fx-border-width: 4;" +
                        "-fx-effect: dropshadow(gaussian, rgba(212,175,55,0.6), 25, 0, 0, 0);" +
                        "-fx-min-height: 80;"
        );

        Button saveBtn = createButton("💾 SAVE", SUCCESS_GREEN);
        Button printBtn = createButton("🖨️ PRINT", "#3498DB");
        Button removeBtn = createButton("🗑️ REMOVE", REMOVE_COLOR);
        Button resetBtn = createButton("🔄 NEW ORDER", WARNING_ORANGE);
        Button exitBtn = createButton("🚪 EXIT", ERROR_RED);

        // Make buttons larger and more visible
        saveBtn.setPrefWidth(140);
        saveBtn.setPrefHeight(50);
        saveBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        printBtn.setPrefWidth(140);
        printBtn.setPrefHeight(50);
        printBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        removeBtn.setPrefWidth(140);
        removeBtn.setPrefHeight(50);
        removeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        resetBtn.setPrefWidth(140);
        resetBtn.setPrefHeight(50);
        resetBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        exitBtn.setPrefWidth(140);
        exitBtn.setPrefHeight(50);
        exitBtn.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        saveBtn.setOnAction(e -> saveTransaction());
        printBtn.setOnAction(e -> printReceipt());
        removeBtn.setOnAction(e -> showRemoveItemDialog());
        resetBtn.setOnAction(e -> resetOrder());
        exitBtn.setOnAction(e -> confirmExit());

        bar.getChildren().addAll(saveBtn, printBtn, removeBtn, resetBtn, exitBtn);
        return bar;
    }

    private Button createButton(String text, String color) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        btn.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 12 25;" +
                        "-fx-background-radius: 40;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 3);"
        );

        btn.setOnMouseEntered(e -> {
            btn.setStyle(
                    "-fx-background-color: derive(" + color + ", 20%);" +
                            "-fx-text-fill: white;" +
                            "-fx-padding: 12 25;" +
                            "-fx-background-radius: 40;" +
                            "-fx-cursor: hand;" +
                            "-fx-effect: dropshadow(gaussian, " + color + ", 20, 0, 0, 0);"
            );
            ScaleTransition st = new ScaleTransition(Duration.millis(150), btn);
            st.setToX(1.08);
            st.setToY(1.08);
            st.play();
        });

        btn.setOnMouseExited(e -> {
            btn.setStyle(
                    "-fx-background-color: " + color + ";" +
                            "-fx-text-fill: white;" +
                            "-fx-padding: 12 25;" +
                            "-fx-background-radius: 40;" +
                            "-fx-cursor: hand;"
            );
            ScaleTransition st = new ScaleTransition(Duration.millis(150), btn);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });

        return btn;
    }

    private void showRemoveItemDialog() {
        if (selectedItems.isEmpty()) {
            showError("No items to remove!");
            return;
        }

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Remove Item");
        dialog.setHeaderText("Select item to remove from order");

        ButtonType removeBtn = new ButtonType("Remove", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(removeBtn, ButtonType.CANCEL);

        ListView<String> itemList = new ListView<>();

        Map<String, Integer> counts = new HashMap<>();
        for (String item : selectedItems) {
            counts.put(item, counts.getOrDefault(item, 0) + 1);
        }

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            String display = entry.getValue() > 1
                    ? entry.getKey() + " (x" + entry.getValue() + ")"
                    : entry.getKey();
            itemList.getItems().add(display);
        }

        itemList.setPrefHeight(150);
        dialog.getDialogPane().setContent(itemList);
        dialog.getDialogPane().setStyle("-fx-background-color: white;");

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == removeBtn) {
                String selected = itemList.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    if (selected.contains(" (x")) {
                        return selected.substring(0, selected.indexOf(" (x"));
                    }
                    return selected;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(this::removeSpecificItem);
    }

    private void removeSpecificItem(String itemName) {
        int qtyToRemove = 0;
        for (int i = 0; i < selectedItems.size(); i++) {
            if (selectedItems.get(i).equals(itemName)) {
                qtyToRemove++;
            }
        }

        if (qtyToRemove > 0) {
            selectedItems.removeIf(item -> item.equals(itemName));
            totalAmount -= getItemPrice(itemName) * qtyToRemove;
            itemQuantities.remove(itemName);
            updateCheckboxesFromRemoval(itemName);
            updateGrandTotal();
            refreshReceipt();
            updateItemCount();
            showAlert("Item Removed", itemName + " (x" + qtyToRemove + ") has been removed.");
        }
    }

    private void updateCheckboxesFromRemoval(String itemName) {
        boolean stillHasItem = selectedItems.contains(itemName);

        if (!stillHasItem) {
            switch (itemName) {
                case "Grilled Steak":
                    if (steakCheck != null) steakCheck.setSelected(false);
                    break;
                case "Grilled Salmon":
                    if (salmonCheck != null) salmonCheck.setSelected(false);
                    break;
                case "Roasted Chicken":
                    if (chickenCheck != null) chickenCheck.setSelected(false);
                    break;
                case "Seafood Pasta":
                    if (pastaCheck != null) pastaCheck.setSelected(false);
                    break;
                case "Chocolate Cake":
                case "Ice Cream":
                case "Apple Pie":
                    boolean hasDessert = selectedItems.stream().anyMatch(
                            d -> d.equals("Chocolate Cake") || d.equals("Ice Cream") || d.equals("Apple Pie")
                    );
                    if (!hasDessert && noDessertRadio != null) {
                        noDessertRadio.setSelected(true);
                    }
                    break;
                case "Soda":
                case "Fresh Juice":
                case "Coffee":
                case "Water":
                    boolean hasDrink = selectedItems.stream().anyMatch(
                            d -> d.equals("Soda") || d.equals("Fresh Juice") || d.equals("Coffee") || d.equals("Water")
                    );
                    if (!hasDrink && drinkMenu != null) {
                        drinkMenu.setText("Select Beverage");
                    }
                    break;
                default:
                    break;
            }
        }
    }

    private void updateGrandTotal() {
        grandTotal = totalAmount + tipAmount;
        String totalStr = String.format("%.2f", grandTotal).replace(".", ",");
        totalLabel.setText(CURRENCY + totalStr);

        String tipStr = String.format("%.2f", tipAmount).replace(".", ",");
        tipLabel.setText(CURRENCY + tipStr);
    }

    private void updateItem(CheckBox checkBox, double price, String itemName) {
        if (checkBox.isSelected()) {
            int qty = 1;
            if (itemName.equals("Grilled Steak") && steakQtyGroup != null) {
                qty = getSelectedQuantity(steakQtyGroup);
            } else if (itemName.equals("Grilled Salmon") && salmonQtyGroup != null) {
                qty = getSelectedQuantity(salmonQtyGroup);
            } else if (itemName.equals("Roasted Chicken") && chickenQtyGroup != null) {
                qty = getSelectedQuantity(chickenQtyGroup);
            } else if (itemName.equals("Seafood Pasta") && pastaQtyGroup != null) {
                qty = getSelectedQuantity(pastaQtyGroup);
            }

            itemQuantities.put(itemName, qty);
            for (int i = 0; i < qty; i++) {
                selectedItems.add(itemName);
            }
            totalAmount += price * qty;
        } else {
            int qty = itemQuantities.getOrDefault(itemName, 0);
            for (int i = 0; i < qty; i++) {
                selectedItems.remove(itemName);
            }
            totalAmount -= price * qty;
            itemQuantities.remove(itemName);
        }
        updateGrandTotal();
        refreshReceipt();
        updateItemCount();
    }

    private void updateDessert(double price, String itemName) {
        removeDessert();

        int qty = 1;
        if (itemName.equals("Chocolate Cake") && cakeQtyGroup != null) {
            qty = getSelectedQuantity(cakeQtyGroup);
        } else if (itemName.equals("Ice Cream") && iceCreamQtyGroup != null) {
            qty = getSelectedQuantity(iceCreamQtyGroup);
        } else if (itemName.equals("Apple Pie") && pieQtyGroup != null) {
            qty = getSelectedQuantity(pieQtyGroup);
        }

        itemQuantities.put(itemName, qty);
        for (int i = 0; i < qty; i++) {
            selectedItems.add(itemName);
        }
        totalAmount += price * qty;

        updateGrandTotal();
        refreshReceipt();
        updateItemCount();
    }

    private void removeDessert() {
        String[] desserts = {"Chocolate Cake", "Ice Cream", "Apple Pie"};
        for (String dessert : desserts) {
            if (selectedItems.contains(dessert)) {
                int qty = itemQuantities.getOrDefault(dessert, 0);
                totalAmount -= getDessertPrice(dessert) * qty;
                for (int i = 0; i < qty; i++) {
                    selectedItems.remove(dessert);
                }
                itemQuantities.remove(dessert);
                break;
            }
        }
        updateGrandTotal();
        refreshReceipt();
        updateItemCount();
    }

    private double getDessertPrice(String dessert) {
        switch (dessert) {
            case "Chocolate Cake": return dessertPrices[0];
            case "Ice Cream": return dessertPrices[1];
            case "Apple Pie": return dessertPrices[2];
            default: return 0;
        }
    }

    private void updateDrink(String itemName, double price) {
        removeDrink();
        itemQuantities.put(itemName, 1);
        selectedItems.add(itemName);
        totalAmount += price;
        updateGrandTotal();
        refreshReceipt();
        updateItemCount();
    }

    private void removeDrink() {
        String[] drinks = {"Soda", "Fresh Juice", "Coffee", "Water"};
        for (String drink : drinks) {
            if (selectedItems.contains(drink)) {
                selectedItems.remove(drink);
                totalAmount -= getDrinkPrice(drink);
                itemQuantities.remove(drink);
                break;
            }
        }
        updateGrandTotal();
        refreshReceipt();
        updateItemCount();
    }

    private double getDrinkPrice(String drink) {
        switch (drink) {
            case "Soda": return drinkPrices[0];
            case "Fresh Juice": return drinkPrices[1];
            case "Coffee": return drinkPrices[2];
            case "Water": return drinkPrices[3];
            default: return 0;
        }
    }

    private void updateItemCount() {
        int count = selectedItems.size();
        if (count == 0) {
            itemCountLabel.setText("No items selected");
        } else if (count == 1) {
            itemCountLabel.setText("1 item selected");
        } else {
            itemCountLabel.setText(count + " items selected");
        }
    }

    private void refreshReceipt() {
        receiptArea.clear();
        if (selectedItems.isEmpty()) {
            receiptArea.setText("   No items selected\n\n");
        } else {
            receiptArea.appendText("┌────────────────────┐\n");
            receiptArea.appendText("│   MOTSEOA ORDER    │\n");
            receiptArea.appendText("├────────────────────┤\n");

            Map<String, Integer> counts = new HashMap<>();
            for (String item : selectedItems) {
                counts.put(item, counts.getOrDefault(item, 0) + 1);
            }

            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                String item = entry.getKey();
                int qty = entry.getValue();
                double price = getItemPrice(item) * qty;
                String priceStr = String.format("%.2f", price).replace(".", ",");

                if (qty > 1) {
                    receiptArea.appendText(String.format("│ %dx %-12s " + CURRENCY + "%5s │\n",
                            qty, item.substring(0, Math.min(10, item.length())), priceStr));
                } else {
                    receiptArea.appendText(String.format("│ %-14s " + CURRENCY + "%5s │\n",
                            item.substring(0, Math.min(12, item.length())), priceStr));
                }
            }

            receiptArea.appendText("├────────────────────┤\n");
            String subtotalStr = String.format("%.2f", totalAmount).replace(".", ",");
            receiptArea.appendText(String.format("│ SUBTOTAL:%9s " + CURRENCY + "%5s │\n", "", subtotalStr));

            if (tipAmount > 0) {
                String tipStr = String.format("%.2f", tipAmount).replace(".", ",");
                receiptArea.appendText(String.format("│ TIP:%13s " + CURRENCY + "%5s │\n", "", tipStr));
            }

            String grandTotalStr = String.format("%.2f", grandTotal).replace(".", ",");
            receiptArea.appendText(String.format("│ TOTAL:%12s " + CURRENCY + "%5s │\n", "", grandTotalStr));
            receiptArea.appendText("└────────────────────┘\n");

            // Add time to receipt display
            receiptArea.appendText("🕐 " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "\n");
        }
    }

    private double getItemPrice(String item) {
        switch (item) {
            case "Grilled Steak": return dinnerPrices[0];
            case "Grilled Salmon": return dinnerPrices[1];
            case "Roasted Chicken": return dinnerPrices[2];
            case "Seafood Pasta": return dinnerPrices[3];
            case "Chocolate Cake": return dessertPrices[0];
            case "Ice Cream": return dessertPrices[1];
            case "Apple Pie": return dessertPrices[2];
            case "Soda": return drinkPrices[0];
            case "Fresh Juice": return drinkPrices[1];
            case "Coffee": return drinkPrices[2];
            case "Water": return drinkPrices[3];
            default: return 0;
        }
    }

    private void calculateChange() {
        try {
            if (!cashField.getText().isEmpty()) {
                String cashText = cashField.getText().replace(",", ".");
                double cashPaid = Double.parseDouble(cashText);
                double change = cashPaid - grandTotal;
                String changeStr = String.format("%.2f", Math.max(change, 0)).replace(".", ",");
                changeLabel.setText(CURRENCY + changeStr);
            } else {
                changeLabel.setText(CURRENCY + "0,00");
            }
        } catch (NumberFormatException e) {
            changeLabel.setText(CURRENCY + "0,00");
        }
    }

    private void updateOrderNumber() {
        orderNumberLabel.setText(String.format("#%03d", orderCounter));
    }

    private void incrementOrderNumber() {
        orderCounter++;
        updateOrderNumber();
    }

    private void resetOrder() {
        if (steakCheck != null) steakCheck.setSelected(false);
        if (salmonCheck != null) salmonCheck.setSelected(false);
        if (chickenCheck != null) chickenCheck.setSelected(false);
        if (pastaCheck != null) pastaCheck.setSelected(false);
        if (noDessertRadio != null) noDessertRadio.setSelected(true);
        if (drinkMenu != null) drinkMenu.setText("Select Beverage");

        totalAmount = 0.0;
        tipAmount = 0.0;
        grandTotal = 0.0;
        totalLabel.setText(CURRENCY + "0,00");
        tipLabel.setText(CURRENCY + "0,00");
        changeLabel.setText(CURRENCY + "0,00");
        cashField.clear();
        selectedItems.clear();
        itemQuantities.clear();
        refreshReceipt();
        updateItemCount();

        photoFramePane.getChildren().clear();
        Label defaultPhotoLabel = new Label("Click any menu item\nto see photo");
        defaultPhotoLabel.setFont(Font.font("Arial", FontWeight.LIGHT, 10));
        defaultPhotoLabel.setTextFill(Color.web(MEDIUM_GRAY));
        defaultPhotoLabel.setWrapText(true);
        defaultPhotoLabel.setAlignment(Pos.CENTER);
        photoFramePane.getChildren().add(defaultPhotoLabel);

        searchField.clear();
        incrementOrderNumber();

        showAlert("Order Reset", "New order started successfully!");
    }

    private void saveTransaction() {
        if (cashField.getText().isEmpty()) {
            showError("Please enter cash paid amount!");
            return;
        }

        try {
            String cashText = cashField.getText().replace(",", ".");
            double cashPaid = Double.parseDouble(cashText);

            if (cashPaid < grandTotal) {
                showError("Insufficient cash paid!");
                return;
            }

            if (totalAmount == 0) {
                showError("No items selected!");
                return;
            }

            double change = cashPaid - grandTotal;
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String timestamp = now.format(dtf);

            try (PrintWriter writer = new PrintWriter(new FileWriter("motseoa_transactions.txt", true))) {
                writer.println("╔════════════════════════════════╗");
                writer.println("║      MOTSEOA RESTAURANT       ║");
                writer.println("╠════════════════════════════════╣");
                writer.println("║ Order #: " + String.format("%03d", orderCounter));
                writer.println("║ Server: " + (currentUser.isEmpty() ? "Guest" : currentUser));
                writer.println("║ Date: " + timestamp);
                writer.println("╠════════════════════════════════╣");
                writer.println("║ ITEMS:                         ║");

                Map<String, Integer> counts = new HashMap<>();
                for (String item : selectedItems) {
                    counts.put(item, counts.getOrDefault(item, 0) + 1);
                }

                for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                    String item = entry.getKey();
                    int qty = entry.getValue();
                    double price = getItemPrice(item) * qty;
                    if (qty > 1) {
                        writer.println("║   • " + item + " x" + qty + " - " + CURRENCY + String.format("%.2f", price));
                    } else {
                        writer.println("║   • " + item + " - " + CURRENCY + String.format("%.2f", price));
                    }
                }

                writer.println("╠════════════════════════════════╣");
                String subtotalStr = String.format("%.2f", totalAmount).replace(".", ",");
                String tipStr = String.format("%.2f", tipAmount).replace(".", ",");
                String grandTotalStr = String.format("%.2f", grandTotal).replace(".", ",");
                String cashStr = String.format("%.2f", cashPaid).replace(".", ",");
                String changeStr = String.format("%.2f", change).replace(".", ",");

                writer.println("║ Subtotal: " + CURRENCY + subtotalStr);
                if (tipAmount > 0) {
                    writer.println("║ Tip:      " + CURRENCY + tipStr);
                }
                writer.println("║ Grand Total: " + CURRENCY + grandTotalStr);
                writer.println("║ Cash:    " + CURRENCY + cashStr);
                writer.println("║ Change:  " + CURRENCY + changeStr);
                writer.println("║ Time:    " + now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                writer.println("╚════════════════════════════════╝\n");

                showAlert("Success", "Transaction saved successfully!");

            } catch (IOException e) {
                showError("Error saving file: " + e.getMessage());
            }

        } catch (NumberFormatException e) {
            showError("Please enter a valid amount!");
        }
    }

    private void printReceipt() {
        if (selectedItems.isEmpty()) {
            showError("No items to print!");
            return;
        }

        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(null)) {
            VBox printContent = new VBox(8);
            printContent.setPadding(new Insets(15));
            printContent.setStyle("-fx-background-color: white;");

            Label title = new Label("MOTSEOA RESTAURANT");
            title.setFont(Font.font("Georgia", FontWeight.BOLD, 16));

            Label subTitle = new Label("FINE DINING & RESTAURANT");
            subTitle.setFont(Font.font("Arial", FontWeight.NORMAL, 10));

            Label orderInfo = new Label("Order #" + String.format("%03d", orderCounter) +
                    " | Server: " + (currentUser.isEmpty() ? "Guest" : currentUser) +
                    " | " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            orderInfo.setFont(Font.font("Arial", FontWeight.NORMAL, 9));

            Separator sep1 = new Separator();

            Label itemsHeader = new Label("ITEMS:");
            itemsHeader.setFont(Font.font("Arial", FontWeight.BOLD, 11));

            VBox itemsList = new VBox(3);
            Map<String, Integer> counts = new HashMap<>();
            for (String item : selectedItems) {
                counts.put(item, counts.getOrDefault(item, 0) + 1);
            }

            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                String item = entry.getKey();
                int qty = entry.getValue();
                double price = getItemPrice(item) * qty;
                String priceStr = String.format("%.2f", price).replace(".", ",");

                HBox itemRow = new HBox(8);
                if (qty > 1) {
                    itemRow.getChildren().addAll(
                            new Label(qty + "x " + item),
                            new Label(CURRENCY + priceStr)
                    );
                } else {
                    itemRow.getChildren().addAll(
                            new Label(item),
                            new Label(CURRENCY + priceStr)
                    );
                }
                itemRow.setAlignment(Pos.CENTER_LEFT);
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                itemRow.getChildren().add(1, spacer);
                itemsList.getChildren().add(itemRow);
            }

            Separator sep2 = new Separator();

            String subtotalStr = String.format("%.2f", totalAmount).replace(".", ",");
            String tipStr = String.format("%.2f", tipAmount).replace(".", ",");
            String grandTotalStr = String.format("%.2f", grandTotal).replace(".", ",");
            String cashStr = cashField.getText().isEmpty() ? "0,00" :
                    String.format("%.2f", Double.parseDouble(cashField.getText().replace(",", "."))).replace(".", ",");
            String changeStr = changeLabel.getText();

            VBox totalsBox = new VBox(2);
            totalsBox.getChildren().add(new Label("Subtotal: " + CURRENCY + subtotalStr));

            if (tipAmount > 0) {
                totalsBox.getChildren().add(new Label("Tip:      " + CURRENCY + tipStr));
            }

            Label grandTotalPrint = new Label("Grand Total: " + CURRENCY + grandTotalStr);
            grandTotalPrint.setFont(Font.font("Arial", FontWeight.BOLD, 12));

            Separator sep3 = new Separator();
            Label thanks = new Label("THANK YOU!");
            thanks.setFont(Font.font("Arial", FontWeight.BOLD, 11));
            thanks.setTextFill(Color.GREEN);

            printContent.getChildren().addAll(
                    title, subTitle, orderInfo, sep1, itemsHeader, itemsList,
                    sep2, totalsBox, grandTotalPrint,
                    new Label("Cash:     " + CURRENCY + cashStr),
                    new Label("Change:   " + changeStr),
                    sep3, thanks
            );

            boolean success = job.printPage(printContent);
            if (success) {
                job.endJob();
                showAlert("Print Success", "Receipt sent to printer!");
            } else {
                showError("Printing failed!");
            }
        }
    }

    private void confirmExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit Application");
        alert.setHeaderText("Exit Confirmation");
        alert.setContentText("Are you sure you want to exit the POS system?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            primaryStage.close(); // This properly closes the application
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void startTimeUpdates() {
        Thread timer = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    javafx.application.Platform.runLater(() -> {
                        LocalDateTime now = LocalDateTime.now();
                        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy");
                        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss");
                        dateLabel.setText(now.format(dateFormat));
                        timeLabel.setText(now.format(timeFormat));
                    });
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        timer.setDaemon(true);
        timer.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}