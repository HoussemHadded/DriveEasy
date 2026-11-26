# Architecture DriveEasy

```mermaid
flowchart LR
  Browser[Angular 4200] --> Gateway[API Gateway 8080]
  Gateway --> Vehicles[vehicule-service 8081]
  Gateway --> Clients[client-service 8082]
  Gateway --> Rentals[location-service 8083]
  Rentals -->|REST load-balanced| Vehicles
  Rentals -->|REST load-balanced| Clients
  Registry[Eureka 8761] --- Gateway
  Registry --- Vehicles
  Registry --- Clients
  Registry --- Rentals
  Config[Config Server 8888] -. configuration .-> Gateway
  Config -. configuration .-> Vehicles
  Config -. configuration .-> Clients
  Config -. configuration .-> Rentals
  Gateway --> Zipkin[Zipkin 9411]
  Vehicles --> Zipkin
  Clients --> Zipkin
  Rentals --> Zipkin
```

## Entités principales

- **Vehicule**: immatriculation unique, marque, modèle, année, couleur, énergie, boîte, places, kilométrage, prix journalier, statut, image.
- **Client**: CIN unique, identité, naissance, email unique, téléphone, adresse, permis unique et expiration, catégorie, date d'inscription.
- **Location**: client, véhicule, dates, départ/retour, kilométrages, prix appliqué, montant, pénalité, statut.
