package com.ndaganiAgro.backoffice;

import javax.swing.*;
import java.awt.*;

// TASK 5(a): separate main class, EDT via invokeLater, JMenuBar,
// product form with GridBagLayout inside BorderLayout
public class BackOfficeApp extends JFrame {
    public BackOfficeApp() {
        setTitle("Ndagani Agrovet - Back Office");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);  // don't kill JavaFX
        setSize(1000, 700);
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());

        // BorderLayout root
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BackOfficeApp().setVisible(true));
    }
}