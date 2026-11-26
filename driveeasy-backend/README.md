# DriveEasy Backend

## Ports

| Application | Port |
|---|---:|
| Eureka | 8761 |
| Config Server | 8888 |
| API Gateway | 8080 |
| vehicule-service | 8081 |
| client-service | 8082 |
| location-service | 8083 |
| Zipkin | 9411 |

## Commandes

```powershell
cd C:\Users\dell\Desktop\weeeeeeeeeeeeeeeeeeeeeeeeeb\DriveEasy\driveeasy-backend
& C:\Tools\apache-maven-3.9.11\bin\mvn.cmd test
```

Démarrer dans cet ordre:

```powershell
cd service-registry; & C:\Tools\apache-maven-3.9.11\bin\mvn.cmd spring-boot:run
cd ..\config-server; & C:\Tools\apache-maven-3.9.11\bin\mvn.cmd spring-boot:run
cd ..\vehicule-service; & C:\Tools\apache-maven-3.9.11\bin\mvn.cmd spring-boot:run
cd ..\client-service; & C:\Tools\apache-maven-3.9.11\bin\mvn.cmd spring-boot:run
cd ..\location-service; & C:\Tools\apache-maven-3.9.11\bin\mvn.cmd spring-boot:run
cd ..\api-gateway; & C:\Tools\apache-maven-3.9.11\bin\mvn.cmd spring-boot:run
```

## Gateway

- `GET http://localhost:8080/api/vehicules`
- `GET http://localhost:8080/api/clients`
- `GET http://localhost:8080/api/locations`

## Exemples

```powershell
Invoke-RestMethod http://localhost:8080/api/vehicules
Invoke-RestMethod http://localhost:8080/api/clients/1/eligibilite
Invoke-RestMethod -Method Post -ContentType application/json -Body '{"clientId":1,"vehiculeId":1,"dateDebut":"2026-12-01","dateFinPrevue":"2026-12-05"}' http://localhost:8080/api/locations/simulation
```

Les réservations doivent utiliser des dates futures validées par le service. Les conflits, retours, départs et annulations sont gérés avec des statuts HTTP explicites.
