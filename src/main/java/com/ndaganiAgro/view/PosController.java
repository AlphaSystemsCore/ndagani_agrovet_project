package com.ndaganiAgro.view;

import com.ndaganiAgro.dao.ProductDao;
import com.ndaganiAgro.dao.ProductDaoImpl;
import com.ndaganiAgro.dao.SaleDao;
import com.ndaganiAgro.dao.SaleDaoImpl;
import com.ndaganiAgro.model.*;
import com.ndaganiAgro.viewmodel.PosViewModel;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// TASK 3: controller has NO SQL — it calls DAOs from Tasks only
public class PosController implements UserAware, ShellAware {

    @FXML private TextField searchField, quantityField;
    @FXML private TableView<Product> productsTable;
    @FXML private TableColumn<Product, String> colName, colCategory;
    @FXML private TableColumn<Product, Number> colPrice, colStock;
    @FXML private TableView<SaleItem> cartTable;
    @FXML private TableColumn<SaleItem, String> colCartName;
    @FXML private TableColumn<SaleItem, Number> colCartQty, colCartPrice, colCartLine;
    @FXML private Label totalLabel;
    @FXML private Button addBtn, checkoutBtn, clearBtn;
    @FXML private ProgressIndicator progress;

    private final ProductDao productDao = new ProductDaoImpl();
    private final SaleDao saleDao = new SaleDaoImpl();
    private final PosViewModel vm = new PosViewModel();

    private User currentUser;
    private DashboardNavigationController shell;

    // ---------- shell wiring ----------

    @Override
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    @Override
    public void setShell(DashboardNavigationController shell) {
        this.shell = shell;
    }

    // ---------- lifecycle ----------

    @FXML
    public void initialize() {
        // Table column bindings (search results)
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        // Table column bindings (cart)
        colCartName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colCartQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colCartPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colCartLine.setCellValueFactory(new PropertyValueFactory<>("lineTotal"));

        productsTable.setItems(vm.searchResults);
        cartTable.setItems(vm.cart);
        searchField.textProperty().bindBidirectional(vm.searchText);
        quantityField.textProperty().bindBidirectional(vm.quantityText);

        // TASK 3(b): total label bound to cart; checkout disabled while cart empty
        totalLabel.textProperty().bind(vm.total.asString("KES %.2f"));
        checkoutBtn.disableProperty().bind(vm.cartEmpty);

        // TASK 3(b): red border while quantity is invalid
        quantityField.textProperty().addListener((o, ov, nv) -> validateQuantityCss());

        progress.setVisible(false);
        loadAllProducts();
    }

    // ---------- validation ----------

    private void validateQuantityCss() {
        String txt = quantityField.getText();
        boolean bad;
        try {
            bad = Integer.parseInt(txt) <= 0;
        } catch (Exception e) {
            bad = true;
        }
        quantityField.getStyleClass().removeAll("invalid");
        if (bad) quantityField.getStyleClass().add("invalid");
    }

    // ---------- background loading (Task + ProgressIndicator) ----------

    // TASK 3(c): load products in a Task
    private void loadAllProducts() {
        Task<List<Product>> task = new Task<>() {
            @Override
            protected List<Product> call() {
                return productDao.findAll();
            }
        };
        task.setOnSucceeded(e -> vm.searchResults.setAll(task.getValue()));
        task.setOnFailed(e -> showError(task.getException()));
        runWithSpinner(task);
    }

    @FXML
    private void onSearch() {
        String q = vm.searchText.get();
        Task<List<Product>> task = new Task<>() {
            @Override
            protected List<Product> call() {
                return (q == null || q.isBlank()) ? productDao.findAll() : productDao.search(q);
            }
        };
        task.setOnSucceeded(e -> vm.searchResults.setAll(task.getValue()));
        task.setOnFailed(e -> showError(task.getException()));
        runWithSpinner(task);
    }

    // ---------- cart actions ----------

    @FXML
    private void onAddToCart() {
        Product p = productsTable.getSelectionModel().getSelectedItem();
        int qty;
        try {
            qty = Integer.parseInt(quantityField.getText());
        } catch (Exception e) {
            qty = -1;
        }
        String err = vm.addToCart(p, qty);
        if (err != null) showError(new RuntimeException(err));
    }

    @FXML
    private void onClearCart() {
        vm.clearCart();
    }

    // ---------- checkout (Task 3c + Task 4 payment) ----------

    @FXML
    private void onCheckout() {
        if (currentUser == null) {
            showError(new RuntimeException("No logged-in user"));
            return;
        }
        if (vm.cart.isEmpty()) {
            showError(new RuntimeException("Cart is empty"));
            return;
        }

        // TASK 4: pick payment method (CashPayment / MpesaPayment via Payment ref)
        Payment payment = askPaymentMethod(vm.total.get());
        if (payment == null) return;

        Receipt receipt;
        try {
            receipt = payment.process(vm.total.get());
        } catch (Exception ex) {
            showError(ex);
            return;
        }

        // Defensive snapshot: the save Task runs on a background thread,
        // so we copy the cart before handing it over (avoids ConcurrentModificationException).
        List<SaleItem> cartSnapshot = new ArrayList<>(vm.cart);
        Sale sale = new Sale(
                0,
                currentUser.getUserId(),
                LocalDateTime.now(),
                receipt.getMethod(),
                receipt.getMpesaCode(),
                BigDecimal.valueOf(vm.total.get()),
                cartSnapshot
        );

        // TASK 3(c): saveSale runs in a Task (transactional DAO does commit/rollback)
        Task<Integer> task = new Task<>() {
            @Override
            protected Integer call() {
                return saleDao.saveSale(sale);
            }
        };
        task.setOnSucceeded(e -> {
            int receiptNo = task.getValue();
            if (shell != null) {
                shell.setStatus("Sale saved (receipt #" + receiptNo + ")");
            }
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setHeaderText("Sale complete (receipt #" + receiptNo + ")");
            a.setContentText(
                    "Method: " + receipt.getMethod()
                    + "\nPaid: KES " + receipt.getAmountPaid()
                    + "\nChange: KES " + receipt.getChangeGiven()
            );
            a.showAndWait();
            vm.clearCart();
            loadAllProducts();          // refresh stock numbers
        });
        task.setOnFailed(e -> showError(task.getException()));
        runWithSpinner(task);
    }

    // ---------- payment dialogs ----------

    private Payment askPaymentMethod(double total) {
        ChoiceDialog<String> d = new ChoiceDialog<>("CASH", "CASH", "MPESA");
        d.setHeaderText("Total: KES " + String.format("%.2f", total));
        d.setContentText("Payment method:");
        String choice = d.showAndWait().orElse(null);
        if (choice == null) return null;

        if ("CASH".equals(choice)) {
            TextInputDialog t = new TextInputDialog(String.format("%.0f", total));
            t.setHeaderText("Cash tendered:");
            String cash = t.showAndWait().orElse(null);
            if (cash == null) return null;
            try {
                return new CashPayment(Double.parseDouble(cash));
            } catch (Exception ex) {
                showError(ex);
                return null;
            }
        } else {
            TextInputDialog t = new TextInputDialog();
            t.setHeaderText("M-Pesa code (10 chars):");
            String code = t.showAndWait().orElse(null);
            if (code == null) return null;
            try {
                return new MpesaPayment(code);
            } catch (Exception ex) {
                showError(ex);
                return null;
            }
        }
    }

    // ---------- helpers ----------

    private void runWithSpinner(Task<?> t) {
        progress.setVisible(true);
        t.setOnSucceeded(e -> progress.setVisible(false));
        t.setOnFailed(e -> progress.setVisible(false));
        new Thread(t, "pos-task").start();
    }

    private void showError(Throwable ex) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText("Error");
        a.setContentText(ex == null ? "Unknown error" : ex.getMessage());
        a.showAndWait();
    }
}