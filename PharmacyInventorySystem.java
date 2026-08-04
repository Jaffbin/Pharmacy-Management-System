package pharmacyinventorysystem.app;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

/**
 * Pharmacy Inventory System with Dashboard + Inventory + Reports
 */
public class PharmacyInventorySystem extends Application {

    private Connection connection;

    // Dashboard components
    private Label profitLabel, expensesLabel, salesLabel;
    private BarChart<String, Number> salesChart;
    private PieChart medicineCategoryChart;

    // Inventory data
    private TableView<Medicine> medicineTable;
    private ObservableList<Medicine> medicineData = FXCollections.observableArrayList();

    // Reports data
    private TableView<Sale> salesTable;
    private TableView<Purchase> purchasesTable;
    private ObservableList<Sale> salesData = FXCollections.observableArrayList();
    private ObservableList<Purchase> purchaseData = FXCollections.observableArrayList();

    @Override
    public void start(Stage primaryStage) {
        connectDatabase();

        TabPane tabPane = new TabPane();
        tabPane.getTabs().addAll(
                new Tab("Dashboard", createDashboardTab()),
                new Tab("Inventory", createInventoryTab()),
                new Tab("Reports", createReportsTab())
        );

        Scene scene = new Scene(tabPane, 1000, 700);
        primaryStage.setTitle("Pharmacy Inventory System");
        primaryStage.setScene(scene);
        primaryStage.show();

        loadAllData();
    }

    /* ======================== DASHBOARD TAB ======================== */
    private BorderPane createDashboardTab() {
        BorderPane dashboardPane = new BorderPane();
        VBox statsBox = new VBox(10);
        statsBox.setPadding(new Insets(20));

        profitLabel = new Label("Profit: RM 0");
        expensesLabel = new Label("Expenses: RM 0");
        salesLabel = new Label("Total Sales: RM 0");

        statsBox.getChildren().addAll(profitLabel, expensesLabel, salesLabel);

        // Sales Chart
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        salesChart = new BarChart<>(xAxis, yAxis);
        salesChart.setTitle("Sales Overview");
        xAxis.setLabel("Month");
        yAxis.setLabel("Sales (RM)");

        // Medicine Category Pie Chart
        medicineCategoryChart = new PieChart();
        medicineCategoryChart.setTitle("Medicine Categories");

        HBox chartBox = new HBox(20, salesChart, medicineCategoryChart);
        chartBox.setPadding(new Insets(20));

        dashboardPane.setTop(statsBox);
        dashboardPane.setCenter(chartBox);

        return dashboardPane;
    }

    /* ======================== INVENTORY TAB ======================== */
    private BorderPane createInventoryTab() {
        BorderPane inventoryPane = new BorderPane();

        medicineTable = new TableView<>();
        medicineTable.setItems(medicineData);

        TableColumn<Medicine, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Medicine, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Medicine, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<Medicine, Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));

        TableColumn<Medicine, LocalDate> expiryCol = new TableColumn<>("Expiry Date");
        expiryCol.setCellValueFactory(new PropertyValueFactory<>("expiryDate"));

        medicineTable.getColumns().addAll(nameCol, categoryCol, priceCol, stockCol, expiryCol);

        Button addButton = new Button("Add Medicine");
        addButton.setOnAction(e -> showAddMedicineDialog());

        VBox controls = new VBox(10, addButton);
        controls.setPadding(new Insets(10));

        inventoryPane.setCenter(medicineTable);
        inventoryPane.setBottom(controls);

        return inventoryPane;
    }

    /* ======================== REPORTS TAB ======================== */
    private BorderPane createReportsTab() {
        BorderPane reportsPane = new BorderPane();

        // Sales Table
        salesTable = new TableView<>();
        salesTable.setItems(salesData);
        TableColumn<Sale, String> saleMedCol = new TableColumn<>("Medicine");
        saleMedCol.setCellValueFactory(new PropertyValueFactory<>("medicineName"));
        TableColumn<Sale, Integer> saleQtyCol = new TableColumn<>("Quantity");
        saleQtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        TableColumn<Sale, Double> saleTotalCol = new TableColumn<>("Total Price");
        saleTotalCol.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        salesTable.getColumns().addAll(saleMedCol, saleQtyCol, saleTotalCol);

        // Purchases Table
        purchasesTable = new TableView<>();
        purchasesTable.setItems(purchaseData);
        TableColumn<Purchase, String> purMedCol = new TableColumn<>("Medicine");
        purMedCol.setCellValueFactory(new PropertyValueFactory<>("medicineName"));
        TableColumn<Purchase, Integer> purQtyCol = new TableColumn<>("Quantity");
        purQtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        TableColumn<Purchase, Double> purCostCol = new TableColumn<>("Total Cost");
        purCostCol.setCellValueFactory(new PropertyValueFactory<>("totalCost"));
        purchasesTable.getColumns().addAll(purMedCol, purQtyCol, purCostCol);

        VBox reportsBox = new VBox(20, new Label("Sales Records"), salesTable,
                new Label("Purchase Records"), purchasesTable);
        reportsBox.setPadding(new Insets(20));

        reportsPane.setCenter(reportsBox);

        return reportsPane;
    }

    /* ======================== DIALOGS ======================== */
    private void showAddMedicineDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Medicine");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setHgap(10);
        grid.setVgap(10);

        TextField nameField = new TextField();
        TextField categoryField = new TextField();
        TextField priceField = new TextField();
        TextField stockField = new TextField();
        DatePicker expiryPicker = new DatePicker();

        grid.addRow(0, new Label("Name:"), nameField);
        grid.addRow(1, new Label("Category:"), categoryField);
        grid.addRow(2, new Label("Price:"), priceField);
        grid.addRow(3, new Label("Stock:"), stockField);
        grid.addRow(4, new Label("Expiry Date:"), expiryPicker);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == ButtonType.OK) {
                saveMedicine(
                        nameField.getText(),
                        categoryField.getText(),
                        Double.parseDouble(priceField.getText()),
                        Integer.parseInt(stockField.getText()),
                        expiryPicker.getValue()
                );
            }
            return null;
        });

        dialog.showAndWait();
    }

    /* ======================== DATABASE CONNECTION ======================== */
    private void connectDatabase() {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:pharmacy.db");
            Statement stmt = connection.createStatement();

            stmt.execute("CREATE TABLE IF NOT EXISTS medicines (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT, category TEXT, price REAL, stock INTEGER, expiry_date DATE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS sales (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "medicine_name TEXT, quantity INTEGER, total_price REAL)");

            stmt.execute("CREATE TABLE IF NOT EXISTS purchases (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "medicine_name TEXT, quantity INTEGER, total_cost REAL)");

            stmt.close();
        } catch (SQLException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    /* ======================== DATA HANDLING ======================== */
    private void loadAllData() {
        loadMedicines();
        loadSales();
        loadPurchases();
        updateDashboard();
    }

    private void loadMedicines() {
        medicineData.clear();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM medicines")) {
            while (rs.next()) {
                medicineData.add(new Medicine(
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("stock"),
                        rs.getDate("expiry_date").toLocalDate()
                ));
            }
        } catch (SQLException e) {
            showAlert("Error Loading Medicines", e.getMessage());
        }
    }

    private void loadSales() {
        salesData.clear();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM sales")) {
            while (rs.next()) {
                salesData.add(new Sale(
                        rs.getString("medicine_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("total_price")
                ));
            }
        } catch (SQLException e) {
            showAlert("Error Loading Sales", e.getMessage());
        }
    }

    private void loadPurchases() {
        purchaseData.clear();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM purchases")) {
            while (rs.next()) {
                purchaseData.add(new Purchase(
                        rs.getString("medicine_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("total_cost")
                ));
            }
        } catch (SQLException e) {
            showAlert("Error Loading Purchases", e.getMessage());
        }
    }

    private void saveMedicine(String name, String category, double price, int stock, LocalDate expiry) {
        try {
            String sql = "INSERT INTO medicines (name, category, price, stock, expiry_date) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, category);
            stmt.setDouble(3, price);
            stmt.setInt(4, stock);
            stmt.setDate(5, java.sql.Date.valueOf(expiry));
            stmt.executeUpdate();
            stmt.close();

            loadAllData();
            showAlert("Success", "Medicine saved successfully!");
        } catch (SQLException e) {
            showAlert("Error", "Failed to save medicine: " + e.getMessage());
        }
    }

    private void updateDashboard() {
        double totalSales = salesData.stream().mapToDouble(Sale::getTotalPrice).sum();
        double totalExpenses = purchaseData.stream().mapToDouble(Purchase::getTotalCost).sum();
        double profit = totalSales - totalExpenses;

        profitLabel.setText("Profit: RM " + profit);
        expensesLabel.setText("Expenses: RM " + totalExpenses);
        salesLabel.setText("Total Sales: RM " + totalSales);

        salesChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Sales");
        series.getData().add(new XYChart.Data<>("Jan", 500));
        series.getData().add(new XYChart.Data<>("Feb", 800));
        series.getData().add(new XYChart.Data<>("Mar", 600));
        salesChart.getData().add(series);

        medicineCategoryChart.getData().clear();
        for (String category : new String[]{"Tablets", "Syrups", "Injections"}) {
            long count = medicineData.stream().filter(m -> m.getCategory().equals(category)).count();
            if (count > 0) {
                medicineCategoryChart.getData().add(new PieChart.Data(category, count));
            }
        }
    }

    /* ======================== UTILITIES ======================== */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /* ======================== MODEL CLASSES ======================== */
    public static class Medicine {
        private final String name;
        private final String category;
        private final double price;
        private final int stock;
        private final LocalDate expiryDate;

        public Medicine(String name, String category, double price, int stock, LocalDate expiryDate) {
            this.name = name;
            this.category = category;
            this.price = price;
            this.stock = stock;
            this.expiryDate = expiryDate;
        }

        public String getName() { return name; }
        public String getCategory() { return category; }
        public double getPrice() { return price; }
        public int getStock() { return stock; }
        public LocalDate getExpiryDate() { return expiryDate; }
    }

    public static class Sale {
        private final String medicineName;
        private final int quantity;
        private final double totalPrice;

        public Sale(String medicineName, int quantity, double totalPrice) {
            this.medicineName = medicineName;
            this.quantity = quantity;
            this.totalPrice = totalPrice;
        }

        public String getMedicineName() { return medicineName; }
        public int getQuantity() { return quantity; }
        public double getTotalPrice() { return totalPrice; }
    }

    public static class Purchase {
        private final String medicineName;
        private final int quantity;
        private final double totalCost;

        public Purchase(String medicineName, int quantity, double totalCost) {
            this.medicineName = medicineName;
            this.quantity = quantity;
            this.totalCost = totalCost;
        }

        public String getMedicineName() { return medicineName; }
        public int getQuantity() { return quantity; }
        public double getTotalCost() { return totalCost; }
    }

    /* ======================== MAIN ======================== */
    public static void main(String[] args) {
        launch(args);
    }
}
