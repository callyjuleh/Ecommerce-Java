package src.ui.seller;

import src.dao.*;
import src.model.*;
import src.ui.MenuFrame;
import src.ui.UIElements;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class SalesFrame extends JFrame {

    // ==== Components =====
    private JTable table;
    private DefaultTableModel model;

    private JTable cartTable;
    private DefaultTableModel cartModel;

    private JTextField txtSearch;
    private JComboBox<String> cmbSearchBy;
    private JSpinner spinnerQuantity;
    private JSpinner spinnerQuantityCart;

    private JLabel lblSubtotal;
    private JLabel lblTax;
    private JLabel lblTotal;

    // ==== Cart Monitoring ====
    private Product selectedProduct = new Product();

    private Double finalSubtotal;
    private Double finalTaxRate;
    private Double finalTax;
    private Double finalTotal;

    // ==== DAOs ====
    private ProductDAO productDAO = new ProductDAO();
    private CategoryDAO categoryDAO = new CategoryDAO();
    private BrandDAO brandDAO = new BrandDAO();
    private OrderDAO orderDAO = new OrderDAO();
    private SaleItemDAO saleItemDAO = new SaleItemDAO();
    NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.of("en", "PH"));

    // ==== Logged-in user ====
    private int loggedInUserId;

    private UIElements elements = new UIElements();

    public SalesFrame(int loggedInUserId) {
        this.loggedInUserId = loggedInUserId;
        elements.loadFonts();
        setTitle("New Sales Transaction");
        setSize(1280, 720);
        setLayout(new GridBagLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.BOTH;

        // ===== Top Panel =====
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JButton btnBack = new JButton("Back");
        btnBack.setBackground(UIElements.Maroon);
        btnBack.setForeground(Color.WHITE);
        btnBack.setFont(elements.bodyFontBold);
        btnBack.setMargin(new Insets(5, 15, 5, 15));
        topPanel.add(btnBack, BorderLayout.WEST);

        JLabel lblTitle = new JLabel("New Sales Transaction", SwingConstants.CENTER);
        lblTitle.setFont(elements.header2Font);
        lblTitle.setForeground(UIElements.Maroon);
        topPanel.add(lblTitle, BorderLayout.CENTER);

        // ===== NEW: Sales & Analytics button in top-right =====
        JButton btnAnalytics = new JButton("Sales & Analytics");
        btnAnalytics.setBackground(UIElements.Maroon);
        btnAnalytics.setForeground(Color.WHITE);
        btnAnalytics.setFont(elements.bodyFontBold);
        btnAnalytics.setMargin(new Insets(5, 15, 5, 15));
        topPanel.add(btnAnalytics, BorderLayout.EAST);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        gbc.weighty = 0.02;
        add(topPanel, gbc);

        // ===== Left Panel =====
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));

        // ===== Search Panel =====
        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        GridBagConstraints searchGBC = new GridBagConstraints();
        searchGBC.insets = new Insets(5, 5, 5, 5);
        searchGBC.fill = GridBagConstraints.HORIZONTAL;
        searchGBC.gridy = 0;

        JLabel lblSearch = new JLabel("Search: ");
        lblSearch.setFont(elements.bodyFontBold);
        searchGBC.gridx = 0;
        searchPanel.add(lblSearch, searchGBC);

        txtSearch = new JTextField();
        txtSearch.setFont(elements.bodyFont);
        txtSearch.setBackground(Color.WHITE);
        searchGBC.gridx = 1;
        searchGBC.weightx = 0.75;
        searchGBC.ipady = 10;
        searchPanel.add(txtSearch, searchGBC);

        cmbSearchBy = new JComboBox<>(new String[] { "By name", "By brand", "By category" });
        cmbSearchBy.setFont(elements.bodyFont);
        cmbSearchBy.setBackground(Color.WHITE);
        searchGBC.gridx = 2;
        searchGBC.weightx = 0;
        searchGBC.ipady = 0;
        searchPanel.add(cmbSearchBy, searchGBC);

        JButton btnSearch = new JButton("Search");
        btnSearch.setFont(elements.bodyFontBold);
        btnSearch.setBackground(UIElements.Maroon);
        btnSearch.setForeground(Color.WHITE);
        searchGBC.gridx = 3;
        searchPanel.add(btnSearch, searchGBC);

        leftPanel.add(searchPanel, BorderLayout.NORTH);

        // ===== Product Table =====
        model = new DefaultTableModel(new String[] {
                "ID", "Product", "Category", "Brand", "Price" }, 0);

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(elements.bodyFont);
        table.setGridColor(UIElements.CustomGray);
        table.setSelectionBackground(UIElements.LightRed);
        table.setSelectionForeground(UIElements.Maroon);
        table.setBackground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setBackground(UIElements.Maroon);
        header.setForeground(Color.WHITE);
        header.setFont(elements.bodyFontBold);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 30));
        header.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));

        TableColumn idColumn = table.getColumnModel().getColumn(0);
        idColumn.setPreferredWidth(40);
        idColumn.setMinWidth(40);
        idColumn.setMaxWidth(40);

        loadProducts();
        leftPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // ==== Product List Actions ====
        JPanel actionPanel = new JPanel(new GridLayout(0, 3, 10, 0));

        JLabel lblQuantity = new JLabel("Quantity: ");
        lblQuantity.setFont(elements.bodyFontBold);
        actionPanel.add(lblQuantity);

        SpinnerNumberModel quantityModel = new SpinnerNumberModel(1, 1, 100000, 1);
        spinnerQuantity = new JSpinner(quantityModel);
        spinnerQuantity.setFont(elements.bodyFont);
        actionPanel.add(spinnerQuantity);

        JButton btnAdd = new JButton("Add");
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setBackground(UIElements.CustomGray);
        btnAdd.setFont(elements.bodyFontBold);
        btnAdd.setEnabled(false);
        actionPanel.add(btnAdd);

        actionPanel.setBorder(new EmptyBorder(10, 30, 10, 30));
        leftPanel.add(actionPanel, BorderLayout.SOUTH);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.gridheight = 2;
        gbc.weightx = 0.75;
        gbc.weighty = 0.95;
        add(leftPanel, gbc);

        // ===== Right Panel =====
        JPanel rightPanel = new JPanel(new BorderLayout(5, 10));

        JLabel lblCart = new JLabel("Cart");
        lblCart.setFont(elements.header2Font);
        rightPanel.add(lblCart, BorderLayout.NORTH);

        // ===== Cart Table =====
        cartModel = new DefaultTableModel(new String[] {
                "ID", "Product", "Price", "Quantity", "Total" }, 0);

        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(30);
        cartTable.setFont(elements.bodyFont);
        cartTable.setGridColor(UIElements.CustomGray);
        cartTable.setSelectionBackground(UIElements.LightRed);
        cartTable.setSelectionForeground(UIElements.Maroon);
        cartTable.setBackground(Color.WHITE);

        JTableHeader cartTableHeader = cartTable.getTableHeader();
        cartTableHeader.setBackground(UIElements.Maroon);
        cartTableHeader.setForeground(Color.WHITE);
        cartTableHeader.setFont(elements.bodyFontBold);
        cartTableHeader.setPreferredSize(new Dimension(header.getPreferredSize().width, 30));
        cartTableHeader.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));

        rightPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        // ==== Cart Details ====
        JPanel cartInfoPanel = new JPanel(new GridLayout(0, 2, 5, 5));

        JLabel lblSelectedProd = new JLabel("Selected product:");
        lblSelectedProd.setFont(elements.bodyFontBold);
        cartInfoPanel.add(lblSelectedProd);

        JLabel lblProductName = new JLabel("N/A");
        lblProductName.setFont(elements.bodyFontBold);
        cartInfoPanel.add(lblProductName);

        JLabel lblQuantityCart = new JLabel("Quantity: ");
        lblQuantityCart.setFont(elements.bodyFontBold);
        lblQuantityCart.setEnabled(false);
        cartInfoPanel.add(lblQuantityCart);

        SpinnerNumberModel cartQuantityModel = new SpinnerNumberModel(1, 1, 100000, 1);
        spinnerQuantityCart = new JSpinner(cartQuantityModel);
        spinnerQuantityCart.setFont(elements.bodyFont);
        spinnerQuantityCart.setEnabled(false);
        cartInfoPanel.add(spinnerQuantityCart);

        JLabel lblSubtotalHead = new JLabel("Subtotal: ");
        lblSubtotalHead.setFont(elements.bodyFontBold);
        cartInfoPanel.add(lblSubtotalHead);

        lblSubtotal = new JLabel("N/A");
        lblSubtotal.setFont(elements.bodyFont);
        cartInfoPanel.add(lblSubtotal);

        JLabel lblTaxHead = new JLabel("VAT (12%):");
        lblTaxHead.setFont(elements.bodyFontBold);
        cartInfoPanel.add(lblTaxHead);

        lblTax = new JLabel("N/A");
        lblTax.setFont(elements.bodyFont);
        cartInfoPanel.add(lblTax);

        JLabel lblTotalHead = new JLabel("Total:");
        lblTotalHead.setFont(elements.bodyFontBold);
        cartInfoPanel.add(lblTotalHead);

        lblTotal = new JLabel("N/A");
        lblTotal.setFont(elements.bodyFont);
        cartInfoPanel.add(lblTotal);

        JButton btnUpdate = new JButton("Update");
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setBackground(UIElements.CustomGray);
        btnUpdate.setFont(elements.bodyFontBold);
        btnUpdate.setEnabled(false);
        cartInfoPanel.add(btnUpdate);

        JButton btnDelete = new JButton("Delete");
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setBackground(UIElements.CustomGray);
        btnDelete.setFont(elements.bodyFontBold);
        btnDelete.setEnabled(false);
        cartInfoPanel.add(btnDelete);

        JButton btnClear = new JButton("Clear");
        btnClear.setForeground(Color.WHITE);
        btnClear.setBackground(UIElements.CustomGray);
        btnClear.setFont(elements.bodyFontBold);
        btnClear.setEnabled(false);
        cartInfoPanel.add(btnClear);

        JButton btnConfirm = new JButton("Confirm Transaction");
        btnConfirm.setForeground(Color.WHITE);
        btnConfirm.setBackground(UIElements.CustomGray);
        btnConfirm.setFont(elements.bodyFontBold);
        btnConfirm.setEnabled(false);
        cartInfoPanel.add(btnConfirm);

        cartInfoPanel.setBorder(new EmptyBorder(10, 5, 10, 5));
        rightPanel.add(cartInfoPanel, BorderLayout.SOUTH);

        gbc.gridx = 2;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.gridheight = 2;
        gbc.weightx = 0.25;
        gbc.weighty = 0.95;
        add(rightPanel, gbc);

        // ===== Table Listeners =====
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    btnAdd.setEnabled(true);
                    btnAdd.setBackground(UIElements.Maroon);

                    selectedProduct.setId((int) model.getValueAt(row, 0));
                    selectedProduct.setName(model.getValueAt(row, 1).toString());
                    selectedProduct.setCategoryId(((Category) model.getValueAt(row, 2)).getId());
                    selectedProduct.setBrandId(((Brand) model.getValueAt(row, 3)).getId());
                    selectedProduct.setPrice(Double.parseDouble(
                            model.getValueAt(row, 4).toString().replace("₱", "").replace(",", "")));
                }
            }
        });

        cartTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = cartTable.getSelectedRow();
                if (row >= 0) {
                    selectedProduct.setId((int) cartModel.getValueAt(row, 0));
                    selectedProduct.setName(cartModel.getValueAt(row, 1).toString());
                    selectedProduct.setPrice(Double.parseDouble(
                            cartModel.getValueAt(row, 2).toString().replace("₱", "").replace(",", "")));
                    selectedProduct.setQuantity((int) cartModel.getValueAt(row, 3));

                    lblProductName.setText(cartModel.getValueAt(row, 1).toString());
                    spinnerQuantityCart.setValue(cartModel.getValueAt(row, 3));
                    lblQuantityCart.setEnabled(true);
                    spinnerQuantityCart.setEnabled(true);

                    btnUpdate.setEnabled(true);
                    btnClear.setEnabled(true);
                    btnConfirm.setEnabled(true);
                    btnDelete.setEnabled(true);

                    btnUpdate.setBackground(UIElements.Maroon);
                    btnClear.setBackground(UIElements.Maroon);
                    btnConfirm.setBackground(UIElements.Maroon);
                    btnDelete.setBackground(UIElements.Maroon);
                }
            }
        });

        // ===== Button Actions =====
        btnBack.addActionListener(e -> {
            dispose();
            new MenuFrame();
        });
        btnSearch.addActionListener(e -> searchProduct());

        // ===== NEW: Open SalesAnalyticsFrame =====
        btnAnalytics.addActionListener(e -> {
            dispose();
            new SalesAnalyticsFrame();
        });

        btnAdd.addActionListener(e -> {
            selectedProduct.setQuantity((int) spinnerQuantity.getValue());
            loadProductToCart(selectedProduct);
        });
        btnUpdate.addActionListener(e -> updateProductInCart(selectedProduct));
        btnDelete.addActionListener(e -> {
            if (cartModel.getRowCount() >= 1) {
                cartModel.removeRow(cartTable.getSelectedRow());
                lblProductName.setText("");
                spinnerQuantityCart.setValue(1);
                btnUpdate.setEnabled(false);
                btnDelete.setEnabled(false);
                btnUpdate.setBackground(UIElements.CustomGray);
                btnDelete.setBackground(UIElements.CustomGray);
                compute();
            }
        });
        btnClear.addActionListener(e -> {
            if (cartModel.getRowCount() >= 1) {
                cartModel.setRowCount(0);
                lblProductName.setText("");
                spinnerQuantityCart.setValue(1);
                btnUpdate.setEnabled(false);
                btnDelete.setEnabled(false);
                btnUpdate.setBackground(UIElements.CustomGray);
                btnDelete.setBackground(UIElements.CustomGray);
                compute();
            }
        });
        btnConfirm.addActionListener(e -> {
            doTransaction();
            cartModel.setRowCount(0);
            lblProductName.setText("");
            spinnerQuantityCart.setValue(1);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);
            btnUpdate.setBackground(UIElements.CustomGray);
            btnDelete.setBackground(UIElements.CustomGray);
        });

        setVisible(true);
    }

    // ===== Load Products =====
    private void loadProducts() {
        model.setRowCount(0);
        List<Product> products = productDAO.getAllProducts();

        for (Product p : products) {
            if (p.getIsActive() > 0 && p.getQuantity() > 0) {
                Category cat = categoryDAO.getCategoryById(p.getCategoryId());
                Brand brand = brandDAO.getBrandById(p.getBrandId());
                model.addRow(new Object[] {
                        p.getId(),
                        p.getName(),
                        cat,
                        brand,
                        currency.format(p.getPrice())
                });
            }
        }
    }

    private void loadProductToCart(Product p) {
        try {
            double price = p.getPrice();
            int quantity = p.getQuantity();
            double total = price * quantity;
            cartModel.addRow(new Object[] {
                    p.getId(),
                    p.getName(),
                    currency.format(price),
                    quantity,
                    currency.format(total)
            });
            compute();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateProductInCart(Product p) {
        try {
            p.setQuantity((int) spinnerQuantityCart.getValue());
            double price = p.getPrice();
            int quantity = p.getQuantity();
            double total = price * quantity;

            cartModel.removeRow(cartTable.getSelectedRow());
            cartModel.addRow(new Object[] {
                    p.getId(),
                    p.getName(),
                    currency.format(price),
                    quantity,
                    currency.format(total)
            });
            compute();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void compute() {
        try {
            finalSubtotal = 0.00;
            for (int i = 0; i < cartTable.getRowCount(); i++) {
                finalSubtotal += Double.parseDouble(
                        cartModel.getValueAt(i, 4).toString().replace("₱", "").replace(",", ""));
            }
            lblSubtotal.setText(currency.format(finalSubtotal));

            finalTaxRate = 0.12;
            finalTax = finalSubtotal * finalTaxRate;
            lblTax.setText(currency.format(finalTax));

            finalTotal = finalSubtotal + finalTax;
            lblTotal.setText(currency.format(finalTotal));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void doTransaction() {

        try {

            if (cartModel.getRowCount() < 1) {

                JOptionPane.showMessageDialog(this,
                        "Empty cart! Add products.");

                return;
            }

            compute();

            String[] options = { "Yes", "No" };

            int choice = JOptionPane.showOptionDialog(
                    this,
                    "Are you sure to do this transaction?",
                    "Transaction Confirmation",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[1]);

            if (choice == 0) {

                // =========================
                // CREATE ORDER
                // =========================
                Order newOrder = new Order();

                newOrder.setTransactionNumber(
                        "TXN-" + UUID.randomUUID()
                                .toString()
                                .substring(0, 8)
                                .toUpperCase());

                newOrder.setUserId(loggedInUserId);

                newOrder.setDatetime(
                        UIElements.dateTime.format(new Date()));

                newOrder.setSubtotal(finalSubtotal);

                newOrder.setTax(finalTax);

                newOrder.setTotal(finalTotal);

                // =========================
                // SAVE ORDER
                // =========================
                int orderId = orderDAO.addOrder(newOrder);

                if (orderId != -1) {

                    // =========================
                    // SAVE SALE ITEMS
                    // =========================
                    for (int i = 0; i < cartModel.getRowCount(); i++) {

                        double itemPrice = Double.parseDouble(
                                cartModel.getValueAt(i, 2)
                                        .toString()
                                        .replace("₱", "")
                                        .replace(",", ""));

                        int itemQuantity = (int) cartModel.getValueAt(i, 3);

                        int productId = (int) cartModel.getValueAt(i, 0);

                        SaleItem item = new SaleItem();

                        item.setSaleId(orderId);

                        item.setUserId(loggedInUserId);

                        item.setProductId(productId);

                        item.setPrice(itemPrice);

                        item.setSubtotal(itemPrice * itemQuantity);

                        boolean itemSaved = saleItemDAO.addSaleItem(item);

                        // =========================
                        // UPDATE PRODUCT STOCK
                        // =========================
                        Product product = productDAO.getProductById(productId);

                        if (product != null) {

                            int newQty = product.getQuantity()
                                    - itemQuantity;

                            product.setQuantity(newQty);

                            productDAO.updateProduct(product);
                        }

                        if (!itemSaved) {

                            JOptionPane.showMessageDialog(this,
                                    "Failed saving sale items.");

                            return;
                        }
                    }

                    // =========================
                    // SUCCESS
                    // =========================
                    JOptionPane.showMessageDialog(this,
                            "Transaction successful!");

                    cartModel.setRowCount(0);

                    lblSubtotal.setText("₱0.00");
                    lblTax.setText("₱0.00");
                    lblTotal.setText("₱0.00");

                    loadProducts();

                } else {

                    JOptionPane.showMessageDialog(this,
                            "Failed to save order.");
                }
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());

            ex.printStackTrace();
        }
    }

    private void searchProduct() {
        String name = txtSearch.getText();
        String optionName = (String) cmbSearchBy.getSelectedItem();

        if (name != null && !name.isBlank()) {
            model.setRowCount(0);
            List<Product> products;

            if ("By brand".equals(optionName)) {
                Brand b = brandDAO.getBrandByName(name);
                products = (b != null) ? productDAO.searchProductByBrand(b.getId()) : new java.util.ArrayList<>();
            } else if ("By category".equals(optionName)) {
                Category c = categoryDAO.getCategoryByName(name);
                products = (c != null) ? productDAO.searchProductByCategory(c.getId()) : new java.util.ArrayList<>();
            } else {
                products = productDAO.searchProductByName(name);
            }

            if (products.isEmpty()) {
                JOptionPane.showMessageDialog(this, name + " is not found!");
                loadProducts();
            } else {
                for (Product p : products) {
                    if (p.getIsActive() > 0 && p.getQuantity() > 0) {
                        Category cat = categoryDAO.getCategoryById(p.getCategoryId());
                        Brand brand = brandDAO.getBrandById(p.getBrandId());
                        model.addRow(new Object[] {
                                p.getId(),
                                p.getName(),
                                cat,
                                brand,
                                currency.format(p.getPrice())
                        });
                    }
                }
            }
        }
    }
}