# EinkaufsApp – Backend

Eine Fullstack-Webanwendung zur Organisation und Verwaltung von Einkäufen und Vorräten. Nutzer können Artikel erfassen, nach Kategorien strukturieren, Mengen verwalten und erledigte Posten dynamisch abhaken.

Dieses Repo enthält das Backend: eine REST-API mit Spring Boot, die die Artikel in einer PostgreSQL-Datenbank speichert und Produkte per Barcode nachschlägt. Die Oberfläche liegt im Repo [EinkaufsApp-Frontend](https://github.com/DanielPietsch/EinkaufsApp-Frontend).

- App: https://einkaufsapp-frontend.onrender.com
- API: https://einkaufsapp-backend.onrender.com/items

Das Backend läuft auf einer kostenlosen Render-Instanz, die bei Inaktivität einschläft. Der erste Aufruf kann deshalb ein bis zwei Minuten dauern.


## Technik

- Java 25, Spring Boot 4 mit Web MVC, Data JPA, Validation und RestClient, Gradle
- PostgreSQL auf Render; Hibernate legt die Tabelle beim Start selbst an (`spring.jpa.hibernate.ddl-auto=update`)
- Tests mit JUnit, MockMvc und Mockito
- GitHub Actions für die Tests, Deployment per Docker auf Render
- Produktdaten für die Barcode-Suche von [Open Food Facts](https://world.openfoodfacts.org), Lizenz [ODbL](https://opendatacommons.org/licenses/odbl/1-0/)

## Datenmodell

Ein Artikel (`Item`) hat diese Felder:

| Feld | Typ | Regel |
| --- | --- | --- |
| `id` | Zahl | vergibt die Datenbank |
| `name` | Text | Pflichtfeld, darf nicht leer sein |
| `quantity` | Zahl | mindestens 1, Standardwert 1 |
| `category` | Text | darf nicht leer sein, Standardwert `Sonstiges` |
| `done` | `true`/`false` | abgehakt oder nicht, Standardwert `false` |

## REST-API

| Methode | Pfad | Zweck | Antwort |
| --- | --- | --- | --- |
| GET | `/items` | alle Artikel laden | 200 mit der Liste |
| POST | `/items` | Artikel anlegen | 201 mit dem gespeicherten Artikel, 400 bei ungültiger Eingabe |
| PUT | `/items/{id}` | Artikel ändern oder abhaken | 200 mit dem geänderten Artikel, 400 bei ungültiger Eingabe, 404 bei unbekannter id |
| DELETE | `/items/{id}` | Artikel löschen | 204 ohne Inhalt, 404 bei unbekannter id |
| GET | `/products/{barcode}` | Name und Kategorie zu einem Barcode | 200 mit Name und Kategorie, 400 bei ungültigem Barcode, 404 ohne Treffer, 502, wenn Open Food Facts nicht oder fehlerhaft antwortet |

Beispiel für einen POST-Body:

```json
{ "name": "Milch", "quantity": 2, "category": "Milchprodukte" }
```

Fehlen `quantity` oder `category`, gelten die Standardwerte. PUT ersetzt den ganzen Artikel, deshalb schickt man dort alle Felder mit.

Beispiel für die Barcode-Suche: `/products/4008400402222` liefert

```json
{ "name": "Nutella", "category": "Vorrat" }
```

## Aufbau

| Klasse | Aufgabe |
| --- | --- |
| `ItemController` | REST-Routen; prüft Eingaben mit `@Valid` und loggt erfolgreiche Aufrufe |
| `ItemService` | Laden, Speichern, Ändern und Löschen; eine unbekannte id ergibt 404 |
| `ItemRepository` | Datenbankzugriff über Spring Data (`CrudRepository`) |
| `Item` | Entity mit den Regeln für gültige Eingaben |
| `WebConfig` | CORS für `http://localhost:5173` und `https://einkaufsapp-frontend.onrender.com` |
| `ProductController` | Route für die Barcode-Suche; lässt nur 8 bis 14 Ziffern zu |
| `ProductService` | fragt Open Food Facts und übersetzt die Antwort in Name und Kategorie |
| `Product` | Ergebnis der Barcode-Suche |

## Lokal starten

Voraussetzungen: JDK 25 und eine PostgreSQL-Datenbank, zum Beispiel die auf Render. Die Zugangsdaten stehen nicht im Repo, Spring liest sie aus drei Umgebungsvariablen:

| Variable | Inhalt |
| --- | --- |
| `DB_URL` | `jdbc:postgresql://<host>/<datenbank>`, lokal mit dem Host aus der externen Render-URL|
| `DB_USER` | Benutzername der Datenbank |
| `DB_PASSWORD` | Passwort der Datenbank |


**In IntelliJ:** Run → Edit Configurations… → `EinkaufsAppApplication` → Modify options → Environment variables, dort die drei Werte eintragen. „Store as project file“ bleibt aus, damit die Werte nicht ins Repo gelangen.

**Im Terminal:**

```bash
DB_URL=jdbc:postgresql://<host>/<datenbank> DB_USER=<user> DB_PASSWORD=<passwort> ./gradlew bootRun
```

Danach liefert http://localhost:8080/items die Artikel als JSON.

## Tests

```bash
./gradlew test
```

Die Tests brauchen keine Zugangsdaten: Sie nutzen eine H2-Datenbank im Speicher (`src/test/resources/application.properties`), und die Antworten von Open Food Facts sind simuliert. GitHub Actions führt sie bei jedem Push und Pull Request auf `main` aus (`.github/workflows/gradle.yml`).

## Deployment

Das Backend läuft als Web Service auf Render (Region Frankfurt, Runtime Docker, Free). Das `Dockerfile` baut die App mit Gradle, dabei laufen auch die Tests, und startet das Jar mit Java 25. Auf Render sind diese Umgebungsvariablen gesetzt:

- `PORT=8080`
- `DB_URL`, `DB_USER` und `DB_PASSWORD` für die PostgreSQL-Datenbank auf Render, mit der internen URL