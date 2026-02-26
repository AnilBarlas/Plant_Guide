package plants;

public abstract class Plant {
	
	private String name;
	private String scientificName;
	private boolean hasFlowers;
	private String waterNeeds;
	private boolean isEndangered;
	private String generalInfo;
	private boolean reproducesBySpores;
	 
	public abstract String getInfo();
	
	public Plant(String name, String scientificName, String waterNeeds, boolean isEndangered, String generalInfo, boolean hasFlowers, boolean reproducesBySpores) {
		
		this.name=name;
		this.scientificName=scientificName;
		this.hasFlowers=hasFlowers;
		this.waterNeeds=waterNeeds;
		this.isEndangered=isEndangered;
		this.generalInfo=generalInfo;
		this.reproducesBySpores=reproducesBySpores;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getScientificName() {
		return scientificName;
	}

	public void setScientificName(String scientificName) {
		this.scientificName = scientificName;
	}

	public boolean isHasFlowers() {
		return hasFlowers;
	}

	public void setHasFlowers(boolean hasFlowers) {
		this.hasFlowers = hasFlowers;
	}

	public String getWaterNeeds() {
		return waterNeeds;
	}

	public void setWaterNeeds(String waterNeeds) {
		this.waterNeeds = waterNeeds;
	}
	
	public boolean isEndangered() {
		return isEndangered;
	}

	public void setEndangered(boolean isEndangered) {
		this.isEndangered = isEndangered;
	}

	public String getGeneralInfo() {
		return generalInfo;
	}

	public void setGeneralInfo(String generalInfo) {
		this.generalInfo = generalInfo;
	}
	
	public boolean isReproducesBySpores() {
		return reproducesBySpores;
	}

	public void setReproducesBySpores(boolean reproducesBySpores) {
		this.reproducesBySpores = reproducesBySpores;
	}

}
