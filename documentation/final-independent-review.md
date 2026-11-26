# Revue indépendante finale

## Corrections critiques

- Le retour du véhicule utilise maintenant `VehiculeService.returnFromRental()`: kilométrage et statut sont sauvegardés dans la même opération de dépôt en mémoire.
- Le nombre de locations terminées du client utilise un identifiant de location (`rentalId`) pour rendre l'opération idempotente.
- Une location terminée conserve un indicateur `loyaltySynchronized`.
- En cas d'échec de synchronisation client, un endpoint de réconciliation permet de retenter la mise à jour.
- Répéter un retour est refusé par la transition de statut.
- La suppression client analyse les objets JSON structurés retournés par location-service et bloque les statuts `RESERVEE` ou `EN_COURS`.
- Une indisponibilité de location-service empêche la suppression plutôt que de risquer une suppression incohérente.

## Limites en mémoire

Les compteurs de fidélité et les ensembles d'identifiants utilisés pour l'idempotence sont conservés en RAM. Le redémarrage de client-service ou location-service peut perdre l'historique de synchronisation. L'endpoint de réconciliation restaure explicitement une mise à jour lorsque les deux services sont disponibles. Une architecture persistante serait nécessaire pour garantir une réconciliation distribuée durable.
