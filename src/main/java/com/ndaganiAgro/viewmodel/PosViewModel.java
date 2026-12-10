package com.ndaganiAgro.viewmodel;

import com.ndaganiAgro.model.Product;
import com.ndaganiAgro.model.SaleItem;
import javafx.beans.binding.Bindings;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.math.BigDecimal;

// TASK 3(a): cart is an ObservableList; total is a property. No SQL here.
public class PosViewModel {
    // Products in the search results (also bound to a TableView)
    public final ObservableList<Product> searchResults = FXCollections.observableArrayList();
    // Cart = ObservableList of SaleItem
    public final ObservableList<SaleItem> cart = FXCollections.observableArrayList();
    // Total property (bound to the label)
    public final DoubleProperty total = new SimpleDoubleProperty(0);
    // Search box value
    public final StringProperty searchText = new SimpleStringProperty("");
    // Quantity field value
    public final StringProperty quantityText = new SimpleStringProperty("1");
    // True when the cart is empty (drives Checkout disabled binding)
    public final BooleanProperty cartEmpty = new SimpleBooleanProperty(true);

    public PosViewModel() {
        // TASK 3(b): total label always tracks cart
        total.bind(Bindings.createDoubleBinding(
                () -> cart.stream().mapToDouble(i -> i.getLineTotal().doubleValue()).sum(),
                cart));
        // TASK 3(b): checkout disabled while cart is empty
        cartEmpty.bind(Bindings.isEmpty(cart));
    }

    /** Add product with qty; validates against stock. Returns null on success, error text otherwise. */
    public String addToCart(Product p, int quantity) {
        if (p == null) return "Select a product first";
        if (quantity <= 0) return "Quantity must be a positive whole number";
        if (quantity > p.getStock()) return "Quantity exceeds available stock (" + p.getStock() + ")";

        // if already in cart, merge quantities
        for (int i = 0; i < cart.size(); i++) {
            SaleItem it = cart.get(i);
            if (it.getProductId() == p.getProductId()) {
                int newQty = it.getQuantity() + quantity;
                if (newQty > p.getStock()) return "Quantity exceeds available stock";
                BigDecimal line = p.getUnitPrice().multiply(BigDecimal.valueOf(newQty));
                cart.set(i, new SaleItem(p.getProductId(), p.getName(), newQty, p.getUnitPrice(), line));
                return null;
            }
        }
        BigDecimal line = p.getUnitPrice().multiply(BigDecimal.valueOf(quantity));
        cart.add(new SaleItem(p.getProductId(), p.getName(), quantity, p.getUnitPrice(), line));
        return null;
    }

    public void clearCart() { cart.clear(); }
}