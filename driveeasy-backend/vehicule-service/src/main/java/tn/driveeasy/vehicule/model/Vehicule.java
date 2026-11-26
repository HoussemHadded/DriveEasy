package tn.driveeasy.vehicule.model;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class Vehicule {
    private Long id;
    @NotBlank private String immatriculation;
    @NotBlank private String marque;
    @NotBlank private String modele;
    @Min(1900) @Max(2100) private int annee;
    @NotBlank private String couleur;
    @NotNull private Carburant carburant;
    @NotNull private Boite boite;
    @Min(1) @Max(9) private int nbPlaces;
    @PositiveOrZero private long kilometrage;
    @NotNull @DecimalMin("0.01") private BigDecimal prixJournalier;
    @NotNull private StatutVehicule statut = StatutVehicule.DISPONIBLE;
    private String imageUrl;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getImmatriculation() { return immatriculation; } public void setImmatriculation(String v) { this.immatriculation = v; }
    public String getMarque() { return marque; } public void setMarque(String v) { this.marque = v; }
    public String getModele() { return modele; } public void setModele(String v) { this.modele = v; }
    public int getAnnee() { return annee; } public void setAnnee(int v) { this.annee = v; }
    public String getCouleur() { return couleur; } public void setCouleur(String v) { this.couleur = v; }
    public Carburant getCarburant() { return carburant; } public void setCarburant(Carburant v) { this.carburant = v; }
    public Boite getBoite() { return boite; } public void setBoite(Boite v) { this.boite = v; }
    public int getNbPlaces() { return nbPlaces; } public void setNbPlaces(int v) { this.nbPlaces = v; }
    public long getKilometrage() { return kilometrage; } public void setKilometrage(long v) { this.kilometrage = v; }
    public BigDecimal getPrixJournalier() { return prixJournalier; } public void setPrixJournalier(BigDecimal v) { this.prixJournalier = v; }
    public StatutVehicule getStatut() { return statut; } public void setStatut(StatutVehicule v) { this.statut = v; }
    public String getImageUrl() { return imageUrl; } public void setImageUrl(String v) { this.imageUrl = v; }
}
