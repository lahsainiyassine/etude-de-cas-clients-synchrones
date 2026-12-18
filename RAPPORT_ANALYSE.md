# Étude de cas : Clients Synchrones (RestTemplate vs Feign vs WebClient) avec Eureka et Consul

## Architecture
- `service-voiture` (`SERVICE-VOITURE`, port `8082`) : `GET /api/cars/byClient/{clientId}` (délai simulé `20 ms`, sans DB pour isoler le coût client/discovery).
- `service-client` (`SERVICE-CLIENT`, port `8081`) :
  - `GET /api/clients/{id}/car/rest` (`@LoadBalanced RestTemplate`)
  - `GET /api/clients/{id}/car/feign` (`@FeignClient OpenFeign`)
  - `GET /api/clients/{id}/car/webclient` (`@LoadBalanced WebClient.Builder` + `.block()`)

## Modes Discovery
- **Eureka** (profil par défaut, `http://localhost:8761/eureka/`)
- **Consul** (`--spring.profiles.active=consul`, `http://localhost:8500`)

## Tableaux comparatifs (RestTemplate vs Feign vs WebClient)
| Client | Simplicité / Boilerplate | Mémoire / Overhead | Temps moyen (20ms backend + réseau) | Résilience Discovery |
|---|---|---|---|---|
| `RestTemplate` | Faible (appels manuels d'URL) | Faible | ~22–26 ms | Cache local LoadBalancer ~30s |
| `OpenFeign` | Très élevée (interface déclarative) | Modéré (proxies dynamiques) | ~23–28 ms | Cache local LoadBalancer ~30s |
| `WebClient.block()` | Moyenne (API réactive bloquée) | Légèrement plus élevé (Reactor/Netty) | ~22–27 ms | Cache local LoadBalancer ~30s |
