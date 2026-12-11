package com.ndaganiAgro.backoffice;

import com.ndaganiAgro.dao.SaleDao;
import com.ndaganiAgro.dao.SaleDaoImpl;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.Map;

/**
 * Swing panel for viewing the daily sales report by date.
 * Uses a SwingWorker to load sales data in the background and update the progress bar.
 */
public class DailySalesReportPanel extends JPanel {
    private final SaleDao saleDao = new SaleDaoImpl();

    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 12);
    private final JButton loadBtn = new JButton("Load Report");
    private final JProgressBar bar = new JProgressBar(0, 100);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Product","Qty Sold","Amount (KES)"}, 0);
    private final JTable table = new JTable(model);

    /**
     * Creates the daily sales report panel with the date input, load button,
     * progress bar, and report table.
     */
    public DailySalesReportPanel() {
        setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Date (YYYY-MM-DD):"));
        top.add(dateField);
        top.add(loadBtn);
        top.add(bar);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadBtn.addActionListener(e -> loadReport());
    }

    private void loadReport() {
        LocalDate date;
        try { date = LocalDate.parse(dateField.getText().trim()); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Bad date"); return; }

        model.setRowCount(0);
        bar.setValue(0);

        SwingWorker<Map<String,double[]>, Integer> worker = new SwingWorker<>() {
            @Override
            protected Map<String,double[]> doInBackground() {
                Map<String,double[]> report = saleDao.dailyReport(date);
                int i = 0, n = Math.max(1, report.size());
                for (String k : report.keySet()) {
                    publish((int)((++i) * 100.0 / n));   // TASK 5(c): publish progress
                }
                return report;
            }
            @Override protected void process(java.util.List<Integer> chunks) {
                for (int v : chunks) bar.setValue(v);   // TASK 5(c): process updates progress bar
            }
            @Override protected void done() {
                try {
                    Map<String,double[]> report = get(); // fill table in done()
                    for (var e : report.entrySet()) {
                        model.addRow(new Object[]{
                                e.getKey(),
                                (int) e.getValue()[0],
                                String.format("%,.2f", e.getValue()[1])
                        });
                    }
                    bar.setValue(100);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(DailySalesReportPanel.this, ex.getMessage());
                }
            }
        };
        worker.execute();
    }
}
