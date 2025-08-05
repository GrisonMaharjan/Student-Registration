package com.education.systemregistration;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.*;
import java.util.Optional;
import java.util.regex.Pattern;

public class SignUpController {
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Button signUpButton;
    @FXML private Button loginLink;
    @FXML private ToggleGroup accountTypeGroup;

    private static final String USERS_FILE = "users.json";
    private static final String ADMIN_CODE_FILE = "AdminSecretCode.json";
    private static final String SECRET_CODE_KEY = "code";

    @FXML
    public void initialize() {
        signUpButton.setOnAction(event -> handleSignUp());
        loginLink.setOnAction(event -> redirectToLogin());
        setupButtonHoverEffects();
    }

    private void setupButtonHoverEffects() {
        signUpButton.setOnMouseEntered(e -> signUpButton.setStyle(
                "-fx-background-color: #3a5a9a;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-pref-width: 120;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"));

        signUpButton.setOnMouseExited(e -> signUpButton.setStyle(
                "-fx-background-color: #4a6baf;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-pref-width: 120;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"));
    }

    private void handleSignUp() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String accountType = accountTypeGroup.getSelectedToggle().getUserData().toString();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showAlert("Error", "Please fill in all fields", Alert.AlertType.ERROR);
            return;
        }

        if (!password.equals(confirmPassword)) {
            showAlert("Error", "Passwords do not match", Alert.AlertType.ERROR);
            return;
        }

        if (!isValidEmail(email)) {
            showAlert("Error", "Please enter a valid email address", Alert.AlertType.ERROR);
            return;
        }

        if (isUsernameTaken(username)) {
            showAlert("Error", "Username already exists", Alert.AlertType.ERROR);
            return;
        }

        if (password.length() < 8) {
            showAlert("Error", "Password must be at least 8 characters", Alert.AlertType.ERROR);
            return;
        }

        if (accountType.equals("admin")) {
            if (!verifyAdminSecretCode()) {
                showAlert("Error", "Admin registration failed", Alert.AlertType.ERROR);
                return;
            }
        }

        JSONObject user = new JSONObject();
        user.put("username", username);
        user.put("email", email);
        user.put("password", password);
        user.put("accountType", accountType);

        if (saveUser(user)) {
            showAlert("Success", "Account created successfully!", Alert.AlertType.INFORMATION);
            redirectToLogin();
        } else {
            showAlert("Error", "Failed to create account", Alert.AlertType.ERROR);
        }
    }

    private boolean verifyAdminSecretCode() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Admin Verification");
        dialog.setHeaderText("Enter Admin Secret Code");
        dialog.setContentText("Code:");

        Optional<String> result = dialog.showAndWait();

        if (!result.isPresent()) {
            return false;
        }

        String enteredCode = result.get();
        String correctCode = readAdminSecretCode();

        if (correctCode == null) {
            showAlert("Error", "Admin verification system unavailable", Alert.AlertType.ERROR);
            return false;
        }

        if (!enteredCode.equals(correctCode)) {
            showAlert("Error", "Invalid admin secret code", Alert.AlertType.ERROR);
            return false;
        }

        return true;
    }

    private String readAdminSecretCode() {
        JSONParser parser = new JSONParser();
        File file = new File(ADMIN_CODE_FILE);

        if (!file.exists()) {
            return null;
        }

        try (FileReader reader = new FileReader(file)) {
            JSONObject codeObj = (JSONObject) parser.parse(reader);
            return (String) codeObj.get(SECRET_CODE_KEY);
        } catch (IOException | ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }

    private boolean isUsernameTaken(String username) {
        JSONArray users = readUsersFile();
        if (users != null) {
            for (Object obj : users) {
                JSONObject user = (JSONObject) obj;
                if (user.get("username").equals(username)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void redirectToLogin() {
        try {
            Stage currentStage = (Stage) signUpButton.getScene().getWindow();
            currentStage.close();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("LogInPage.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            showAlert("Error", "Failed to load login page", Alert.AlertType.ERROR);
        }
    }

    private boolean saveUser(JSONObject newUser) {
        try {
            JSONArray users = readUsersFile();
            if (users == null) {
                users = new JSONArray();
            }

            users.add(newUser);

            try (FileWriter file = new FileWriter(USERS_FILE)) {
                file.write(users.toJSONString());
                return true;
            }
        } catch (IOException e) {
            return false;
        }
    }

    private JSONArray readUsersFile() {
        JSONParser parser = new JSONParser();
        File file = new File(USERS_FILE);

        if (!file.exists()) {
            return new JSONArray();
        }

        try (FileReader reader = new FileReader(file)) {
            return (JSONArray) parser.parse(reader);
        } catch (IOException | ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}