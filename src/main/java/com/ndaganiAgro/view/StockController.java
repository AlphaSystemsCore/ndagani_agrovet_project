package com.ndaganiAgro.view;

import com.ndaganiAgro.dao.ProductDao;
import com.ndaganiAgro.dao.ProductDaoImpl;
import com.ndaganiAgro.model.Product;
import com.ndaganiAgro.model.User;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.util.List;

// TASK 2(b): View Stock page — supervisor + admin only (gated in the shell)
public class StockController implements UserAware, ShellAware {

    @FXML private TextField filterField;
    @FXML private TableView<Product> table;
    @FXML private TableColumn<Product, Number> cId, cPrice, cStock, cReorder;
    @FXML private TableColumn<Product, String> cName, cCat, cStatus;
    @FXML private Label lowStockLabel;

    private final ProductDao productDao = new ProductDaoImpl();
    private final ObservableList<Product> rows = FXCollections.observableArrayList();

    private User currentUser;
    private DashboardNavigationController shell;

    @Override public void setCurrentUser(User user) { this.currentUser = user; }
    @Override public void setShell(DashboardNavigationController shell) { this.shell = shell; }

    @FXML
    public void initialize() {
        cId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getProductId()));
        cName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        cCat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));
        cPrice.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getUnitPrice()));
        cStock.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStock()));
        cReorder.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getReorderLevel()));
        cStatus.setCellValueFactory(c -> {
            Product p = c.getValue();
            return new SimpleStringProperty(p.getStock() <= p.getReorderLevel() ? "LOW" : "OK");
        });

        // Currency rendering for price column
        cPrice.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Number v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null
                        : "KES " + String.format("%,.2f", v.doubleValue()));
            }
        });

        // Red status cell when stock is low
        cStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty ? null : v);
                getStyleClass().removeAll("low-stock", "ok-stock");
                if (!empty && "LOW".equals(v)) getStyleClass().add("low-stock");
            }
        });

        table.setItems(rows);

        // Live filter
        filterField.textProperty().addListener((o, ov, nv) -> applyFilter(nv));

        onRefresh();
    }

    @FXML
    private void onRefresh() {
        Task<List<Product>> task = new Task<>() {
            @Override protected List<Product> call() { return productDao.findAll(); }
        };
        task.setOnSucceeded(e -> {
            rows.setAll(task.getValue());
            applyFilter(filterField.getText());
            if (shell != null) shell.setStatus("Loaded " + rows.size() + " products");
        });
        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            if (shell != null) shell.setStatus("Stock load FAILED: " + (ex == null ? "?" : ex.getMessage()));
            showError(ex);
        });
        runInBackground(task);
    }

    private void applyFilter(String term) {
        if (term == null || term.isBlank()) {
            table.setItems(rows);
        } else {
            String t = term.toLowerCase();
            table.setItems(FXCollections.observableArrayList(
                    rows.stream()
                        .filter(p -> p.getName().toLowerCase().contains(t)
                                  || p.getCategory().toLowerCase().contains(t))
                        .toList()));
        }
        long lowCount = table.getItems().stream()
                .filter(p -> p.getStock() <= p.getReorderLevel())
                .count();
        lowStockLabel.setText(lowCount == 0
                ? "All stock levels OK."
                : " #" + lowCount + " product(s) at or below reorder level.");
    }

    private void runInBackground(Task<?> t) {
        // Do not touch onSucceeded/onFailed — caller owns them
        new Thread(t, "stock-task").start();
    }

    private void showError(Throwable ex) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText("Error");
        a.setContentText(ex == null ? "Unknown error" : ex.getMessage());
        a.showAndWait();
    }
}