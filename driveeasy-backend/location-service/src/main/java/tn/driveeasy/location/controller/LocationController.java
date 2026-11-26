package tn.driveeasy.location.controller;
import java.time.LocalDate;
import java.util.*;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.driveeasy.location.dto.RequestDtos.*;
import tn.driveeasy.location.model.*;
import tn.driveeasy.location.service.LocationService;

@RestController @RequestMapping("/locations")
public class LocationController {
    private final LocationService service;
    public LocationController(LocationService service){this.service=service;}
    @GetMapping public List<Location> all(@RequestParam(required=false)StatutLocation statut,
        @RequestParam(required=false)Long client,@RequestParam(required=false)Long vehicule,
        @RequestParam(required=false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate debut,
        @RequestParam(required=false)@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)LocalDate fin){return service.findAll(statut,client,vehicule,debut,fin);}
    @GetMapping("/{id}") public Map<String,Object> get(@PathVariable Long id){return service.findEnriched(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Location create(@Valid @RequestBody CreateRental request){return service.create(request);}
    @PostMapping("/simulation") public Map<String,Object> simulation(@Valid @RequestBody CreateRental request){return service.simulate(request);}
    @PatchMapping("/{id}/depart") public Location depart(@PathVariable Long id,@Valid @RequestBody StartRental request){return service.start(id,request);}
    @PatchMapping("/{id}/retour") public Location retour(@PathVariable Long id,@Valid @RequestBody ReturnRental request){return service.returnVehicle(id,request);}
    @PatchMapping("/{id}/annulation") public Location annulation(@PathVariable Long id){return service.cancel(id);}
    @GetMapping("/statistiques") public Map<String,Object> statistiques(){return service.statistics();}
    @PostMapping("/{id}/loyalty/reconciliation")
    public Location reconcileLoyalty(@PathVariable Long id){return service.reconcileLoyalty(id);}
    @GetMapping("/vehicules/indisponibles")
    public java.util.List<Long> unavailableVehicles(
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dateDebut,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate dateFin){return service.unavailableVehicleIds(dateDebut,dateFin);}
}
