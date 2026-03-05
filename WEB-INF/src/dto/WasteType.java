package dto;

public class WasteType {
    private int id;
    private String nom;
    private int pointsPerKilo;
    
    public WasteType(int id, String nom, int pointsPerKilo){
        this.id=id;
        this.nom=nom;
        this.pointsPerKilo=pointsPerKilo;
    }

    public WasteType(String nom, int ppk){
        this(0, nom, ppk);
    }
    
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getNom() {
        return nom;
    }
    public void setNom(String nom) {
        this.nom = nom;
    }
    public int getPointsPerKilo() {
        return pointsPerKilo;
    }
    public void setPointsPerKilo(int pointsPerKilo) {
        this.pointsPerKilo = pointsPerKilo;
    }
}
