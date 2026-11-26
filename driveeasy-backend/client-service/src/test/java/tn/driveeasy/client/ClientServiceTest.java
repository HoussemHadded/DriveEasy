package tn.driveeasy.client;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import tn.driveeasy.client.model.*;
import tn.driveeasy.client.repository.ClientRepository;
import tn.driveeasy.client.service.ClientService;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Map;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
class ClientServiceTest {
    @Test void rejectsUnder21(){
        ClientService service=new ClientService(new ClientRepository());
        Client c=new Client();c.setCin("TEST");c.setNom("Test");c.setPrenom("User");
        c.setDateNaissance(LocalDate.now().minusYears(20));c.setEmail("test@example.com");
        c.setTelephone("1");c.setAdresse("Tunis");c.setNumeroPermis("P1");
        c.setDateExpirationPermis(LocalDate.now().plusYears(1));
        assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.create(c));
    }
    @Test void demoClientIsEligible(){
        ClientService service=new ClientService(new ClientRepository());
        assertTrue(service.eligibility(1L).eligible());
    }
    @Test void loyaltyUpdateIsNotDuplicatedByRentalId(){
        ClientRepository repo=new ClientRepository();
        ClientService service=new ClientService(repo);
        Client first=service.completedRental(1L,99L);
        Client second=service.completedRental(1L,99L);
        assertEquals(1, first.getLocationsTerminees());
        assertEquals(1, second.getLocationsTerminees());
    }
    @Test void deleteAllowsClientWithoutActiveRentals(){
        ClientRepository repo=new ClientRepository();
        RestTemplate http=mock(RestTemplate.class);
        when(http.getForObject(anyString(), eq(Map[].class))).thenReturn(new Map[]{Map.of("statut","TERMINEE")});
        ClientService service=new ClientService(repo,http);
        assertDoesNotThrow(()->service.delete(1L));
        assertTrue(repo.findById(1L).isEmpty());
    }
    @Test void deleteBlocksReservation(){
        RestTemplate http=mock(RestTemplate.class);
        when(http.getForObject(anyString(), eq(Map[].class))).thenReturn(new Map[]{Map.of("statut","RESERVEE")});
        ClientService service=new ClientService(new ClientRepository(),http);
        org.springframework.web.server.ResponseStatusException ex=assertThrows(
            org.springframework.web.server.ResponseStatusException.class,()->service.delete(1L));
        assertEquals(409,ex.getStatusCode().value());
    }
    @Test void deleteBlocksActiveRental(){
        RestTemplate http=mock(RestTemplate.class);
        when(http.getForObject(anyString(), eq(Map[].class))).thenReturn(new Map[]{Map.of("statut","EN_COURS")});
        ClientService service=new ClientService(new ClientRepository(),http);
        assertEquals(409,assertThrows(
            org.springframework.web.server.ResponseStatusException.class,()->service.delete(1L)).getStatusCode().value());
    }
    @Test void deleteHandlesLocationServiceFailure(){
        RestTemplate http=mock(RestTemplate.class);
        when(http.getForObject(anyString(), eq(Map[].class))).thenThrow(new RestClientException("unavailable"));
        ClientService service=new ClientService(new ClientRepository(),http);
        org.springframework.web.server.ResponseStatusException ex=assertThrows(
            org.springframework.web.server.ResponseStatusException.class,()->service.delete(1L));
        assertEquals(503,ex.getStatusCode().value());
    }
}
