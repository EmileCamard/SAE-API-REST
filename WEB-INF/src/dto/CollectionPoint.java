package dto;

import java.util.ArrayList;

public class CollectionPoint {

    private int id;
    private String adresse;
    private int capaciteMax;

    private ArrayList<WasteType> wasteTypes;

    public CollectionPoint() {}

    public CollectionPoint(int id, String adresse, int capaciteMax) {
        this.id = id;
        this.adresse = adresse;
        this.capaciteMax = capaciteMax;
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getAddresse() { return adresse; }

    public void setAddresse(String adresse) { this.adresse = adresse; }

    public int getCapaciteMax() { return capaciteMax; }

    public void setCapaciteMax(int capaciteMax) { this.capaciteMax = capaciteMax; }

    public ArrayList<WasteType> getWasteTypes() { return wasteTypes; }

    public void setWasteTypes(ArrayList<WasteType> wasteTypes) {
        this.wasteTypes = wasteTypes;
    }
}