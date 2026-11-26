package tn.driveeasy.client.controller;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.driveeasy.client.model.*;
import tn.driveeasy.client.service.ClientService;

@RestController @RequestMapping("/clients")
public class ClientController {
    private final ClientService service;
    public ClientController(ClientService service){this.service=service;}
    @GetMapping public List<Client> all(@RequestParam(required=false)String name,@RequestParam(required=false)String cin,@RequestParam(required=false)String email){return service.search(name,cin,email);}
    @GetMapping("/{id}") public Client get(@PathVariable Long id){return service.find(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Client create(@Valid @RequestBody Client client){return service.create(client);}
    @PutMapping("/{id}") public Client update(@PathVariable Long id,@Valid @RequestBody Client client){return service.update(id,client);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
    @GetMapping("/{id}/eligibilite") public ClientService.Eligibility eligibility(@PathVariable Long id){return service.eligibility(id);}
    @PatchMapping("/{id}/categorie") public Client category(@PathVariable Long id,@RequestParam CategorieClient categorie){return service.category(id,categorie);}
    @PatchMapping("/{id}/location-terminee") public Client completed(@PathVariable Long id,@RequestParam(required=false) Long rentalId){return service.completedRental(id,rentalId);}
    @PutMapping("/{id}/location-terminee") public Client completedPut(@PathVariable Long id,@RequestParam(required=false) Long rentalId){return service.completedRental(id,rentalId);}
}
