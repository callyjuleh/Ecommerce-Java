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

public class BrandsFrame extends JFrame {
    
    // ==== Components =====
    private JTable table;
    private DefaultTableModel model;

    private JTextField txtBrand;
    private JTextField descField;

    private JButton btnUpdate;
    private JButton btnDelete;

    // ==== DAOs ====
    private BrandDAO brandDAO = new BrandDAO();
    private ProductDAO productDAO = new ProductDAO();

    private UIElements elements = new UIElements();

    public BrandsFrame() {
        elements.loadFonts();
        setTitle("Manage Brands");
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

        topGBC.gridx = 0; topGBC.gridy = 0;
        topGBC.weightx = 0;
        topGBC.anchor = GridBagConstraints.WEST;
        topPanel.add(btnBack, topGBC);

        // Title
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        centerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Brands");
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
        model = new DefaultTableModel(new String[]{
                "ID", "Name", "Description"}, 0);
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

        TableColumn idColumn = table.getColumnModel().getColumn(0);
        idColumn.setPreferredWidth(40);
        idColumn.setMinWidth(40);
        idColumn.setMaxWidth(40);

        loadBrands();
        add(new JScrollPane(table), BorderLayout.CENTER);
    

        // ==== Bottom Panel: Action Buttons ====
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridBagLayout());
        GridBagConstraints bottomGBC = new GridBagConstraints();
        bottomGBC.insets = new Insets(5, 5, 5, 5); 
        bottomGBC.fill = GridBagConstraints.HORIZONTAL;

        // Row 1
        bottomGBC.ipadx = 100; bottomGBC.ipady = 10;
        bottomGBC.gridx = 0; bottomGBC.gridy = 0;
        JLabel categoryLabel = new JLabel("Brand name:");
        categoryLabel.setFont(elements.bodyFontBold);
        categoryLabel.setForeground(Color.BLACK);
        bottomPanel.add(categoryLabel, bottomGBC);

        bottomGBC.gridx = 1;
        bottomGBC.gridwidth = 2;
        txtBrand = new JTextField();
        txtBrand.setFont(elements.bodyFont);
        txtBrand.setBackground(Color.WHITE);
        bottomPanel.add(txtBrand, bottomGBC);

        // Row 2
        JLabel descLabel = new JLabel("Description: ");
        descLabel.setFont(elements.bodyFontBold);
        bottomGBC.gridx = 0; bottomGBC.gridy = 1;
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
        bottomGBC.gridwidth = 1; bottomGBC.gridheight = 0;
        bottomGBC.gridx = 0; bottomGBC.gridy = 2;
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
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(bottomPanel, BorderLayout.SOUTH);


        // ===== Button Actions =====
        btnBack.addActionListener(e -> {
                dispose(); new ProductFrame();
            }
        );
        btnAdd.addActionListener(e -> addBrand());
        btnUpdate.addActionListener(e -> updateBrand());
        btnDelete.addActionListener(e -> deleteBrand());


        // ===== Table Click =====
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtBrand.setText(model.getValueAt(row, 1).toString());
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

    // ===== Load Brands =====
    private void loadBrands() {
        model.setRowCount(0);
        List<Brand> brands = brandDAO.getAllBrands();

        for (Brand myBrand : brands) {
            model.addRow(new Object[]{
                myBrand.getId(),
                myBrand.getName(),  
                myBrand.getDescription(),
            });
        }
    }

    private void addBrand() {
        try {
            String name = txtBrand.getText();
            String description = descField.getText();
            
            if (name != null && !name.isBlank()) {
                Brand myBrand = new Brand();
                myBrand.setName(name);
                myBrand.setDescription(description);

                String[] options = {"Yes", "No"};
                int choice = JOptionPane.showOptionDialog(this, "Are you sure to add this Brand?", "Add Confirmation", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);
            
                if (choice == 0) {
                    if (brandDAO.addBrand(myBrand)) {
                        JOptionPane.showMessageDialog(this,  "Brand " + myBrand.getName() + " added!");
                        loadBrands();
                    }
                }
            }
            else {
                JOptionPane.showMessageDialog(this, "Please enter a Brand name!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateBrand() {
        String[] options = {"Yes", "No"};
        int choice = JOptionPane.showOptionDialog(this, "Are you sure to update the name of this Brand?", "Update Confirmation", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);

        if (choice == 0) {
            int row = table.getSelectedRow();
            if (row >= 0) {
                try {
                    Brand myBrand = new Brand();
                    myBrand.setId((int) model.getValueAt(row, 0));
                    myBrand.setName(txtBrand.getText());
                    myBrand.setDescription(descField.getText());

                    if (brandDAO.updateBrand(myBrand)) {
                        JOptionPane.showMessageDialog(this, "Brand updated!");
                        loadBrands();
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

    private void deleteBrand() {
        String[] options = {"Yes", "No"};
        int choice = JOptionPane.showOptionDialog(this, "Are you sure to delete this Brand?", "Delete Confirmation", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[1]);
        
        if (choice == 0) {
            int row = table.getSelectedRow();
            if(row >= 0) {
                int id = (int)model.getValueAt(row, 0);

                boolean toUpdate = true;
                List<Product> products = productDAO.getAllProducts();

                for (Product p : products) {
                    Brand myBrand = brandDAO.getBrandById(p.getBrandId());
                    if (id == myBrand.getId()) 
                        toUpdate = false;
                }

                if (toUpdate == true) {
                    if (brandDAO.deleteBrand(id)) {
                        JOptionPane.showMessageDialog(this, "Brand deleted!");
                        loadBrands();
                        btnUpdate.setEnabled(false);
                        btnDelete.setEnabled(false);
                        btnUpdate.setBackground(UIElements.CustomGray);
                        btnDelete.setBackground(UIElements.CustomGray);
                    }
                }
                else {
                    JOptionPane.showMessageDialog(this, "You may not remove this Brand as there are products still associated with it!");
                }
            }
        }  
    }
}
