package com.ndaganiAgro.backoffice;

import com.ndaganiAgro.dao.ProductDao;
import com.ndaganiAgro.dao.ProductDaoImpl;
import com.ndaganiAgro.model.Product;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

/**
 * Swing panel providing a back-office user interface for managing product inventory.
 * <p>
 * Displays a form for adding, editing, and deleting {@link Product} records alongside
 * a live {@link JTable} backed by {@link ProductTableModel} and {@link ProductDao}.
 * Selecting a row in the table automatically populates the input fields for quick editing.
 * </p>
 */
public class ProductFormPanel extends JPanel {
    private final ProductDao dao = new ProductDaoImpl();
    private final ProductTableModel model = new ProductTableModel();
    private final JTable table = new JTable(model);

    private final JTextField nameField  = new JTextField(20);
    private final JTextField catField   = new JTextField(20);
    private final JTextField priceField = new JTextField(10);
    private final JTextField stockField = new JTextField(5);
    private final JTextField reorderField = new JTextField(5);
    private final JTextField idField    = new JTextField(3);

    /**
     * Constructs and initializes the product management panel.
     * <p>
     * Sets up the input form layout, action buttons ({@code Add}, {@code Edit}, and
     * {@code Delete}), custom table cell renderers, row-selection listeners, and loads
     * the initial product list from the database.
     * </p>
     */
    public ProductFormPanel() {
        setLayout(new BorderLayout(8, 8));

      
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4,4,4,4);
        g.anchor = GridBagConstraints.WEST;

        int row = 0;
        addRow(form, g, row++, "ID (for edit/delete):", idField);
        addRow(form, g, row++, "Name:", nameField);
        addRow(form, g, row++, "Category:", catField);
        addRow(form, g, row++, "Unit Price:", priceField);
        addRow(form, g, row++, "Stock:", stockField);
        addRow(form, g, row++, "Reorder Level:", reorderField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit (ID)");
        JButton delBtn = new JButton("Delete (ID)");
        buttons.add(addBtn); buttons.add(editBtn); buttons.add(delBtn);

        g.gridx = 0; g.gridy = row; g.gridwidth = 2;
        form.add(buttons, g);

        add(form, BorderLayout.NORTH);

        //  table 
        table.getColumnModel().getColumn(3).setCellRenderer(new PriceCellRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new PriceCellRenderer());
        add(new JScrollPane(table), BorderLayout.CENTER);

        // actions 
        addBtn.addActionListener(e -> doAdd());
        editBtn.addActionListener(e -> doEdit());
        delBtn.addActionListener(e -> doDelete());

        // row click fills form
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) return;
            Product p = model.get(r);
            idField.setText(String.valueOf(p.getProductId()));
            nameField.setText(p.getName());
            catField.setText(p.getCategory());
            priceField.setText(p.getUnitPrice().toString());
            stockField.setText(String.valueOf(p.getStock()));
            reorderField.setText(String.valueOf(p.getReorderLevel()));
        });

        reload();
    }

    private void addRow(JPanel form, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridx = 0; g.gridy = row; g.gridwidth = 1;
        form.add(new JLabel(label), g);
        g.gridx = 1;
        form.add(field, g);
    }

    private void reload() { model.setProducts(dao.findAll()); }

    private Product readForm(int id) {
        return new Product(id,
                nameField.getText().trim(),
                catField.getText().trim(),
                new BigDecimal(priceField.getText().trim()),
                Integer.parseInt(stockField.getText().trim()),
                Integer.parseInt(reorderField.getText().trim()));
    }

    private void doAdd() {
        try { dao.insert(readForm(0)); reload(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }
    private void doEdit() {
        try { dao.update(readForm(Integer.parseInt(idField.getText().trim()))); reload(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }
    private void doDelete() {
        try { dao.delete(Integer.parseInt(idField.getText().trim())); reload(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }
}
