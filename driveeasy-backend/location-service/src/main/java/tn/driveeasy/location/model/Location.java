package tn.driveeasy.location.model;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
public class Location {
    private Long id, clientId, vehiculeId;
    private LocalDate dateDebut, dateFinPrevue, dateRetourEffectif;
    private Long kmDepart, kmRetour;
    private BigDecimal prixJournalierApplique, montantTotal, penalite;
    private StatutLocation statut;
    private LocalDateTime dateCreation;
    private boolean loyaltySynchronized;
    public Location(){montantTotal=BigDecimal.ZERO;penalite=BigDecimal.ZERO;statut=StatutLocation.RESERVEE;dateCreation=LocalDateTime.now();loyaltySynchronized=false;}
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Long getClientId(){return clientId;} public void setClientId(Long v){clientId=v;}
    public Long getVehiculeId(){return vehiculeId;} public void setVehiculeId(Long v){vehiculeId=v;}
    public LocalDate getDateDebut(){return dateDebut;} public void setDateDebut(LocalDate v){dateDebut=v;}
    public LocalDate getDateFinPrevue(){return dateFinPrevue;} public void setDateFinPrevue(LocalDate v){dateFinPrevue=v;}
    public LocalDate getDateRetourEffectif(){return dateRetourEffectif;} public void setDateRetourEffectif(LocalDate v){dateRetourEffectif=v;}
    public Long getKmDepart(){return kmDepart;} public void setKmDepart(Long v){kmDepart=v;}
    public Long getKmRetour(){return kmRetour;} public void setKmRetour(Long v){kmRetour=v;}
    public BigDecimal getPrixJournalierApplique(){return prixJournalierApplique;} public void setPrixJournalierApplique(BigDecimal v){prixJournalierApplique=v;}
    public BigDecimal getMontantTotal(){return montantTotal;} public void setMontantTotal(BigDecimal v){montantTotal=v;}
    public BigDecimal getPenalite(){return penalite;} public void setPenalite(BigDecimal v){penalite=v;}
    public StatutLocation getStatut(){return statut;} public void setStatut(StatutLocation v){statut=v;}
    public LocalDateTime getDateCreation(){return dateCreation;} public void setDateCreation(LocalDateTime v){dateCreation=v;}
    public boolean isLoyaltySynchronized(){return loyaltySynchronized;} public void setLoyaltySynchronized(boolean v){loyaltySynchronized=v;}
}
