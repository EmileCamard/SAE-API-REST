package dto;

import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("wasteType")
public class WasteType {
    private int id;
    private String nom;
    private int pointsPerKilo;

    public WasteType() {}

    public WasteType(int id, String nom, int pointsPerKilo) {
        this.id = id;
        this.nom = nom;
        this.pointsPerKilo = pointsPerKilo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public int getPointsPerKilo() { return pointsPerKilo; }
    public void setPointsPerKilo(int pointsPerKilo) { this.pointsPerKilo = pointsPerKilo; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WasteType wasteType = (WasteType) o;
        return id == wasteType.id;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id);
    }
}
