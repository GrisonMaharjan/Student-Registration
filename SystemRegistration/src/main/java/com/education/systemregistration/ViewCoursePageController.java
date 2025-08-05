package com.education.systemregistration;

import com.education.systemregistration.Model.Course;
import com.education.systemregistration.Model.EnrolledCourse;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class ViewCoursePageController implements Initializable {
    @FXML
    private VBox coursesContainer;
    @FXML
    private Button backButton;
    private static final String COURSES_FILE = "Course.json";
    private static final String ENROLLMENTS_FILE = "Enrollments.json";
    private String currentUsername;
    private String currentEmail;


    private static final String ENROLL_BUTTON_STYLE =
            "-fx-background-color: #4CAF50; -fx-text-fill: white;";
    private static final String ENROLLED_BUTTON_STYLE =
            "-fx-background-color: #FFD700; -fx-text-fill: black;";

    public void setUserData(String username, String email) {
        this.currentUsername = username;
        this.currentEmail = email;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        backButton.setOnAction(event -> redirectToDashboard());
        refreshCourses();
    }

    public void refreshCourses() {
        coursesContainer.getChildren().clear();
        loadCourses();
    }

    private void loadCourses() {
        JSONParser parser = new JSONParser();

        try (FileReader reader = new FileReader(COURSES_FILE)) {
            System.out.println("Attempting to parse courses file...");
            JSONArray coursesArray = (JSONArray) parser.parse(reader);
            System.out.println("Found " + coursesArray.size() + " courses");

            if (coursesArray.isEmpty()) {
                showEmptyState();
                return;
            }

            for (Object obj : coursesArray) {
                JSONObject courseJson = (JSONObject) obj;
                System.out.println("Processing course: " + courseJson);

                Course course = new Course(
                        (String) courseJson.getOrDefault("courseId", ""),
                        (String) courseJson.getOrDefault("courseName", "Unknown Course"),
                        (String) courseJson.getOrDefault("field", "General"),
                        (String) courseJson.getOrDefault("difficulty", "Not specified"),
                        (String) courseJson.getOrDefault("dates", "Flexible"),
                        (String) courseJson.getOrDefault("duration", "Varies"),
                        (String) courseJson.getOrDefault("price", "Contact for pricing")
                );
                addCourseCard(course);
            }
        } catch (IOException e) {
            System.err.println("IO Error: " + e.getMessage());
            showErrorState("Courses data file not found or inaccessible");
        } catch (ParseException e) {
            System.err.println("Parse Error: " + e.getMessage());
            showErrorState("Error parsing courses data");
        } catch (Exception e) {
            System.err.println("Unexpected Error: " + e.getMessage());
            e.printStackTrace();
            showErrorState("Unexpected error loading courses");
        }
    }


    private void addCourseCard(Course course) {
        if (course.getPrice() == null || course.getPrice().isEmpty()) {
            course.setPrice("Not specified");
        }
        if (course.getDifficulty() == null || course.getDifficulty().isEmpty()) {
            course.setDifficulty("Not specified");
        }

        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setPrefWidth(950);
        card.setMaxWidth(950);

        Label nameLabel = new Label(course.getCourseName());
        nameLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #4a6baf;");

        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(20);
        detailsGrid.setVgap(10);

        detailsGrid.add(new Label("Field:"), 0, 0);
        detailsGrid.add(new Label(course.getField()), 1, 0);
        detailsGrid.add(new Label("Duration:"), 2, 0);
        detailsGrid.add(new Label(course.getDuration()), 3, 0);

        detailsGrid.add(new Label("Dates:"), 0, 1);
        detailsGrid.add(new Label(course.getDates()), 1, 1);
        detailsGrid.add(new Label("Difficulty:"), 2, 1);
        detailsGrid.add(new Label(course.getDifficulty()), 3, 1);

        detailsGrid.add(new Label("Price:"), 0, 2);
        Label priceLabel = new Label(course.getPrice());
        priceLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #4a6baf;");
        detailsGrid.add(priceLabel, 1, 2);

        Button enrollButton = new Button();
        enrollButton.setPrefWidth(120);

        if (isAlreadyEnrolled(course.getCourseId())) {
            enrollButton.setText("Enrolled");
            enrollButton.setStyle("-fx-background-color: #FFD700; -fx-text-fill: black; -fx-font-weight: bold;");
            enrollButton.setDisable(true);
        } else {
            enrollButton.setText("Enroll Now");
            enrollButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
            enrollButton.setOnAction(e -> handleEnrollment(course, enrollButton));

            enrollButton.setOnMouseEntered(e -> enrollButton.setStyle("-fx-background-color: #3e8e41; -fx-text-fill: white; -fx-font-weight: bold;"));
            enrollButton.setOnMouseExited(e -> enrollButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;"));
        }

        card.getChildren().addAll(nameLabel, detailsGrid, enrollButton);
        coursesContainer.getChildren().add(card);
    }

    private void handleEnrollment(Course course, Button enrollButton) {
        if (currentUsername == null || currentEmail == null) {
            showAlert("Error", "Please login again to enroll in courses");
            return;
        }

        if (enrollCourse(course)) {
            enrollButton.setText("Enrolled");
            enrollButton.setStyle(ENROLLED_BUTTON_STYLE);
            enrollButton.setDisable(true);
            showAlert("Success", "Successfully enrolled in " + course.getCourseName());
        }
    }

    private boolean enrollCourse(Course course) {
        if (isAlreadyEnrolled(course.getCourseId())) {
            showAlert("Info", "You are already enrolled in this course");
            return false;
        }

        EnrolledCourse enrollment = new EnrolledCourse(
                currentUsername,
                currentEmail,
                course.getCourseId(),
                course.getCourseName()
        );

        return saveEnrollment(enrollment);
    }

    private boolean isAlreadyEnrolled(String courseId) {
        if (currentUsername == null || currentUsername.isEmpty()) {
            return false;
        }

        File file = new File(ENROLLMENTS_FILE);
        if (!file.exists() || file.length() == 0) {
            return false;
        }

        JSONParser parser = new JSONParser();
        try (FileReader reader = new FileReader(ENROLLMENTS_FILE)) {
            JSONArray enrollments = (JSONArray) parser.parse(reader);
            for (Object obj : enrollments) {
                JSONObject enrollment = (JSONObject) obj;
                String enrolledUser = (String) enrollment.get("username");
                String enrolledCourse = (String) enrollment.get("courseId");

                if (enrolledUser != null && enrolledCourse != null &&
                        enrolledUser.equals(currentUsername) &&
                        enrolledCourse.equals(courseId)) {
                    return true;
                }
            }
        } catch (Exception e) {
            System.err.println("Error checking enrollment: " + e.getMessage());
        }
        return false;
    }

    private boolean saveEnrollment(EnrolledCourse enrollment) {
        JSONArray enrollmentsArray = new JSONArray();
        JSONParser parser = new JSONParser();

        try {
            File file = new File(ENROLLMENTS_FILE);
            if (file.exists() && file.length() > 0) {
                try (FileReader reader = new FileReader(ENROLLMENTS_FILE)) {
                    enrollmentsArray = (JSONArray) parser.parse(reader);
                }
            }

            JSONObject enrollmentJson = new JSONObject();
            enrollmentJson.put("username", enrollment.getUsername());
            enrollmentJson.put("email", enrollment.getEmail());
            enrollmentJson.put("courseId", enrollment.getCourseId());
            enrollmentJson.put("courseName", enrollment.getCourseName());
            enrollmentsArray.add(enrollmentJson);

            try (FileWriter fileWriter = new FileWriter(ENROLLMENTS_FILE)) {
                fileWriter.write(enrollmentsArray.toJSONString());
                return true;
            }
        } catch (Exception e) {
            System.err.println("Error saving enrollment: " + e.getMessage());
            return false;
        }
    }

    private void showEmptyState() {
        Label emptyLabel = new Label("No courses available at this time");
        emptyLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: gray; -fx-padding: 20;");
        coursesContainer.getChildren().add(emptyLabel);
    }

    private void showErrorState(String message) {
        VBox errorBox = new VBox(10);
        errorBox.setAlignment(Pos.CENTER);
        errorBox.setStyle("-fx-padding: 20;");

        Label errorLabel = new Label("Error: " + message);
        errorLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: red;");

        Button retryButton = new Button("Try Again");
        retryButton.setStyle("-fx-background-color: #4a6baf; -fx-text-fill: white; -fx-font-weight: bold;");
        retryButton.setOnAction(e -> refreshCourses());

        errorBox.getChildren().addAll(errorLabel, retryButton);
        coursesContainer.getChildren().add(errorBox);
    }

    private void redirectToDashboard() {
        try {
            Stage currentStage = (Stage) backButton.getScene().getWindow();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/education/systemregistration/DashboardPage.fxml"));
            Parent root = loader.load();

            DashboardController dashboardController = loader.getController();
            dashboardController.setUserData(currentUsername, currentEmail);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Dashboard");
            stage.show();

            currentStage.close();
        } catch (IOException e) {
            showAlert("Error", "Unable to load dashboard");
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}