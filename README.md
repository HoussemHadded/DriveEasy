# DriveEasy

DriveEasy est une plateforme académique de gestion de location de véhicules basée sur Spring Cloud et Angular.

## Structure

```text
DriveEasy/
├── driveeasy-backend/
│   ├── service-registry/
│   ├── config-server/
│   ├── vehicule-service/
│   ├── client-service/
│   ├── location-service/
│   ├── api-gateway/
│   ├── config-repo/
│   ├── docker-compose.yml
│   └── README.md
├── driveeasy-frontend/
└── documentation/
```

## Démarrage rapide

1. Java 21+ et Maven 3.9+, Node.js 22+, npm.
2. Démarrer Zipkin avec Docker: `cd driveeasy-backend && docker compose up -d`.
3. Dans six terminaux, lancer `service-registry`, `config-server`, `vehicule-service`, `client-service`, `location-service`, puis `api-gateway`.
4. Démarrer Angular: `cd driveeasy-frontend && npm start`.

Consulter [documentation backend](driveeasy-backend/README.md), [documentation frontend](driveeasy-frontend/README.md) et [l'architecture](documentation/architecture.md).

## Limites

Les trois services métier utilisent uniquement des collections Java en mémoire. Toutes les données sont perdues au redémarrage. Aucune base de données n'est présente dans les services métier.
