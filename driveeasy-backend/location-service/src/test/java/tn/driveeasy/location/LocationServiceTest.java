package tn.driveeasy.location;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;
import tn.driveeasy.location.dto.RequestDtos.CreateRental;
import tn.driveeasy.location.model.Location;
import tn.driveeasy.location.repository.LocationRepository;
import tn.driveeasy.location.service.LocationService;
import tn.driveeasy.location.dto.RequestDtos.ReturnRental;
import tn.driveeasy.location.model.StatutLocation;

class LocationServiceTest {
    @Test
    void rejectsOverlappingReservations(){
        LocationRepository repo=new LocationRepository();
        Location existing=new Location();
        existing.setClientId(1L); existing.setVehiculeId(1L);
        existing.setDateDebut(LocalDate.now().plusDays(10));
        existing.setDateFinPrevue(LocalDate.now().plusDays(15));
        repo.save(existing);

        RestTemplate http=mock(RestTemplate.class);
        when(http.getForObject(contains("/eligibilite"), eq(Map.class))).thenReturn(Map.of("eligible",true));
        when(http.getForObject(contains("/vehicules/1"), eq(Map.class)))
            .thenReturn(Map.of("statut","DISPONIBLE","prixJournalier",75));
        when(http.getForObject(contains("/clients/1"), eq(Map.class)))
            .thenReturn(Map.of("categorieClient","STANDARD"));

        LocationService service=new LocationService(repo,http);
        CreateRental overlapping=new CreateRental(1L,1L,
            LocalDate.now().plusDays(12),LocalDate.now().plusDays(13));
        assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.create(overlapping));
    }

    @Test
    void returnsUnavailableVehiclesForOverlappingPeriod(){
        LocationRepository repo=new LocationRepository();
        Location existing=new Location();
        existing.setVehiculeId(3L);
        existing.setDateDebut(LocalDate.now().plusDays(5));
        existing.setDateFinPrevue(LocalDate.now().plusDays(8));
        repo.save(existing);
        LocationService service=new LocationService(repo,mock(RestTemplate.class));

        assertEquals(java.util.List.of(3L),
            service.unavailableVehicleIds(LocalDate.now().plusDays(7),LocalDate.now().plusDays(10)));
    }
    @Test
    void normalReturnHasNoPenalty(){
        LocationRepository repo=new LocationRepository();
        Location rental=new Location();
        rental.setClientId(1L); rental.setVehiculeId(1L);
        rental.setDateDebut(LocalDate.now().minusDays(3)); rental.setDateFinPrevue(LocalDate.now());
        rental.setKmDepart(12000L); rental.setPrixJournalierApplique(new java.math.BigDecimal("75"));
        rental.setMontantTotal(new java.math.BigDecimal("225")); rental.setStatut(StatutLocation.EN_COURS);
        repo.save(rental);
        RestTemplate http=mock(RestTemplate.class);
        when(http.getForObject(contains("/vehicules/1"),eq(Map.class))).thenReturn(Map.of("kilometrage",12000));
        LocationService service=new LocationService(repo,http);
        Location returned=service.returnVehicle(rental.getId(),new ReturnRental(12100L,LocalDate.now()));
        assertEquals(StatutLocation.TERMINEE,returned.getStatut());
        assertEquals(0,java.math.BigDecimal.ZERO.compareTo(returned.getPenalite()));
    }
    @Test
    void lateReturnCalculatesPenaltyAndTotal(){
        LocationRepository repo=new LocationRepository();
        Location rental=new Location();
        rental.setClientId(1L); rental.setVehiculeId(1L);
        rental.setDateDebut(LocalDate.now().minusDays(5)); rental.setDateFinPrevue(LocalDate.now().minusDays(2));
        rental.setKmDepart(12000L); rental.setPrixJournalierApplique(new java.math.BigDecimal("75"));
        rental.setMontantTotal(new java.math.BigDecimal("225")); rental.setStatut(StatutLocation.EN_COURS);
        repo.save(rental);
        RestTemplate http=mock(RestTemplate.class);
        when(http.getForObject(contains("/vehicules/1"),eq(Map.class))).thenReturn(Map.of("kilometrage",12000));
        LocationService service=new LocationService(repo,http);
        Location returned=service.returnVehicle(rental.getId(),new ReturnRental(12150L,LocalDate.now()));
        assertEquals(0,returned.getPenalite().compareTo(new java.math.BigDecimal("225.00")));
        assertEquals(0,returned.getMontantTotal().compareTo(new java.math.BigDecimal("450.000")));
    }
    @Test
    void repeatedReturnIsRejected(){
        LocationRepository repo=new LocationRepository();
        Location rental=new Location();
        rental.setClientId(1L); rental.setVehiculeId(1L);
        rental.setDateDebut(LocalDate.now().minusDays(2)); rental.setDateFinPrevue(LocalDate.now());
        rental.setKmDepart(12000L); rental.setPrixJournalierApplique(new java.math.BigDecimal("75"));
        rental.setMontantTotal(new java.math.BigDecimal("150")); rental.setStatut(StatutLocation.EN_COURS);
        repo.save(rental);
        RestTemplate http=mock(RestTemplate.class);
        when(http.getForObject(contains("/vehicules/1"),eq(Map.class))).thenReturn(Map.of("kilometrage",12000));
        LocationService service=new LocationService(repo,http);
        service.returnVehicle(rental.getId(),new ReturnRental(12100L,LocalDate.now()));
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
            ()->service.returnVehicle(rental.getId(),new ReturnRental(12200L,LocalDate.now())));
    }
}
