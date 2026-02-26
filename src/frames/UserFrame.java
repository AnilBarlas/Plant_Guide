package frames;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import plants.NonVascularPlant;
import plants.Plant;
import plants.VascularPlant;
import users.RegularUser;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;
import javax.swing.table.DefaultTableModel;

import file.File;

public class UserFrame extends JFrame {
    
    private static final long serialVersionUID = 1L;
    private JTextField searchField;
    private JButton searchButton;
    private JTable plantsTable;
    private JButton detailsButton;
    private JButton buttonLogout;
    private JButton buttonAccountSettings;
    private RegularUser user;
    private JButton btnSelectedPrint;
    private JButton btnPrintAll;
    private JButton btnRefreshPlants;
    
    public UserFrame(RegularUser user) {
        this.user = user;
        setTitle(user.getName() + " " + user.getSurname());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setVisible(true);

        searchField = new JTextField(20);
        searchButton = new JButton("Search");
        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                performSearch();
            }
        });
        
        detailsButton = new JButton("View Details");
        detailsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showPlantDetails();
            }
        });
        
        plantsTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(plantsTable);
        
        getContentPane().setLayout(new BorderLayout());
        
        JPanel topPanel = new JPanel(new BorderLayout());
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        
        buttonLogout = new JButton("Logout");
        buttonLogout.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                ((JFrame) SwingUtilities.getWindowAncestor(buttonLogout)).dispose();
                new LoginFrame();
            }
        });
        
        buttonAccountSettings = new JButton("Account Settings");
        buttonAccountSettings.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateUser();
            }
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(buttonAccountSettings);
        buttonPanel.add(buttonLogout);
        
        topPanel.add(searchPanel, BorderLayout.CENTER);
        
        btnSelectedPrint = new JButton("Print");
        btnSelectedPrint.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        		printSelectedPlant();
        	}
        });
        
        btnRefreshPlants = new JButton("Refresh");
        btnRefreshPlants.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        		loadPlantsData();
        	}
        });
        searchPanel.add(btnRefreshPlants);
        searchPanel.add(btnSelectedPrint);
        
        btnPrintAll = new JButton("Print All");
        btnPrintAll.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        		printAllPlants();
        	}
        });
        searchPanel.add(btnPrintAll);
        topPanel.add(buttonPanel, BorderLayout.EAST);
        
        getContentPane().add(topPanel, BorderLayout.NORTH);
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(detailsButton, BorderLayout.SOUTH);
       
        loadAllPlants();
    }
    
    private void loadPlantsData() {
        try {
            List<Plant> plants = user.viewAllPlants();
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
            JOptionPane.showMessageDialog(null, "Error loading plants: " + e.getMessage());
        }
    }
    
    private void printSelectedPlant() {
        int selectedRow = plantsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a plant to print");
            return;
        }

        try {
            String plantName = plantsTable.getValueAt(selectedRow, 0).toString();
            String plantScientificName = plantsTable.getValueAt(selectedRow, 1).toString();
            
            Plant plant = user.getPlant(plantName, plantScientificName);
            if (plant == null) {
                JOptionPane.showMessageDialog(this, "Plant not found!");
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Plant Details");
            fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
            fileChooser.setSelectedFile(new java.io.File(plantName + "_details.txt"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.toLowerCase().endsWith(".txt")) {
                    filePath += ".txt";
                }
                
                File.writeSelectedPlant(plant, filePath);
                JOptionPane.showMessageDialog(this, 
                    "Plant details saved to:\n" + filePath, 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Error printing plant: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printAllPlants() {
        try {
            List<Plant> plants = user.viewAllPlants();
            if (plants.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No plants to print");
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save All Plants");
            fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
            fileChooser.setSelectedFile(new java.io.File("all_plants.txt"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.toLowerCase().endsWith(".txt")) {
                    filePath += ".txt";
                }
                
                File.writePlants(plants, filePath);
                JOptionPane.showMessageDialog(this, 
                    "All plants saved to:\n" + filePath, 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Error printing plants: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateUser() {
        JDialog updateDialog = new JDialog(this, "Update Account", true);
        updateDialog.getContentPane().setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        
        JTextField nameField = new JTextField(user.getName());
        JTextField surnameField = new JTextField(user.getSurname());
        JPasswordField passwordField = new JPasswordField(user.getPassword());
        
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Surname:"));
        inputPanel.add(surnameField);
        inputPanel.add(new JLabel("New Password:"));
        inputPanel.add(passwordField);

        JButton updateButton = new JButton("Update");
        updateButton.addActionListener(e -> {
            String newName = nameField.getText().trim();
            String newSurname = surnameField.getText().trim();
            String newPassword = new String(passwordField.getPassword()).trim();

            if (newName.isEmpty() || newSurname.isEmpty()) {
                JOptionPane.showMessageDialog(updateDialog,
                    "Name and surname cannot be empty!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
           
            if(!newName.equals(user.getName()) || !newSurname.equals(user.getSurname())) {
            	try {
            		if (user.userExists(newName, newSurname)) {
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
                RegularUser updatedUser = new RegularUser(newName, newSurname, newPassword, false);
                
                if (user.updateUser(user, updatedUser)) {
                    this.user = updatedUser;
                    setTitle(user.getName() + " " + user.getSurname());
                    updateDialog.dispose();
                    JOptionPane.showMessageDialog(this, 
                        "Account updated successfully!", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(updateDialog,
                        "Failed to update account",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(updateDialog,
                    "Error updating account: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        updateDialog.getContentPane().add(inputPanel, BorderLayout.CENTER);
        updateDialog.getContentPane().add(updateButton, BorderLayout.SOUTH);
        updateDialog.pack();
        updateDialog.setLocationRelativeTo(this);
        updateDialog.setVisible(true);
    }
    
    private void updateTableModel(List<Plant> plants) {
        DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Name", "Scientific Name", "Type", "Water Needs", "Endangered"}, 0);
        
        for (Plant plant : plants) {
            String type = plant.getClass().getSimpleName().replace("Plant", "");
            model.addRow(new Object[]{
                plant.getName(),
                plant.getScientificName(),
                type,
                plant.getWaterNeeds(),
                plant.isEndangered() ? "Yes" : "No"
            });
        }
        plantsTable.setModel(model);
    }
    
    private void performSearch() {
        String keyword = searchField.getText().trim();
        
        if (keyword.isEmpty()) {
            loadAllPlants();
            return;
        }

        try {
            List<Plant> result = user.searchPlants(keyword);
            updateTableModel(result);
            
            if (result.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No plants found matching: " + keyword,
                    "No Results",
                    JOptionPane.INFORMATION_MESSAGE);
                loadAllPlants();
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Database error while searching plants:\n" + ex.getMessage(),
                "Search Error",
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void loadAllPlants() {
        try {
            List<Plant> plants = user.viewAllPlants();
            updateTableModel(plants);
            
            if (plants.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No plants found in the database.", 
                    "Information", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Database error while loading plants:\n" + ex.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void showPlantDetails() {
        int selectedRow = plantsTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a plant first by clicking on a row", 
                "No Plant Selected", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            String plantName = plantsTable.getValueAt(selectedRow, 0).toString();
            String plantScientificName = plantsTable.getValueAt(selectedRow, 1).toString();
            String plantType = plantsTable.getValueAt(selectedRow, 2).toString();
            
            Plant selectedPlant = user.getPlant(plantName, plantScientificName);
            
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
                
                JOptionPane.showMessageDialog(this, scrollPane, 
                    "Plant Details: " + selectedPlant.getName(), JOptionPane.PLAIN_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Could not load plant details.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Error loading plant details:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (ClassCastException ex) {
            JOptionPane.showMessageDialog(this,
                "Error: Plant type mismatch",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}