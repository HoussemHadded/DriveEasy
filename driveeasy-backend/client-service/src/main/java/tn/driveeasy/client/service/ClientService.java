package tn.driveeasy.client.service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import tn.driveeasy.client.model.*;
import tn.driveeasy.client.repository.ClientRepository;

@Service
public class ClientService {
    private final ClientRepository repository;
    private final RestTemplate http;
    private final Map<Long, Set<Long>> completedRentalIds = new ConcurrentHashMap<>();
    public ClientService(ClientRepository repository){this.repository=repository;this.http=null;}
    @org.springframework.beans.factory.annotation.Autowired
    public ClientService(ClientRepository repository, RestTemplate http){this.repository=repository;this.http=http;}

    public List<Client> search(String name, String cin, String email){
        String n=name==null?null:name.toLowerCase();
        String c=cin==null?null:cin.toLowerCase();
        String e=email==null?null:email.toLowerCase();
        return repository.findAll().stream()
            .filter(x->n==null||(x.getNom()+" "+x.getPrenom()).toLowerCase().contains(n))
            .filter(x->c==null||x.getCin().toLowerCase().contains(c))
            .filter(x->e==null||x.getEmail().toLowerCase().contains(e)).toList();
    }
    public Client find(Long id){return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Client introuvable")); }
    public Client create(Client input){
        validate(input);
        if(repository.findByCin(input.getCin()).isPresent()) throw duplicate("CIN");
        if(repository.findByEmail(input.getEmail()).isPresent()) throw duplicate("Email");
        if(repository.findByPermis(input.getNumeroPermis()).isPresent()) throw duplicate("Permis");
        input.setId(null); input.setDateInscription(LocalDate.now());
        input.setLocationsTerminees(0); return repository.save(input);
    }
    public Client update(Long id, Client input){
        find(id); validate(input);
        repository.findByCin(input.getCin()).filter(c->!c.getId().equals(id)).ifPresent(c->{throw duplicate("CIN");});
        repository.findByEmail(input.getEmail()).filter(c->!c.getId().equals(id)).ifPresent(c->{throw duplicate("Email");});
        repository.findByPermis(input.getNumeroPermis()).filter(c->!c.getId().equals(id)).ifPresent(c->{throw duplicate("Permis");});
        input.setId(id); return repository.save(input);
    }
    public void delete(Long id){
        find(id);
        if(http!=null){
            try{
                Map<String,Object>[] rentals=http.getForObject("http://location-service/locations?client="+id,Map[].class);
                if(rentals!=null&&java.util.Arrays.stream(rentals).anyMatch(r->{
                    Object status=r.get("statut");
                    return "RESERVEE".equals(status)||"EN_COURS".equals(status);
                }))
                    throw new ResponseStatusException(HttpStatus.CONFLICT,"Client lié à une réservation ou à une location active");
            }catch(RestClientException e){
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Impossible de vérifier les locations du client");
            }
        }
        repository.deleteById(id);
    }
    public Eligibility eligibility(Long id){
        Client c=find(id);
        boolean age=Period.between(c.getDateNaissance(),LocalDate.now()).getYears()>=21;
        boolean permit=c.getDateExpirationPermis()!=null&&!c.getDateExpirationPermis().isBefore(LocalDate.now());
        return new Eligibility(age&&permit, age&&permit?"Éligible à la location":"Âge ou permis invalide");
    }
    public Client category(Long id,CategorieClient category){Client c=find(id);c.setCategorieClient(category);return repository.save(c);}
    public Client completedRental(Long id){
        return completedRental(id,null);
    }
    public Client completedRental(Long id, Long rentalId){
        Client c=find(id);
        Set<Long> completed = completedRentalIds.computeIfAbsent(id, key -> ConcurrentHashMap.newKeySet());
        if(rentalId!=null&&!completed.add(rentalId))
            return c;
        c.setLocationsTerminees(c.getLocationsTerminees()+1);
        if(c.getLocationsTerminees()>=15)c.setCategorieClient(CategorieClient.VIP);
        else if(c.getLocationsTerminees()>=5)c.setCategorieClient(CategorieClient.FIDELE);
        return repository.save(c);
    }
    private void validate(Client c){
        if(c.getDateNaissance()==null||Period.between(c.getDateNaissance(),LocalDate.now()).getYears()<21)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Le client doit avoir au moins 21 ans");
        if(c.getDateExpirationPermis()==null||c.getDateExpirationPermis().isBefore(LocalDate.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Le permis de conduire est expiré");
    }
    private ResponseStatusException duplicate(String field){return new ResponseStatusException(HttpStatus.CONFLICT,field+" déjà utilisé");}
    public record Eligibility(boolean eligible,String reason){}
}
