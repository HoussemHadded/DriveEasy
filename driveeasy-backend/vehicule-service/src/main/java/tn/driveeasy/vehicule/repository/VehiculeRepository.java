package tn.driveeasy.vehicule.repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;
import tn.driveeasy.vehicule.model.Vehicule;

@Repository
public class VehiculeRepository {
    private final Map<Long, Vehicule> vehicles = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public VehiculeRepository() {
        createDemo("TN-101-TO", "Renault", "Clio 5", 2024, "Blanc", "ESSENCE", "MANUELLE", 5, 12000, "75.000");
        createDemo("TN-202-TO", "Peugeot", "208", 2023, "Bleu", "ESSENCE", "AUTOMATIQUE", 5, 26000, "85.000");
        createDemo("TN-303-TO", "Hyundai", "Tucson", 2025, "Noir", "HYBRIDE", "AUTOMATIQUE", 5, 9000, "140.000");
    }

    public List<Vehicule> findAll() { return new ArrayList<>(vehicles.values()); }
    public Optional<Vehicule> findById(Long id) { return Optional.ofNullable(vehicles.get(id)); }
    public Optional<Vehicule> findByImmatriculation(String value) {
        return vehicles.values().stream().filter(v -> v.getImmatriculation().equalsIgnoreCase(value)).findFirst();
    }
    public Vehicule save(Vehicule v) {
        if (v.getId() == null) v.setId(sequence.incrementAndGet());
        vehicles.put(v.getId(), v);
        return v;
    }
    public boolean deleteById(Long id) { return vehicles.remove(id) != null; }

    private void createDemo(String reg, String marque, String modele, int year, String color,
                            String fuel, String box, int seats, long km, String price) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(reg); v.setMarque(marque); v.setModele(modele); v.setAnnee(year);
        v.setCouleur(color); v.setCarburant(Enum.valueOf(tn.driveeasy.vehicule.model.Carburant.class, fuel));
        v.setBoite(Enum.valueOf(tn.driveeasy.vehicule.model.Boite.class, box)); v.setNbPlaces(seats);
        v.setKilometrage(km); v.setPrixJournalier(new java.math.BigDecimal(price));
        v.setStatut(tn.driveeasy.vehicule.model.StatutVehicule.DISPONIBLE);
        v.setImageUrl("https://images.unsplash.com/photo-1494976388531-d1058494cdd8");
        save(v);
    }
}
