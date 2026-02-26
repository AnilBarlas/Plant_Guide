package users;


import java.sql.SQLException;  
import java.util.List;

import plants.Plant;

public abstract class User {
    private String name;
    private String surname;
    private String password;
    private boolean isAdmin;

    public User(String name, String surname, String password, boolean isAdmin) {
        this.name = name;
        this.surname = surname;
        this.password = password;
        this.isAdmin=isAdmin;
    }

    public abstract boolean userExists(String name, String surname) throws SQLException;
    public abstract boolean updateUser(User currentUser, User updatedUser) throws SQLException;
    public abstract Plant getPlant(String name, String scientificName) throws SQLException;
    public abstract List<Plant> viewAllPlants() throws SQLException;
    public abstract List<Plant> searchPlants(String keyword) throws SQLException;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getPassword() {
        return password;
    }

    public boolean verifyPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    public void changePassword(String newPassword) {
        this.password = newPassword;
    }

	public boolean getisAdmin() {
		return isAdmin;
	}

	public void setAdmin(boolean isAdmin) {
		this.isAdmin = isAdmin;
	}
}
