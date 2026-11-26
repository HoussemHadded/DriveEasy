# Audit et réparations DriveEasy

## Corrections vérifiées

- Ajout d'une vérification de chevauchement réelle pour les locations réservées ou en cours.
- Ajout d'un endpoint de véhicules indisponibles pour une période donnée.
- Frontend connecté à la disponibilité basée sur les dates.
- Kilométrage de départ obligatoire, validé avec le kilométrage actuel du véhicule.
- Kilométrage de retour obligatoire et supérieur ou égal au départ.
- Kilométrage du véhicule mis à jour après un retour.
- Pénalité de retard calculée à partir du nombre réel de jours de retard.
- Statistiques séparant réservations, locations actives, terminées et annulées.
- Pénalités distinguées du chiffre d'affaires.
- Ajout des écrans Angular de création/modification/suppression des clients.
- Ajout des actions de suppression des véhicules avec confirmation.
- Ajout du kilométrage réel au départ depuis l'interface.
- Ajout des confirmations critiques pour départ, annulation et suppression.
- Dépendances Eureka/load-balancing ajoutées aux services communicants.

## Résultat des tests

- Maven clean test: BUILD SUCCESS.
- 6 tests backend réussis au total: véhicule, client et chevauchement/location.
- Angular 22 build: BUILD SUCCESS.
- Smoke test Eureka/Config/Gateway: services démarrés et enregistrés.
- Période chevauchante: HTTP 409.
- Retour avec retard: statut TERMINEE, pénalité vérifiée.

## Limite non vérifiée

Zipkin reste non vérifié à l'exécution tant que Docker Desktop n'est pas installé. La configuration Micrometer/Brave est présente sur tous les services.
