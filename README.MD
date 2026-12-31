# Mandi Board

Farmer Produce Listing and Price Board (PS-JV-03).
Farmers list produce, buyers search and bid, and a price board shows recent mandi prices by crop and district.

Team: Shaline.P(PS-3)

## Tech stack

- Java 17, Spring Boot 4.2.0, Spring Data JPA, Spring Data REST
- PostgreSQL (database `mandi_db`)
- JUnit 5
- Postman
- HTML5, CSS3, JavaScript, Bootstrap 5 (loaded from a CDN, so the pages need internet)

## Project structure

```
Mandi-board
├── src/main/java/com/example/mandi   model, repository, service, controller, exception
├── src/main/resources/static         index.html, sell.html, prices.html, style.css
├── src/test/java/com/example/mandi   BidServiceTest (service layer tests)
├── sql/mandi_db.sql                  tables, sample data, GROUP BY query
└── postman/                          Postman collection
```

Request flow: Postman or browser -> Controller -> Service -> JPA Repository -> PostgreSQL.

## How to run

1. Install PostgreSQL and create an empty database:
   ```sql
   CREATE DATABASE mandi_db;
   ```
2. Open `src/main/resources/application.properties` and set your PostgreSQL username and password.
3. Run `MandiBoardApplication` in Spring Tools (Run As -> Spring Boot App), or run `./mvnw spring-boot:run` (needs Java 17; the Maven wrapper is included).
4. Open http://localhost:8080 in a browser.

The tables are also available as a plain script in `sql/mandi_db.sql`.
Run that script only on an empty database, because it inserts the sample prices.

## Web pages

Three Bootstrap 5 pages share one stylesheet (`style.css`) and call the REST API with `fetch`.
Crop and district tags fill the search boxes, and open listings have a Bid button.

| Page | URL | What it does |
|------|-----|--------------|
| Buy produce | http://localhost:8080/index.html | Search listings by crop and district, place a bid |
| Sell produce | http://localhost:8080/sell.html | Register farmer and buyer, create a listing, accept a bid |
| Mandi prices | http://localhost:8080/prices.html | 7-day average, highest and lowest price for a crop |

## API

| Method | Path | Purpose |
|--------|------|---------|
| POST | /api/farmers | Register a farmer |
| POST | /api/buyers | Register a buyer |
| POST | /api/listings | Create a listing |
| GET | /api/listings?crop=&district= | Search listings |
| POST | /api/listings/{id}/bids | Place a bid |
| POST | /api/bids/{id}/accept | Accept a bid and close the listing |
| GET | /api/prices/{crop}/summary | 7-day average, highest and lowest price |
| GET | /api/mandiPrices | List mandi prices (Spring Data REST) |

Example bodies:

```json
{"name":"Ravi","phone":"9000000001","district":"Koppal"}
{"farmer":{"id":1},"crop":"Rice","quantity":10,"district":"Koppal","askingPrice":2500}
{"buyerId":1,"amount":2400}
```

## Business rules

- A bid on a closed listing is rejected ("Listing is closed").
- A farmer cannot bid on their own listing.
- Accepting a bid closes the listing.
- A price summary for a crop with no prices in the last 7 days returns 404.

## Sample data

5 crops (Rice, Wheat, Maize, Tomato, Onion), 3 districts (Koppal, Raichur, Ballari), 7 days of prices: 105 rows.

## Tests

Run `BidServiceTest` in Spring Tools: right-click it -> Run As -> JUnit Test.
All 6 tests pass.

## Postman

Import `postman/Mandi-board.postman_collection.json` into Postman (Import -> choose the file).
The requests use these IDs: farmer 3, listing 1, buyer 1, bid 1.
If your database has different IDs, change them in the URL or body.
After "Accept Bid" succeeds, run "Place Bid" again to see the "Listing is closed" error.
"Price Summary (no data)" should return 404, which is expected.

## Course topics used

| Topic | Where |
|-------|-------|
| OOP, collections | Model classes, price lists |
| Exception handling | BidRejectedException |
| Java 8 streams, date and time | 7-day price summary |
| PostgreSQL, GROUP BY | `sql/mandi_db.sql` |
| Spring Boot, JPA, Data REST | Repositories and REST endpoints |
| JUnit 5 | BidServiceTest |
| HTML, CSS, JS, Bootstrap | Pages and `style.css` in `static` |