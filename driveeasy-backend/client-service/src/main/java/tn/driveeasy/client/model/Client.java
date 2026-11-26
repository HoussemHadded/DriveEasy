package tn.driveeasy.client.model;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class Client {
    private Long id;
    @NotBlank private String cin;
    @NotBlank private String nom;
    @NotBlank private String prenom;
    @NotNull @Past private LocalDate dateNaissance;
    @Email @NotBlank private String email;
    @NotBlank @Pattern(regexp="^[0-9+() .-]{6,20}$", message="Numéro de téléphone invalide") private String telephone;
    @NotBlank private String adresse;
    @NotBlank private String numeroPermis;
    @NotNull private LocalDate dateExpirationPermis;
    private CategorieClient categorieClient = CategorieClient.STANDARD;
    private LocalDate dateInscription = LocalDate.now();
    private int locationsTerminees;

    public Long getId() { return id; } public void setId(Long id) { this.id=id; }
    public String getCin(){return cin;} public void setCin(String v){cin=v;}
    public String getNom(){return nom;} public void setNom(String v){nom=v;}
    public String getPrenom(){return prenom;} public void setPrenom(String v){prenom=v;}
    public LocalDate getDateNaissance(){return dateNaissance;} public void setDateNaissance(LocalDate v){dateNaissance=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getTelephone(){return telephone;} public void setTelephone(String v){telephone=v;}
    public String getAdresse(){return adresse;} public void setAdresse(String v){adresse=v;}
    public String getNumeroPermis(){return numeroPermis;} public void setNumeroPermis(String v){numeroPermis=v;}
    public LocalDate getDateExpirationPermis(){return dateExpirationPermis;} public void setDateExpirationPermis(LocalDate v){dateExpirationPermis=v;}
    public CategorieClient getCategorieClient(){return categorieClient;} public void setCategorieClient(CategorieClient v){categorieClient=v;}
    public LocalDate getDateInscription(){return dateInscription;} public void setDateInscription(LocalDate v){dateInscription=v;}
    public int getLocationsTerminees(){return locationsTerminees;} public void setLocationsTerminees(int v){locationsTerminees=v;}
}
