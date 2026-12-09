# Home Renovation Planner

Aplicație pentru planificarea renovărilor: **Renovation → Room → Task → Item**
(`NOTE`, `PHOTO`, `EXPENSE`, `DURATION`), cu operațiile **add**, **view** și **summary**.

Descrierea proiectului: [`../PROJECT.txt`](../PROJECT.txt). Pattern-urile folosite: [`PATTERNS.md`](PATTERNS.md).

## Cerințe
- Java 17 sau mai nou
- Maven 3.9+

## Rulare
```bash
mvn spring-boot:run
```
- Interfața web: <http://localhost:8080/>
- API: <http://localhost:8080/api/renovations>
- Consola H2: <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:file:./data/renovations`, user `sa`, fără parolă)

Dacă portul 8080 e ocupat, pornește pe altul:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=18080
```
Datele se salvează în `data/` (H2 în mod fișier) și rămân între porniri. Pentru o bază curată, șterge folderul `data/`.

## Build și teste
```bash
mvn verify
```
Testele folosesc H2 în memorie (`src/test/resources/application.properties`), deci nu ating `data/`.

## Endpoint-uri
| Metodă | URL | Descriere |
|---|---|---|
| GET / POST | `/api/renovations` | listă / creare renovare |
| GET / PUT / DELETE | `/api/renovations/{id}` | detalii / modificare / ștergere (cu tot conținutul) |
| GET | `/api/renovations/{id}/tree` | arborele complet (JSON) |
| GET | `/api/renovations/{id}/summary` | cost, ore, progres, alertă de buget, top 3 task-uri după cost |
| GET | `/api/renovations/{id}/toc` | cuprins |
| GET | `/api/renovations/{id}/render` | randare text |
| POST | `/api/renovations/{id}/rooms` | adaugă cameră |
| POST | `/api/rooms/{id}/tasks` | adaugă task |
| PUT | `/api/tasks/{id}/status` | schimbă statusul (`TODO`, `IN_PROGRESS`, `DONE`) |
| POST | `/api/tasks/{id}/items` | adaugă item (`NOTE`, `PHOTO`, `EXPENSE`, `DURATION`) |
| DELETE | `/api/rooms/{id}`, `/api/tasks/{id}`, `/api/items/{id}` | șterge |

Erori: `404` pentru id inexistent, `400` pentru validare sau corp invalid (răspuns JSON `{status, message, details}`).

## Exemplu
```bash
curl -X POST localhost:8080/api/renovations -H 'Content-Type: application/json' \
  -d '{"name":"Apartament","budgetLimit":5000}'
curl -X POST localhost:8080/api/renovations/1/rooms -H 'Content-Type: application/json' \
  -d '{"name":"Bucatarie","areaSqm":12.5}'
curl -X POST localhost:8080/api/rooms/1/tasks -H 'Content-Type: application/json' \
  -d '{"title":"Faianta","priority":"HIGH"}'
curl -X POST localhost:8080/api/tasks/1/items -H 'Content-Type: application/json' \
  -d '{"type":"EXPENSE","cost":3800.50}'
curl localhost:8080/api/renovations/1/summary
```
