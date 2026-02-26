package frames;
import javax.swing.*;  

import database.Database;
import users.Admin;
import users.RegularUser;
import users.User;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.sql.SQLException;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JTextField nameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JTextField surnameField;
    private JPanel centerPanel;
    private JCheckBox chckbxNewCheckBox;
    private JLabel lblNewLabel;

    public LoginFrame() {

        setTitle("Login System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(893, 669);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        getContentPane().add(mainPanel);
        
        GridBagLayout gbl_centerPanel = new GridBagLayout();
        gbl_centerPanel.columnWeights = new double[]{0.0, 0.0, 0.0};
        centerPanel = new JPanel(gbl_centerPanel);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        createComponents(centerPanel);
        
        setVisible(true);
    }
    
    private void createComponents(JPanel panel) {
        
        lblNewLabel = new JLabel("Plant Guide");
        lblNewLabel.setFont(new Font("Tahoma", Font.PLAIN, 20));
        GridBagConstraints gbc_lblNewLabel = new GridBagConstraints();
        gbc_lblNewLabel.insets = new Insets(0, 0, 5, 5);
        gbc_lblNewLabel.gridx = 1;
        gbc_lblNewLabel.gridy = 0;
        centerPanel.add(lblNewLabel, gbc_lblNewLabel);
    	
        GridBagConstraints nameLabelConstraints = new GridBagConstraints();
        nameLabelConstraints.insets = new Insets(5, 5, 5, 5);
        nameLabelConstraints.anchor = GridBagConstraints.EAST;
        nameLabelConstraints.gridx = 0;
        nameLabelConstraints.gridy = 1;
        
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(new Font("Tahoma", Font.PLAIN, 15));
        panel.add(nameLabel, nameLabelConstraints);

        GridBagConstraints nameFieldConstraints = new GridBagConstraints();
        nameFieldConstraints.insets = new Insets(5, 5, 5, 5);
        nameFieldConstraints.fill = GridBagConstraints.NONE;
        nameFieldConstraints.gridx = 1;
        nameFieldConstraints.gridy = 1;
        
        nameField = new JTextField(15);
        nameField.setPreferredSize(new Dimension(200, 25));
        panel.add(nameField, nameFieldConstraints);
        
        JLabel lblSurname = new JLabel("Surname:");
        lblSurname.setFont(new Font("Tahoma", Font.PLAIN, 15));
        GridBagConstraints gbc_lblSurname = new GridBagConstraints();
        gbc_lblSurname.insets = new Insets(0, 0, 5, 5);
        gbc_lblSurname.anchor = GridBagConstraints.EAST;
        gbc_lblSurname.gridx = 0;
        gbc_lblSurname.gridy = 2;
        centerPanel.add(lblSurname, gbc_lblSurname);
        
        surnameField = new JTextField(15);
        surnameField.setPreferredSize(new Dimension(200, 25));
        GridBagConstraints gbc_surnameField = new GridBagConstraints();
        gbc_surnameField.insets = new Insets(0, 0, 5, 5);
        gbc_surnameField.fill = GridBagConstraints.HORIZONTAL;
        gbc_surnameField.gridx = 1;
        gbc_surnameField.gridy = 2;
        centerPanel.add(surnameField, gbc_surnameField);

        GridBagConstraints passLabelConstraints = new GridBagConstraints();
        passLabelConstraints.insets = new Insets(5, 5, 5, 5);
        passLabelConstraints.anchor = GridBagConstraints.EAST;
        passLabelConstraints.gridx = 0;
        passLabelConstraints.gridy = 3;
        
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Tahoma", Font.PLAIN, 15));
        panel.add(passwordLabel, passLabelConstraints);

        GridBagConstraints passFieldConstraints = new GridBagConstraints();
        passFieldConstraints.insets = new Insets(5, 5, 5, 5);
        passFieldConstraints.fill = GridBagConstraints.NONE;
        passFieldConstraints.gridx = 1;
        passFieldConstraints.gridy = 3;
        
        passwordField = new JPasswordField(15);
        passwordField.setPreferredSize(new Dimension(200, 25));
        panel.add(passwordField, passFieldConstraints);
        
        chckbxNewCheckBox = new JCheckBox("Visible");
        chckbxNewCheckBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    passwordField.setEchoChar((char)0);
                } else {
                    passwordField.setEchoChar('•'); 
                }
            }
        });
        
        GridBagConstraints gbc_chckbxNewCheckBox = new GridBagConstraints();
        gbc_chckbxNewCheckBox.insets = new Insets(0, 0, 5, 0);
        gbc_chckbxNewCheckBox.gridx = 2;
        gbc_chckbxNewCheckBox.gridy = 3;
        centerPanel.add(chckbxNewCheckBox, gbc_chckbxNewCheckBox);

        GridBagConstraints buttonPanelConstraints = new GridBagConstraints();
        buttonPanelConstraints.anchor = GridBagConstraints.EAST;
        buttonPanelConstraints.insets = new Insets(15, 5, 0, 5);
        buttonPanelConstraints.gridx = 0;
        buttonPanelConstraints.gridy = 4;
        buttonPanelConstraints.gridwidth = 2;
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        
        loginButton = new JButton("Login");
        loginButton.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
                String name = nameField.getText().trim();
                String surname = surnameField.getText().trim();
                String password = new String(passwordField.getPassword()).trim();
                
                if (name.isEmpty() || surname.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please fill in all fields!", "Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                try {
                	Database db = Database.getInstance();
                    User user = db.authenticateUser(name, surname, password);
                    
                    if (user != null) {
                    	((JFrame) SwingUtilities.getWindowAncestor(loginButton)).dispose();

                        if (user.getisAdmin()) {
                            new AdminFrame((Admin)user);
                        } else {
                            new UserFrame((RegularUser) user);
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, 
                            "Invalid login credentials. Please try again.", 
                            "Login Failed", 
                            JOptionPane.ERROR_MESSAGE);
                        passwordField.setText("");
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, 
                        "Database error: " + ex.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        });
        
        registerButton = new JButton("Register");
        registerButton.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        		  ((JFrame) SwingUtilities.getWindowAncestor(registerButton)).dispose();
        		  new RegisterFrame();
        	}
        });
        
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        
        panel.add(buttonPanel, buttonPanelConstraints);
    }
}