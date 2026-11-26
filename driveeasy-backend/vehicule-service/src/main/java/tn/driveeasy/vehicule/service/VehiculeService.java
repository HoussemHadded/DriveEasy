package tn.driveeasy.vehicule.service;

import java.time.Year;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.driveeasy.vehicule.model.*;
import tn.driveeasy.vehicule.repository.VehiculeRepository;

@Service
public class VehiculeService {
    private final VehiculeRepository repository;
    public VehiculeService(VehiculeRepository repository) { this.repository = repository; }

    public List<Vehicule> findAll(Carburant carburant, StatutVehicule statut, java.math.BigDecimal prixMax) {
        return repository.findAll().stream()
            .filter(v -> carburant == null || v.getCarburant() == carburant)
            .filter(v -> statut == null || v.getStatut() == statut)
            .filter(v -> prixMax == null || v.getPrixJournalier().compareTo(prixMax) <= 0)
            .toList();
    }
    public Vehicule findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Véhicule introuvable"));
    }
    public Vehicule create(Vehicule input) {
        validate(input);
        if (repository.findByImmatriculation(input.getImmatriculation()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Immatriculation déjà utilisée");
        input.setId(null);
        return repository.save(input);
    }
    public Vehicule update(Long id, Vehicule input) {
        Vehicule existing = findById(id);
        validate(input);
        repository.findByImmatriculation(input.getImmatriculation())
            .filter(v -> !v.getId().equals(id))
            .ifPresent(v -> { throw new ResponseStatusException(HttpStatus.CONFLICT, "Immatriculation déjà utilisée"); });
        input.setId(id); return repository.save(input);
    }
    public void delete(Long id) {
        Vehicule v = findById(id);
        if (v.getStatut() == StatutVehicule.LOUE)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un véhicule loué ne peut pas être supprimé");
        repository.deleteById(id);
    }
    public Vehicule updateStatus(Long id, StatutVehicule statut) {
        Vehicule v = findById(id); v.setStatut(statut); return repository.save(v);
    }
    public Vehicule returnFromRental(Long id, long kmRetour) {
        Vehicule v = findById(id);
        if (kmRetour < v.getKilometrage())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Kilométrage retour invalide");
        v.setKilometrage(kmRetour);
        v.setStatut(StatutVehicule.DISPONIBLE);
        return repository.save(v);
    }
    public List<Vehicule> disponibles() {
        return repository.findAll().stream().filter(v -> v.getStatut() == StatutVehicule.DISPONIBLE).toList();
    }
    private void validate(Vehicule v) {
        if (v.getAnnee() > Year.now().getValue())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'année ne peut pas être future");
        if (v.getPrixJournalier() == null || v.getPrixJournalier().signum() <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le prix journalier doit être positif");
    }
}
