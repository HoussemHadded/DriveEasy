package tn.driveeasy.vehicule.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import tn.driveeasy.vehicule.model.*;
import tn.driveeasy.vehicule.service.VehiculeService;

@RestController
@RequestMapping("/vehicules")
public class VehiculeController {
    private final VehiculeService service;
    private final RestTemplate http;
    public VehiculeController(VehiculeService service, RestTemplate http) { this.service = service; this.http=http; }

    @GetMapping
    public List<Vehicule> all(@RequestParam(required=false) Carburant carburant,
                              @RequestParam(required=false) StatutVehicule statut,
                              @RequestParam(required=false) BigDecimal prixMax) {
        return service.findAll(carburant, statut, prixMax);
    }
    @GetMapping("/disponibles")
    public List<Vehicule> disponibles(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dateDebut,
                                      @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        if (dateDebut != null && dateFin != null && dateFin.isBefore(dateDebut))
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "dateFin doit être postérieure à dateDebut");
        List<Vehicule> available=service.disponibles();
        if(dateDebut==null||dateFin==null) return available;
        try{
            Long[] occupied=http.getForObject("http://location-service/locations/vehicules/indisponibles?dateDebut="+dateDebut+"&dateFin="+dateFin,Long[].class);
            Set<Long> occupiedIds=new HashSet<>(occupied==null?List.of():Arrays.asList(occupied));
            return available.stream().filter(v->!occupiedIds.contains(v.getId())).toList();
        }catch(RestClientException e){
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Disponibilité impossible: location-service indisponible");
        }
    }
    @GetMapping("/{id}")
    public Vehicule get(@PathVariable Long id) { return service.findById(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Vehicule create(@Valid @RequestBody Vehicule vehicule) { return service.create(vehicule); }
    @PutMapping("/{id}")
    public Vehicule update(@PathVariable Long id, @Valid @RequestBody Vehicule vehicule) { return service.update(id, vehicule); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
    @PatchMapping("/{id}/statut")
    public Vehicule status(@PathVariable Long id, @RequestParam StatutVehicule statut) { return service.updateStatus(id, statut); }
    @PutMapping("/{id}/statut")
    public Vehicule statusPut(@PathVariable Long id, @RequestParam StatutVehicule statut) { return service.updateStatus(id, statut); }
    @PutMapping("/{id}/retour")
    public Vehicule returnVehicle(@PathVariable Long id, @RequestParam long kmRetour) {
        return service.returnFromRental(id, kmRetour);
    }
}
