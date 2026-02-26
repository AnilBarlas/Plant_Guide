package file;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import plants.Plant;
import users.User;

public class File {
    
    public static void writeUsers(List<User> users, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("=== USER LIST ===\n\n");
            for (User user : users) {
                writer.write("Name: " + user.getName() + "\n");
                writer.write("Surname: " + user.getSurname() + "\n");
                writer.write("User Type: " + (user.getisAdmin() ? "Admin" : "Regular User") + "\n");
                writer.write("----------------------------\n");
            }
            writer.write("\nTotal Users: " + users.size());
        } catch (IOException e) {
            System.err.println("Error writing users to file: " + e.getMessage());
        }
    }
    
    public static void writePlants(List<Plant> plants, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("=== PLANT LIST ===\n\n");
            for (Plant plant : plants) {
                writer.write("Name: " + plant.getName() + "\n");
                writer.write("Scientific Name: " + plant.getScientificName() + "\n");
                writer.write("Water Needs: " + plant.getWaterNeeds() + "\n");
                writer.write("Endangered: " + (plant.isEndangered() ? "Yes" : "No") + "\n");
                writer.write("Has Flowers: " + (plant.isHasFlowers() ? "Yes" : "No") + "\n");
                writer.write("Plant Type: " + plant.getClass().getSimpleName() + "\n");
                writer.write("General Info: " + plant.getGeneralInfo() + "\n");
                writer.write("----------------------------\n");
            }
            writer.write("\nTotal Plants: " + plants.size());
        } catch (IOException e) {
            System.err.println("Error writing plants to file: " + e.getMessage());
        }
    }
    
    public static void writeSelectedPlant(Plant plant, String filePath) {
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("=== PLANT DETAILS ===\n\n");
            writer.write("Name: " + plant.getName() + "\n");
            writer.write("Scientific Name: " + plant.getScientificName() + "\n");
            writer.write("Water Needs: " + plant.getWaterNeeds() + "\n");
            writer.write("Endangered: " + (plant.isEndangered() ? "Yes" : "No") + "\n");
            writer.write("Has Flowers: " + (plant.isHasFlowers() ? "Yes" : "No") + "\n");
            writer.write("Plant Type: " + plant.getClass().getSimpleName() + "\n");
            
            if (plant instanceof plants.NonVascularPlant) {
                plants.NonVascularPlant nvp = (plants.NonVascularPlant) plant;
                writer.write("Reproduces by Spores: " + (nvp.isReproducesBySpores() ? "Yes" : "No") + "\n");
            } else if (plant instanceof plants.VascularPlant) {
                plants.VascularPlant vp = (plants.VascularPlant) plant;
                writer.write("Has Seeds: " + (vp.isHasSeeds() ? "Yes" : "No") + "\n");
            }
            writer.write("General Info: " + plant.getGeneralInfo() + "\n");
        } catch (IOException e) {
            System.err.println("Error writing selected plant to file: " + e.getMessage());
        }
    }
}