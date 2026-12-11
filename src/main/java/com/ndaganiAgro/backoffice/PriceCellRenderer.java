package com.ndaganiAgro.backoffice;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;

/**
 * Custom table cell renderer for formatting prices in KES and highlighting
 * low-stock products in red.
 */
public class PriceCellRenderer extends DefaultTableCellRenderer {

    /**
     * Formats the cell value as Kenyan Shillings (KES) and changes the text color
     * to red if the product stock is at or below its reorder level.
     *
     * @param table      the JTable being rendered
     * @param value      the value to display in the cell
     * @param isSelected true if the cell is selected
     * @param hasFocus   true if the cell has focus
     * @param row        the row index of the cell
     * @param col        the column index of the cell
     * @return the component used to draw the cell
     */
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int col) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);

        if (value instanceof BigDecimal price) {
            setText("KES " + String.format("%,.2f", price));  // 1,250.00
        } else {
            setText(value == null ? "" : value.toString());
        }

        int stock   = ((Number) table.getModel().getValueAt(row, 4)).intValue();
        int reorder = ((Number) table.getModel().getValueAt(row, 5)).intValue();
        if (!isSelected) {
            c.setForeground(stock <= reorder ? Color.RED : Color.BLACK);
        }
        return c;
    }
}
