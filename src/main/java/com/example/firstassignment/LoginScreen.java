package com.example.firstassignment;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.Node;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class LoginScreen extends Application {

    // For registration mode
    private boolean isRegistrationMode = false;
    private ComboBox<String> roleComboBox;
    private Label togglePromptLabel;
    private static final String USERS_FILE = "users.txt";

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Motseoa Restaurant - Login");

        /* ---------------------------------------------------------
         *   MAIN ROOT WITH LOGO AS FULL BACKGROUND
         * --------------------------------------------------------- */
        BorderPane root = new BorderPane();

        // Set logo as FULL background image
        try {
            Image backgroundImage = new Image(getClass().getResourceAsStream("/logo.png"));
            BackgroundImage background = new BackgroundImage(
                    backgroundImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(100, 100, true, true, true, true)
            );
            root.setBackground(new Background(background));
        } catch (Exception e) {
            root.setStyle("-fx-background-color: linear-gradient(to bottom, #000000, #1a1a1a);");
        }

        /* ---------------------------------------------------------
         *   SEMI-TRANSPARENT OVERLAY
         * --------------------------------------------------------- */
        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(50));
        centerBox.setStyle(
                "-fx-background-color: rgba(0, 0, 0, 0.4);" +
                        "-fx-background-radius: 25;" +
                        "-fx-border-radius: 25;" +
                        "-fx-border-color: gold;" +
                        "-fx-border-width: 2;"
        );
        centerBox.setMaxWidth(600);
        centerBox.setMaxHeight(700);

        StackPane centerWrapper = new StackPane(centerBox);
        centerWrapper.setPadding(new Insets(50));
        root.setCenter(centerWrapper);

        /* ---------------------------------------------------------
         *   LOGO
         * --------------------------------------------------------- */
        try {
            Image smallLogo = new Image(getClass().getResourceAsStream("/logo.png"));
            ImageView logoView = new ImageView(smallLogo);
            logoView.setFitHeight(80);
            logoView.setFitWidth(80);
            logoView.setPreserveRatio(true);

            DropShadow goldGlow = new DropShadow();
            goldGlow.setColor(Color.web("#FFD700"));
            goldGlow.setRadius(25);
            logoView.setEffect(goldGlow);

            ScaleTransition pulse = new ScaleTransition(Duration.seconds(2), logoView);
            pulse.setFromX(0.95);
            pulse.setFromY(0.95);
            pulse.setToX(1.08);
            pulse.setToY(1.08);
            pulse.setCycleCount(ScaleTransition.INDEFINITE);
            pulse.setAutoReverse(true);
            pulse.play();

            centerBox.getChildren().add(logoView);

        } catch (Exception e) {
            Label logoPlaceholder = new Label("🍽️");
            logoPlaceholder.setFont(Font.font("Arial", FontWeight.BOLD, 60));
            logoPlaceholder.setTextFill(Color.GOLD);
            centerBox.getChildren().add(logoPlaceholder);
        }

        /* ---------------------------------------------------------
         *   TITLE TEXT
         * --------------------------------------------------------- */
        Label welcomeLabel = new Label("WELCOME TO");
        welcomeLabel.setFont(Font.font("Poppins", FontWeight.LIGHT, 20));
        welcomeLabel.setTextFill(Color.GOLD);

        Label restaurantLabel = new Label("MOTSEOA");
        restaurantLabel.setFont(Font.font("Poppins", FontWeight.BOLD, 52));
        restaurantLabel.setTextFill(Color.GOLD);

        Label subLabel = new Label("FINE DINING & RESTAURANT");
        subLabel.setFont(Font.font("Poppins", FontWeight.MEDIUM, 18));
        subLabel.setTextFill(Color.web("#FFD700"));

        DropShadow textShadow = new DropShadow();
        textShadow.setColor(Color.BLACK);
        textShadow.setRadius(8);
        textShadow.setOffsetX(2);
        textShadow.setOffsetY(2);

        welcomeLabel.setEffect(textShadow);
        restaurantLabel.setEffect(textShadow);
        subLabel.setEffect(textShadow);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1.5), restaurantLabel);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        centerBox.getChildren().addAll(welcomeLabel, restaurantLabel, subLabel);

        /* ---------------------------------------------------------
         *   LOGIN/REGISTRATION FORM
         * --------------------------------------------------------- */
        GridPane loginForm = new GridPane();
        loginForm.setHgap(15);
        loginForm.setVgap(15);
        loginForm.setAlignment(Pos.CENTER);
        loginForm.setStyle(
                "-fx-background-color: rgba(0,0,0,0.5);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: #FFD700;" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 25;"
        );

        // Username field
        Label userLabel = new Label("USERNAME");
        userLabel.setFont(Font.font("Poppins", FontWeight.BOLD, 14));
        userLabel.setTextFill(Color.GOLD);

        TextField userField = new TextField();
        userField.setPromptText("Enter username");
        userField.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: gold;" +
                        "-fx-background-color: rgba(255,255,255,0.9);" +
                        "-fx-padding: 10;" +
                        "-fx-font-size: 14px;"
        );

        // Password field
        Label passLabel = new Label("PASSWORD");
        passLabel.setTextFill(Color.GOLD);
        passLabel.setFont(Font.font("Poppins", FontWeight.BOLD, 14));

        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter password");
        passField.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: gold;" +
                        "-fx-background-color: rgba(255,255,255,0.9);" +
                        "-fx-padding: 10;" +
                        "-fx-font-size: 14px;"
        );

        // Confirm Password field (for registration only)
        Label confirmPassLabel = new Label("CONFIRM");
        confirmPassLabel.setTextFill(Color.GOLD);
        confirmPassLabel.setFont(Font.font("Poppins", FontWeight.BOLD, 14));
        confirmPassLabel.setVisible(false);

        PasswordField confirmPassField = new PasswordField();
        confirmPassField.setPromptText("Confirm password");
        confirmPassField.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: gold;" +
                        "-fx-background-color: rgba(255,255,255,0.9);" +
                        "-fx-padding: 10;" +
                        "-fx-font-size: 14px;"
        );
        confirmPassField.setVisible(false);

        // Role selection (for registration)
        Label roleLabel = new Label("ROLE");
        roleLabel.setTextFill(Color.GOLD);
        roleLabel.setFont(Font.font("Poppins", FontWeight.BOLD, 14));
        roleLabel.setVisible(false);

        roleComboBox = new ComboBox<>();
        roleComboBox.getItems().addAll("Admin", "Manager", "Cashier", "Waiter");
        roleComboBox.setValue("Cashier");
        roleComboBox.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-color: rgba(255,255,255,0.9);" +
                        "-fx-padding: 8;"
        );
        roleComboBox.setVisible(false);

        // Main action button (Login/Register)
        Button actionBtn = new Button("LOGIN");
        actionBtn.setFont(Font.font("Poppins", FontWeight.BOLD, 18));
        actionBtn.setStyle(
                "-fx-background-color: #FFD700;" +
                        "-fx-text-fill: black;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 12 50;" +
                        "-fx-background-radius: 30;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 3);"
        );

        // Hover effect
        actionBtn.setOnMouseEntered(e -> {
            actionBtn.setStyle(
                    "-fx-background-color: #FFC800;" +
                            "-fx-text-fill: black;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 30;" +
                            "-fx-padding: 12 50;" +
                            "-fx-effect: dropshadow(gaussian, gold, 25, 0, 0, 0);" +
                            "-fx-cursor: hand;"
            );
            ScaleTransition st = new ScaleTransition(Duration.millis(200), actionBtn);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });

        actionBtn.setOnMouseExited(e -> {
            actionBtn.setStyle(
                    "-fx-background-color: #FFD700;" +
                            "-fx-text-fill: black;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 30;" +
                            "-fx-padding: 12 50;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 3);"
            );
            ScaleTransition st = new ScaleTransition(Duration.millis(200), actionBtn);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });

        // Toggle between Login and Register modes
        Hyperlink toggleLink = new Hyperlink("Don't have an account? Register");
        toggleLink.setTextFill(Color.web("#FFD700"));
        toggleLink.setStyle("-fx-border-color: transparent; -fx-font-size: 12px;");

        // Prompt label for registration success
        togglePromptLabel = new Label();
        togglePromptLabel.setTextFill(Color.LIGHTGREEN);
        togglePromptLabel.setFont(Font.font("Poppins", FontWeight.MEDIUM, 12));
        togglePromptLabel.setVisible(false);

        // Add all components to grid
        loginForm.add(userLabel, 0, 0);
        loginForm.add(userField, 1, 0);
        loginForm.add(passLabel, 0, 1);
        loginForm.add(passField, 1, 1);
        loginForm.add(confirmPassLabel, 0, 2);
        loginForm.add(confirmPassField, 1, 2);
        loginForm.add(roleLabel, 0, 3);
        loginForm.add(roleComboBox, 1, 3);
        loginForm.add(actionBtn, 0, 4, 2, 1);
        loginForm.add(toggleLink, 0, 5, 2, 1);
        loginForm.add(togglePromptLabel, 0, 6, 2, 1);

        GridPane.setHalignment(actionBtn, javafx.geometry.HPos.CENTER);
        GridPane.setHalignment(toggleLink, javafx.geometry.HPos.CENTER);
        GridPane.setHalignment(togglePromptLabel, javafx.geometry.HPos.CENTER);

        centerBox.getChildren().add(loginForm);

        /* ---------------------------------------------------------
         *   ERROR LABEL
         * --------------------------------------------------------- */
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setVisible(false);
        errorLabel.setStyle(
                "-fx-background-color: rgba(255,255,255,0.9);" +
                        "-fx-padding: 10 20;" +
                        "-fx-background-radius: 20;" +
                        "-fx-font-weight: bold;" +
                        "-fx-border-color: red;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-width: 1;"
        );

        centerBox.getChildren().add(errorLabel);

        /* ---------------------------------------------------------
         *   FOOTER
         * --------------------------------------------------------- */
        Label footer = new Label("© 2026 Motseoa Restaurant. Fine Dining & Restaurant. All Rights Reserved.");
        footer.setTextFill(Color.web("#FFD700"));
        footer.setFont(Font.font("Poppins", FontWeight.LIGHT, 11));
        footer.setEffect(textShadow);
        centerBox.getChildren().add(footer);

        /* ---------------------------------------------------------
         *   TOGGLE LOGIN/REGISTRATION MODE
         * --------------------------------------------------------- */
        toggleLink.setOnAction(e -> {
            isRegistrationMode = !isRegistrationMode;

            if (isRegistrationMode) {
                // Switch to registration mode
                actionBtn.setText("REGISTER");
                toggleLink.setText("Already have an account? Login");

                // Show registration fields
                confirmPassLabel.setVisible(true);
                confirmPassField.setVisible(true);
                roleLabel.setVisible(true);
                roleComboBox.setVisible(true);

                // Clear fields
                userField.clear();
                passField.clear();
                confirmPassField.clear();
                errorLabel.setVisible(false);
                togglePromptLabel.setVisible(false);

            } else {
                // Switch to login mode
                actionBtn.setText("LOGIN");
                toggleLink.setText("Don't have an account? Register");

                // Hide registration fields
                confirmPassLabel.setVisible(false);
                confirmPassField.setVisible(false);
                roleLabel.setVisible(false);
                roleComboBox.setVisible(false);

                // Clear fields
                userField.clear();
                passField.clear();
                confirmPassField.clear();
                errorLabel.setVisible(false);
            }
        });

        /* ---------------------------------------------------------
         *   ACTION BUTTON LOGIC (LOGIN/REGISTER)
         * --------------------------------------------------------- */
        actionBtn.setOnAction(e -> {
            if (isRegistrationMode) {
                // Handle Registration
                String username = userField.getText().trim();
                String password = passField.getText().trim();
                String confirmPassword = confirmPassField.getText().trim();
                String role = roleComboBox.getValue();

                // Validate inputs
                if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    errorLabel.setText("✗ All fields are required!");
                    errorLabel.setVisible(true);
                    shakeNode(loginForm);
                    return;
                }

                if (!password.equals(confirmPassword)) {
                    errorLabel.setText("✗ Passwords do not match!");
                    errorLabel.setVisible(true);
                    shakeNode(loginForm);
                    confirmPassField.clear();
                    return;
                }

                if (password.length() < 4) {
                    errorLabel.setText("✗ Password must be at least 4 characters!");
                    errorLabel.setVisible(true);
                    shakeNode(loginForm);
                    return;
                }

                // Check if username already exists
                if (userExists(username)) {
                    errorLabel.setText("✗ Username already exists!");
                    errorLabel.setVisible(true);
                    shakeNode(loginForm);
                    return;
                }

                // Save user to file
                if (saveUserToFile(username, password, role)) {
                    // Show success message
                    togglePromptLabel.setText("✓ Registration successful! You can now login.");
                    togglePromptLabel.setVisible(true);
                    togglePromptLabel.setTextFill(Color.LIGHTGREEN);

                    // Switch back to login mode
                    toggleLink.fire();

                    // Clear fields
                    userField.clear();
                    passField.clear();
                } else {
                    errorLabel.setText("✗ Error saving user!");
                    errorLabel.setVisible(true);
                }

            } else {
                // Handle Login
                String username = userField.getText().trim();
                String password = passField.getText().trim();

                if (username.isEmpty() || password.isEmpty()) {
                    errorLabel.setText("✗ Please enter username and password!");
                    errorLabel.setVisible(true);
                    shakeNode(loginForm);
                    return;
                }

                // Check credentials (admin or registered user)
                if (validateUser(username, password)) {
                    // Success animation
                    ScaleTransition success = new ScaleTransition(Duration.millis(300), loginForm);
                    success.setFromX(1);
                    success.setToX(0.95);
                    success.setAutoReverse(true);
                    success.setCycleCount(2);
                    success.play();

                    success.setOnFinished(event -> {
                        primaryStage.close();
                        POSSystem posSystem = new POSSystem();

                        // Pass the username to POSSystem
                        posSystem.setCurrentUser(username);

                        posSystem.start(new Stage());
                    });

                } else {
                    errorLabel.setText("✗ INVALID USERNAME OR PASSWORD!");
                    errorLabel.setVisible(true);
                    shakeNode(loginForm);
                    passField.clear();
                }
            }
        });

        // Enter key handlers
        passField.setOnAction(e -> actionBtn.fire());
        confirmPassField.setOnAction(e -> actionBtn.fire());
        userField.setOnAction(e -> passField.requestFocus());

        /* ---------------------------------------------------------
         *   FINAL SCENE + SHOW
         * --------------------------------------------------------- */
        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Create users file if it doesn't exist
        createUsersFileIfNotExists();
    }

    /* ---------------------------------------------------------
     *   HELPER METHODS FOR USER MANAGEMENT
     * --------------------------------------------------------- */

    private void createUsersFileIfNotExists() {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            try {
                file.createNewFile();
                // Add default admin user
                try (PrintWriter writer = new PrintWriter(new FileWriter(file, true))) {
                    writer.println("admin,admin,Admin");
                }
            } catch (IOException e) {
                System.out.println("Could not create users file: " + e.getMessage());
            }
        }
    }

    private boolean userExists(String username) {
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 1 && parts[0].equals(username)) {
                    return true;
                }
            }
        } catch (IOException e) {
            // File might not exist yet
        }
        return false;
    }

    private boolean saveUserToFile(String username, String password, String role) {
        try (FileWriter fw = new FileWriter(USERS_FILE, true);
             PrintWriter writer = new PrintWriter(fw)) {

            // In a real application, you should hash the password!
            writer.println(username + "," + password + "," + role);
            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean validateUser(String username, String password) {
        // First check admin (hardcoded)
        if (username.equals("admin") && password.equals("admin")) {
            return true;
        }

        // Then check registered users
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2 &&
                        parts[0].equals(username) &&
                        parts[1].equals(password)) {
                    return true;
                }
            }
        } catch (IOException e) {
            // File might not exist yet
        }
        return false;
    }

    private String getUserRole(String username) {
        // Default admin role
        if (username.equals("admin")) {
            return "Admin";
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3 && parts[0].equals(username)) {
                    return parts[2];
                }
            }
        } catch (IOException e) {
            // Ignore
        }
        return "Cashier"; // Default role
    }

    private void shakeNode(Node node) {
        ScaleTransition shake = new ScaleTransition(Duration.millis(60), node);
        shake.setFromX(1.05);
        shake.setToX(0.95);
        shake.setAutoReverse(true);
        shake.setCycleCount(8);
        shake.play();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}