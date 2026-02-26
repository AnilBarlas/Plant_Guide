package users;

import java.sql.SQLException;
import java.util.List;
import database.Database;
import plants.Plant;

public class Admin extends User {
	
    public Admin(String name, String surname, String password, boolean isAdmin) {
        super(name, surname, password,isAdmin);
    }
    
    public User getUser(String name,String surname) throws SQLException {
        return Database.getInstance().getUser(name, surname);
    }
    
    public void addUser(User user) throws SQLException {
        Database.getInstance().addUser(user);
    }
    
    public boolean deleteUser(String name, String surname) throws SQLException {
        return Database.getInstance().deleteUser(name, surname);
    }
    
    public boolean userExists(String name, String surname) throws SQLException {
        return Database.getInstance().userExists(name, surname);
     }
    
    public boolean updateUser(User currentUser, User updatedUser) throws SQLException {
       return Database.getInstance().updateUser(currentUser, updatedUser);
    }
    
    public List<User> viewAllUsers() throws SQLException {
        return Database.getInstance().viewAllUsers();
    }
    
    public List<User> searchUsers(String keyword) throws SQLException {
       return Database.getInstance().viewUsers(keyword);
    }
    
    public void addPlant(Plant plant) throws SQLException {
        Database.getInstance().addPlant(plant);
    }
    
    public List<Plant> viewAllPlants() throws SQLException {
    	 return Database.getInstance().viewAllPlants();
	}
    
    public List<Plant> searchPlants(String keyword) throws SQLException {
   	 return Database.getInstance().viewPlants(keyword);
	}

    public boolean updatePlant(Plant currentPlant, Plant updatedPlant) throws SQLException {
        return Database.getInstance().updatePlant(currentPlant, updatedPlant);
    }

    public void deletePlant(String keyword) throws SQLException {
        Database.getInstance().deletePlant(keyword);
    }

    public Plant getPlant(String name, String scientificName) throws SQLException {
        return Database.getInstance().getPlant(name, scientificName);
    }
}
