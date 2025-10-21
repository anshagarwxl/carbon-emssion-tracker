package Gui;

import db.DbConnect;
import com.toedter.calendar.JDateChooser;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class SpendingTracker extends JFrame {
    private DbConnect db;
    private JComboBox<String> categoryCombo;
    private JTextField amountField;
    private JDateChooser dateChooser;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel totalSpendingLabel;
    private JLabel totalEmissionsLabel;
    private JTabbedPane tabbedPane;
    private JTextField newCategoryField;
    private JButton addCategoryButton;
    private ChartPanel chartPanel;
    private JLabel highestEmissionLabel;

    public SpendingTracker() {
        db = new DbConnect();
        setTitle("Spending Tracker with Carbon Emission Estimator");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadCategories();
        loadSpendings();
        updateTotals();
        updateDashboard();
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();

        // Spending Tracker Tab
        JPanel spendingPanel = new JPanel(new BorderLayout());

        JPanel inputPanel = new JPanel(new FlowLayout());

        categoryCombo = new JComboBox<>();
        categoryCombo.setEditable(true); // Make the combo box editable
        amountField = new JTextField(10);
        dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("yyyy-MM-dd");
        dateChooser.setDate(new Date());

        JButton addButton = new JButton("Add");
        JButton refreshButton = new JButton("Refresh");
        JButton deleteButton = new JButton("Delete");

        inputPanel.add(new JLabel("Category:"));
        inputPanel.add(categoryCombo);
        inputPanel.add(new JLabel("Amount:"));
        inputPanel.add(amountField);
        inputPanel.add(new JLabel("Date:"));
        inputPanel.add(dateChooser);
        inputPanel.add(addButton);
        inputPanel.add(refreshButton);
        inputPanel.add(deleteButton);

        // Add custom category input
        newCategoryField = new JTextField(10);
        addCategoryButton = new JButton("Add Category");
        inputPanel.add(new JLabel("New Category:"));
        inputPanel.add(newCategoryField);
        inputPanel.add(addCategoryButton);

        String[] columns = {"ID", "Date", "Category", "Amount (INR)", "Carbon Emissions (kg CO₂e)"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        totalSpendingLabel = new JLabel("Total Spending: 0.00 INR");
        totalEmissionsLabel = new JLabel("Total Emissions: 0.00 kg CO₂e");

        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        summaryPanel.add(totalSpendingLabel);
        summaryPanel.add(Box.createHorizontalStrut(20));
        summaryPanel.add(totalEmissionsLabel);

        spendingPanel.add(inputPanel, BorderLayout.NORTH);
        spendingPanel.add(scrollPane, BorderLayout.CENTER);
        spendingPanel.add(summaryPanel, BorderLayout.SOUTH);

        tabbedPane.addTab("Spending Tracker", spendingPanel);

        // Carbon Emissions Dashboard Tab
        JPanel dashboardPanel = new JPanel(new BorderLayout());
        chartPanel = new ChartPanel(null);
        highestEmissionLabel = new JLabel("Category with Highest Emissions: None");
        highestEmissionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        dashboardPanel.add(chartPanel, BorderLayout.CENTER);
        dashboardPanel.add(highestEmissionLabel, BorderLayout.SOUTH);

        tabbedPane.addTab("Carbon Emissions Dashboard", dashboardPanel);

        add(tabbedPane);

        addButton.addActionListener(e -> addSpending());
        refreshButton.addActionListener(e -> {
            loadSpendings();
            updateTotals();
            updateDashboard();
        });
        deleteButton.addActionListener(e -> deleteSelectedSpending());
        addCategoryButton.addActionListener(e -> addCustomCategory());
    }

    private void loadCategories() {
        List<String> categories = db.getCategories();
        categoryCombo.removeAllItems();
        // Only add default categories to the dropdown
        for (String cat : categories) {
            if (isDefaultCategory(cat)) {
                categoryCombo.addItem(cat);
            }
        }
    }

    private boolean isDefaultCategory(String category) {
        return category.equals("Food") || category.equals("Transport") || category.equals("Electronics") || category.equals("Other");
    }

    private void loadSpendings() {
        tableModel.setRowCount(0);
        List<Object[]> spendings = db.getAllSpendings();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Object[] row : spendings) {
            // row: id, category, date, amount, kg_co2e
            Object[] tableRow = new Object[]{
                row[0],
                row[2], // date
                row[1], // category
                String.format("%.2f", row[3]),
                String.format("%.4f", row[4])
            };
            tableModel.addRow(tableRow);
        }
    }

    private void addSpending() {
        String category = (String) categoryCombo.getSelectedItem();
        if (category == null || category.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a category.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String amountText = amountField.getText().trim();
        Date date = dateChooser.getDate();

        if (amountText.isEmpty() || date == null) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive amount.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if category exists, if not, add it
        List<String> existingCategories = db.getCategories();
        if (!existingCategories.contains(category)) {
            if (!db.addCategory(category)) {
                JOptionPane.showMessageDialog(this, "Failed to add new category.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Do not refresh the combo box to keep it clean
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String dateStr = sdf.format(date);

        db.addSpending(category, dateStr, amount);
        loadSpendings();
        updateTotals();
        updateDashboard();
        amountField.setText("");
        dateChooser.setDate(new Date());
    }

    private void deleteSelectedSpending() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a spending to delete.", "Selection Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        db.deleteSpending(id);
        loadSpendings();
        updateTotals();
        updateDashboard();
    }

    private void updateTotals() {
        double[] totals = db.getTotals();
        totalSpendingLabel.setText(String.format("Total Spending: %.2f INR", totals[0]));
        totalEmissionsLabel.setText(String.format("Total Emissions: %.4f kg CO₂e", totals[1]));
    }

    private void addCustomCategory() {
        String newCategory = newCategoryField.getText().trim();
        if (newCategory.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a category name.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        List<String> existingCategories = db.getCategories();
        if (existingCategories.contains(newCategory)) {
            JOptionPane.showMessageDialog(this, "Category already exists.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (db.addCategory(newCategory)) {
            newCategoryField.setText("");
            JOptionPane.showMessageDialog(this, "Category added successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add category.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateDashboard() {
        Map<String, Double> emissions = db.getEmissionsByCategory();
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Double> entry : emissions.entrySet()) {
            dataset.addValue(entry.getValue(), "Emissions", entry.getKey());
        }

        JFreeChart barChart = ChartFactory.createBarChart(
            "Carbon Emissions by Category",
            "Category",
            "kg CO₂e",
            dataset,
            PlotOrientation.VERTICAL,
            false, true, false
        );

        // Improve chart appearance
        CategoryPlot plot = barChart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.GRAY);
        plot.setDomainGridlinePaint(Color.GRAY);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, Color.BLUE); // Set bar color
        renderer.setDrawBarOutline(true);
        renderer.setSeriesOutlinePaint(0, Color.BLACK);

        chartPanel.setChart(barChart);

        String highestCategory = db.getHighestEmissionCategory();
        highestEmissionLabel.setText("Category with Highest Emissions: " + highestCategory);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SpendingTracker app = new SpendingTracker();
            app.setVisible(true);
        });
    }
}
