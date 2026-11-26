package tn.driveeasy.location.service;

import java.math.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import tn.driveeasy.location.dto.RequestDtos.*;
import tn.driveeasy.location.model.*;
import tn.driveeasy.location.repository.LocationRepository;

@Service
public class LocationService {
    private final LocationRepository repository;
    private final RestTemplate http;
    private final Set<Long> pendingLoyaltyUpdates = ConcurrentHashMap.newKeySet();
    public LocationService(LocationRepository repository, RestTemplate http){this.repository=repository;this.http=http;}

    public List<Location> findAll(StatutLocation statut, Long clientId, Long vehiculeId, LocalDate debut, LocalDate fin){
        return repository.findAll().stream()
            .filter(l->statut==null||l.getStatut()==statut)
            .filter(l->clientId==null||l.getClientId().equals(clientId))
            .filter(l->vehiculeId==null||l.getVehiculeId().equals(vehiculeId))
            .filter(l->debut==null||fin==null||!l.getDateFinPrevue().isBefore(debut)&&!l.getDateDebut().isAfter(fin)).toList();
    }
    public Map<String,Object> findEnriched(Long id){
        Location l=find(id); Map<String,Object> result=new LinkedHashMap<>();
        result.put("id",l.getId()); result.put("clientId",l.getClientId()); result.put("vehiculeId",l.getVehiculeId());
        result.put("dateDebut",l.getDateDebut()); result.put("dateFinPrevue",l.getDateFinPrevue());
        result.put("dateRetourEffectif",l.getDateRetourEffectif()); result.put("kmDepart",l.getKmDepart());
        result.put("kmRetour",l.getKmRetour()); result.put("prixJournalierApplique",l.getPrixJournalierApplique());
        result.put("montantTotal",l.getMontantTotal()); result.put("penalite",l.getPenalite());
        result.put("statut",l.getStatut()); result.put("dateCreation",l.getDateCreation());
        result.put("loyaltySynchronized",l.isLoyaltySynchronized());
        try{result.put("client",http.getForObject("http://client-service/clients/"+l.getClientId(),Map.class));}
        catch(RestClientException e){result.put("client",null);}
        try{result.put("vehicule",http.getForObject("http://vehicule-service/vehicules/"+l.getVehiculeId(),Map.class));}
        catch(RestClientException e){result.put("vehicule",null);}
        return result;
    }
    public Location find(Long id){return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Location introuvable")); }
    public Map<String,Object> simulate(CreateRental r){
        validatePeriod(r.dateDebut(),r.dateFinPrevue());
        Map<String,Object> client=loadClient(r.clientId());
        Map<String,Object> vehicle=loadVehicle(r.vehiculeId());
        BigDecimal daily=new BigDecimal(vehicle.get("prixJournalier").toString());
        BigDecimal total=price(daily,r.dateDebut(),r.dateFinPrevue(),String.valueOf(client.get("categorieClient")));
        Map<String,Object> result=new LinkedHashMap<>();
        result.put("basePrice",daily.multiply(BigDecimal.valueOf(days(r.dateDebut(),r.dateFinPrevue()))));
        result.put("discount",String.valueOf(client.get("categorieClient")));
        result.put("montantTotal",total);
        return result;
    }
    public Location create(CreateRental r){
        validatePeriod(r.dateDebut(),r.dateFinPrevue());
        Map<String,Object> eligibility;
        try{eligibility=http.getForObject("http://client-service/clients/"+r.clientId()+"/eligibilite",Map.class);}
        catch(RestClientException e){throw unavailable("client-service");}
        if(eligibility==null||!Boolean.TRUE.equals(eligibility.get("eligible")))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Client non éligible");
        Map<String,Object> vehicle=loadVehicle(r.vehiculeId());
        String status=String.valueOf(vehicle.get("statut"));
        if(!"DISPONIBLE".equals(status)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Véhicule indisponible");
        boolean conflict=repository.findAll().stream()
            .filter(l->l.getVehiculeId().equals(r.vehiculeId()))
            .filter(l->l.getStatut()==StatutLocation.RESERVEE||l.getStatut()==StatutLocation.EN_COURS)
            .anyMatch(l->!r.dateFinPrevue().isBefore(l.getDateDebut())&&!r.dateDebut().isAfter(l.getDateFinPrevue()));
        if(conflict)throw new ResponseStatusException(HttpStatus.CONFLICT,"Période déjà réservée pour ce véhicule");
        Map<String,Object> client=loadClient(r.clientId());
        BigDecimal daily=new BigDecimal(vehicle.get("prixJournalier").toString());
        Location l=new Location();l.setClientId(r.clientId());l.setVehiculeId(r.vehiculeId());
        l.setDateDebut(r.dateDebut());l.setDateFinPrevue(r.dateFinPrevue());
        l.setPrixJournalierApplique(daily);l.setMontantTotal(price(daily,r.dateDebut(),r.dateFinPrevue(),String.valueOf(client.get("categorieClient"))));
        return repository.save(l);
    }
    public Location start(Long id, StartRental r){
        Location l=find(id);
        if(l.getStatut()!=StatutLocation.RESERVEE)throw conflict("Seule une réservation peut démarrer");
        if(r.kmDepart()==null) throw bad("Le kilométrage de départ est obligatoire");
        Map<String,Object> vehicle=loadVehicle(l.getVehiculeId());
        Object previousMileage=vehicle.get("kilometrage");
        if(previousMileage!=null){
            long previous=Long.parseLong(previousMileage.toString());
            if(r.kmDepart()<previous) throw bad("Le kilométrage de départ ne peut pas être inférieur au kilométrage actuel du véhicule");
        }
        if(LocalDate.now().isBefore(l.getDateDebut()))
            throw bad("Une location ne peut pas démarrer avant sa date de début");
        l.setKmDepart(r.kmDepart());l.setStatut(StatutLocation.EN_COURS);
        try{http.exchange("http://vehicule-service/vehicules/"+l.getVehiculeId()+"/statut?statut=LOUE",HttpMethod.PUT,HttpEntity.EMPTY,Map.class);}
        catch(RestClientException e){
            l.setStatut(StatutLocation.RESERVEE);
            l.setKmDepart(null);
            throw unavailable("Impossible de mettre à jour le véhicule: départ annulé");
        }
        return repository.save(l);
    }
    public Location returnVehicle(Long id, ReturnRental r){
        Location l=find(id);
        if(l.getStatut()!=StatutLocation.EN_COURS)throw conflict("Seule une location en cours peut être retournée");
        if(r.kmRetour()==null) throw bad("Le kilométrage retour est obligatoire");
        if(l.getKmDepart()!=null&&r.kmRetour()<l.getKmDepart())throw bad("Le kilométrage retour est inférieur au départ");
        Map<String,Object> vehicle=loadVehicle(l.getVehiculeId());
        Object previousMileage=vehicle.get("kilometrage");
        if(previousMileage!=null&&r.kmRetour()<Long.parseLong(previousMileage.toString()))
            throw bad("Le kilométrage retour ne peut pas être inférieur au kilométrage actuel du véhicule");
        if(r.dateRetourEffectif()!=null&&r.dateRetourEffectif().isBefore(l.getDateDebut()))
            throw bad("La date effective ne peut pas précéder le départ");
        l.setKmRetour(r.kmRetour()); LocalDate actual=r.dateRetourEffectif()==null?LocalDate.now():r.dateRetourEffectif();
        l.setDateRetourEffectif(actual);
        long late=Math.max(0,ChronoUnit.DAYS.between(l.getDateFinPrevue(),actual));
        BigDecimal penalty=l.getPrixJournalierApplique().multiply(new BigDecimal("1.5")).multiply(BigDecimal.valueOf(late));
        l.setPenalite(penalty);l.setMontantTotal(l.getMontantTotal().add(penalty));
        try{
            http.exchange("http://vehicule-service/vehicules/"+l.getVehiculeId()+"/retour?kmRetour="+r.kmRetour(),HttpMethod.PUT,HttpEntity.EMPTY,Map.class);
        }catch(RestClientException e){
            throw unavailable("Impossible de synchroniser le retour du véhicule");
        }
        try{
            http.exchange("http://client-service/clients/"+l.getClientId()+"/location-terminee?rentalId="+l.getId(),HttpMethod.PUT,HttpEntity.EMPTY,Map.class);
            pendingLoyaltyUpdates.remove(l.getId());
            l.setLoyaltySynchronized(true);
        }catch(RestClientException e){
            pendingLoyaltyUpdates.add(l.getId());
            l.setLoyaltySynchronized(false);
        }
        l.setStatut(StatutLocation.TERMINEE);
        return repository.save(l);
    }
    public Location cancel(Long id){
        Location l=find(id);
        if(l.getStatut()!=StatutLocation.RESERVEE)throw conflict("Seule une réservation peut être annulée");
        l.setStatut(StatutLocation.ANNULEE);
        try{http.exchange("http://vehicule-service/vehicules/"+l.getVehiculeId()+"/statut?statut=DISPONIBLE",HttpMethod.PUT,HttpEntity.EMPTY,Map.class);}
        catch(RestClientException e){throw unavailable("Annulation enregistrée mais synchronisation véhicule impossible");}
        return repository.save(l);
    }
    public Map<String,Object> statistics(){
        List<Location> all=repository.findAll();
        BigDecimal revenue=all.stream().filter(l->l.getStatut()==StatutLocation.TERMINEE)
            .map(Location::getMontantTotal).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add);
        long active=all.stream().filter(l->l.getStatut()==StatutLocation.EN_COURS).count();
        long reservations=all.stream().filter(l->l.getStatut()==StatutLocation.RESERVEE).count();
        long completed=all.stream().filter(l->l.getStatut()==StatutLocation.TERMINEE).count();
        long cancelled=all.stream().filter(l->l.getStatut()==StatutLocation.ANNULEE).count();
        BigDecimal penalties=all.stream().map(Location::getPenalite).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add);
        Map<Long,Long> rentalCounts=all.stream().filter(l->l.getStatut()!=StatutLocation.ANNULEE)
            .collect(Collectors.groupingBy(Location::getVehiculeId,Collectors.counting()));
        Long most=rentalCounts.entrySet().stream().sorted(Map.Entry.<Long,Long>comparingByValue().reversed()).map(Map.Entry::getKey).findFirst().orElse(null);
        Map<String,Object> result=new LinkedHashMap<>();result.put("revenue",revenue);result.put("activeRentals",active);
        result.put("reservations",reservations);result.put("completedRentals",completed);result.put("cancelledRentals",cancelled);
        result.put("penalties",penalties);result.put("rentalCount",all.size());result.put("mostRentedVehicleId",most);return result;
    }
    public List<Long> unavailableVehicleIds(LocalDate dateDebut, LocalDate dateFin){
        if(dateDebut==null||dateFin==null||dateFin.isBefore(dateDebut))
            throw bad("Période invalide");
        return repository.findAll().stream()
            .filter(l->l.getStatut()==StatutLocation.RESERVEE||l.getStatut()==StatutLocation.EN_COURS)
            .filter(l->!l.getDateFinPrevue().isBefore(dateDebut)&&!l.getDateDebut().isAfter(dateFin))
            .map(Location::getVehiculeId).distinct().sorted().toList();
    }
    public Location reconcileLoyalty(Long id){
        Location l=find(id);
        if(l.getStatut()!=StatutLocation.TERMINEE)
            throw conflict("Une seule location terminée peut être réconciliée");
        try{
            http.exchange("http://client-service/clients/"+l.getClientId()+"/location-terminee?rentalId="+l.getId(),HttpMethod.PUT,HttpEntity.EMPTY,Map.class);
            pendingLoyaltyUpdates.remove(l.getId());
            l.setLoyaltySynchronized(true);
            return l;
        }catch(RestClientException e){
            pendingLoyaltyUpdates.add(l.getId());
            throw unavailable("Impossible de synchroniser la fidélité du client");
        }
    }
    private Map<String,Object> loadClient(Long id){
        try{return http.getForObject("http://client-service/clients/"+id,Map.class);}
        catch(RestClientException e){throw unavailable("client-service");}
    }
    private Map<String,Object> loadVehicle(Long id){
        try{return http.getForObject("http://vehicule-service/vehicules/"+id,Map.class);}
        catch(RestClientException e){throw unavailable("vehicule-service");}
    }
    private BigDecimal price(BigDecimal daily,LocalDate start,LocalDate end,String category){
        BigDecimal base=daily.multiply(BigDecimal.valueOf(days(start,end)));
        BigDecimal discount="VIP".equals(category)?new BigDecimal("0.10"):"FIDELE".equals(category)?new BigDecimal("0.05"):BigDecimal.ZERO;
        return base.multiply(BigDecimal.ONE.subtract(discount)).setScale(3,RoundingMode.HALF_UP);
    }
    private long days(LocalDate start,LocalDate end){return Math.max(1,ChronoUnit.DAYS.between(start,end)+1);}
    private void validatePeriod(LocalDate start,LocalDate end){
        if(start==null||end==null||end.isBefore(start)||start.isBefore(LocalDate.now()))
            throw bad("Période invalide");
    }
    private ResponseStatusException bad(String msg){return new ResponseStatusException(HttpStatus.BAD_REQUEST,msg);}
    private ResponseStatusException conflict(String msg){return new ResponseStatusException(HttpStatus.CONFLICT,msg);}
    private ResponseStatusException unavailable(String msg){return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,msg);}
}
