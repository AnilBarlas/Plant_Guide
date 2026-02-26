package database;

import java.sql.Connection;  
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import plants.NonVascularPlant;
import plants.Plant;
import plants.VascularPlant;
import users.Admin;
import users.RegularUser;
import users.User;

public class Database {
    private static final String DB_URL = "jdbc:sqlite:database.db"; // --> database file name
    private static Database instance;
    private static Connection connection;

    private Database() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            createTables();
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }
        
    public static synchronized Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }
    
    // Tables
    private void createTables() throws SQLException {
    	
    	Statement stmt = connection.createStatement();
    	
    	stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT, surname TEXT, password TEXT, is_admin BOOLEAN)");

        stmt.execute("CREATE TABLE IF NOT EXISTS plants (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                     "name TEXT, scientific_name TEXT, water_needs TEXT, " +
                     "is_endangered BOOLEAN, general_info TEXT, plant_type TEXT, has_flowers BOOLEAN, reproduces_by_spores BOOLEAN)");

        stmt.execute("CREATE TABLE IF NOT EXISTS non_vascular_plants (" +
                "plant_id INTEGER, reproduces_by_spores BOOLEAN, " +
                "FOREIGN KEY(plant_id) REFERENCES plants(id))");

        stmt.execute("CREATE TABLE IF NOT EXISTS vascular_plants (" +
                "plant_id INTEGER, has_seeds BOOLEAN, reproduces_by_spores BOOLEAN, " +
                "FOREIGN KEY(plant_id) REFERENCES plants(id))");
      
    }

   
    public User authenticateUser(String name, String surname, String password) throws SQLException {
	    String query = "SELECT * FROM users WHERE name = ? AND surname = ? AND password = ?";
	    PreparedStatement stmt = connection.prepareStatement(query);
	    stmt.setString(1, name);
	    stmt.setString(2, surname);
	    stmt.setString(3, password);
	    ResultSet rs = stmt.executeQuery();
	    
	    if (rs.next()) {
	        boolean isAdmin = rs.getBoolean("is_admin");
	        if (isAdmin) {
	            return new users.Admin(name, surname, password, isAdmin);
	        } else {
	            return new users.RegularUser(name, surname, password, isAdmin);
	        }
	    }
	    return null;
	}

	public boolean userExists(String name, String surname) {
	    String sql = "SELECT COUNT(*) FROM users WHERE name = ? AND surname= ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
	        pstmt.setString(1, name);
	        pstmt.setString(2, surname);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            return rs.getInt(1) > 0;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false;
	}
	
	public List<User> viewAllUsers() throws SQLException {
	    List<User> users = new ArrayList<>();
	    String sql = "SELECT * FROM users";
	    
	    try (PreparedStatement pstmt = connection.prepareStatement(sql);
	         ResultSet rs = pstmt.executeQuery()) {
	        
	        while (rs.next()) {
	            String name = rs.getString("name");
	            String surname = rs.getString("surname");
	            String password = rs.getString("password");
	            boolean isAdmin = rs.getBoolean("is_admin");
	            
	            User user = isAdmin ? 
	                new Admin(name, surname, password, isAdmin) : 
	                new RegularUser(name, surname, password, isAdmin);
	            users.add(user);
	        }
	    }
	    return users;
	}

	public List<User> viewUsers(String keyword) throws SQLException {
	   	 
	    	List<User> results = new ArrayList<>();
	        String sql = "SELECT * FROM users WHERE name LIKE ? OR surname LIKE ?";
	        
	        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
	            pstmt.setString(1, keyword + "%");
	            pstmt.setString(2, keyword + "%");
	            
	            ResultSet rs = pstmt.executeQuery();
	            while (rs.next()) {
	                String name = rs.getString("name");
	                String surname = rs.getString("surname");
	                String password = rs.getString("password");
	                boolean isAdmin = rs.getBoolean("is_admin");
	                
	                User user;
	                if (isAdmin) {
	                    user = new Admin(name, surname, password, isAdmin);
	                } else {
	                    user = new RegularUser(name, surname, password, isAdmin);
	                }
	                results.add(user);
	            }
	        }
	        return results;
	   }

	 public Plant getPlant(String name, String scientificName) throws SQLException {
	        String sql = "SELECT p.id, p.name, p.scientific_name, p.water_needs, " +
	                     "p.is_endangered, p.general_info, p.plant_type, p.has_flowers, p.reproduces_by_spores " +
	                     "FROM plants p WHERE p.name = ? AND p.scientific_name = ?";
	        
	        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
	            pstmt.setString(1, name);
	            pstmt.setString(2, scientificName);
	            
	            ResultSet rs = pstmt.executeQuery();
	            if (rs.next()) {
	                int plantId = rs.getInt("id");
	                name = rs.getString("name");
	                scientificName = rs.getString("scientific_name");
	                String waterNeeds = rs.getString("water_needs");
	                boolean isEndangered = rs.getBoolean("is_endangered");
	                String generalInfo = rs.getString("general_info");
	                String plantType = rs.getString("plant_type");
	                boolean hasFlowers = rs.getBoolean("has_flowers");
	                boolean reproducesBySpores = rs.getBoolean("reproduces_by_spores");
	                
	                if ("NonVascular".equals(plantType)) {
	                    return new NonVascularPlant(name, scientificName, hasFlowers, 
	                                               waterNeeds, isEndangered, generalInfo, 
	                                               reproducesBySpores);
	                } else if ("Vascular".equals(plantType)) {
	                    String vSql = "SELECT has_seeds FROM vascular_plants WHERE plant_id = ?";
	                    try (PreparedStatement vPstmt = connection.prepareStatement(vSql)) {
	                        vPstmt.setInt(1, plantId);
	                        ResultSet vRs = vPstmt.executeQuery();
	                        if (vRs.next()) {
	                            boolean hasSeeds = vRs.getBoolean("has_seeds");
	                            return new VascularPlant(name, scientificName, hasFlowers, 
	                                    waterNeeds, isEndangered, generalInfo, 
	                                    hasSeeds, reproducesBySpores);
	                        }
	                    }
	                }
	            }
	        }
	        return null; 
	    }
	
	public User getUser(String name, String surname) throws SQLException {
	    String sql = "SELECT * FROM users WHERE name = ? AND surname = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
	        pstmt.setString(1, name);
	        pstmt.setString(2, surname);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            String password = rs.getString("password");
	            boolean isAdmin = rs.getBoolean("is_admin");
	            return isAdmin ? 
	                new Admin(name, surname, password, isAdmin) : 
	                new RegularUser(name, surname, password, isAdmin);
	        }
	    }
	    return null;
	}

	public void addPlant(Plant plant) throws SQLException {
	    connection.setAutoCommit(false);
	    
	    try {
	        String plantSql = "INSERT INTO plants(name, scientific_name, water_needs, " +
	                         "is_endangered, general_info, plant_type, has_flowers, reproduces_by_spores) " +
	                         "VALUES(?,?,?,?,?,?,?,?)";
	        
	        try (PreparedStatement pstmt = connection.prepareStatement(plantSql, Statement.RETURN_GENERATED_KEYS)) {
	            pstmt.setString(1, plant.getName());
	            pstmt.setString(2, plant.getScientificName());
	            pstmt.setString(3, plant.getWaterNeeds());
	            pstmt.setBoolean(4, plant.isEndangered());
	            pstmt.setString(5, plant.getGeneralInfo());
	            pstmt.setBoolean(7, plant.isHasFlowers());
	            
	            boolean reproducesBySpores = false;
	            if (plant instanceof NonVascularPlant) {
	                pstmt.setString(6, "NonVascular");
	                reproducesBySpores = ((NonVascularPlant)plant).isReproducesBySpores();
	            } else if (plant instanceof VascularPlant) {
	                pstmt.setString(6, "Vascular");
	                reproducesBySpores = ((VascularPlant)plant).isReproducesBySpores();
	            }
	            
	            pstmt.setBoolean(8, reproducesBySpores);
	            
	            pstmt.executeUpdate();
	            
	            try (ResultSet rs = pstmt.getGeneratedKeys()) {
	                if (rs.next()) {
	                    int plantId = rs.getInt(1);
	                    
	                    if (plant instanceof NonVascularPlant) {
	                        NonVascularPlant nvp = (NonVascularPlant)plant;
	                        String nvpSql = "INSERT INTO non_vascular_plants(plant_id, reproduces_by_spores) VALUES(?,?)";
	                        try (PreparedStatement nvpStmt = connection.prepareStatement(nvpSql)) {
	                            nvpStmt.setInt(1, plantId);
	                            nvpStmt.setBoolean(2, nvp.isReproducesBySpores());
	                            nvpStmt.executeUpdate();
	                        }
	                    } else if (plant instanceof VascularPlant) {
	                        VascularPlant vp = (VascularPlant)plant;
	                        String vpSql = "INSERT INTO vascular_plants(plant_id, has_seeds, reproduces_by_spores) VALUES(?,?,?)";
	                        try (PreparedStatement vpStmt = connection.prepareStatement(vpSql)) {
	                            vpStmt.setInt(1, plantId);
	                            vpStmt.setBoolean(2, vp.isHasSeeds());
	                            vpStmt.setBoolean(3, vp.isReproducesBySpores());
	                            vpStmt.executeUpdate();
	                        }
	                    }
	                } else {
	                    throw new SQLException("Failed to get generated plant ID");
	                }
	            }
	        }
	        
	        connection.commit();
	    } catch (SQLException e) {
	        connection.rollback();
	        throw e;
	    } 
	}

	public void addUser(User user) throws SQLException {
        String sql = "INSERT INTO users(name, surname, password, is_admin) VALUES(?,?,?,?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getSurname());
            pstmt.setString(3, user.getPassword()); 
            pstmt.setBoolean(4, user.getisAdmin());
            pstmt.executeUpdate();
        }
    }
    
	public boolean updatePlant(Plant currentPlant, Plant updatedPlant) throws SQLException {
	    if (currentPlant == null || updatedPlant == null) {
	        return false;
	    }
	    
	    try {
	        deletePlant(currentPlant.getName());
	        addPlant(updatedPlant);
	        
	        connection.commit();
	        return true;
	    } catch (SQLException e) {
	        connection.rollback();
	        throw e;
	    } 
	}
    
    public boolean updateUser(User currentUser, User updatedUser) throws SQLException {
        String sql = "UPDATE users SET name = ?, surname = ?, password = ?, is_admin = ? " +
                     "WHERE name = ? AND surname = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, updatedUser.getName());
            pstmt.setString(2, updatedUser.getSurname());
            pstmt.setString(3, updatedUser.getPassword());
            pstmt.setBoolean(4, updatedUser.getisAdmin());
            pstmt.setString(5, currentUser.getName());
            pstmt.setString(6, currentUser.getSurname());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    public void deletePlant(String name) throws SQLException {
        connection.setAutoCommit(false);
        try {
            String getPlantInfoSql = "SELECT id, plant_type FROM plants WHERE name = ?";
            int plantId = -1;
            String plantType = null;
            
            try (PreparedStatement pstmt = connection.prepareStatement(getPlantInfoSql)) {
                pstmt.setString(1, name);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    plantId = rs.getInt("id");
                    plantType = rs.getString("plant_type");
                } else {
                    throw new SQLException("Plant not found: " + name);
                }
            }

            String deleteSubtypeSql;
            if ("Vascular".equals(plantType)) {
                deleteSubtypeSql = "DELETE FROM vascular_plants WHERE plant_id = ?";
            } else if ("NonVascular".equals(plantType)) {
                deleteSubtypeSql = "DELETE FROM non_vascular_plants WHERE plant_id = ?";
            } else {
                throw new SQLException("Invalid plant type: " + plantType);
            }

            try (PreparedStatement pstmt = connection.prepareStatement(deleteSubtypeSql)) {
                pstmt.setInt(1, plantId);
                pstmt.executeUpdate();
            }

            String deletePlantSql = "DELETE FROM plants WHERE id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(deletePlantSql)) {
                pstmt.setInt(1, plantId);
                pstmt.executeUpdate();
            }

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
    
    public boolean deleteUser(String name, String surname) throws SQLException {
	    String sql = "DELETE FROM users WHERE name = ? AND surname = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
	        pstmt.setString(1, name);
	        pstmt.setString(2, surname);
	        int affectedRows = pstmt.executeUpdate();
	        return affectedRows > 0;
	    }
	}

    public List<Plant> viewAllPlants() throws SQLException {
        List<Plant> plants = new ArrayList<>();
        String sql = "SELECT p.id, p.name, p.scientific_name, p.water_needs, " +
                    "p.is_endangered, p.general_info, p.plant_type, p.has_flowers, p.reproduces_by_spores " +
                    "FROM plants p";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String scientificName = rs.getString("scientific_name");
                String waterNeeds = rs.getString("water_needs");
                boolean isEndangered = rs.getBoolean("is_endangered");
                String generalInfo = rs.getString("general_info");
                String plantType = rs.getString("plant_type");
                boolean hasFlowers = rs.getBoolean("has_flowers");
                boolean reproducesBySpores = rs.getBoolean("reproduces_by_spores");
                
                if ("NonVascular".equals(plantType)) {
                    plants.add(new NonVascularPlant(name, scientificName, hasFlowers, 
                            waterNeeds, isEndangered, generalInfo, reproducesBySpores));
                } else if ("Vascular".equals(plantType)) {
                    String vSql = "SELECT has_seeds FROM vascular_plants WHERE plant_id = ?";
                    try (PreparedStatement vPstmt = connection.prepareStatement(vSql)) {
                        vPstmt.setInt(1, id);
                        try (ResultSet vRs = vPstmt.executeQuery()) {
                            if (vRs.next()) {
                                boolean hasSeeds = vRs.getBoolean("has_seeds");
                                plants.add(new VascularPlant(name, scientificName, hasFlowers, 
                                        waterNeeds, isEndangered, generalInfo, 
                                        hasSeeds, reproducesBySpores));
                            }
                        }
                    }
                }
            }
        }
        return plants;
    }
    
    public List<Plant> viewPlants(String keyword) throws SQLException {
        List<Plant> plants = new ArrayList<>();
        String sql = "SELECT p.id, p.name, p.scientific_name, p.water_needs, " +
                     "p.is_endangered, p.general_info, p.plant_type, p.has_flowers, p.reproduces_by_spores " +
                     "FROM plants p WHERE p.name LIKE ? OR p.scientific_name LIKE ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, keyword + "%");
            pstmt.setString(2, keyword + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String scientificName = rs.getString("scientific_name");
                    String waterNeeds = rs.getString("water_needs");
                    boolean isEndangered = rs.getBoolean("is_endangered");
                    String generalInfo = rs.getString("general_info");
                    String plantType = rs.getString("plant_type");
                    boolean hasFlowers = rs.getBoolean("has_flowers");
                    boolean reproducesBySpores = rs.getBoolean("reproduces_by_spores");
                    
                    if ("NonVascular".equals(plantType)) {
                        plants.add(new NonVascularPlant(name, scientificName, hasFlowers, 
                                waterNeeds, isEndangered, generalInfo, reproducesBySpores));
                    } else if ("Vascular".equals(plantType)) {
                        String vSql = "SELECT has_seeds FROM vascular_plants WHERE plant_id = ?";
                        try (PreparedStatement vPstmt = connection.prepareStatement(vSql)) {
                            vPstmt.setInt(1, id);
                            try (ResultSet vRs = vPstmt.executeQuery()) {
                                if (vRs.next()) {
                                    boolean hasSeeds = vRs.getBoolean("has_seeds");
                                    plants.add(new VascularPlant(name, scientificName, hasFlowers, 
                                            waterNeeds, isEndangered, generalInfo, 
                                            hasSeeds, reproducesBySpores));
                                }
                            }
                        }
                    }
                }
            }
        }
        return plants;
    }
    
    // Adding to database
    /*public static void main(String[] args) {
        try {
            Database db = Database.getInstance();
            
            Admin admin = new Admin("Admin", "Admin", "12345", true);
            db.addUser(admin);
            System.out.println("Admin user added successfully.");

            VascularPlant rose = new VascularPlant("Rose", "Rosa", true, 
                "Moderate", false, "Popular flowering plant", true, false);
            
            VascularPlant fern = new VascularPlant("Fern", "Polypodiopsida", false, 
                "High", false, "Non-flowering vascular plant", false, true);
            
            VascularPlant oak = new VascularPlant("Oak", "Quercus", false, 
                "Low", false, "Large deciduous tree", true, false);
            
            NonVascularPlant moss = new NonVascularPlant("Moss", "Bryophyta", false, 
                "High", false, "Small non-vascular plant", true);
            
            NonVascularPlant liverwort = new NonVascularPlant("Liverwort", "Marchantiophyta", false, 
                "High", true, "Non-vascular plant similar to moss", true);
            
            db.addPlant(rose);
            db.addPlant(fern);
            db.addPlant(oak);
            db.addPlant(moss);
            db.addPlant(liverwort);
            
            System.out.println("Successfully added plants to the database.");
            
            System.out.println("\nAll plants in database:");
            db.viewAllPlants().forEach(System.out::println);
            
            System.out.println("\nAdmin user details:");
            System.out.println(db.getUser("Admin", "Admin"));
            
        } catch (Exception e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }*/
}