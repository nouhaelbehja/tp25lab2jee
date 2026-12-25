# TP 25 — Microservices avec Docker et Consul

Trois microservices Spring Boot (Client, Voiture, Gateway), MySQL, Consul et phpMyAdmin lancés avec un seul `docker compose`. Les services se trouvent par leur nom dans Consul, sans adresse fixe.

## Architecture

| Service | Port | Rôle |
| --- | --- | --- |
| `gateway` | 8888 | Point d'entrée, routes `lb://service-client` et `lb://service-voiture` |
| `service-client` | 8088 | Gestion des clients, base `Micro_ClientDB` |
| `service-voiture` | 8089 | Gestion des voitures, base `Micro_VoitureDB`, appelle `service-client` avec OpenFeign |
| Consul | 8500 | Découverte de services et contrôles de santé |
| phpMyAdmin | 8081 | Consultation des bases |

## Champs ajoutés

| Entité | Champs |
| --- | --- |
| Client | `email`, `telephone`, `ville`, `categorie` (`STANDARD`, `FIDELE`, `VIP`), `dateInscription` fixée par le serveur |
| Voiture | `couleur`, `carburant` (`ESSENCE`, `DIESEL`, `HYBRIDE`, `ELECTRIQUE`), `kilometrage`, `prixJour` |

## Lancement

```bash
docker compose up -d --build
docker compose ps
```

Si un port est déjà utilisé, copier `.env.example` en `.env` et le modifier.

## Utilisation

```bash
curl -X POST http://localhost:8888/api/clients -H "Content-Type: application/json" \
  -d '{"nom":"Alami","prenom":"Sara","age":24,"email":"sara@example.com","telephone":"0612345678","ville":"Marrakech","categorie":"VIP"}'

curl -X POST http://localhost:8888/api/voitures -H "Content-Type: application/json" \
  -d '{"marque":"Dacia","matricule":"12345-A-26","model":"Duster","clientId":1,"couleur":"Gris","carburant":"HYBRIDE","kilometrage":12000,"prixJour":350}'

curl http://localhost:8888/api/voitures
```

- Consul : http://localhost:8500
- phpMyAdmin : http://localhost:8081 (`root` / `root`)

Dans Docker, `localhost` désigne le conteneur lui-même. Les services utilisent donc les noms `mysql` et `consul`.

## Tests

```bash
mvn -f clientService/pom.xml clean verify
mvn -f voitureService/pom.xml clean verify
mvn -f gatewayService/pom.xml clean verify
```
