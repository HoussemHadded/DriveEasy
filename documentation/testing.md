# Tests et vérifications

## Backend

Commande validée:

```powershell
cd driveeasy-backend
& C:\Tools\apache-maven-3.9.11\bin\mvn.cmd test
```

Tests unitaires présents pour les dépôts véhicule et les règles d'éligibilité client.

## Frontend

Commande validée:

```powershell
cd driveeasy-frontend
npm run build
```

## Vérifications système non disponibles

Docker n'était pas installé dans cet environnement, donc Zipkin n'a pas été démarré. Eureka, Config Server, les services REST et le Gateway doivent être démarrés manuellement pour effectuer les tests d'intégration. Les traces ne peuvent pas être vérifiées jusqu'à l'installation de Docker Desktop ou l'exécution autonome de Zipkin.
