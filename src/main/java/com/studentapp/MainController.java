package com.studentapp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private TableView<Student> studentTable;
    @FXML private TableColumn<Student, Integer> colId;
    @FXML private TableColumn<Student, String>  colName;
    @FXML private TableColumn<Student, Integer> colAge;
    @FXML private TableColumn<Student, String>  colCourse;
    @FXML private TableColumn<Student, String>  colEmail;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colCourse.setCellValueFactory(new PropertyValueFactory<>("course"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        loadStudents();
    }

    @FXML
    public void loadStudents() {
        try {
            List<Student> students = StudentService.getAllStudents();
            ObservableList<Student> data = FXCollections.observableArrayList(students);
            studentTable.setItems(data);
            statusLabel.setText("Loaded " + students.size() + " student(s).");
        } catch (IOException e) {
            statusLabel.setText("Error loading students: " + e.getMessage());
        }
    }

    @FXML
    public void addStudent() {
        Dialog<Student> dialog = buildDialog("Add Student", null);
        Optional<Student> result = dialog.showAndWait();
        result.ifPresent(student -> {
            try {
                StudentService.addStudent(student);
                loadStudents();
                statusLabel.setText("Student added!");
            } catch (IOException e) {
                statusLabel.setText("Error adding student: " + e.getMessage());
            }
        });
    }

    @FXML
    public void editStudent() {
        Student selected = studentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Please select a student to edit.");
            return;
        }
        Dialog<Student> dialog = buildDialog("Edit Student", selected);
        Optional<Student> result = dialog.showAndWait();
        result.ifPresent(student -> {
            student.setId(selected.getId());
            try {
                StudentService.updateStudent(student);
                loadStudents();
                statusLabel.setText("Student updated!");
            } catch (IOException e) {
                statusLabel.setText("Error updating student: " + e.getMessage());
            }
        });
    }

    @FXML
    public void deleteStudent() {
        Student selected = studentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Please select a student to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete " + selected.getName() + "?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    StudentService.deleteStudent(selected.getId());
                    loadStudents();
                    statusLabel.setText("Student deleted!");
                } catch (IOException e) {
                    statusLabel.setText("Error deleting: " + e.getMessage());
                }
            }
        });
    }

    private Dialog<Student> buildDialog(String title, Student existing) {
        Dialog<Student> dialog = new Dialog<>();
        dialog.setTitle(title);

        TextField nameField   = new TextField();
        TextField ageField    = new TextField();
        TextField courseField = new TextField();
        TextField emailField  = new TextField();

        nameField.setPromptText("Full Name");
        ageField.setPromptText("Age");
        courseField.setPromptText("Course");
        emailField.setPromptText("Email");

        if (existing != null) {
            nameField.setText(existing.getName());
            ageField.setText(String.valueOf(existing.getAge()));
            courseField.setText(existing.getCourse());
            emailField.setText(existing.getEmail());
        }

        VBox form = new VBox(8,
                new Label("Name:"),   nameField,
                new Label("Age:"),    ageField,
                new Label("Course:"), courseField,
                new Label("Email:"),  emailField
        );
        form.setStyle("-fx-padding: 10;");
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    Student s = new Student(
                            nameField.getText(),
                            Integer.parseInt(ageField.getText()),
                            courseField.getText(),
                            emailField.getText()
                    );
                    return s;
                } catch (NumberFormatException e) {
                    statusLabel.setText("Age must be a number!");
                    return null;
                }
            }
            return null;
        });

        return dialog;
    }
}