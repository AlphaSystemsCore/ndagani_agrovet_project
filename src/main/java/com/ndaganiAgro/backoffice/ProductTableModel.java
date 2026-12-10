package com.ndaganiAgro.backoffice;

import com.ndaganiAgro.model.Product;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class ProductTableModel extends AbstractTableModel {
    private final String[] cols = {"ID","Name","Category","Unit Price","Stock","Reorder"};
    private final List<Product> data = new ArrayList<>();

    public void setProducts(List<Product> products) {
        data.clear(); data.addAll(products); fireTableDataChanged();
    }
    public Product get(int row) { return data.get(row); }

    @Override public int getRowCount()    { return data.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int c) { return cols[c]; }
    @Override public Object getValueAt(int r, int c) {
        Product p = data.get(r);
        return switch (c) {
            case 0 -> p.getProductId();
            case 1 -> p.getName();
            case 2 -> p.getCategory();
            case 3 -> p.getUnitPrice();   // renders via PriceCellRenderer
            case 4 -> p.getStock();
            case 5 -> p.getReorderLevel();
            default -> "";
        };
    }
}