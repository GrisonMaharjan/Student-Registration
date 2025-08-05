package com.education.systemregistration;

import com.education.systemregistration.Model.Course;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import java.time.LocalDate;
import java.util.Iterator;
import java.util.Optional;

public class AdminCourseAddController {
    @FXML private TextField courseNameField;
    @FXML private TextField fieldField;
    @FXML private TextField durationField;
    @FXML private ComboBox<String> difficultyComboBox;
    @FXML private DatePicker datesDatePicker;
    @FXML private TextField priceField;
    @FXML private TableView<Course> courseTable;
    @FXML private TableColumn<Course, String> courseIdColumn;
    @FXML private TableColumn<Course, String> courseNameColumn;
    @FXML private TableColumn<Course, String> fieldColumn;
    @FXML private TableColumn<Course, String> difficultyColumn;
    @FXML private TableColumn<Course, String> datesColumn;
    @FXML private TableColumn<Course, String> durationColumn;
    @FXML private TableColumn<Course, String> priceColumn;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Label welcomeLabel;
    @FXML private Button logoutButton;


    private ObservableList<Course> courseData = FXCollections.observableArrayList();
    private static final String COURSES_FILE = "Course.json";

    private String username;
    private String email;

    public void setUserData(String username, String email) {
        this.username = username;
        this.email = email;
        System.out.println("Admin logged in: " + username + ", " + email);
        welcomeLabel.setText("Welcome, " + username + "!");
    }

    @FXML
    public void initialize() {
        difficultyComboBox.getItems().addAll("Beginner", "Intermediate", "Advanced");

        courseIdColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCourseId()));
        courseNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCourseName()));
        fieldColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getField()));
        difficultyColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDifficulty()));
        datesColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDates()));
        durationColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDuration()));
        priceColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPrice()));

        loadCoursesFromFile();
        courseTable.setItems(courseData);

        courseTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        populateFieldsWithSelectedCourse(newSelection);
                    }
                });

        addButton.setOnAction(event -> {
            if (validateInputs()) {
                Course newCourse = createCourseFromInputs();
                courseData.add(newCourse);
                saveCoursesToFile();
                clearFields();
                showAlert("Success", "Course added successfully!");
            }
        });

        editButton.setOnAction(event -> {
            Course selectedCourse = courseTable.getSelectionModel().getSelectedItem();
            if (selectedCourse == null) {
                showAlert("Error", "Please select a course to edit");
                return;
            }

            if (!validateInputs()) {
                return;
            }

            selectedCourse.setCourseName(courseNameField.getText());
            selectedCourse.setField(fieldField.getText());
            selectedCourse.setDifficulty(difficultyComboBox.getValue());
            selectedCourse.setDates(datesDatePicker.getValue().toString());
            selectedCourse.setDuration(durationField.getText());
            selectedCourse.setPrice(priceField.getText());

            courseTable.refresh();
            saveCoursesToFile();
            showAlert("Success", "Course updated successfully!");
        });

        deleteButton.setOnAction(event -> {
            Course selectedCourse = courseTable.getSelectionModel().getSelectedItem();
            if (selectedCourse == null) {
                showAlert("Error", "Please select a course to delete");
                return;
            }

            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Confirm Delete");
            confirmation.setHeaderText(null);
            confirmation.setContentText("Are you sure you want to delete this course?");

            Optional<ButtonType> result = confirmation.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                courseData.remove(selectedCourse);
                saveCoursesToFile();
                clearFields();
                showAlert("Success", "Course deleted successfully!");
            }
        });

        logoutButton.setOnAction(event -> handleLogout());

        setupButtonHoverEffects();
    }

    private boolean validateCourseInputs() {
        if (courseNameField.getText().isEmpty() ||
                priceField.getText().isEmpty() ||
                difficultyComboBox.getValue() == null) {
            showAlert("Error", "Please fill all required fields");
            return false;
        }
        return true;
    }

    @FXML
    private void handleAddCourse() {
        if (validateInputs()) {
            Course newCourse = createCourseFromInputs();
            courseData.add(newCourse);
            saveCoursesToFile();
            clearFields();
            showAlert("Success", "Course added successfully!");
        }
    }

    @FXML
    private void handleEditCourse() {
        Course selectedCourse = courseTable.getSelectionModel().getSelectedItem();
        if (selectedCourse != null && validateInputs()) {
            updateCourseFromInputs(selectedCourse);
            saveCoursesToFile();
            courseTable.refresh();
            showAlert("Success", "Course updated successfully!");
        } else {
            showAlert("Error", "Please select a course to edit");
        }
    }

    @FXML
    private void handleDeleteCourse() {
        Course selectedCourse = courseTable.getSelectionModel().getSelectedItem();
        if (selectedCourse != null) {
            courseData.remove(selectedCourse);
            saveCoursesToFile();
            clearFields();
            showAlert("Success", "Course deleted successfully!");
        } else {
            showAlert("Error", "Please select a course to delete");
        }
    }

    @FXML
    private void handleReturn() {
        try {
            Stage currentStage = (Stage) courseTable.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Dashboard");
            stage.show();
            currentStage.close();
        } catch (IOException e) {
            showAlert("Error", "Unable to return to dashboard");
        }
    }

    private void loadCoursesFromFile() {
        JSONParser parser = new JSONParser();
        File file = new File(COURSES_FILE);

        if (!file.exists()) {
            return;
        }

        try (FileReader reader = new FileReader(file)) {
            JSONArray coursesArray = (JSONArray) parser.parse(reader);
            for (Object obj : coursesArray) {
                JSONObject courseJson = (JSONObject) obj;
                Course course = new Course(
                        (String) courseJson.get("courseId"),
                        (String) courseJson.get("courseName"),
                        (String) courseJson.get("field"),
                        (String) courseJson.get("difficulty"),
                        (String) courseJson.get("dates"),
                        (String) courseJson.get("duration"),
                        (String) courseJson.get("price")
                );
                courseData.add(course);
            }
        } catch (IOException | ParseException e) {
            showAlert("Error", "Failed to load courses from file");
        }
    }

    private void saveCoursesToFile() {
        JSONArray coursesArray = new JSONArray();

        for (Course course : courseData) {
            JSONObject courseJson = new JSONObject();
            courseJson.put("courseId", course.getCourseId());
            courseJson.put("courseName", course.getCourseName());
            courseJson.put("field", course.getField());
            courseJson.put("difficulty", course.getDifficulty());
            courseJson.put("dates", course.getDates());
            courseJson.put("duration", course.getDuration());
            courseJson.put("price", course.getPrice());
            coursesArray.add(courseJson);
        }

        try (FileWriter file = new FileWriter(COURSES_FILE)) {
            file.write(coursesArray.toJSONString());
            file.flush();
        } catch (IOException e) {
            showAlert("Error", "Failed to save courses to file");
        }
    }

    private boolean validateInputs() {
        if (courseNameField.getText().isEmpty() ||
                fieldField.getText().isEmpty() ||
                durationField.getText().isEmpty() ||
                difficultyComboBox.getValue() == null ||
                datesDatePicker.getValue() == null ||
                priceField.getText().isEmpty()) {
            showAlert("Error", "Please fill in all fields");
            return false;
        }
        return true;
    }

    private Course createCourseFromInputs() {
        String courseId = "C" + (courseData.size() + 1);
        return new Course(
                courseId,
                courseNameField.getText(),
                fieldField.getText(),
                difficultyComboBox.getValue(),
                datesDatePicker.getValue().toString(),
                durationField.getText(),
                priceField.getText()
        );
    }

    private void updateCourseFromInputs(Course course) {
        course.setCourseName(courseNameField.getText());
        course.setField(fieldField.getText());
        course.setDifficulty(difficultyComboBox.getValue());
        course.setDates(datesDatePicker.getValue().toString());
        course.setDuration(durationField.getText());
        course.setPrice(priceField.getText());
    }

    private void populateFieldsWithSelectedCourse(Course course) {
        courseNameField.setText(course.getCourseName());
        fieldField.setText(course.getField());
        difficultyComboBox.setValue(course.getDifficulty());
        datesDatePicker.setValue(LocalDate.parse(course.getDates()));
        durationField.setText(course.getDuration());
        priceField.setText(course.getPrice());
    }

    private void clearFields() {
        courseNameField.clear();
        fieldField.clear();
        durationField.clear();
        difficultyComboBox.getSelectionModel().clearSelection();
        datesDatePicker.setValue(null);
        priceField.clear();
    }

    private void setupButtonHoverEffects() {
        addButton.setOnMouseEntered(e -> addButton.setStyle(
                "-fx-background-color: #43a047;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-pref-width: 120;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"));

        addButton.setOnMouseExited(e -> addButton.setStyle(
                "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-pref-width: 120;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"));

        editButton.setOnMouseEntered(e -> editButton.setStyle(
                "-fx-background-color: #1976d2;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-pref-width: 120;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"));

        editButton.setOnMouseExited(e -> editButton.setStyle(
                "-fx-background-color: #2196F3;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-pref-width: 120;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"));

        deleteButton.setOnMouseEntered(e -> deleteButton.setStyle(
                "-fx-background-color: #e53935;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-pref-width: 120;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"));

        deleteButton.setOnMouseExited(e -> deleteButton.setStyle(
                "-fx-background-color: #f44336;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-pref-width: 120;" +
                        "-fx-background-radius: 5;" +
                        "-fx-cursor: hand;"));


        logoutButton.setOnMouseEntered(e -> logoutButton.setStyle(
                "-fx-background-color: #D25D5D;" +
                        "-fx-underline: true;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"));

        logoutButton.setOnMouseExited(e -> logoutButton.setStyle(
                "-fx-background-color: #FB4141;" +
                        "-fx-underline: false;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"));
    }

    private void handleLogout() {
        try {
            Stage currentStage = (Stage) logoutButton.getScene().getWindow();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("LogInPage.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.show();

            currentStage.close();
        } catch (IOException e) {
            showAlert("Error", "Unable to logout: " + e.getMessage());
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