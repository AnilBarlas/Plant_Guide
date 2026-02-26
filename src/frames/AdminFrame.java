package frames;

import java.awt.*;   
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;

import file.File;
import plants.Plant;
import plants.NonVascularPlant;
import plants.VascularPlant;
import users.Admin;
import users.RegularUser;
import users.User;

public class AdminFrame {

	private JFrame frame;
    private JTable plantsTable;
    private JTable usersTable;
    private JTextField searchPlantField;
    private JTextField searchUserField;
    public Admin admin;

    public AdminFrame(Admin user) {
        initialize(user);
        centerFrame();
        loadData();
    }

    private void initialize(Admin admin) {
        this.admin = admin;
        frame = new JFrame("Admin Panel");
        frame.setSize(891, 781);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setLayout(new BorderLayout());
        frame.setVisible(true);
        
        JPanel plantsPanel = new JPanel(new BorderLayout());
        plantsPanel.setBorder(BorderFactory.createTitledBorder("Plants Management"));

        JPanel plantsButtonPanel = new JPanel(new FlowLayout());
        JButton btnAddPlant = new JButton("Add");
        JButton btnUpdatePlant = new JButton("Update");
        JButton btnDeletePlant = new JButton("Delete");
        JButton btnRefreshPlants = new JButton("Refresh");
        
        searchPlantField = new JTextField();
        plantsButtonPanel.add(searchPlantField);
        searchPlantField.setColumns(10);
        JButton btnSearchPlants = new JButton("Search");
        
        plantsButtonPanel.add(btnSearchPlants);
        
        JButton detailsButton = new JButton("View Details");
 
        plantsButtonPanel.add(detailsButton);
        plantsButtonPanel.add(btnAddPlant);
        plantsButtonPanel.add(btnUpdatePlant);
        plantsButtonPanel.add(btnDeletePlant);
        
        JButton btnSelectedPlantPrint = new JButton("Selected Print");
        plantsButtonPanel.add(btnSelectedPlantPrint);
        
        JButton btnPlantAllPrint = new JButton("Print All");
        plantsButtonPanel.add(btnPlantAllPrint);
        plantsButtonPanel.add(btnRefreshPlants);

        plantsTable = new JTable();
        JScrollPane plantsScrollPane = new JScrollPane(plantsTable);

        plantsPanel.add(plantsButtonPanel, BorderLayout.NORTH);
        plantsPanel.add(plantsScrollPane, BorderLayout.CENTER);

        JPanel usersPanel = new JPanel(new BorderLayout());
        usersPanel.setBorder(BorderFactory.createTitledBorder("Users Management"));

        JPanel btn = new JPanel(new FlowLayout());
        JButton btnAddUser = new JButton("Add");
        JButton btnDeleteUser = new JButton("Delete");
        JButton btnRefreshUsers = new JButton("Refresh");
        
        searchUserField = new JTextField();
        btn.add(searchUserField);
        searchUserField.setColumns(10);
        JButton btnSearchUsers = new JButton("Search");
        
        btn.add(btnSearchUsers);
        btn.add(btnAddUser);
        
        JButton btnUpdateUser = new JButton("Update");
        btn.add(btnUpdateUser);
        btn.add(btnDeleteUser);
        
        JButton btnUserAllPrint = new JButton("Print All");
        btn.add(btnUserAllPrint);
        btn.add(btnRefreshUsers);

        usersTable = new JTable();
        JScrollPane usersScrollPane = new JScrollPane(usersTable);

        usersPanel.add(btn, BorderLayout.NORTH);
        usersPanel.add(usersScrollPane, BorderLayout.CENTER);

        JPanel mainPanel = new JPanel(new GridLayout(2, 1));
        mainPanel.add(plantsPanel);
        mainPanel.add(usersPanel);

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            frame.dispose();
            new LoginFrame();
        });

        frame.getContentPane().add(mainPanel, BorderLayout.CENTER);
        frame.getContentPane().add(btnLogout, BorderLayout.SOUTH);

        btnSearchPlants.addActionListener(e -> searchPlant(searchPlantField.getText().trim()));
        btnSearchUsers.addActionListener(e -> {
            try {
                searchUser(searchUserField.getText().trim());
            } catch (SQLException e1) {
                e1.printStackTrace();
            }
        });
        
        detailsButton.addActionListener(e -> showPlantDetails());
        btnRefreshPlants.addActionListener(e -> loadPlantsData());
        btnRefreshUsers.addActionListener(e -> loadUsersData());
        
        btnAddPlant.addActionListener(e -> addPlant());
        btnUpdatePlant.addActionListener(e -> updatePlant());
        btnDeletePlant.addActionListener(e -> deletePlant());
        
        btnAddUser.addActionListener(e -> addUser());
        btnSelectedPlantPrint.addActionListener(e -> updateUser());
        btnUpdateUser.addActionListener(e -> updateUser());
        btnDeleteUser.addActionListener(e -> deleteUser());
        
        btnSelectedPlantPrint.addActionListener(e -> printSelectedPlant());
        btnPlantAllPrint.addActionListener(e -> printAllPlants());
        btnUserAllPrint.addActionListener(e -> printAllUsers());
    }

    private void centerFrame() {
        frame.setLocationRelativeTo(null);
    }

    private void loadData() {
        loadPlantsData();
        loadUsersData();
    }

    private void loadPlantsData() {
        try {
            List<Plant> plants = admin.viewAllPlants();
            DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Name", "Scientific Name", "Type", "Water Needs", "Endangered"}, 0);
            
            for (Plant plant : plants) {
                String type = plant instanceof VascularPlant ? "Vascular" : "NonVascular";
                model.addRow(new Object[]{
                    plant.getName(),
                    plant.getScientificName(),
                    type,
                    plant.getWaterNeeds(),
                    plant.isEndangered() ? "Yes" : "No"
                });
            }
            plantsTable.setModel(model);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error loading plants: " + e.getMessage());
        }
    }
    
    private void showPlantDetails() {
        int selectedRow = plantsTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(null, 
                "Please select a plant first by clicking on a row", 
                "No Plant Selected", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            String plantName = plantsTable.getValueAt(selectedRow, 0).toString();
            String plantScientificName = plantsTable.getValueAt(selectedRow, 1).toString();
            String plantType = plantsTable.getValueAt(selectedRow, 2).toString();
            
            Plant selectedPlant = admin.getPlant(plantName, plantScientificName);
            
            if (selectedPlant != null) {
                String details;
                
                if ("Vascular".equalsIgnoreCase(plantType)) {
                    VascularPlant vascularPlant = (VascularPlant) selectedPlant;
                    details = String.format(
                        "Vascular Plant Details:\n" +
                        "Name: %s\nScientific Name: %s\n" +
                        "Water Needs: %s\nEndangered: %s\n" +
                        "Has Flowers: %s\nHas Seeds: %s\n" +
                        "Reproduces by Spores: %s\n" +
                        "General Info: %s",
                        vascularPlant.getName(),
                        vascularPlant.getScientificName(),
                        vascularPlant.getWaterNeeds(),
                        vascularPlant.isEndangered() ? "Yes" : "No",
                        vascularPlant.isHasFlowers() ? "Yes" : "No",
                        vascularPlant.isHasSeeds() ? "Yes" : "No",
                        vascularPlant.isReproducesBySpores() ? "Yes" : "No",
                        vascularPlant.getGeneralInfo()
                    );
                } else {
                    NonVascularPlant nonVascularPlant = (NonVascularPlant) selectedPlant;
                    details = String.format(
                        "Non-Vascular Plant Details:\n" +
                        "Name: %s\nScientific Name: %s\n" +
                        "Water Needs: %s\nEndangered: %s\n" +
                        "Has Flowers: %s\nReproduces by Spores: %s\n" +
                        "General Info: %s",
                        nonVascularPlant.getName(),
                        nonVascularPlant.getScientificName(),
                        nonVascularPlant.getWaterNeeds(),
                        nonVascularPlant.isEndangered() ? "Yes" : "No",
                        nonVascularPlant.isHasFlowers() ? "Yes" : "No",
                        nonVascularPlant.isReproducesBySpores() ? "Yes" : "No",
                        nonVascularPlant.getGeneralInfo()
                    );
                }
                
                JTextArea textArea = new JTextArea(details);
                textArea.setEditable(false);
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);
                textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(600, 400));
                
                JOptionPane.showMessageDialog(null, scrollPane, 
                    "Plant Details: " + selectedPlant.getName(), JOptionPane.PLAIN_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null,
                    "Could not load plant details.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null,
                "Error loading plant details:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (ClassCastException ex) {
            JOptionPane.showMessageDialog(null,
                "Error: Plant type mismatch",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadUsersData() {
        try {
            List<User> users = admin.viewAllUsers();
            DefaultTableModel model = new DefaultTableModel(new Object[]{"Name", "Surname", "Type"}, 0);
            for (User user : users) {
                String type = user instanceof Admin ? "Admin" : "Regular User";
                model.addRow(new Object[]{user.getName(), user.getSurname(), type});
            }
            usersTable.setModel(model);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Error loading users: " + e.getMessage());
        }
    }
    
    private void printSelectedPlant() {
        int selectedRow = plantsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a plant to print");
            return;
        }

        try {
            String plantName = (String) plantsTable.getValueAt(selectedRow, 0);
            String plantScientificName = plantsTable.getValueAt(selectedRow, 1).toString();
            
            Plant plant = admin.getPlant(plantName, plantScientificName);
            if (plant == null) {
                JOptionPane.showMessageDialog(frame, "Plant not found!");
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Plant Details");
            fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
            fileChooser.setSelectedFile(new java.io.File(plantName + "_details.txt"));
            
            int userSelection = fileChooser.showSaveDialog(frame);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.toLowerCase().endsWith(".txt")) {
                    filePath += ".txt";
                }
                
                File.writeSelectedPlant(plant, filePath);
                JOptionPane.showMessageDialog(frame, 
                    "Plant details saved to:\n" + filePath, 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, 
                "Error printing plant: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printAllPlants() {
        try {
            List<Plant> plants = admin.viewAllPlants();
            if (plants.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "No plants to print");
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save All Plants");
            fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
            fileChooser.setSelectedFile(new java.io.File("all_plants.txt"));
            
            int userSelection = fileChooser.showSaveDialog(frame);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.toLowerCase().endsWith(".txt")) {
                    filePath += ".txt";
                }
                
                File.writePlants(plants, filePath);
                JOptionPane.showMessageDialog(frame, 
                    "All plants saved to:\n" + filePath, 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, 
                "Error printing plants: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printAllUsers() {
        try {
            List<User> users = admin.viewAllUsers();
            if (users.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "No users to print");
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save All Users");
            fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
            fileChooser.setSelectedFile(new java.io.File("all_users.txt"));
            
            int userSelection = fileChooser.showSaveDialog(frame);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.toLowerCase().endsWith(".txt")) {
                    filePath += ".txt";
                }
                
                File.writeUsers(users, filePath);
                JOptionPane.showMessageDialog(frame, 
                    "All users saved to:\n" + filePath, 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, 
                "Error printing users: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchPlant(String keyword) {
        if (keyword.isEmpty()) {
            loadPlantsData(); 
            return;
        }
        
        try {
            List<Plant> plants = admin.searchPlants(keyword);
            
            DefaultTableModel model = (DefaultTableModel) plantsTable.getModel();
            model.setRowCount(0);
            
            for (Plant plant : plants) {
                boolean isVascular = plant instanceof VascularPlant;
                model.addRow(new Object[]{
                    plant.getName(),
                    plant.getScientificName(),
                    isVascular ? "Vascular" : "NonVascular",
                    plant.getWaterNeeds(),
                    plant.isEndangered() ? "Yes" : "No"
                });
            }
            
            if (plants.isEmpty()) {
                JOptionPane.showMessageDialog(frame, 
                    "No plants found for: " + keyword, 
                    "No Results", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadPlantsData(); 
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame,
                "Search error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void searchUser(String keyword) throws SQLException {
        if (keyword.isEmpty()) {
            loadUsersData(); 
            return;
        }
        
        try {
            List<User> users = admin.searchUsers(keyword);
            
            DefaultTableModel model = (DefaultTableModel) usersTable.getModel();
            model.setRowCount(0);
            
            for (User user : users) {
                boolean isAdmin = user instanceof Admin;
                model.addRow(new Object[]{
                    user.getName(),
                    user.getSurname(),
                    isAdmin ? "Admin" : "Regular User"
                });
            }
            
            if (users.isEmpty()) {
                JOptionPane.showMessageDialog(frame, 
                    "No user found for: " + keyword, 
                    "No Results", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadUsersData(); 
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame,
                "Search error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void addPlant() {
        JDialog addDialog = new JDialog(frame, "Add New Plant", true);
        addDialog.getContentPane().setLayout(new BorderLayout());
        
        JPanel inputPanel = new JPanel(new GridLayout(0, 2));
        
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Vascular", "NonVascular"});
        JTextField nameField = new JTextField();
        JTextField sciNameField = new JTextField();
        JTextField waterNeedsField = new JTextField();
        JCheckBox hasFlowersCheck = new JCheckBox();
        JCheckBox isEndangeredCheck = new JCheckBox();
        JTextField generalInfoField = new JTextField();
        JCheckBox hasSeedsCheck = new JCheckBox("Has Seeds");
        JCheckBox reproducesBySporesCheck = new JCheckBox("Reproduces by Spores");
        
        typeCombo.addActionListener(e -> {
            String type = (String)typeCombo.getSelectedItem();
            if ("Vascular".equals(type)) {
                hasSeedsCheck.setVisible(true);
                reproducesBySporesCheck.setVisible(true);
            } else {
                hasSeedsCheck.setVisible(false);
                reproducesBySporesCheck.setVisible(false);
            }
        });
        
        hasSeedsCheck.addActionListener(e -> {
            if (hasSeedsCheck.isSelected()) {
                reproducesBySporesCheck.setSelected(false);
            }
        });
        
        reproducesBySporesCheck.addActionListener(e -> {
            if (reproducesBySporesCheck.isSelected()) {
                hasSeedsCheck.setSelected(false);
            }
        });
        
        inputPanel.add(new JLabel("Plant Type:"));
        inputPanel.add(typeCombo);
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Scientific Name:"));
        inputPanel.add(sciNameField);
        inputPanel.add(new JLabel("Water Needs:"));
        inputPanel.add(waterNeedsField);
        inputPanel.add(new JLabel("Has Flowers:"));
        inputPanel.add(hasFlowersCheck);
        inputPanel.add(new JLabel("Is Endangered:"));
        inputPanel.add(isEndangeredCheck);
        inputPanel.add(new JLabel("General Info:"));
        inputPanel.add(generalInfoField);
        inputPanel.add(hasSeedsCheck);
        inputPanel.add(reproducesBySporesCheck);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton saveButton = new JButton("Save");
        buttonPanel.add(saveButton);
        
        addDialog.getContentPane().add(inputPanel, BorderLayout.CENTER);
        addDialog.getContentPane().add(buttonPanel, BorderLayout.SOUTH);
        
        saveButton.addActionListener(e -> {
            try {
                String type = (String)typeCombo.getSelectedItem();
                Plant newPlant;
                
                if ("Vascular".equals(type)) {
                    newPlant = new VascularPlant(nameField.getText(), sciNameField.getText(),
                            hasFlowersCheck.isSelected(), waterNeedsField.getText(),
                            isEndangeredCheck.isSelected(), generalInfoField.getText(),
                            hasSeedsCheck.isSelected(), reproducesBySporesCheck.isSelected());
                } else {
                    newPlant = new NonVascularPlant(nameField.getText(), sciNameField.getText(),
                            hasFlowersCheck.isSelected(), waterNeedsField.getText(),
                            isEndangeredCheck.isSelected(), generalInfoField.getText(),
                            true);
                }
                
                admin.addPlant(newPlant);
                loadPlantsData();
                addDialog.dispose();
                JOptionPane.showMessageDialog(frame, "Plant added successfully!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Error adding plant: " + ex.getMessage());
            }
        });
        
        addDialog.pack();
        addDialog.setLocationRelativeTo(frame);
        addDialog.setVisible(true);
    }
    
    private void addUser() {
        JDialog addDialog = new JDialog(frame, "Add New User", true);
        addDialog.getContentPane().setLayout(new BorderLayout());
        
        JPanel inputPanel = new JPanel(new GridLayout(0, 2));
        
        JTextField nameField = new JTextField();
        JTextField surnameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Regular User", "Admin"});
        
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Surname:"));
        inputPanel.add(surnameField);
        inputPanel.add(new JLabel("Password:"));
        inputPanel.add(passwordField);
        inputPanel.add(new JLabel("User Type:"));
        inputPanel.add(typeCombo);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton saveButton = new JButton("Save");
        buttonPanel.add(saveButton);
        
        addDialog.getContentPane().add(inputPanel, BorderLayout.CENTER);
        addDialog.getContentPane().add(buttonPanel, BorderLayout.SOUTH);
        
        saveButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            boolean isAdmin = typeCombo.getSelectedItem().equals("Admin");
            
            if (name.isEmpty() || surname.isEmpty() || password.isEmpty() || !(password.length()>=5)) {
                JOptionPane.showMessageDialog(addDialog, 
                    "Please fill in all fields and password must be at least 5 characters.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                if (admin.userExists(name, surname)) {
                    JOptionPane.showMessageDialog(addDialog, 
                        "User already exists!", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                User newUser;
                if (isAdmin) {
                    newUser = new Admin(name, surname, password, isAdmin);
                } else {
                    newUser = new RegularUser(name, surname, password, isAdmin);
                }
                
                admin.addUser(newUser);
                loadUsersData();
                addDialog.dispose();
                JOptionPane.showMessageDialog(frame, "User added successfully!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(addDialog, 
                    "Error adding user: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        addDialog.pack();
        addDialog.setLocationRelativeTo(frame);
        addDialog.setVisible(true);
    }


    private void updatePlant() {
        int selectedRow = plantsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a plant to update");
            return;
        }

        try {
            String plantName = (String) plantsTable.getValueAt(selectedRow, 0);
            String plantScientificName = plantsTable.getValueAt(selectedRow, 1).toString();
            
            Plant plantToUpdate = admin.getPlant(plantName, plantScientificName);
            
            if (plantToUpdate == null) {
                JOptionPane.showMessageDialog(frame, "Plant not found!");
                return;
            }

            JDialog updateDialog = new JDialog(frame, "Update Plant", true);
            updateDialog.getContentPane().setLayout(new BorderLayout());
            
            JPanel inputPanel = new JPanel(new GridLayout(0, 2));
            
            JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Vascular", "NonVascular"});
            typeCombo.setSelectedItem(plantToUpdate instanceof VascularPlant ? "Vascular" : "NonVascular");
            JTextField nameField = new JTextField(plantToUpdate.getName());
            JTextField sciNameField = new JTextField(plantToUpdate.getScientificName());
            JTextField waterNeedsField = new JTextField(plantToUpdate.getWaterNeeds());
            JCheckBox hasFlowersCheck = new JCheckBox("", plantToUpdate.isHasFlowers());
            JCheckBox isEndangeredCheck = new JCheckBox("", plantToUpdate.isEndangered());
            JTextField generalInfoField = new JTextField(plantToUpdate.getGeneralInfo());
            JCheckBox hasSeedsCheck = new JCheckBox("Has Seeds");
            JCheckBox reproducesBySporesCheck = new JCheckBox("Reproduces by Spores");
            
            if (plantToUpdate instanceof VascularPlant) {
                hasSeedsCheck.setSelected(((VascularPlant)plantToUpdate).isHasSeeds());
                reproducesBySporesCheck.setSelected(((VascularPlant)plantToUpdate).isReproducesBySpores());
            } else {
                reproducesBySporesCheck.setSelected(true);
            }
            
            typeCombo.addActionListener(e -> {
                String type = (String)typeCombo.getSelectedItem();
                if ("Vascular".equals(type)) {
                    hasSeedsCheck.setVisible(true);
                    reproducesBySporesCheck.setVisible(true);
                } else {
                    hasSeedsCheck.setVisible(false);
                    reproducesBySporesCheck.setVisible(false);
                }
            });
            
            hasSeedsCheck.addActionListener(e -> {
                if (hasSeedsCheck.isSelected()) {
                    reproducesBySporesCheck.setSelected(false);
                }
            });
            
            reproducesBySporesCheck.addActionListener(e -> {
                if (reproducesBySporesCheck.isSelected()) {
                    hasSeedsCheck.setSelected(false);
                }
            });
            
            inputPanel.add(new JLabel("Plant Type:"));
            inputPanel.add(typeCombo);
            inputPanel.add(new JLabel("Name:"));
            inputPanel.add(nameField);
            inputPanel.add(new JLabel("Scientific Name:"));
            inputPanel.add(sciNameField);
            inputPanel.add(new JLabel("Water Needs:"));
            inputPanel.add(waterNeedsField);
            inputPanel.add(new JLabel("Has Flowers:"));
            inputPanel.add(hasFlowersCheck);
            inputPanel.add(new JLabel("Is Endangered:"));
            inputPanel.add(isEndangeredCheck);
            inputPanel.add(new JLabel("General Info:"));
            inputPanel.add(generalInfoField);
            inputPanel.add(hasSeedsCheck);
            inputPanel.add(reproducesBySporesCheck);
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            JButton saveButton = new JButton("Update");
            buttonPanel.add(saveButton);
            
            updateDialog.getContentPane().add(inputPanel, BorderLayout.CENTER);
            updateDialog.getContentPane().add(buttonPanel, BorderLayout.SOUTH);
            
            saveButton.addActionListener(e -> {
                try {
                    String type = (String)typeCombo.getSelectedItem();
                    Plant updatedPlant;
                    
                    if ("Vascular".equals(type)) {
                        updatedPlant = new VascularPlant(
                            nameField.getText(), 
                            sciNameField.getText(),
                            hasFlowersCheck.isSelected(), 
                            waterNeedsField.getText(),
                            isEndangeredCheck.isSelected(), 
                            generalInfoField.getText(),
                            hasSeedsCheck.isSelected(), 
                            reproducesBySporesCheck.isSelected() 
                        );
                    } else {
                        updatedPlant = new NonVascularPlant(
                            nameField.getText(), 
                            sciNameField.getText(),
                            hasFlowersCheck.isSelected(), 
                            waterNeedsField.getText(),
                            isEndangeredCheck.isSelected(), 
                            generalInfoField.getText(),
                            true
                        );
                    }
                    
                    if (admin.updatePlant(plantToUpdate, updatedPlant)) {
                        loadPlantsData();
                        updateDialog.dispose();
                        JOptionPane.showMessageDialog(frame, "Plant updated successfully!");
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(frame, "Error updating plant: " + ex.getMessage());
                }
            });
            
            updateDialog.pack();
            updateDialog.setLocationRelativeTo(frame);
            updateDialog.setVisible(true);
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
        }
    }


    private void updateUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a user to update");
            return;
        }

        String currentName = (String) usersTable.getValueAt(selectedRow, 0);
        String currentSurname = (String) usersTable.getValueAt(selectedRow, 1);

        try {
            User userToUpdate = admin.getUser(currentName, currentSurname);
            if (userToUpdate == null) {
                JOptionPane.showMessageDialog(frame, "User not found!");
                return;
            }

            JDialog updateDialog = new JDialog(frame, "Update User", true);
            updateDialog.getContentPane().setLayout(new BorderLayout());

            JPanel inputPanel = new JPanel(new GridLayout(0, 2));

            JTextField nameField = new JTextField(userToUpdate.getName());
            JTextField surnameField = new JTextField(userToUpdate.getSurname());
            JPasswordField passwordField = new JPasswordField(userToUpdate.getPassword());
            JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Regular User", "Admin"});
            typeCombo.setSelectedItem(userToUpdate instanceof Admin ? "Admin" : "Regular User");

            inputPanel.add(new JLabel("Name:"));
            inputPanel.add(nameField);
            inputPanel.add(new JLabel("Surname:"));
            inputPanel.add(surnameField);
            inputPanel.add(new JLabel("New Password:"));
            inputPanel.add(passwordField);
            inputPanel.add(new JLabel("User Type:"));
            inputPanel.add(typeCombo);

            JButton updateButton = new JButton("Update");
            updateButton.addActionListener(e -> {
                String newName = nameField.getText().trim();
                String newSurname = surnameField.getText().trim();
                String newPassword = new String(passwordField.getPassword()).trim();
                boolean isAdmin = typeCombo.getSelectedItem().equals("Admin");

                if (newName.isEmpty() || newSurname.isEmpty()) {
                    JOptionPane.showMessageDialog(updateDialog,
                        "Name and surname cannot be empty!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                
                if (!newName.equals(userToUpdate.getName()) || !newSurname.equals(userToUpdate.getSurname())) {
                    try {
                        if (admin.userExists(newName, newSurname)) {
                            JOptionPane.showMessageDialog(updateDialog, 
                                "User already exists!", 
                                "Error", 
                                JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(updateDialog, 
                            "Error updating user: " + ex.getMessage(), 
                            "Error", 
                            JOptionPane.ERROR_MESSAGE);
                    }
                }

                if (newPassword.length() < 5) {
                    JOptionPane.showMessageDialog(updateDialog,
                        "Password must be at least 5 characters!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }

                try {
                    User updatedUser;
                    if (isAdmin) {
                        updatedUser = new Admin(newName, newSurname, newPassword, isAdmin);
                    } else {
                        updatedUser = new RegularUser(newName, newSurname, newPassword, isAdmin);
                    }

                    if (admin.updateUser(userToUpdate, updatedUser)) {
                        loadUsersData();
                        updateDialog.dispose();
                        JOptionPane.showMessageDialog(frame, "User updated successfully!");
                    } else {
                        JOptionPane.showMessageDialog(frame,
                            "Failed to update user",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(updateDialog,
                        "Error updating user: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            });

            updateDialog.getContentPane().add(inputPanel, BorderLayout.CENTER);
            updateDialog.getContentPane().add(updateButton, BorderLayout.SOUTH);
            updateDialog.pack();
            updateDialog.setLocationRelativeTo(frame);
            updateDialog.setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
        }
    }
    
    private void deletePlant() {
        int selectedRow = plantsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a plant to delete");
            return;
        }

        String plantName = (String) plantsTable.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
            frame, 
            "Are you sure you want to delete the plant: " + plantName + "?",
            "Deletion Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                admin.deletePlant(plantName);
                loadPlantsData();
                JOptionPane.showMessageDialog(frame, "Plant successfully deleted");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                    frame, 
                    "Delete Error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void deleteUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a user to delete");
            return;
        }

        String name = (String) usersTable.getValueAt(selectedRow, 0);
        String surname = (String) usersTable.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(
            frame, 
            "Are you sure you want to delete the user: " + name + " " + surname + "?",
            "Deletion Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (admin.deleteUser(name, surname)) {
                    loadUsersData(); 
                    JOptionPane.showMessageDialog(frame, "User deleted successfully");
                } else {
                    JOptionPane.showMessageDialog(frame, "Failed to delete user");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                    frame, 
                    "Delete Error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}