package com.education.systemregistration;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.FileReader;
import java.io.IOException;

public class DashboardController {
    @FXML private Label welcomeLabel;
    @FXML private Label enrolledCountLabel;
    @FXML private Label availableCountLabel;
    @FXML private HBox availableCoursesContainer;
    @FXML private HBox enrolledCoursesContainer;
    @FXML private Button viewAllCoursesBtn;
    @FXML private Button viewAllEnrolledBtn;
    @FXML private Button profileBtn;
    @FXML private Button logoutBtn;

    private String currentUsername;
    private String currentEmail;
    private static final String COURSES_FILE = "Course.json";
    private static final String ENROLLMENTS_FILE = "Enrollments.json";

    public void setUserData(String username, String email) {
        this.currentUsername = username;
        this.currentEmail = email;
        welcomeLabel.setText("Welcome back, " + username + "!");
        loadCourseData();
    }

    @FXML
    public void initialize() {
        viewAllCoursesBtn.setOnAction(e -> openViewCoursesPage());
        viewAllEnrolledBtn.setOnAction(e -> openEnrolledCoursesPage());
        profileBtn.setOnAction(e -> openProfilePage());
        logoutBtn.setOnAction(e -> logout());

        styleButton(viewAllCoursesBtn);
        styleButton(viewAllEnrolledBtn);
        profileBtn.setStyle("-fx-background-color: #3a5a9a; -fx-text-fill: white; -fx-font-weight: bold;");
        logoutBtn.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white; -fx-font-weight: bold;");
    }

    private void styleButton(Button button) {
        button.setStyle("-fx-background-color: transparent; -fx-text-fill: #4a6baf; -fx-font-weight: bold; -fx-underline: true; -fx-padding: 0;");
        button.setOnMouseEntered(e -> button.setStyle("-fx-background-color: transparent; -fx-text-fill: #3a4b8a; -fx-font-weight: bold; -fx-underline: true; -fx-padding: 0;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-background-color: transparent; -fx-text-fill: #4a6baf; -fx-font-weight: bold; -fx-underline: true; -fx-padding: 0;"));
    }

    private void loadCourseData() {
        try {
            availableCoursesContainer.getChildren().clear();
            enrolledCoursesContainer.getChildren().clear();

            JSONArray courses = (JSONArray) new JSONParser().parse(new FileReader(COURSES_FILE));
            availableCountLabel.setText(String.valueOf(courses.size()));

            int displayCount = Math.min(courses.size(), 3);
            for (int i = 0; i < displayCount; i++) {
                JSONObject course = (JSONObject) courses.get(i);
                availableCoursesContainer.getChildren().add(createCourseCard(course, false));
            }

            JSONArray enrollments = (JSONArray) new JSONParser().parse(new FileReader(ENROLLMENTS_FILE));
            int userEnrollments = 0;
            for (Object obj : enrollments) {
                JSONObject enrollment = (JSONObject) obj;
                if (enrollment.get("username").equals(currentUsername)) {
                    userEnrollments++;
                    if (userEnrollments <= 3) {
                        enrolledCoursesContainer.getChildren().add(createEnrolledCourseCard(enrollment));
                    }
                }
            }
            enrolledCountLabel.setText(String.valueOf(userEnrollments));

        } catch (IOException | ParseException e) {
            showAlert("Error", "Failed to load course data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private VBox createCourseCard(JSONObject course, boolean isEnrolled) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setPrefWidth(280);
        card.setPrefHeight(180);

        Label title = new Label((String) course.get("courseName"));
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #4a6baf;");

        Label field = new Label("Field: " + course.get("field"));
        Label difficulty = new Label("Level: " + course.get("difficulty"));
        Label duration = new Label("Duration: " + course.get("duration"));
        Label price = new Label("Price: $" + course.get("price"));

        if (isEnrolled) {
            Label enrolledBadge = new Label("ENROLLED");
            enrolledBadge.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 3 8; -fx-font-size: 12; -fx-font-weight: bold;");
            card.getChildren().add(enrolledBadge);
        }

        card.getChildren().addAll(title, field, difficulty, duration, price);
        return card;
    }

    private VBox createEnrolledCourseCard(JSONObject enrollment) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setPrefWidth(280);
        card.setPrefHeight(180);

        Label title = new Label((String) enrollment.get("courseName"));
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #4a6baf;");

        Label enrolledBadge = new Label("ENROLLED");
        enrolledBadge.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 3 8; -fx-font-size: 12; -fx-font-weight: bold;");

        Label progressLabel = new Label("Progress: 65%");
        ProgressBar progressBar = new ProgressBar(0.65);
        progressBar.setStyle("-fx-accent: #4CAF50;");
        progressBar.setPrefWidth(200);

        card.getChildren().addAll(enrolledBadge, title, progressLabel, progressBar);
        return card;
    }

    private void openViewCoursesPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ViewCoursePage.fxml"));
            Parent root = loader.load();

            ViewCoursePageController controller = loader.getController();
            controller.setUserData(currentUsername, currentEmail);

            Stage stage = new Stage();
            stage.setScene(new Scene(root, 1000, 700));
            stage.setTitle("Available Courses");
            stage.show();

            ((Stage) viewAllCoursesBtn.getScene().getWindow()).close();
        } catch (Exception e) {
            showAlert("Error", "Failed to open courses page: " + e.getMessage());
        }
    }

    private void openEnrolledCoursesPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("EnrolledCoursesPage.fxml"));
            Parent root = loader.load();

            EnrolledCoursesController controller = loader.getController();
            controller.setUserData(currentUsername, currentEmail);
            controller.loadEnrolledCourses();

            Stage stage = new Stage();
            stage.setScene(new Scene(root, 1000, 700));
            stage.setTitle("My Enrolled Courses");
            stage.show();

            ((Stage) viewAllEnrolledBtn.getScene().getWindow()).close();
        } catch (Exception e) {
            showAlert("Error", "Failed to open enrolled courses: " + e.getMessage());
        }
    }

    private void openProfilePage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ProfilePage.fxml"));
            Parent root = loader.load();

            ProfileController controller = loader.getController();
            controller.setUserData(currentUsername, currentEmail);

            Stage stage = new Stage();
            stage.setScene(new Scene(root, 1000, 700));
            stage.setTitle("My Profile");
            stage.show();
        } catch (Exception e) {
            showAlert("Error", "Failed to open profile: " + e.getMessage());
        }
    }

    private void logout() {
        try {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Logout");
            alert.setHeaderText("Are you sure you want to logout?");
            alert.setContentText("Any unsaved changes will be lost.");

            if (alert.showAndWait().get() == ButtonType.OK) {

                ((Stage) logoutBtn.getScene().getWindow()).close();

                FXMLLoader loader = new FXMLLoader(getClass().getResource("LogInPage.fxml"));
                Parent root = loader.load();
                Stage stage = new Stage();
                stage.setScene(new Scene(root, 1000, 700));
                stage.setTitle("Login");
                stage.show();
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to logout: " + e.getMessage());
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