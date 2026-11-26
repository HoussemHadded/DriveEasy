package tn.driveeasy.vehicule;
import org.junit.jupiter.api.Test;
import tn.driveeasy.vehicule.model.*;
import tn.driveeasy.vehicule.repository.VehiculeRepository;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import tn.driveeasy.vehicule.service.VehiculeService;
class VehiculeRepositoryTest {
    @Test void demoAndLookupByRegistrationWork(){
        VehiculeRepository repo=new VehiculeRepository();
        assertTrue(repo.findByImmatriculation("TN-101-TO").isPresent());
    }
    @Test void savesVehicleInMemory(){
        VehiculeRepository repo=new VehiculeRepository();
        Vehicule v=new Vehicule();v.setImmatriculation("TEST-001");v.setMarque("Test");v.setModele("One");
        v.setAnnee(2024);v.setCouleur("Rouge");v.setCarburant(Carburant.ESSENCE);v.setBoite(Boite.MANUELLE);
        v.setNbPlaces(5);v.setKilometrage(100);v.setPrixJournalier(new BigDecimal("50"));
        assertNotNull(repo.save(v).getId());
    }
    @Test void returnPersistsMileageAndAvailableStatus(){
        VehiculeRepository repo=new VehiculeRepository();
        VehiculeService service=new VehiculeService(repo);
        Vehicule returned=service.returnFromRental(1L,12500);
        assertEquals(12500, repo.findById(1L).orElseThrow().getKilometrage());
        assertEquals(StatutVehicule.DISPONIBLE, repo.findById(1L).orElseThrow().getStatut());
        assertEquals(12500, returned.getKilometrage());
    }
    @Test void returnRejectsLowerMileage(){
        VehiculeRepository repo=new VehiculeRepository();
        VehiculeService service=new VehiculeService(repo);
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
            ()->service.returnFromRental(1L,100));
    }
}
