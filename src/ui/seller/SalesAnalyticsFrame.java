package src.ui.seller;

import src.dao.*;
import src.model.*;
import src.ui.MenuFrame;
import src.ui.UIElements;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;

public class SalesAnalyticsFrame extends JFrame {

    // ===== Components =====
    private JTable txnTable;
    private DefaultTableModel txnModel;

    private JComboBox<String> cmbPeriod;

    // Summary labels
    private JLabel lblTotalSales, lblTotalProductsSold, lblTotalCustomers;

    // Ranking labels
    private JLabel lblTopProduct, lblLeastProduct;

    // Per-product card container
    private JPanel cardsPanel;

    // ===== DAOs =====
    private final SalesAnalyticsDAO analyticsDAO = new SalesAnalyticsDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final SaleItemDAO saleItemDAO = new SaleItemDAO();

    private final UIElements elements = new UIElements();

    // ===== Color aliases =====
    private static final Color MAROON = UIElements.Maroon;
    private static final Color LIGHT_RED = UIElements.LightRed;
    private static final Color CUSTOM_GRAY = UIElements.CustomGray;
    private static final Color DARK_GREEN = UIElements.darkGreen;
    private static final Color WHITE = Color.WHITE;

    // =============================================
    public SalesAnalyticsFrame() {

        elements.loadFonts();

        setTitle("E-Commerce Sales & Analytics");
        setSize(1280, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(WHITE);

        // ==========================================
        // NORTH
        // ==========================================
        JPanel north = new JPanel(new GridBagLayout());
        north.setBackground(WHITE);
        north.setBorder(new EmptyBorder(20, 20, 10, 20));

        GridBagConstraints nc = new GridBagConstraints();
        nc.insets = new Insets(5, 5, 5, 5);
        nc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Sales & Analytics", SwingConstants.CENTER);
        title.setFont(elements.header2Font);
        title.setForeground(MAROON);

        nc.gridx = 0;
        nc.gridy = 0;
        nc.gridwidth = 5;
        north.add(title, nc);

        nc.gridwidth = 1;

        JButton btnNewTransaction = makeNavBtn("New Transaction");
        nc.gridx = 0;
        nc.gridy = 1;
        north.add(btnNewTransaction, nc);

        JButton btnProducts = makeNavBtn("Manage Products");
        nc.gridx = 1;
        north.add(btnProducts, nc);

        JButton btnBack = makeNavBtn("Back");
        nc.gridx = 2;
        north.add(btnBack, nc);

        JLabel lblFilter = new JLabel("View by:");
        lblFilter.setFont(elements.bodyFontBold);

        nc.gridx = 3;
        north.add(lblFilter, nc);

        cmbPeriod = new JComboBox<>(new String[] { "Daily", "Monthly", "Annual" });
        cmbPeriod.setFont(elements.bodyFont);
        cmbPeriod.setBackground(CUSTOM_GRAY);

        nc.gridx = 4;
        north.add(cmbPeriod, nc);

        add(north, BorderLayout.NORTH);

        // ==========================================
        // CENTER
        // ==========================================
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(380);
        split.setDividerSize(4);
        split.setBorder(null);

        // ==========================================
        // LEFT PANEL
        // ==========================================
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(WHITE);
        leftPanel.setBorder(new EmptyBorder(10, 20, 10, 10));

        leftPanel.add(sectionLabel("Summary"));
        leftPanel.add(Box.createVerticalStrut(8));

        JPanel summaryGrid = new JPanel(new GridLayout(3, 1, 5, 5));
        summaryGrid.setBackground(WHITE);
        summaryGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));

        lblTotalSales = makeSummaryTile("Total Sales", "₱0.00");
        lblTotalProductsSold = makeSummaryTile("Total Products Sold", "0 units");
        lblTotalCustomers = makeSummaryTile("Total Customers", "0");

        summaryGrid.add(lblTotalSales);
        summaryGrid.add(lblTotalProductsSold);
        summaryGrid.add(lblTotalCustomers);

        leftPanel.add(summaryGrid);
        leftPanel.add(Box.createVerticalStrut(14));

        // Rankings
        leftPanel.add(sectionLabel("Rankings"));
        leftPanel.add(Box.createVerticalStrut(8));

        JPanel rankGrid = new JPanel(new GridLayout(2, 1, 5, 5));
        rankGrid.setBackground(WHITE);
        rankGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        lblTopProduct = makeRankTile("🏆 Top Product", "—");
        lblLeastProduct = makeRankTile("📉 Least Sold", "—");

        rankGrid.add(lblTopProduct);
        rankGrid.add(lblLeastProduct);

        leftPanel.add(rankGrid);
        leftPanel.add(Box.createVerticalStrut(14));

        // Cards
        leftPanel.add(sectionLabel("Sales per Product"));
        leftPanel.add(Box.createVerticalStrut(8));

        cardsPanel = new JPanel();
        cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));
        cardsPanel.setBackground(WHITE);

        JScrollPane cardsScroll = new JScrollPane(cardsPanel);
        cardsScroll.setBorder(BorderFactory.createLineBorder(CUSTOM_GRAY));

        leftPanel.add(cardsScroll);

        split.setLeftComponent(leftPanel);

        // ==========================================
        // RIGHT PANEL
        // ==========================================
        JPanel rightPanel = new JPanel(new BorderLayout(0, 8));
        rightPanel.setBackground(WHITE);
        rightPanel.setBorder(new EmptyBorder(10, 10, 10, 20));

        JLabel tableTitle = new JLabel("Transaction Records");
        tableTitle.setFont(elements.header2Font);
        tableTitle.setForeground(MAROON);

        rightPanel.add(tableTitle, BorderLayout.NORTH);

        txnModel = new DefaultTableModel(
                new String[] {
                        "#",
                        "Txn No.",
                        "Product",
                        "Category",
                        "Brand",
                        "Unit Price",
                        "Subtotal",
                        "Date & Time"
                }, 0) {

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        txnTable = new JTable(txnModel);

        txnTable.setRowHeight(30);
        txnTable.setFont(elements.bodyFont);
        txnTable.setGridColor(CUSTOM_GRAY);
        txnTable.setSelectionBackground(LIGHT_RED);
        txnTable.setSelectionForeground(MAROON);

        JTableHeader hdr = txnTable.getTableHeader();

        hdr.setBackground(MAROON);
        hdr.setForeground(WHITE);
        hdr.setFont(elements.bodyFontBold);

        rightPanel.add(new JScrollPane(txnTable), BorderLayout.CENTER);

        split.setRightComponent(rightPanel);

        add(split, BorderLayout.CENTER);

        // ==========================================
        // SOUTH PANEL
        // ==========================================
        JPanel south = new JPanel(new GridBagLayout());
        south.setBackground(WHITE);
        south.setBorder(new EmptyBorder(10, 80, 20, 80));

        GridBagConstraints sc = new GridBagConstraints();

        sc.insets = new Insets(5, 10, 5, 10);
        sc.fill = GridBagConstraints.HORIZONTAL;
        sc.weightx = 1;

        JButton btnRefresh = makeActionBtn("Refresh Data", DARK_GREEN);

        JButton btnUpdate = makeActionBtn("Update Transaction", MAROON);
        JButton btnDelete = makeActionBtn("Delete Transaction", MAROON);

        sc.gridx = 0;
        south.add(btnRefresh, sc);

        sc.gridx = 2;
        south.add(btnUpdate, sc);

        sc.gridx = 3;
        south.add(btnDelete, sc);

        add(south, BorderLayout.SOUTH);

        // ==========================================
        // ACTIONS
        // ==========================================
        btnBack.addActionListener(e -> {
            dispose();
            new MenuFrame();
        });

        btnProducts.addActionListener(e -> {
            dispose();
            new ProductFrame();
        });

        cmbPeriod.addActionListener(e -> loadData());

        btnRefresh.addActionListener(e -> loadData());

        btnNewTransaction.addActionListener(e -> openNewTransactionDialog());

        btnUpdate.addActionListener(e -> updateTransaction());

        btnDelete.addActionListener(e -> deleteTransaction());

        // ==========================================
        // INITIAL LOAD
        // ==========================================
        loadData();

        setVisible(true);
    }

    // =============================================
    // UPDATE TRANSACTION
    // =============================================
    private void updateTransaction() {

        int selectedRow = txnTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(this,
                    "Please select a transaction.");

            return;
        }

        try {

            int saleId = Integer.parseInt(
                    txnModel.getValueAt(selectedRow, 0).toString());

            String currentSubtotal = txnModel
                    .getValueAt(selectedRow, 6)
                    .toString()
                    .replace("₱", "")
                    .replace(",", "");

            String newSubtotal = JOptionPane.showInputDialog(
                    this,
                    "Enter new subtotal:",
                    currentSubtotal);

            if (newSubtotal == null)
                return;

            double subtotal = Double.parseDouble(newSubtotal);

            boolean updated = analyticsDAO.updateSaleSubtotal(
                    saleId,
                    subtotal);

            if (updated) {

                JOptionPane.showMessageDialog(this,
                        "Transaction updated successfully.");

                loadData();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Failed to update transaction.");
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }

    // =============================================
    // DELETE TRANSACTION
    // =============================================
    private void deleteTransaction() {

        int selectedRow = txnTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(this,
                    "Please select a transaction.");

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete this transaction?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION)
            return;

        try {

            int saleId = Integer.parseInt(
                    txnModel.getValueAt(selectedRow, 0).toString());

            boolean deleted = analyticsDAO.deleteTransaction(saleId);

            if (deleted) {

                JOptionPane.showMessageDialog(this,
                        "Transaction deleted successfully.");

                loadData();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Failed to delete transaction.");
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }

    // =============================================
    // LOAD DATA
    // =============================================
    // =============================================
    // LOAD DATA
    // =============================================
    private void loadData() {

        String period = (String) cmbPeriod.getSelectedItem();

        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.of("en", "PH"));

        // =========================================
        // SUMMARY
        // =========================================
        double totalSales = analyticsDAO.getTotalSales(period);

        int totalProducts = analyticsDAO.getTotalProductsSold(period);

        int totalCustomers = analyticsDAO.getTotalCustomers(period);

        lblTotalSales.setText(
                "<html><b>Total Sales</b><br/>"
                        + currency.format(totalSales)
                        + "</html>");

        lblTotalProductsSold.setText(
                "<html><b>Total Products Sold</b><br/>"
                        + totalProducts
                        + " units</html>");

        lblTotalCustomers.setText(
                "<html><b>Total Customers</b><br/>"
                        + totalCustomers
                        + "</html>");

        // =========================================
        // RANKINGS
        // =========================================
        String[] top = analyticsDAO.getTopProduct(period);

        String[] least = analyticsDAO.getLeastProduct(period);

        if (top != null) {

            lblTopProduct.setText(
                    "<html><b>🏆 Top Product</b><br/>"
                            + top[0]
                            + "<br/>"
                            + currency.format(
                                    Double.parseDouble(top[1]))
                            + "</html>");
        }

        if (least != null) {

            lblLeastProduct.setText(
                    "<html><b>📉 Least Sold</b><br/>"
                            + least[0]
                            + "<br/>"
                            + currency.format(
                                    Double.parseDouble(least[1]))
                            + "</html>");
        }

        // =========================================
        // PRODUCT CARDS
        // =========================================
        cardsPanel.removeAll();

        List<Productsalessummary> summaries = analyticsDAO.getProductSalesSummaries(period);

        if (summaries.isEmpty()) {

            JLabel empty = new JLabel(
                    "No sales data available.");

            empty.setFont(elements.bodyFont);

            empty.setBorder(
                    new EmptyBorder(20, 10, 20, 10));

            cardsPanel.add(empty);

        } else {

            for (Productsalessummary s : summaries) {

                cardsPanel.add(
                        buildProductCard(s, currency));

                cardsPanel.add(
                        Box.createVerticalStrut(10));
            }
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();

        // =========================================
        // TABLE
        // =========================================
        txnModel.setRowCount(0);

        List<Salerecord> records = analyticsDAO.getSaleRecords(period);

        for (Salerecord r : records) {

            txnModel.addRow(new Object[] {

                    r.getId(),
                    r.getTransactionNumber(),
                    r.getProductName(),
                    r.getCategoryName(),
                    r.getBrandName(),
                    currency.format(r.getUnitPrice()),
                    currency.format(r.getSubtotal()),
                    r.getDatetime()
            });
        }
    }

    // =============================================
    // PRODUCT CARD
    // =============================================
    private JPanel buildProductCard(
            Productsalessummary s,
            NumberFormat currency) {

        JPanel card = new JPanel();

        card.setLayout(new BorderLayout(10, 10));

        card.setBackground(LIGHT_RED);

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 160));

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MAROON, 2),
                new EmptyBorder(15, 15, 15, 15)));

        // =========================================
        // PRODUCT NAME
        // =========================================
        JLabel lblName = new JLabel(
                s.getProductName());

        lblName.setFont(elements.header2Font);

        lblName.setForeground(MAROON);

        // =========================================
        // DETAILS PANEL
        // =========================================
        JPanel details = new JPanel(
                new GridLayout(3, 2, 10, 8));

        details.setOpaque(false);

        JLabel lblCustTitle = new JLabel("Customers:");

        lblCustTitle.setFont(elements.bodyFontBold);

        JLabel lblCust = new JLabel(String.valueOf(
                s.getNumberOfCustomers()));

        lblCust.setFont(elements.bodyFont);

        JLabel lblSalesTitle = new JLabel("Total Sales:");

        lblSalesTitle.setFont(elements.bodyFontBold);

        JLabel lblSales = new JLabel(currency.format(
                s.getCumulativeSales()));

        lblSales.setFont(elements.bodyFont);

        JLabel lblAvgTitle = new JLabel("Average Sales:");

        lblAvgTitle.setFont(elements.bodyFontBold);

        JLabel lblAvg = new JLabel(currency.format(
                s.getAverageSales()));

        lblAvg.setFont(elements.bodyFont);

        details.add(lblCustTitle);
        details.add(lblCust);

        details.add(lblSalesTitle);
        details.add(lblSales);

        details.add(lblAvgTitle);
        details.add(lblAvg);

        card.add(lblName, BorderLayout.NORTH);
        card.add(details, BorderLayout.CENTER);

        return card;
    }

    // =============================================
    // NEW TRANSACTION DIALOG
    // =============================================
    // =============================================
    // NEW TRANSACTION DIALOG
    // =============================================
    private void openNewTransactionDialog() {

        JDialog dialog = new JDialog(this,
                "New Transaction",
                true);

        dialog.setSize(500, 450);

        dialog.setLocationRelativeTo(this);

        dialog.setLayout(new BorderLayout());

        // =========================================
        // HEADER
        // =========================================
        JPanel header = new JPanel();

        header.setBackground(MAROON);

        JLabel lblTitle = new JLabel("New Transaction");

        lblTitle.setFont(elements.header2Font);

        lblTitle.setForeground(WHITE);

        header.add(lblTitle);

        dialog.add(header, BorderLayout.NORTH);

        // =========================================
        // FORM
        // =========================================
        JPanel form = new JPanel(
                new GridLayout(6, 2, 10, 10));

        form.setBorder(
                new EmptyBorder(20, 20, 20, 20));

        // PRODUCT
        JLabel lblProduct = makeFormLabel("Product:");

        JComboBox<Product> cmbProduct = new JComboBox<>();

        cmbProduct.setFont(elements.bodyFont);

        List<Product> products = productDAO.getAllProducts();

        for (Product p : products) {

            cmbProduct.addItem(p);
        }

        // USER ID
        JLabel lblUser = makeFormLabel("User ID:");

        JTextField txtUser = new JTextField();

        // PRICE
        JLabel lblPrice = makeFormLabel("Unit Price:");

        JTextField txtPrice = new JTextField();

        txtPrice.setEditable(false);

        // SUBTOTAL
        JLabel lblSubtotal = makeFormLabel("Subtotal:");

        JTextField txtSubtotal = new JTextField();

        txtSubtotal.setEditable(false);

        // TAX
        JLabel lblTax = makeFormLabel("Tax:");

        JTextField txtTax = new JTextField("0");

        // TOTAL
        JLabel lblTotal = makeFormLabel("Total:");

        JTextField txtTotal = new JTextField();

        txtTotal.setEditable(false);

        form.add(lblProduct);
        form.add(cmbProduct);

        form.add(lblUser);
        form.add(txtUser);

        form.add(lblPrice);
        form.add(txtPrice);

        form.add(lblSubtotal);
        form.add(txtSubtotal);

        form.add(lblTax);
        form.add(txtTax);

        form.add(lblTotal);
        form.add(txtTotal);

        dialog.add(form, BorderLayout.CENTER);

        // =========================================
        // AUTO UPDATE VALUES
        // =========================================
        Runnable computeTotal = () -> {

            try {

                double price = Double.parseDouble(
                        txtPrice.getText());

                double tax = Double.parseDouble(
                        txtTax.getText());

                double total = price + tax;

                txtSubtotal.setText(
                        String.format("%.2f", price));

                txtTotal.setText(
                        String.format("%.2f", total));

            } catch (Exception ex) {

                txtTotal.setText("0.00");
            }
        };

        cmbProduct.addActionListener(e -> {

            Product p = (Product) cmbProduct.getSelectedItem();

            if (p != null) {

                txtPrice.setText(
                        String.format("%.2f",
                                p.getPrice()));

                computeTotal.run();
            }
        });

        txtTax.addKeyListener(new KeyAdapter() {

            @Override
            public void keyReleased(KeyEvent e) {

                computeTotal.run();
            }
        });

        // Initial load
        if (cmbProduct.getItemCount() > 0) {

            Product p = (Product) cmbProduct.getSelectedItem();

            if (p != null) {

                txtPrice.setText(
                        String.format("%.2f",
                                p.getPrice()));

                computeTotal.run();
            }
        }

        // =========================================
        // BUTTONS
        // =========================================
        JPanel buttons = new JPanel();

        JButton btnSave = makeActionBtn("Save", DARK_GREEN);

        JButton btnCancel = makeActionBtn("Cancel", MAROON);

        buttons.add(btnSave);
        buttons.add(btnCancel);

        dialog.add(buttons, BorderLayout.SOUTH);

        // CANCEL
        btnCancel.addActionListener(e -> dialog.dispose());

        // SAVE
        btnSave.addActionListener(e -> {

            try {

                Product selectedProduct = (Product) cmbProduct.getSelectedItem();

                if (selectedProduct == null) {

                    JOptionPane.showMessageDialog(dialog,
                            "Please select a product.");

                    return;
                }

                int userId = Integer.parseInt(
                        txtUser.getText());

                double subtotal = Double.parseDouble(
                        txtSubtotal.getText());

                double tax = Double.parseDouble(
                        txtTax.getText());

                double total = Double.parseDouble(
                        txtTotal.getText());

                // =====================================
                // CREATE ORDER
                // =====================================
                Order order = new Order();

                order.setTransactionNumber(
                        "TXN-" + System.currentTimeMillis());

                order.setUserId(userId);

                order.setDatetime(
                        UIElements.dateTime
                                .format(new Date()));

                order.setSubtotal(subtotal);

                order.setTax(tax);

                order.setTotal(total);

                boolean orderSaved = orderDAO.addOrder(order) > 0;

                if (!orderSaved) {

                    JOptionPane.showMessageDialog(dialog,
                            "Failed to save order.");

                    return;
                }

                // =====================================
                // GET LAST ORDER
                // =====================================
                Order savedOrder = orderDAO.getLastInsertedOrder();

                if (savedOrder == null) {

                    JOptionPane.showMessageDialog(dialog,
                            "Failed to retrieve order.");

                    return;
                }

                // =====================================
                // CREATE SALE ITEM
                // =====================================
                SaleItem item = new SaleItem();

                item.setSaleId(savedOrder.getId());

                item.setUserId(userId);

                item.setProductId(
                        selectedProduct.getId());

                item.setPrice(
                        selectedProduct.getPrice());

                item.setSubtotal(subtotal);

                boolean saved = saleItemDAO.addSaleItem(item);

                if (saved) {

                    JOptionPane.showMessageDialog(dialog,
                            "Transaction added successfully!");

                    dialog.dispose();

                    loadData();

                } else {

                    JOptionPane.showMessageDialog(dialog,
                            "Failed to save sale item.");
                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(dialog,
                        "Error: " + ex.getMessage());
            }
        });

        dialog.setVisible(true);
    }

    // =============================================
    // UI HELPERS
    // =============================================
    private JButton makeNavBtn(String text) {

        JButton btn = new JButton(text);

        btn.setFont(elements.bodyFontBold);
        btn.setBackground(MAROON);
        btn.setForeground(WHITE);

        return btn;
    }

    private JButton makeActionBtn(String text, Color bg) {

        JButton btn = new JButton(text);

        btn.setFont(elements.bodyFontBold);
        btn.setBackground(bg);
        btn.setForeground(WHITE);

        return btn;
    }

    private JLabel makeSummaryTile(String title, String value) {

        JLabel lbl = new JLabel(
                "<html><b>" + title +
                        "</b><br/>" +
                        value +
                        "</html>");

        lbl.setOpaque(true);
        lbl.setBackground(LIGHT_RED);

        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MAROON, 1),
                new EmptyBorder(6, 10, 6, 10)));

        return lbl;
    }

    private JLabel makeRankTile(String badge, String name) {

        JLabel lbl = new JLabel(
                "<html><b>" + badge +
                        "</b><br/>" +
                        name +
                        "</html>");

        lbl.setOpaque(true);

        lbl.setBackground(CUSTOM_GRAY);

        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MAROON, 1),
                new EmptyBorder(6, 10, 6, 10)));

        return lbl;
    }

    private JLabel sectionLabel(String text) {

        JLabel lbl = new JLabel(text);

        lbl.setFont(elements.header2Font);
        lbl.setForeground(MAROON);

        return lbl;
    }

    private JLabel makeFormLabel(String text) {

        JLabel lbl = new JLabel(text);

        lbl.setFont(elements.bodyFontBold);

        return lbl;
    }
}