package com.education.systemregistration;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class EnrolledCoursesController {
    @FXML private VBox enrolledCoursesContainer;
    @FXML private Button backButton;
    private String username;
    private String email;
    private static final String ENROLLMENTS_FILE = "Enrollments.json";

    public void initialize() {
        backButton.setOnAction(event -> redirectToDashboard());
    }

    public void setUserData(String username, String email) {
        this.username = username;
        this.email = email;
    }

    public void loadEnrolledCourses() {
        enrolledCoursesContainer.getChildren().clear();
        JSONParser parser = new JSONParser();

        try (FileReader reader = new FileReader(ENROLLMENTS_FILE)) {
            JSONArray enrollments = (JSONArray) parser.parse(reader);
            boolean hasEnrollments = false;

            for (Object obj : enrollments) {
                JSONObject enrollment = (JSONObject) obj;
                if (enrollment.get("username").equals(username)) {
                    hasEnrollments = true;
                    addEnrolledCourseCard(
                            (String) enrollment.get("courseName"),
                            (String) enrollment.get("courseId")
                    );
                }
            }

            if (!hasEnrollments) {
                showEmptyState();
            }

        } catch (IOException | ParseException e) {
            showErrorState("Error loading enrolled courses");
        }
    }

    private void addEnrolledCourseCard(String courseName, String courseId) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setPrefWidth(950);
        card.setMaxWidth(950);

        HBox topRow = new HBox();
        topRow.setSpacing(10);

        Label enrolledBadge = new Label("ENROLLED");
        enrolledBadge.setStyle("-fx-font-weight: bold; -fx-text-fill: #4a6baf; -fx-font-size: 14;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button deleteButton = new Button("Delete");
        deleteButton.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white; -fx-font-weight: bold;");
        deleteButton.setOnAction(e -> handleDeleteCourse(courseId, card));


        deleteButton.setOnMouseEntered(e -> deleteButton.setStyle("-fx-background-color: #cc0000; -fx-text-fill: white; -fx-font-weight: bold;"));
        deleteButton.setOnMouseExited(e -> deleteButton.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white; -fx-font-weight: bold;"));

        topRow.getChildren().addAll(enrolledBadge, spacer, deleteButton);

        Label nameLabel = new Label(courseName);
        nameLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #4a6baf;");

        Label idLabel = new Label("Course ID: " + courseId);
        idLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #666;");

        card.getChildren().addAll(topRow, nameLabel, idLabel);
        enrolledCoursesContainer.getChildren().add(card);
    }

    private void handleDeleteCourse(String courseId, VBox card) {
        try {
            JSONParser parser = new JSONParser();
            JSONArray enrollments = (JSONArray) parser.parse(new FileReader(ENROLLMENTS_FILE));

            boolean found = false;
            for (int i = 0; i < enrollments.size(); i++) {
                JSONObject enrollment = (JSONObject) enrollments.get(i);
                if (enrollment.get("username").equals(username) &&
                        enrollment.get("courseId").equals(courseId)) {
                    enrollments.remove(i);
                    found = true;
                    break;
                }
            }

            if (found) {
                try (FileWriter file = new FileWriter(ENROLLMENTS_FILE)) {
                    file.write(enrollments.toJSONString());
                }

                enrolledCoursesContainer.getChildren().remove(card);

                showAlert("Success", "Course successfully unenrolled");

                if (enrolledCoursesContainer.getChildren().isEmpty()) {
                    showEmptyState();
                }
            } else {
                showAlert("Error", "Enrollment not found");
            }
        } catch (IOException | ParseException e) {
            showAlert("Error", "Failed to unenroll from course: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION
        );
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showEmptyState() {
        Label emptyLabel = new Label("You haven't enrolled in any courses yet");
        emptyLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: gray; -fx-padding: 20;");
        enrolledCoursesContainer.getChildren().add(emptyLabel);
    }

    private void showErrorState(String message) {
        Label errorLabel = new Label("Error: " + message);
        errorLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: red; -fx-padding: 20;");
        enrolledCoursesContainer.getChildren().add(errorLabel);
    }

    private void redirectToDashboard() {
        try {
            Stage currentStage = (Stage) backButton.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/education/systemregistration/DashboardPage.fxml"));
            Parent root = loader.load();

            DashboardController dashboardController = loader.getController();
            dashboardController.setUserData(username, email);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Dashboard");
            stage.show();

            currentStage.close();
        } catch (IOException e) {
            showErrorState("Unable to load dashboard");
            e.printStackTrace();
        }
    }
}