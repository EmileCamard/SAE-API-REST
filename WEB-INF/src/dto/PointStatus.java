package dto;

public class PointStatus {
    private int id;
    private String adresse;
    private double tauxRemplissage;
    private boolean full;

    public PointStatus(int id, String adresse, double tauxRemplissage, boolean full) {
        this.id = id;
        this.adresse = adresse;
        this.tauxRemplissage = tauxRemplissage;
        this.full = full;
    }

    public int getId() { return id; }
    public String getAdresse() { return adresse; }
    public double getTauxRemplissage() { return tauxRemplissage; }
    public boolean isFull() { return full; }
}
