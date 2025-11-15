package com.expensetracker.ui;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.service.ExpenseReportService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class HistoryViewController {

    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private ComboBox<String> periodComboBox;
    @FXML private TextField searchField;
    @FXML private Label totalExpensesLabel;
    
    @FXML private TableView<Expense> expenseTable;
    @FXML private TableColumn<Expense, String> dateColumn;
    @FXML private TableColumn<Expense, String> descriptionColumn;
    @FXML private TableColumn<Expense, String> amountColumn;
    @FXML private TableColumn<Expense, String> categoryColumn;
    
    @FXML private TableView<Map.Entry<Category, BigDecimal>> categoryTable;
    @FXML private TableColumn<Map.Entry<Category, BigDecimal>, String> categoryNameColumn;
    @FXML private TableColumn<Map.Entry<Category, BigDecimal>, String> totalAmountColumn;
    @FXML private TableColumn<Map.Entry<Category, BigDecimal>, String> percentageColumn;
    
    @FXML private PieChart categoryPieChart;
    @FXML private LineChart<String, Number> trendChart;
    
    private FilteredList<Expense> filteredExpenses;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");

    private final ExpenseReportService reportService;

    @Autowired
    public HistoryViewController(ExpenseReportService reportService) {
        this.reportService = reportService;
    }

    @FXML
    public void initialize() {
        setupTables();
        setupFilters();
        setupSearchField();
        setupCharts();
        handleApplyFilter();
    }

    private void setupTables() {
        // Expense table
        dateColumn.setCellValueFactory(data -> new SimpleStringProperty(
            data.getValue().getDate().format(dateFormatter)));
        descriptionColumn.setCellValueFactory(data -> new SimpleStringProperty(
            data.getValue().getDescription()));
        amountColumn.setCellValueFactory(data -> new SimpleStringProperty(
            String.format("$%.2f", data.getValue().getAmount())));
        categoryColumn.setCellValueFactory(data -> new SimpleStringProperty(
            data.getValue().getCategory().getName()));

        // Category summary table
        categoryNameColumn.setCellValueFactory(data -> new SimpleStringProperty(
            data.getValue().getKey().getName()));
        totalAmountColumn.setCellValueFactory(data -> new SimpleStringProperty(
            String.format("$%.2f", data.getValue().getValue())));
        percentageColumn.setCellValueFactory(data -> new SimpleStringProperty(
            String.format("%.1f%%", data.getValue().getValue())));
    }

    private void setupFilters() {
        // Set up period combo box
        periodComboBox.setItems(FXCollections.observableArrayList(
            "Last 7 Days",
            "Last 30 Days",
            "This Month",
            "Last Month",
            "Last 3 Months",
            "This Year",
            "Custom Range"
        ));

        periodComboBox.setOnAction(e -> {
            String selected = periodComboBox.getValue();
            LocalDate now = LocalDate.now();
            
            switch (selected) {
                case "Last 7 Days":
                    endDatePicker.setValue(now);
                    startDatePicker.setValue(now.minusDays(7));
                    break;
                case "Last 30 Days":
                    endDatePicker.setValue(now);
                    startDatePicker.setValue(now.minusDays(30));
                    break;
                case "This Month":
                    endDatePicker.setValue(now);
                    startDatePicker.setValue(now.withDayOfMonth(1));
                    break;
                case "Last Month":
                    endDatePicker.setValue(now.withDayOfMonth(1).minusDays(1));
                    startDatePicker.setValue(now.withDayOfMonth(1).minusMonths(1));
                    break;
                case "Last 3 Months":
                    endDatePicker.setValue(now);
                    startDatePicker.setValue(now.minusMonths(3));
                    break;
                case "This Year":
                    endDatePicker.setValue(now);
                    startDatePicker.setValue(now.withDayOfYear(1));
                    break;
            }
            
            if (!selected.equals("Custom Range")) {
                handleApplyFilter();
            }
        });

        // Initialize with current month
        LocalDate now = LocalDate.now();
        startDatePicker.setValue(now.withDayOfMonth(1));
        endDatePicker.setValue(now);
    }

    private void setupSearchField() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                expenseTable.setItems(FXCollections.observableArrayList(
                    reportService.getExpensesByDateRange(
                        startDatePicker.getValue().atStartOfDay(),
                        endDatePicker.getValue().atTime(LocalTime.MAX)
                    )
                ));
            } else {
                String searchText = newValue.toLowerCase();
                expenseTable.setItems(FXCollections.observableArrayList(
                    expenseTable.getItems().stream()
                        .filter(expense ->
                            expense.getDescription().toLowerCase().contains(searchText) ||
                            expense.getCategory().getName().toLowerCase().contains(searchText))
                        .collect(Collectors.toList())
                ));
            }
        });
    }

    private void setupCharts() {
        // Initialize charts
        categoryPieChart.setTitle("Expenses by Category");
        categoryPieChart.setLabelsVisible(true);
        
        trendChart.setTitle("Expense Trends");
        trendChart.setAnimated(false);
    }

    @FXML
    public void handleApplyFilter() {
        LocalDateTime start = startDatePicker.getValue().atStartOfDay();
        LocalDateTime end = endDatePicker.getValue().atTime(LocalTime.MAX);

        // Update expenses list
        List<Expense> expenses = reportService.getExpensesByDateRange(start, end);
        expenseTable.setItems(FXCollections.observableArrayList(expenses));
        filteredExpenses = new FilteredList<>(FXCollections.observableArrayList(expenses));

        // Update total expenses
        BigDecimal total = reportService.getTotalExpenses(start, end);
        totalExpensesLabel.setText(String.format("Total Expenses for Period: $%,.2f", total));

        // Update category summary
        Map<Category, BigDecimal> categoryTotals = reportService.getExpensesByCategory(start, end);
        Map<Category, BigDecimal> percentages = reportService.getCategoryPercentages(start, end);
        
        // Update category table
        List<Map.Entry<Category, BigDecimal>> categoryData = percentages.entrySet()
            .stream()
            .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
            .collect(Collectors.toList());
        categoryTable.setItems(FXCollections.observableArrayList(categoryData));

        // Update pie chart
        categoryPieChart.getData().clear();
        categoryTotals.forEach((category, amount) -> {
            PieChart.Data slice = new PieChart.Data(
                String.format("%s ($%,.2f)", category.getName(), amount),
                amount.doubleValue()
            );
            categoryPieChart.getData().add(slice);
        });

        // Update trend chart
        updateTrendChart(expenses);
    }

    private void updateTrendChart(List<Expense> expenses) {
        trendChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Daily Expenses");

        // Group expenses by date and calculate daily totals
        Map<LocalDate, BigDecimal> dailyTotals = expenses.stream()
            .collect(Collectors.groupingBy(
                expense -> expense.getDate().toLocalDate(),
                Collectors.mapping(
                    Expense::getAmount,
                    Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                )
            ));

        // Add data points to the series
        dailyTotals.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> {
                series.getData().add(new XYChart.Data<>(
                    entry.getKey().format(dateFormatter),
                    entry.getValue()
                ));
            });

        trendChart.getData().add(series);
    }
}