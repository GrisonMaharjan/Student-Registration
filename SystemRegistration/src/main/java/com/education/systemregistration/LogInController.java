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

import java.io.FileReader;
import java.io.IOException;

public class LogInController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Button signupLink;

    private static final String USERS_FILE = "users.json";

    @FXML
    public void initialize() {
        loginButton.setOnAction(e -> handleLogin());
        signupLink.setOnAction(e -> redirectToSignUp());

        loginButton.setOnMouseEntered(e -> loginButton.setStyle(
                "-fx-background-color: #3a5a9a;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-pref-width: 120;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"));

        loginButton.setOnMouseExited(e -> loginButton.setStyle(
                "-fx-background-color: #4a6baf;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-pref-width: 120;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"));
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Please enter both username and password");
            return;
        }

        JSONObject user = validateCredentials(username, password);
        if (user != null) {
            String accountType = (String) user.get("accountType");
            redirectBasedOnAccountType(username, (String) user.get("email"), accountType);
        } else {
            showAlert("Login Failed", "Invalid username or password");
        }
    }

    private JSONObject validateCredentials(String username, String password) {
        JSONParser parser = new JSONParser();

        try (FileReader reader = new FileReader(USERS_FILE)) {
            JSONArray users = (JSONArray) parser.parse(reader);

            for (Object obj : users) {
                JSONObject user = (JSONObject) obj;
                String storedUsername = (String) user.get("username");
                String storedPassword = (String) user.get("password");

                if (storedUsername.equals(username) && storedPassword.equals(password)) {
                    return user;
                }
            }
        } catch (IOException | ParseException e) {
            showAlert("Error", "Unable to access user data");
        }
        return null;
    }

    private void redirectBasedOnAccountType(String username, String email, String accountType) {
        try {
            String fxmlFile = accountType.equals("admin") ?
                    "AdminCourseAdd.fxml" : "DashboardPage.fxml";
            String title = accountType.equals("admin") ?
                    "Course Management" : "Student Dashboard";

            Stage currentStage = (Stage) loginButton.getScene().getWindow();

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            if (accountType.equals("admin")) {
                AdminCourseAddController controller = loader.getController();
                if (controller != null) {
                    controller.setUserData(username, email);
                } else {
                    throw new RuntimeException("Failed to get AdminCourseAddController");
                }
            } else {
                DashboardController controller = loader.getController();
                controller.setUserData(username, email);
            }

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.show();

            currentStage.close();
        } catch (IOException e) {
            showAlert("Error", "Unable to load dashboard");
            e.printStackTrace();
        }
    }

    private void redirectToSignUp() {
        try {
            Stage currentStage = (Stage) signupLink.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("SignUpPage.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Sign Up");
            stage.show();

            currentStage.close();
        } catch (IOException e) {
            showAlert("Error", "Unable to load sign up page");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}