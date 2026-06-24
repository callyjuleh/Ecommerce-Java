package src.ui.seller;

import src.dao.*;
import src.model.*;
import src.ui.UIElements;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class CategoriesFrame extends JFrame {

    // ==== Components =====
    private JTable table;
    private DefaultTableModel model;

    private JTextField txtCategory;
    private JTextField descField;

    private JButton btnUpdate;
    private JButton btnDelete;

    // ==== DAOs ====
    private CategoryDAO categoryDAO = new CategoryDAO();
    private ProductDAO productDAO = new ProductDAO();

    private UIElements elements = new UIElements();

    public CategoriesFrame() {
        elements.loadFonts();
        setTitle("Manage Categories");
        setSize(1000, 600);
        setLayout(new BorderLayout(5, 5));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ===== Top Panel ======
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        GridBagConstraints topGBC = new GridBagConstraints();
        topGBC.insets = new Insets(5, 5, 5, 5);
        topGBC.fill = GridBagConstraints.NONE;

        JButton btnBack = new JButton("Back");
        btnBack.setFont(elements.bodyFontBold);
        btnBack.setBackground(UIElements.Maroon);
        btnBack.setForeground(Color.WHITE);

        topGBC.gridx = 0;
        topGBC.gridy = 0;
        topGBC.weightx = 0;
        topGBC.anchor = GridBagConstraints.WEST;
        topPanel.add(btnBack, topGBC);

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        centerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Categories");
        titleLabel.setFont(elements.header2Font);
        titleLabel.setForeground(UIElements.Maroon);
        centerPanel.add(titleLabel);

        topGBC.gridx = 1;
        topGBC.weightx = 1;
        topGBC.anchor = GridBagConstraints.CENTER;
        topPanel.add(centerPanel, topGBC);

        topGBC.gridx = 2;
        topGBC.weightx = 0;
        topPanel.add(Box.createHorizontalStrut(btnBack.getPreferredSize().width), topGBC);

        add(topPanel, BorderLayout.NORTH);

        // ===== Table Panel =====
        model = new DefaultTableModel(new String[] {
                "ID", "Name", "Description" }, 0);
        table = new JTable(model);

        table.setRowHeight(30);
        table.setFont(elements.bodyFont);
        table.setGridColor(UIElements.CustomGray);
        table.setSelectionBackground(UIElements.LightRed); // background
        table.setSelectionForeground(UIElements.Maroon); // text color

        JTableHeader header = new JTableHeader();
        header = table.getTableHeader();
        header.setBackground(UIElements.Maroon);
        header.setForeground(Color.WHITE);
        header.setFont(elements.bodyFontBold);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 30));
        header.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));

        TableColumn idColumn = table.getColumnModel().getColumn(0);
        idColumn.setPreferredWidth(40);
        idColumn.setMinWidth(40);
        idColumn.setMaxWidth(40);

        loadCategories();
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ==== Bottom Panel: Action Buttons ====
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridBagLayout());
        GridBagConstraints bottomGBC = new GridBagConstraints();
        bottomGBC.insets = new Insets(5, 5, 5, 5);
        bottomGBC.fill = GridBagConstraints.HORIZONTAL;

        // Row 1
        bottomGBC.ipadx = 100;
        bottomGBC.ipady = 10;
        bottomGBC.gridx = 0;
        bottomGBC.gridy = 0;
        JLabel categoryLabel = new JLabel("Category name:");
        categoryLabel.setFont(elements.bodyFontBold);
        categoryLabel.setForeground(Color.BLACK);
        bottomPanel.add(categoryLabel, bottomGBC);

        bottomGBC.gridx = 1;
        bottomGBC.gridwidth = 2;
        txtCategory = new JTextField();
        txtCategory.setFont(elements.bodyFont);
        txtCategory.setBackground(Color.WHITE);
        bottomPanel.add(txtCategory, bottomGBC);

        // Row 2
        JLabel descLabel = new JLabel("Description: ");
        descLabel.setFont(elements.bodyFontBold);
        bottomGBC.gridx = 0;
        bottomGBC.gridy = 1;
        bottomPanel.add(descLabel, bottomGBC);

        descField = new JTextField();
        descField.setBackground(Color.WHITE);
        descField.setFont(elements.bodyFont);
        bottomGBC.gridwidth = 2;
        bottomGBC.gridx = 1;
        bottomPanel.add(descField, bottomGBC);

        // Row 3
        JButton btnAdd = new JButton("Add");
        btnAdd.setFont(elements.bodyFontBold);
        btnAdd.setBackground(UIElements.Maroon);
        btnAdd.setForeground(Color.WHITE);
        bottomGBC.gridwidth = 1;
        bottomGBC.gridheight = 0;
        bottomGBC.gridx = 0;
        bottomGBC.gridy = 2;
        bottomPanel.add(btnAdd, bottomGBC);

        btnUpdate = new JButton("Update");
        btnUpdate.setFont(elements.bodyFontBold);
        btnUpdate.setBackground(UIElements.CustomGray);
        btnUpdate.setForeground(Color.WHITE);
        bottomGBC.gridx = 1;
        bottomPanel.add(btnUpdate, bottomGBC);
        btnUpdate.setEnabled(false);

        btnDelete = new JButton("Delete");
        btnDelete.setFont(elements.bodyFontBold);
        btnDelete.setBackground(UIElements.CustomGray);
        btnDelete.setForeground(Color.WHITE);
        bottomGBC.gridx = 2;
        bottomPanel.add(btnDelete, bottomGBC);
        btnDelete.setEnabled(false);

        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(new EmptyBorder(15, 10, 15, 10));
        add(bottomPanel, BorderLayout.SOUTH);

        // ===== Button Actions =====
        btnBack.addActionListener(e -> {
            dispose();
            new ProductFrame();
        });
        btnAdd.addActionListener(e -> addCategory());
        btnUpdate.addActionListener(e -> updateCategory());
        btnDelete.addActionListener(e -> deleteCategory());

        // ===== Table Click =====
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtCategory.setText(model.getValueAt(row, 1).toString());
                    descField.setText(model.getValueAt(row, 2).toString());

                    btnUpdate.setEnabled(true);
                    btnDelete.setEnabled(true);
                    btnUpdate.setBackground(UIElements.Maroon);
                    btnDelete.setBackground(UIElements.Maroon);
                }
            }
        });
        setVisible(true);
    }

    // ===== Load Categories =====
    private void loadCategories() {
        model.setRowCount(0);
        List<Category> categories = categoryDAO.getAllCategories();

        for (Category cat : categories) {
            model.addRow(new Object[] {
                    cat.getId(),
                    cat.getName(),
                    cat.getDescription(),
            });
        }
    }

    private void addCategory() {
        try {
            String name = txtCategory.getText();
            String description = descField.getText();

            if (name != null && !name.isBlank()) {
                Category cat = new Category();
                cat.setName(name);
                cat.setDescription(description);

                String[] options = { "Yes", "No" };
                int choice = JOptionPane.showOptionDialog(this, "Are you sure to add this category?",
                        "Add Confirmation", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                        options, options[1]);

                if (choice == 0) {
                    if (categoryDAO.addCategory(cat)) {
                        JOptionPane.showMessageDialog(this, "Category " + cat.getName() + " added!");
                        loadCategories();
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please enter a Category name!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateCategory() {
        String[] options = { "Yes", "No" };
        int choice = JOptionPane.showOptionDialog(this, "Are you sure to update the name of this category?",
                "Update Confirmation", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options,
                options[1]);

        if (choice == 0) {
            int row = table.getSelectedRow();
            if (row >= 0) {
                try {
                    Category cat = new Category();
                    cat.setId((int) model.getValueAt(row, 0));
                    cat.setName(txtCategory.getText());
                    cat.setDescription(descField.getText());

                    if (categoryDAO.updateCategory(cat)) {
                        JOptionPane.showMessageDialog(this, "Category updated!");
                        loadCategories();
                        btnUpdate.setEnabled(false);
                        btnDelete.setEnabled(false);
                        btnUpdate.setBackground(UIElements.CustomGray);
                        btnDelete.setBackground(UIElements.CustomGray);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            }
        }
    }

    private void deleteCategory() {
        String[] options = { "Yes", "No" };
        int choice = JOptionPane.showOptionDialog(this, "Are you sure to delete this category?", "Delete Confirmation",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);

        if (choice == 0) {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);

                boolean toUpdate = true;
                List<Product> products = productDAO.getAllProducts();

                for (Product p : products) {
                    Category cat = categoryDAO.getCategoryById(p.getCategoryId());
                    if (id == cat.getId())
                        toUpdate = false;
                }

                if (toUpdate == true) {
                    if (categoryDAO.deleteCategory(id)) {
                        JOptionPane.showMessageDialog(this, "Category deleted!");
                        loadCategories();
                        btnUpdate.setEnabled(false);
                        btnDelete.setEnabled(false);
                        btnUpdate.setBackground(UIElements.CustomGray);
                        btnDelete.setBackground(UIElements.CustomGray);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                            "You may not remove this category as there are products still associated with it!");
                }
            }
        }
    }
}
