package com.education.systemregistration;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Pair;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

public class ProfileController {
    @FXML private Label usernameLabel;
    @FXML private Label emailLabel;
    @FXML private VBox enrolledCoursesContainer;
    @FXML private Button editProfileBtn;
    @FXML private Button changePasswordBtn;
    @FXML private Button deleteAccountBtn;
    @FXML private Button backButton;

    private String currentUsername;
    private String currentEmail;
    private static final String USERS_FILE = "users.json";
    private static final String ENROLLMENTS_FILE = "Enrollments.json";

    public void setUserData(String username, String email) {
        this.currentUsername = username;
        this.currentEmail = email;
        updateProfileDisplay();
        loadEnrolledCourses();
    }

    @FXML
    public void initialize() {
        editProfileBtn.setOnAction(e -> openEditProfileDialog());
        changePasswordBtn.setOnAction(e -> openChangePasswordDialog());
        deleteAccountBtn.setOnAction(e -> openDeleteAccountDialog());
        backButton.setOnAction(e -> goBackToDashboard());

    }

    private void updateProfileDisplay() {
        usernameLabel.setText("Username: " + currentUsername);
        emailLabel.setText("Email: " + currentEmail);
    }

    private void loadEnrolledCourses() {
        enrolledCoursesContainer.getChildren().clear();
        JSONParser parser = new JSONParser();

        try (FileReader reader = new FileReader(ENROLLMENTS_FILE)) {
            JSONArray enrollments = (JSONArray) parser.parse(reader);
            boolean hasEnrollments = false;

            for (Object obj : enrollments) {
                JSONObject enrollment = (JSONObject) obj;
                if (enrollment.get("username").equals(currentUsername)) {
                    hasEnrollments = true;
                    addEnrolledCourseCard(enrollment);
                }
            }

            if (!hasEnrollments) {
                Label emptyLabel = new Label("You haven't enrolled in any courses yet");
                emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: gray;");
                enrolledCoursesContainer.getChildren().add(emptyLabel);
            }

        } catch (IOException | ParseException e) {
            showAlert("Error", "Failed to load enrolled courses");
        }
    }

    private void addEnrolledCourseCard(JSONObject enrollment) {
        HBox card = new HBox(10);
        card.setStyle("-fx-background-color: #f5f5f5; -fx-padding: 10; -fx-background-radius: 5;");

        Label courseLabel = new Label((String) enrollment.get("courseName"));
        courseLabel.setStyle("-fx-font-weight: bold;");

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white;");
        deleteBtn.setOnAction(e -> confirmDeleteCourse((String) enrollment.get("courseId")));

        card.getChildren().addAll(courseLabel, deleteBtn);
        enrolledCoursesContainer.getChildren().add(card);
    }

    private void confirmDeleteCourse(String courseId) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Delete Course Enrollment");
        alert.setContentText("Are you sure you want to unenroll from this course?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                deleteCourseEnrollment(courseId);
            }
        });
    }

    private void deleteCourseEnrollment(String courseId) {
        try {
            JSONParser parser = new JSONParser();
            JSONArray enrollments = (JSONArray) parser.parse(new FileReader(ENROLLMENTS_FILE));

            JSONArray updatedEnrollments = new JSONArray();
            boolean courseFound = false;

            for (Object obj : enrollments) {
                JSONObject enrollment = (JSONObject) obj;
                if (enrollment.get("username").equals(currentUsername) &&
                        enrollment.get("courseId").equals(courseId)) {
                    courseFound = true;
                } else {
                    updatedEnrollments.add(enrollment);
                }
            }

            if (courseFound) {
                try (FileWriter file = new FileWriter(ENROLLMENTS_FILE)) {
                    file.write(updatedEnrollments.toJSONString());
                }

                Platform.runLater(() -> {
                    enrolledCoursesContainer.getChildren().clear();
                    loadEnrolledCourses();
                });

                showAlert("Success", "Course unenrolled successfully");
            } else {
                showAlert("Error", "Course not found in your enrollments");
            }
        } catch (IOException | ParseException e) {
            showAlert("Error", "Failed to unenroll from course");
            e.printStackTrace();
        }
    }

    private void openEditProfileDialog() {
        Dialog<Pair<String, String>> dialog = new Dialog<>();
        dialog.setTitle("Edit Profile");
        dialog.setHeaderText("Update your profile information");

        TextField usernameField = new TextField(currentUsername);
        TextField emailField = new TextField(currentEmail);

        GridPane grid = new GridPane();
        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return new Pair<>(usernameField.getText(), emailField.getText());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(result -> {
            updateUserProfile(result.getKey(), result.getValue());
        });
    }

    private void updateUserProfile(String newUsername, String newEmail) {
        try {
            JSONParser parser = new JSONParser();
            JSONArray users = (JSONArray) parser.parse(new FileReader(USERS_FILE));

            JSONArray updatedUsers = new JSONArray();
            for (Object obj : users) {
                JSONObject user = (JSONObject) obj;
                if (user.get("username").equals(currentUsername)) {
                    user.put("username", newUsername);
                    user.put("email", newEmail);
                }
                updatedUsers.add(user);
            }

            try (FileWriter file = new FileWriter(USERS_FILE)) {
                file.write(updatedUsers.toJSONString());
                currentUsername = newUsername;
                currentEmail = newEmail;
                updateProfileDisplay();
                showAlert("Success", "Profile updated successfully");
            }
        } catch (IOException | ParseException e) {
            showAlert("Error", "Failed to update profile");
        }
    }

    private void openChangePasswordDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Change Password");
        dialog.setHeaderText("Enter your current and new password");

        PasswordField currentPasswordField = new PasswordField();
        PasswordField newPasswordField = new PasswordField();
        PasswordField confirmPasswordField = new PasswordField();

        GridPane grid = new GridPane();
        grid.add(new Label("Current Password:"), 0, 0);
        grid.add(currentPasswordField, 1, 0);
        grid.add(new Label("New Password:"), 0, 1);
        grid.add(newPasswordField, 1, 1);
        grid.add(new Label("Confirm New Password:"), 0, 2);
        grid.add(confirmPasswordField, 1, 2);
        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                if (!newPasswordField.getText().equals(confirmPasswordField.getText())) {
                    showAlert("Error", "New passwords don't match");
                    return null;
                }
                return currentPasswordField.getText() + ":" + newPasswordField.getText();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(result -> {
            changePassword(result.split(":")[0], result.split(":")[1]);
        });
    }

    private void changePassword(String currentPassword, String newPassword) {
        try {
            JSONParser parser = new JSONParser();
            JSONArray users = (JSONArray) parser.parse(new FileReader(USERS_FILE));

            for (Object obj : users) {
                JSONObject user = (JSONObject) obj;
                if (user.get("username").equals(currentUsername) &&
                        user.get("password").equals(currentPassword)) {
                    user.put("password", newPassword);

                    try (FileWriter file = new FileWriter(USERS_FILE)) {
                        file.write(users.toJSONString());
                        showAlert("Success", "Password changed successfully");
                        return;
                    }
                }
            }
            showAlert("Error", "Current password is incorrect");
        } catch (IOException | ParseException e) {
            showAlert("Error", "Failed to change password");
        }
    }

    private void openDeleteAccountDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Delete Account");
        dialog.setHeaderText("Confirm account deletion (this cannot be undone)");

        PasswordField passwordField = new PasswordField();
        dialog.getDialogPane().setContent(new VBox(8,
                new Label("Enter your password to confirm:"),
                passwordField
        ));

        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return passwordField.getText();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(password -> {
            deleteAccount(password);
        });
    }

    private void deleteAccount(String password) {
        try {
            JSONParser parser = new JSONParser();
            JSONArray users = (JSONArray) parser.parse(new FileReader(USERS_FILE));

            boolean passwordCorrect = false;
            for (Object obj : users) {
                JSONObject user = (JSONObject) obj;
                if (user.get("username").equals(currentUsername) &&
                        user.get("password").equals(password)) {
                    passwordCorrect = true;
                    break;
                }
            }

            if (!passwordCorrect) {
                showAlert("Error", "Incorrect password");
                return;
            }

            JSONArray updatedUsers = new JSONArray();
            for (Object obj : users) {
                JSONObject user = (JSONObject) obj;
                if (!user.get("username").equals(currentUsername)) {
                    updatedUsers.add(user);
                }
            }

            JSONArray enrollments = (JSONArray) parser.parse(new FileReader(ENROLLMENTS_FILE));
            JSONArray updatedEnrollments = new JSONArray();
            for (Object obj : enrollments) {
                JSONObject enrollment = (JSONObject) obj;
                if (!enrollment.get("username").equals(currentUsername)) {
                    updatedEnrollments.add(enrollment);
                }
            }

            try (FileWriter usersFile = new FileWriter(USERS_FILE);
                 FileWriter enrollmentsFile = new FileWriter(ENROLLMENTS_FILE)) {
                usersFile.write(updatedUsers.toJSONString());
                enrollmentsFile.write(updatedEnrollments.toJSONString());

                closeAllWindowsAndRedirect();
            }
        } catch (IOException | ParseException e) {
            showAlert("Error", "Failed to delete account: " + e.getMessage());
        }
    }
    private void closeAllWindowsAndRedirect() {
        Set<Stage> stages = Stage.getWindows().stream()
                .filter(window -> window instanceof Stage)
                .map(window -> (Stage) window)
                .collect(Collectors.toSet());

        stages.forEach(Stage::close);

        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("SignUpPage.fxml"));
                Parent root = loader.load();
                Stage stage = new Stage();
                stage.setScene(new Scene(root));
                stage.setTitle("Sign Up");
                stage.show();

                showAlert("Success", "Your account has been deleted successfully");
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void goBackToDashboard() {
        try {
            Stage currentStage = (Stage) backButton.getScene().getWindow();
            Stage dashboardStage = findExistingDashboard();

            if (dashboardStage != null) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("DashboardPage.fxml"));
                Parent root = loader.load();
                DashboardController controller = loader.getController();
                controller.setUserData(currentUsername, currentEmail);

                dashboardStage.setScene(new Scene(root));
                dashboardStage.toFront();
                currentStage.close();
            } else {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("DashboardPage.fxml"));
                Parent root = loader.load();
                Stage stage = new Stage();
                stage.setScene(new Scene(root));
                stage.setTitle("Dashboard");
                stage.show();
                currentStage.close();
            }
        } catch (IOException e) {
            showAlert("Error", "Failed to load dashboard");
        }
    }

    private Stage findExistingDashboard() {
        for (Window window : Window.getWindows()) {
            if (window instanceof Stage &&
                    "Dashboard".equals(((Stage) window).getTitle()) &&
                    window != backButton.getScene().getWindow()) {
                return (Stage) window;
            }
        }
        return null;
    }


    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}