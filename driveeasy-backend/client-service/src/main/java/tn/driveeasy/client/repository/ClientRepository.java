package tn.driveeasy.client.repository;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;
import tn.driveeasy.client.model.*;

@Repository
public class ClientRepository {
    private final Map<Long, Client> clients = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();
    public ClientRepository() {
        Client c = new Client();
        c.setCin("01234567"); c.setNom("Hadded"); c.setPrenom("Houssem");
        c.setDateNaissance(LocalDate.now().minusYears(25)); c.setEmail("houssem@example.com");
        c.setTelephone("22111222"); c.setAdresse("Tunis"); c.setNumeroPermis("TN123456");
        c.setDateExpirationPermis(LocalDate.now().plusYears(3)); c.setCategorieClient(CategorieClient.STANDARD);
        save(c);
    }
    public List<Client> findAll(){return new ArrayList<>(clients.values());}
    public Optional<Client> findById(Long id){return Optional.ofNullable(clients.get(id));}
    public Optional<Client> findByCin(String cin){return clients.values().stream().filter(c->c.getCin().equalsIgnoreCase(cin)).findFirst();}
    public Optional<Client> findByEmail(String email){return clients.values().stream().filter(c->c.getEmail().equalsIgnoreCase(email)).findFirst();}
    public Optional<Client> findByPermis(String permis){return clients.values().stream().filter(c->c.getNumeroPermis().equalsIgnoreCase(permis)).findFirst();}
    public Client save(Client c){if(c.getId()==null)c.setId(sequence.incrementAndGet());clients.put(c.getId(),c);return c;}
    public boolean deleteById(Long id){return clients.remove(id)!=null;}
}
