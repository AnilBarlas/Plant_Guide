package frames;

import javax.swing.*;

import database.Database;
import users.RegularUser;
import users.User;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.sql.SQLException;
import java.util.Arrays;

public class RegisterFrame extends JFrame {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private JPasswordField passwordFieldAgain;
    
    public RegisterFrame() {
        
        setTitle("Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(885, 711);
        setLocationRelativeTo(null);
        setVisible(true);
        
      
        GridBagLayout gbl_mainPanel = new GridBagLayout();
        gbl_mainPanel.columnWeights = new double[]{0.0, 0.0, 0.0};
        JPanel mainPanel = new JPanel(gbl_mainPanel);
        
       
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(new Font("Tahoma", Font.PLAIN, 15));
        JTextField nameField = new JTextField(15);
        
      
        JLabel surnameLabel = new JLabel("Surname:");
        surnameLabel.setFont(new Font("Tahoma", Font.PLAIN, 15));
        JTextField surnameField = new JTextField(15);
        
     
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Tahoma", Font.PLAIN, 15));
        JPasswordField passwordField = new JPasswordField(15);
        
        JButton buttonBack = new JButton("Back");
        buttonBack.setFont(new Font("Tahoma", Font.PLAIN, 15));
        buttonBack.addActionListener(new ActionListener() {
        	public void actionPerformed(ActionEvent e) {
        		((JFrame) SwingUtilities.getWindowAncestor(buttonBack)).dispose();
        		new LoginFrame();
        	}
        });
        GridBagConstraints gbc_buttonBack = new GridBagConstraints();
        gbc_buttonBack.insets = new Insets(0, 0, 5, 5);
        gbc_buttonBack.gridx = 0;
        gbc_buttonBack.gridy = 0;
        mainPanel.add(buttonBack, gbc_buttonBack);
        
      
        GridBagConstraints gbcLabel = new GridBagConstraints();
        gbcLabel.insets = new Insets(5, 5, 5, 5);
        gbcLabel.gridx = 1;
        gbcLabel.gridy = 0;
        gbcLabel.anchor = GridBagConstraints.LINE_END;
        mainPanel.add(nameLabel, gbcLabel);
        
        GridBagConstraints gbcField = new GridBagConstraints();
        gbcField.insets = new Insets(5, 5, 5, 5);
        gbcField.gridx = 2;
        gbcField.gridy = 0;
        gbcField.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(nameField, gbcField);
        
     
        gbcLabel = new GridBagConstraints();
        gbcLabel.insets = new Insets(5, 5, 5, 5);
        gbcLabel.gridx = 1;
        gbcLabel.gridy = 1;
        gbcLabel.anchor = GridBagConstraints.LINE_END;
        mainPanel.add(surnameLabel, gbcLabel);
        
        gbcField = new GridBagConstraints();
        gbcField.insets = new Insets(5, 5, 5, 5);
        gbcField.gridx = 2;
        gbcField.gridy = 1;
        gbcField.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(surnameField, gbcField);
        
   
        gbcLabel = new GridBagConstraints();
        gbcLabel.insets = new Insets(5, 5, 5, 5);
        gbcLabel.gridx = 1;
        gbcLabel.gridy = 2;
        gbcLabel.anchor = GridBagConstraints.LINE_END;
        mainPanel.add(passwordLabel, gbcLabel);
        
        gbcField = new GridBagConstraints();
        gbcField.insets = new Insets(5, 5, 5, 5);
        gbcField.gridx = 2;
        gbcField.gridy = 2;
        gbcField.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(passwordField, gbcField);
        
       
        getContentPane().add(mainPanel);
        
        JCheckBox chckbxNewCheckBox = new JCheckBox("Visible");
        GridBagConstraints gbc_chckbxNewCheckBox = new GridBagConstraints();
        chckbxNewCheckBox.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) {
                    passwordField.setEchoChar((char)0);
                } else {
                    passwordField.setEchoChar('•'); 
                }
            }
        });
        gbc_chckbxNewCheckBox.insets = new Insets(0, 0, 5, 0);
        gbc_chckbxNewCheckBox.gridx = 3;
        gbc_chckbxNewCheckBox.gridy = 2;
        mainPanel.add(chckbxNewCheckBox, gbc_chckbxNewCheckBox);
        
     
        JButton submitButton = new JButton("Submit");
        submitButton.setFont(new Font("Tahoma", Font.PLAIN, 15));
        submitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String name = nameField.getText().trim();
                String surname = surnameField.getText().trim();
                char[] passwordChars = passwordField.getPassword();
                char[] confirmPasswordChars = passwordFieldAgain.getPassword();
                
                String password = new String(passwordChars);
                String confirmPassword = new String(confirmPasswordChars);
                
                Arrays.fill(passwordChars, '0');
                Arrays.fill(confirmPasswordChars, '0');
                
                if (name.isEmpty() || surname.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (password.length() < 5) {
                    JOptionPane.showMessageDialog(null, "Your password must be at least 5 characters.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!password.equals(confirmPassword)) {
                    JOptionPane.showMessageDialog(null, "The passwords you entered do not match!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Database db = Database.getInstance();
                try {
                    if (db.userExists(name, surname)) {
                        JOptionPane.showMessageDialog(null, "A user with this name and surname already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                    } else {
                        User newUser = new RegularUser(name, surname, password,false); 
                        db.addUser(newUser);
                        JOptionPane.showMessageDialog(null, "Registration successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        ((JFrame) SwingUtilities.getWindowAncestor(submitButton)).dispose();
                        new LoginFrame();
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        });
        
        JLabel lblYourPasswordMust = new JLabel("Your password must be at least 5 digits.");
        lblYourPasswordMust.setFont(new Font("Tahoma", Font.PLAIN, 13));
        GridBagConstraints gbc_lblYourPasswordMust = new GridBagConstraints();
        gbc_lblYourPasswordMust.insets = new Insets(0, 0, 5, 5);
        gbc_lblYourPasswordMust.gridx = 2;
        gbc_lblYourPasswordMust.gridy = 3;
        mainPanel.add(lblYourPasswordMust, gbc_lblYourPasswordMust);
        
        JLabel lblPasswordAgein = new JLabel("Password again:");
        lblPasswordAgein.setFont(new Font("Tahoma", Font.PLAIN, 15));
        GridBagConstraints gbc_lblPasswordAgein = new GridBagConstraints();
        gbc_lblPasswordAgein.insets = new Insets(0, 0, 5, 5);
        gbc_lblPasswordAgein.anchor = GridBagConstraints.EAST;
        gbc_lblPasswordAgein.gridx = 1;
        gbc_lblPasswordAgein.gridy = 4;
        mainPanel.add(lblPasswordAgein, gbc_lblPasswordAgein);
        
        passwordFieldAgain = new JPasswordField(15);
        GridBagConstraints gbc_passwordFieldAgain = new GridBagConstraints();
        gbc_passwordFieldAgain.insets = new Insets(0, 0, 5, 5);
        gbc_passwordFieldAgain.fill = GridBagConstraints.HORIZONTAL;
        gbc_passwordFieldAgain.gridx = 2;
        gbc_passwordFieldAgain.gridy = 4;
        mainPanel.add(passwordFieldAgain, gbc_passwordFieldAgain);
        
        GridBagConstraints gbcButton = new GridBagConstraints();
        gbcButton.insets = new Insets(15, 5, 0, 5);
        gbcButton.gridx = 2;
        gbcButton.gridy = 5;
        mainPanel.add(submitButton, gbcButton);
    }
}