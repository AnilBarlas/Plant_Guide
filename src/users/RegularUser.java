package users;

import java.sql.SQLException;   
import java.util.List;

import database.Database;
import plants.Plant;

public class RegularUser extends User {
	
    public RegularUser(String name, String surname, String password, boolean isAdmin) {
        super(name, surname, password, isAdmin);
    }

	public Plant getPlant(String name, String scientificName) throws SQLException {
		  return Database.getInstance().getPlant(name, scientificName);
	}

	public List<Plant> viewAllPlants() throws SQLException {
		return Database.getInstance().viewAllPlants();
	}
	
	public List<Plant> searchPlants(String keyword) throws SQLException {
		return Database.getInstance().viewPlants(keyword);
	}

	public boolean updateUser(User currentUser, User updatedUser) throws SQLException {
		return Database.getInstance().updateUser(currentUser, updatedUser);
	}

	public boolean userExists(String name, String surname) throws SQLException {
		return Database.getInstance().userExists(name, surname);
	}
}