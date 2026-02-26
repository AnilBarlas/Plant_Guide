package plants;

public class VascularPlant extends Plant {
    
    private boolean hasSeeds;
    
    public VascularPlant() {
        super("Unknown", "Unknown", "Moderate", false, "No information available", false, false);
        this.hasSeeds = false;
    }
    
    public VascularPlant(String name, String scientificName, 
            boolean hasFlowers, String waterNeeds, 
            boolean isEndangered, String generalInfo,
            boolean hasSeeds, boolean reproducesBySpores) {
        super(name, scientificName, waterNeeds, isEndangered, generalInfo,  hasFlowers,  reproducesBySpores);
        this.hasSeeds = hasSeeds;
    }
    
    public String getInfo() {
        return String.format("Vascular Plant Information:\n" +
                "Name: %s\nScientific Name: %s\n" +
                "Has Flowers: %b\nWater Needs: %s\n" +
                "Endangered: %b\nHas Seeds: %b\n" +
                "General Info: %s",
                getName(), getScientificName(),
                isHasFlowers(), getWaterNeeds(),
                isEndangered() ? "is endangered" : "is not endangered", isHasSeeds(),
                getGeneralInfo());
    }
    
    public boolean isHasSeeds() {
        return hasSeeds;
    }

    public void setHasSeeds(boolean hasSeeds) {
        this.hasSeeds = hasSeeds;
    }
}
