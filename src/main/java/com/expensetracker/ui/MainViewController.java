package com.expensetracker.ui;

import com.expensetracker.controller.ExpenseController;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javafx.collections.FXCollections;
import java.util.List;

@Component
public class MainViewController {

    @FXML private TableView<Expense> expenseTable;
    @FXML private TableColumn<Expense, LocalDateTime> dateColumn;
    @FXML private TableColumn<Expense, String> descriptionColumn;
    @FXML private TableColumn<Expense, BigDecimal> amountColumn;
    @FXML private TableColumn<Expense, String> categoryColumn;
    
    @FXML private ComboBox<Category> categoryComboBox;
    @FXML private TextField descriptionField;
    @FXML private TextField amountField;
    @FXML private TextArea notesArea;
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;

    private final ExpenseController expenseController;

    @Autowired
    public MainViewController(ExpenseController expenseController) {
        this.expenseController = expenseController;
    }

    @FXML
    public void initialize() {
        setupTable();
        loadCategories();
        loadExpenses();
        setupListeners();
    }

    private void setupTable() {
        dateColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getDate()));
        descriptionColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDescription()));
        amountColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getAmount()));
        categoryColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCategory().getName()));
    }

    private void loadCategories() {
        List<Category> categories = expenseController.getAllCategories();
        categoryComboBox.setItems(FXCollections.observableArrayList(categories));
    }

    private void loadExpenses() {
        List<Expense> expenses = expenseController.getAllExpenses();
        expenseTable.setItems(FXCollections.observableArrayList(expenses));
    }

    private void setupListeners() {
        expenseTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                descriptionField.setText(newSelection.getDescription());
                amountField.setText(newSelection.getAmount().toString());
                categoryComboBox.setValue(newSelection.getCategory());
                notesArea.setText(newSelection.getNotes());
                updateButton.setDisable(false);
                deleteButton.setDisable(false);
            } else {
                clearForm();
            }
        });
    }

    @FXML
    private void handleAddExpense() {
        try {
            Expense expense = new Expense();
            expense.setDescription(descriptionField.getText());
            expense.setAmount(new BigDecimal(amountField.getText()));
            expense.setCategory(categoryComboBox.getValue());
            expense.setDate(LocalDateTime.now());
            expense.setNotes(notesArea.getText());

            expenseController.saveExpense(expense);
            loadExpenses();
            clearForm();
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid amount");
        }
    }

    @FXML
    private void handleUpdateExpense() {
        Expense selected = expenseTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                selected.setDescription(descriptionField.getText());
                selected.setAmount(new BigDecimal(amountField.getText()));
                selected.setCategory(categoryComboBox.getValue());
                selected.setNotes(notesArea.getText());

                expenseController.saveExpense(selected);
                loadExpenses();
                clearForm();
            } catch (NumberFormatException e) {
                showAlert("Error", "Please enter a valid amount");
            }
        }
    }

    @FXML
    private void handleDeleteExpense() {
        Expense selected = expenseTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            expenseController.deleteExpense(selected.getId());
            loadExpenses();
            clearForm();
        }
    }

    private void clearForm() {
        descriptionField.clear();
        amountField.clear();
        categoryComboBox.setValue(null);
        notesArea.clear();
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}