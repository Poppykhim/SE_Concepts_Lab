package com.example;

import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;

/**
 * UserController class that acts as the Controller in the MVVM pattern. This
 * class handles the interaction between the View (FXML) and the ViewModel.
 */
public class UserController implements Initializable {

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private Label fullNameLabel;

    @FXML
    private Button saveButton;

    @FXML
    private Button clearButton;

    @FXML
    private TextField searchField;

    @FXML
    private ListView<Student> userListView;

    @FXML
    private TextField emailField;

    @FXML
    private DatePicker birthDatePicker;

    @FXML
    private Button deleteButton;

    @FXML
    private Label userCountLabel;

    @FXML
    private ComboBox<String> sortCriteriaComboBox;

    @FXML
    private CheckBox sortAscendingCheckBox;

    private UserViewModel viewModel;

    public UserController() {
        this.viewModel = new UserViewModel();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupDataBinding();
        setupEventHandlers();
        populateSortingOptions();
        setupSortingBinding();
        setupListView();
    }

    /**
     * Sets up the data binding between View controls and ViewModel properties.
     * This is the key aspect of the MVVM pattern in JavaFX.
     */
    private void setupDataBinding() {
        // Bidirectional binding for text fields
        firstNameField.textProperty().bindBidirectional(viewModel.firstNameProperty());
        lastNameField.textProperty().bindBidirectional(viewModel.lastNameProperty());
        emailField.textProperty().bindBidirectional(viewModel.emailProperty());
        birthDatePicker.valueProperty().bindBidirectional(viewModel.birthDateProperty());
        searchField.textProperty().bindBidirectional(viewModel.searchQueryProperty());

        // Bind full name label to computed property from ViewModel
        fullNameLabel.textProperty().bind(Bindings.createStringBinding(
                () -> {
                    String fullName = viewModel.getFullName();
                    return fullName.isEmpty() ? "Full Name: " : "Full Name: " + fullName;
                },
                viewModel.firstNameProperty(),
                viewModel.lastNameProperty()
        ));

        // Bind save button enabled state to form validation
        saveButton.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !viewModel.isValidUser(),
                viewModel.firstNameProperty(),
                viewModel.lastNameProperty(),
                viewModel.emailProperty(),
                viewModel.birthDateProperty()
        ));

        // Bind delete button enabled state to list selection
        deleteButton.disableProperty().bind(
                userListView.getSelectionModel().selectedItemProperty().isNull()
        );

        // Bind user count label
        userCountLabel.textProperty().bind(Bindings.createStringBinding(
                () -> "Total Users: " + viewModel.getUserCount(),
                viewModel.getUsers()
        ));

        viewModel.searchQueryProperty().addListener((obs, oldVal, newVal) -> {
            viewModel.filterStudents(
                    sortCriteriaComboBox.getValue(),
                    sortAscendingCheckBox.isSelected()
            );
        });
    }

    /**
     * Sets up event handlers for buttons and other controls.
     */
    private void setupEventHandlers() {
        // Save button handler
        saveButton.setOnAction(event -> handleSaveUser());

        // Clear button handler
        clearButton.setOnAction(event -> handleClearForm());

        // Delete button handler
        deleteButton.setOnAction(event -> handleDeleteUser());

        // Double-click on list item to edit
        userListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Student selectedUser = userListView.getSelectionModel().getSelectedItem();
                if (selectedUser != null) {
                    handleEditUser(selectedUser);
                }
            }
        });
    }

    /**
     * Sets up the ListView to display users from the ViewModel.
     */
    private void setupListView() {
        userListView.setItems(viewModel.getFilteredStudents());

        // // Add listener to update UI when list changes
        // viewModel.getStudents().addListener((ListChangeListener<Student>) change -> {
        //     // This will trigger the binding update for user count
        // });
        userListView.setCellFactory(list -> new ListCell<Student>() {
            @Override
            protected void updateItem(Student student, boolean empty) {
                super.updateItem(student, empty);

                if (empty || student == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                // Create 3 labels
                Label name = new Label(student.getFullName());
                name.setPrefWidth(150);
                name.setStyle("-fx-padding: 0 20 0 0;");

                Label email = new Label(student.getEmail());
                email.setPrefWidth(240);
                email.setStyle("-fx-padding: 0 20 0 0;");

                Label birth = new Label(student.getBirthDate().toString());
                birth.setPrefWidth(120);

                HBox row = new HBox(name, email, birth);
                row.setSpacing(10);

                setGraphic(row);
            }
        });

        viewModel.filterStudents(
                sortCriteriaComboBox.getValue(),
                sortAscendingCheckBox.isSelected()
        );
    }

    /**
     * Handles the Save User button action. This method is referenced in the
     * FXML file.
     */
    @FXML
    private void handleSaveUser() {
        if (viewModel.isValidUser()) {

            viewModel.addUser(
                    sortCriteriaComboBox.getValue(),
                    sortAscendingCheckBox.isSelected()
            );

            System.out.println("Student Saved: " + viewModel.getFullName());
            showSuccessMessage("Student saved successfully!");
        }
    }

    /**
     * Handles the Clear Form button action.
     */
    @FXML
    private void handleClearForm() {
        viewModel.clearForm();
        userListView.getSelectionModel().clearSelection();
        birthDatePicker.setValue(null);
        System.out.println("Form cleared");
    }

    /**
     * Handles the Delete User button action.
     */
    @FXML
    private void handleDeleteUser() {
        Student selectedStudent = userListView.getSelectionModel().getSelectedItem();
        if (selectedStudent != null) {
            viewModel.removeUser(selectedStudent);
            viewModel.filterStudents(
                    sortCriteriaComboBox.getValue(),
                    sortAscendingCheckBox.isSelected()
            );
            System.out.println("Student deleted: " + selectedStudent.getFullName());
            showSuccessMessage("Student deleted successfully!");
        }
    }

    /**
     * Handles editing a user by populating the form with their data.
     */
    private void handleEditUser(Student user) {
        if (user != null) {
            viewModel.setFirstName(user.getFirstName());
            viewModel.setLastName(user.getLastName());
            viewModel.setEmail(user.getEmail());
            viewModel.setBirthDate(user.getBirthDate());

            // Remove the user from the list so it can be re-added when saved
            viewModel.removeUser(user);

            System.out.println("Editing user: " + user.getFullName());
            viewModel.sortStudents(
                    sortCriteriaComboBox.getValue(),
                    sortAscendingCheckBox.isSelected()
            );
        }
    }

    /**
     * Shows a success message (in a real application, this might show a toast
     * or status bar message).
     */
    private void showSuccessMessage(String message) {
        // In a real application, you might show this in a status bar, toast, or dialog
        System.out.println("Success: " + message);
    }

    /**
     * Gets the ViewModel instance (useful for testing or external access).
     */
    public UserViewModel getViewModel() {
        return viewModel;
    }

    /**
     * Sets a custom ViewModel (useful for testing or dependency injection).
     */
    public void setViewModel(UserViewModel viewModel) {
        this.viewModel = viewModel;
    }

    private void populateSortingOptions() {
        sortCriteriaComboBox.getItems().addAll(
                "First Name",
                "Last Name",
                "Email",
                "Birthdate"
        );
        sortCriteriaComboBox.getSelectionModel().selectFirst();

        // default ascending = true
        sortAscendingCheckBox.setSelected(true);
    }

    private void setupSortingBinding() {
        sortCriteriaComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            viewModel.filterStudents(newVal, sortAscendingCheckBox.isSelected());
        });

        sortAscendingCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            viewModel.filterStudents(sortCriteriaComboBox.getValue(), newVal);
        });
    }

}
