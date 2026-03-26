package dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class CollectionPoint {
    private int id;
    private String adresse;
    private int capaciteMax;
    private List<WasteType> acceptedWasteTypes;

    public CollectionPoint() {
        this.acceptedWasteTypes = new ArrayList<>();
    }

    public CollectionPoint(int id, String adresse, int capaciteMax) {
        this.id = id;
        this.adresse = adresse;
        this.capaciteMax = capaciteMax;
        this.acceptedWasteTypes = new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public int getCapaciteMax() { return capaciteMax; }
    public void setCapaciteMax(int capaciteMax) { this.capaciteMax = capaciteMax; }
    public List<WasteType> getAcceptedWasteTypes() { return acceptedWasteTypes; }
    public void setAcceptedWasteTypes(List<WasteType> acceptedWasteTypes) { this.acceptedWasteTypes = acceptedWasteTypes; }
    public void addWasteType(WasteType wt) {
        this.acceptedWasteTypes.add(wt);
    }
}
