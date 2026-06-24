package src.ui.seller;

import src.dao.*;
import src.model.*;
import src.ui.MenuFrame;
import src.ui.UIElements;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;

import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.*;

public class ProductFrame extends JFrame {

    // ===== Components =====
    private JTable table;
    private DefaultTableModel model;

    private JTextField txtName, txtPrice, txtQty, searchField;
    private JComboBox<Category> cmbCategory;
    private JComboBox<Brand> cmbBrand;
    private JComboBox<String> cmbSearchOptions;
    private JLabel lblDate;

    private JButton btnUpdate;
    private JButton btnDelete;

    // ===== DAOs =====
    private ProductDAO productDAO = new ProductDAO();
    private CategoryDAO categoryDAO = new CategoryDAO();
    private BrandDAO brandDAO = new BrandDAO();

    private UIElements elements = new UIElements();

    public ProductFrame() {
        elements.loadFonts();
        setTitle("E-Commerce Product Management");
        setSize(1280, 720);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));

        // ==== Upper section: Buttons and Search ====
        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBackground(Color.WHITE);

        GridBagConstraints cons = new GridBagConstraints();
        cons.insets = new Insets(5, 5, 5, 5);
        cons.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Product Management Menu", SwingConstants.CENTER);
        title.setFont(elements.header2Font);
        title.setForeground(UIElements.Maroon);
        cons.gridx = 1;
        cons.gridy = 0;
        cons.gridwidth = 4;
        controls.add(title, cons);
        cons.gridwidth = 1;

        // ===== TOP CENTER BUTTONS =====
        JPanel topButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        topButtons.setBackground(Color.WHITE);

        JButton btnCategories = new JButton("Manage Categories");
        btnCategories.setFont(elements.bodyFontBold);
        btnCategories.setBackground(UIElements.Maroon);
        btnCategories.setForeground(Color.WHITE);

        JButton btnBrands = new JButton("Manage Brands");
        btnBrands.setFont(elements.bodyFontBold);
        btnBrands.setBackground(UIElements.Maroon);
        btnBrands.setForeground(Color.WHITE);

        JButton btnReports = new JButton("Manage Reports");
        btnReports.setFont(elements.bodyFontBold);
        btnReports.setBackground(UIElements.Maroon);
        btnReports.setForeground(Color.WHITE);

        JButton btnLogout = new JButton("Back");
        btnLogout.setFont(elements.bodyFontBold);
        btnLogout.setBackground(UIElements.Maroon);
        btnLogout.setForeground(Color.WHITE);

        topButtons.add(btnCategories);
        topButtons.add(btnBrands);
        topButtons.add(btnReports);
        topButtons.add(btnLogout);

        cons.gridx = 0;
        cons.gridy = 1;
        cons.gridwidth = 6;
        controls.add(topButtons, cons);
        cons.gridwidth = 1;

        // ==== Row 2 - Search ====
        JLabel searchLabel = new JLabel("Search product");
        searchLabel.setFont(elements.bodyFontBold);
        cons.gridx = 0;
        cons.gridy = 2;
        controls.add(searchLabel, cons);

        searchField = new JTextField(5);
        searchField.setFont(elements.bodyFont);
        searchField.setBackground(UIElements.CustomGray);
        cons.gridx = 1;
        cons.gridwidth = 2;
        cons.ipady = 5;
        controls.add(searchField, cons);

        String[] searchOptions = { "By name", "By brand", "By category" };
        cmbSearchOptions = new JComboBox<>(searchOptions);
        cmbSearchOptions.setFont(elements.bodyFont);
        cmbSearchOptions.setBackground(UIElements.CustomGray);
        cons.gridwidth = 1;
        cons.ipady = 0;
        cons.gridx = 3;
        controls.add(cmbSearchOptions, cons);

        JButton btnSearch = new JButton("Search");
        btnSearch.setFont(elements.bodyFontBold);
        btnSearch.setBackground(UIElements.Maroon);
        btnSearch.setForeground(Color.WHITE);
        cons.gridx = 4;
        controls.add(btnSearch, cons);

        JButton btnClear = new JButton("Clear");
        btnClear.setFont(elements.bodyFontBold);
        btnClear.setBackground(UIElements.Maroon);
        btnClear.setForeground(Color.WHITE);
        cons.ipadx = 80;
        cons.gridx = 5;
        controls.add(btnClear, cons);

        controls.setBorder(new EmptyBorder(20, 0, 10, 0));
        add(controls, BorderLayout.NORTH);

        // ===== Table Panel =====
        model = new DefaultTableModel(new String[] {
                "ID", "Name", "Category", "Brand", "Price", "Quantity", "Active", "Date Added" }, 0);
        table = new JTable(model);

        table.setRowHeight(30);
        table.setFont(elements.bodyFont);
        table.setGridColor(UIElements.CustomGray);
        table.setSelectionBackground(UIElements.LightRed);
        table.setSelectionForeground(UIElements.Maroon);

        TableColumn idColumn = table.getColumnModel().getColumn(0);
        idColumn.setPreferredWidth(40);
        idColumn.setMinWidth(40);
        idColumn.setMaxWidth(40);

        JTableHeader header = table.getTableHeader();
        header.setBackground(UIElements.Maroon);
        header.setForeground(Color.WHITE);
        header.setFont(elements.bodyFontBold);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 30));
        header.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));

        loadProducts();
        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(new EmptyBorder(10, 20, 10, 20));

        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));

        scrollPane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(180, 0, 0);
                trackColor = new Color(255, 230, 230);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(255, 230, 230));

                g2.fillRoundRect(
                        trackBounds.x + 2,
                        trackBounds.y,
                        trackBounds.width - 4,
                        trackBounds.height,
                        10,
                        10);

                g2.dispose();
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {

                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(180, 0, 0));

                g2.fillRoundRect(
                        thumbBounds.x + 2,
                        thumbBounds.y + 2,
                        thumbBounds.width - 4,
                        thumbBounds.height - 4,
                        10,
                        10);

                g2.dispose();
            }
        });

        add(scrollPane, BorderLayout.CENTER);

        // ===== Bottom: Form Panel =====
        JPanel form = new JPanel(new GridLayout(0, 4, 10, 10));
        form.setBackground(Color.WHITE);

        // Row 0
        JLabel lblModuleName = new JLabel("Manage products");
        lblModuleName.setFont(elements.header2Font);
        form.add(lblModuleName);
        form.add(Box.createGlue());
        form.add(Box.createGlue());
        form.add(Box.createGlue());

        // Row 1
        JLabel lblName = new JLabel("Name:");
        lblName.setFont(elements.bodyFontBold);
        form.add(lblName);

        txtName = new JTextField();
        txtName.setFont(elements.bodyFont);
        txtName.setForeground(Color.BLACK);
        form.add(txtName);

        JLabel lblCategory = new JLabel("Category:");
        lblCategory.setFont(elements.bodyFontBold);
        form.add(lblCategory);

        cmbCategory = new JComboBox<>();
        cmbCategory.setFont(elements.bodyFont);
        cmbCategory.setBackground(UIElements.CustomGray);

        JButton btnAddCategory = new JButton("+");
        btnAddCategory.setToolTipText("Add New Category");
        btnAddCategory.setBackground(UIElements.Maroon);
        btnAddCategory.setForeground(Color.WHITE);
        btnAddCategory.setFont(elements.bodyFontBold);

        JPanel catPanel = new JPanel(new BorderLayout());
        catPanel.add(cmbCategory, BorderLayout.CENTER);
        catPanel.add(btnAddCategory, BorderLayout.EAST);
        form.add(catPanel);

        // Row 2
        JLabel lblBrand = new JLabel("Brand:");
        lblBrand.setFont(elements.bodyFontBold);
        form.add(lblBrand);

        cmbBrand = new JComboBox<>();
        cmbBrand.setFont(elements.bodyFont);
        cmbBrand.setBackground(UIElements.CustomGray);

        JButton btnAddBrand = new JButton("+");
        btnAddBrand.setToolTipText("Add New Brand");
        btnAddBrand.setBackground(UIElements.Maroon);
        btnAddBrand.setForeground(Color.WHITE);
        btnAddBrand.setFont(elements.bodyFontBold);

        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.add(cmbBrand, BorderLayout.CENTER);
        brandPanel.add(btnAddBrand, BorderLayout.EAST);
        form.add(brandPanel);

        JLabel lblPrice = new JLabel("Price (PHP):");
        lblPrice.setFont(elements.bodyFontBold);
        form.add(lblPrice);

        txtPrice = new JTextField();
        txtPrice.setFont(elements.bodyFont);
        txtPrice.setForeground(Color.BLACK);
        form.add(txtPrice);

        // Row 3
        JLabel lblQuantity = new JLabel("Quantity:");
        lblQuantity.setFont(elements.bodyFontBold);
        form.add(lblQuantity);

        txtQty = new JTextField();
        txtQty.setFont(elements.bodyFont);
        txtQty.setForeground(Color.BLACK);
        form.add(txtQty);

        JLabel lblDateLabel = new JLabel("Date Added:");
        lblDateLabel.setFont(elements.bodyFontBold);
        form.add(lblDateLabel);

        lblDate = new JLabel("Select a product");
        lblDate.setFont(elements.bodyFont);
        form.add(lblDate);

        // Row 4 - Action Buttons
        JButton btnAdd = new JButton("Add");
        btnAdd.setBackground(UIElements.darkGreen);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(elements.bodyFontBold);
        form.add(btnAdd);

        btnUpdate = new JButton("Update");
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setFont(elements.bodyFontBold);
        form.add(btnUpdate);

        btnDelete = new JButton("Delete");
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFont(elements.bodyFontBold);
        form.add(btnDelete);

        JButton btnReset = new JButton("Reset");
        btnReset.setBackground(UIElements.Maroon);
        btnReset.setForeground(Color.WHITE);
        btnReset.setFont(elements.bodyFontBold);
        form.add(btnReset);

        btnUpdate.setBackground(UIElements.CustomGray);
        btnDelete.setBackground(UIElements.CustomGray);
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);

        form.setBorder(new EmptyBorder(30, 80, 30, 80));
        add(form, BorderLayout.SOUTH);

        // ===== Load Dropdowns =====
        loadDropdowns();

        // ===== Button Actions =====
        btnBrands.addActionListener(e -> {
            dispose();
            new BrandsFrame();
        });
        btnCategories.addActionListener(e -> {
            dispose();
            new CategoriesFrame();
        });
        btnReports.addActionListener(e -> {
            dispose();
            new SalesAnalyticsFrame();
        });
        btnLogout.addActionListener(e -> {
            dispose();
            new MenuFrame();
        });

        btnSearch.addActionListener(e -> searchProduct());
        btnClear.addActionListener(e -> {
            loadProducts();
            searchField.setText("");
            cmbSearchOptions.setSelectedItem("By name");
            btnUpdate.setBackground(UIElements.CustomGray);
            btnDelete.setBackground(UIElements.CustomGray);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);
        });

        btnAddCategory.addActionListener(e -> addNewCategory());
        btnAddBrand.addActionListener(e -> addNewBrand());

        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnReset.addActionListener(e -> {
            loadProducts();
            loadDropdowns();
            txtName.setText("");
            txtPrice.setText("");
            txtQty.setText("");
            lblDate.setText("Select a product");
            btnUpdate.setBackground(UIElements.CustomGray);
            btnDelete.setBackground(UIElements.CustomGray);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);
        });

        // ===== Table Click =====
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtName.setText(model.getValueAt(row, 1).toString());
                    cmbCategory.setSelectedItem(model.getValueAt(row, 2));
                    cmbBrand.setSelectedItem(model.getValueAt(row, 3));
                    txtPrice.setText(model.getValueAt(row, 4).toString().replace("₱", "").replace(",", ""));
                    txtQty.setText(model.getValueAt(row, 5).toString());
                    lblDate.setText(model.getValueAt(row, 7).toString());

                    btnUpdate.setBackground(UIElements.Maroon);
                    btnDelete.setBackground(UIElements.Maroon);
                    btnUpdate.setEnabled(true);
                    btnDelete.setEnabled(true);
                }
            }
        });

        setVisible(true);
    }

    // ===== Load Products =====
    private void loadProducts() {
        model.setRowCount(0);
        List<Product> products = productDAO.getAllProducts();
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.of("en", "PH"));

        for (Product p : products) {
            Category cat = categoryDAO.getCategoryById(p.getCategoryId());
            Brand brand = brandDAO.getBrandById(p.getBrandId());

            model.addRow(new Object[] {
                    p.getId(),
                    p.getName(),
                    cat,
                    brand,
                    currency.format(p.getPrice()),
                    p.getQuantity(),
                    p.getIsActive() == 1 ? "Yes" : "No",
                    p.getDateAdded()
            });
        }
    }

    // ===== Load Dropdowns =====
    private void loadDropdowns() {
        cmbCategory.removeAllItems();
        for (Category cat : categoryDAO.getAllCategories())
            cmbCategory.addItem(cat);

        cmbBrand.removeAllItems();
        for (Brand brand : brandDAO.getAllBrands())
            cmbBrand.addItem(brand);
    }

    // ===== Add Product =====
    private void addProduct() {
        try {
            Product p = new Product();
            p.setName(txtName.getText());
            p.setCategoryId(((Category) cmbCategory.getSelectedItem()).getId());
            p.setBrandId(((Brand) cmbBrand.getSelectedItem()).getId());
            p.setPrice(Double.parseDouble(txtPrice.getText()));
            p.setQuantity(Integer.parseInt(txtQty.getText()));
            p.setIsActive(1);
            p.setDateAdded(UIElements.dateTime.format(new Date()));

            String[] options = { "Yes", "No" };
            int choice = JOptionPane.showOptionDialog(this, "Are you sure to add this product?",
                    "Add Product Confirmation",
                    JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);

            if (choice == 0) {
                if (productDAO.addProduct(p)) {
                    JOptionPane.showMessageDialog(this, "Product added!");
                    loadProducts();
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // ===== Update Product =====
    private void updateProduct() {
        String[] options = { "Yes", "No" };
        int choice = JOptionPane.showOptionDialog(this, "Are you sure to update this product?", "Update Confirmation",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);

        if (choice == 0) {
            int row = table.getSelectedRow();
            if (row >= 0) {
                try {
                    Product p = new Product();
                    p.setId((int) model.getValueAt(row, 0));
                    p.setName(txtName.getText());
                    p.setCategoryId(((Category) cmbCategory.getSelectedItem()).getId());
                    p.setBrandId(((Brand) cmbBrand.getSelectedItem()).getId());
                    p.setPrice(Double.parseDouble(txtPrice.getText()));
                    p.setQuantity(Integer.parseInt(txtQty.getText()));
                    p.setIsActive(1);
                    p.setDateAdded(lblDate.getText());

                    if (productDAO.updateProduct(p)) {
                        JOptionPane.showMessageDialog(this, "Product updated!");
                        loadProducts();
                        btnUpdate.setBackground(UIElements.CustomGray);
                        btnDelete.setBackground(UIElements.CustomGray);
                        btnUpdate.setEnabled(false);
                        btnDelete.setEnabled(false);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            }
        }
    }

    // ===== Delete Product =====
    private void deleteProduct() {
        String[] options = { "Yes", "No" };
        int choice = JOptionPane.showOptionDialog(this, "Are you sure to delete this product?", "Delete Confirmation",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);

        if (choice == 0) {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                if (productDAO.deleteProduct(id)) {
                    JOptionPane.showMessageDialog(this, "Product deleted!");
                    loadProducts();
                    btnUpdate.setBackground(UIElements.CustomGray);
                    btnDelete.setBackground(UIElements.CustomGray);
                    btnUpdate.setEnabled(false);
                    btnDelete.setEnabled(false);
                }
            }
        }
    }

    // ===== Add New Category / Brand =====
    private void addNewCategory() {
        String name = JOptionPane.showInputDialog(this, "Enter new category:");
        if (name != null && !name.isBlank()) {
            if (categoryDAO.addCategory(new Category(0, name, ""))) {
                JOptionPane.showMessageDialog(this, "Category added!");
                loadDropdowns();
            }
        }
    }

    private void addNewBrand() {
        String name = JOptionPane.showInputDialog(this, "Enter new brand:");
        if (name != null && !name.isBlank()) {
            if (brandDAO.addBrand(new Brand(0, name, ""))) {
                JOptionPane.showMessageDialog(this, "Brand added!");
                loadDropdowns();
            }
        }
    }

    // ===== Search Product =====
    private void searchProduct() {
        String name = searchField.getText();
        String optionName = (String) cmbSearchOptions.getSelectedItem();

        if (name != null && !name.isBlank()) {
            model.setRowCount(0);
            List<Product> products;

            if ("By brand".equals(optionName)) {
                Brand b = brandDAO.getBrandByName(name);
                products = (b != null) ? productDAO.searchProductByBrand(b.getId()) : new ArrayList<>();
            } else if ("By category".equals(optionName)) {
                Category c = categoryDAO.getCategoryByName(name);
                products = (c != null) ? productDAO.searchProductByCategory(c.getId()) : new ArrayList<>();
            } else {
                products = productDAO.searchProductByName(name);
            }

            if (products.isEmpty()) {
                JOptionPane.showMessageDialog(this, name + " is not found!");
                loadProducts();
            } else {
                NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.of("en", "PH"));
                for (Product p : products) {
                    Category cat = categoryDAO.getCategoryById(p.getCategoryId());
                    Brand brand = brandDAO.getBrandById(p.getBrandId());
                    model.addRow(new Object[] {
                            p.getId(),
                            p.getName(),
                            cat,
                            brand,
                            currency.format(p.getPrice()),
                            p.getQuantity(),
                            p.getIsActive() == 1 ? "Yes" : "No",
                            p.getDateAdded()
                    });
                }
            }
        }
    }
}