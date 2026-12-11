package com.ndaganiAgro.backoffice;

import javax.swing.*;
import java.awt.*;

/**
 * Main Swing window for the Ndagani Agrovet back-office module.
 * Provides tabs for managing products and viewing daily sales reports.
 */
public class BackOfficeApp extends JFrame {

    /**
     * Sets up the back-office frame, menu bar, and tabbed panes.
     */
    public BackOfficeApp() {
        setTitle("Ndagani Agrovet - Back Office");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);  
        setSize(1000, 700);
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());

        setLayout(new BorderLayout());

        ProductFormPanel form = new ProductFormPanel();
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Products", form);
        tabs.addTab("Daily Sales Report", new DailySalesReportPanel());

        add(tabs, BorderLayout.CENTER);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        file.add(exit);
        bar.add(file);
        return bar;
    }

    /**
     * Launches the back-office Swing application on the Event Dispatch Thread.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BackOfficeApp().setVisible(true));
    }
}
