package plants;

public class NonVascularPlant extends Plant {
    
    public NonVascularPlant() {
        super("Unknown", "Unknown", "Moderate", false, "No information available", false, false);
    }
    
    public NonVascularPlant(String name, String scientificName, 
            boolean hasFlowers, String waterNeeds, 
            boolean isEndangered, String generalInfo,
            boolean reproducesBySpores) {
        super(name, scientificName, waterNeeds, isEndangered, generalInfo,  hasFlowers,  reproducesBySpores);
    }
    
    public String getInfo() {
        return String.format("Non-Vascular Plant Information:\n" +
                "Name: %s\nScientific Name: %s\n" +
                "Has Flowers: %b\nWater Needs: %s\n" +
                "Endangered: %b\nReproduces by Spores: %b\n" +
                "General Info: %s",
                getName(), getScientificName(),
                isHasFlowers(), getWaterNeeds(),
                isEndangered() ? "is endangered" : "is not endangered", isReproducesBySpores(),
                getGeneralInfo());
    }

}