# BO4-Loadout-Builder
A fan-made Call of Duty: Black Ops 4 loadout builder. Browse meta loadouts or
build and save your own personal loadouts using the Pick 10 system: weapons, attachments, gear, equipment,
perks, and wildcards.

Not affiliated with or endorsed by Activision.

## Tech stack
Spring Boot 4, Java 25, Spring Data JPA, FreeMarker, PostgreSQL (Neon), Maven

## Project structure
    config      web and upload configuration
    controller  REST endpoints
    dto         request and response records
    entity      JPA entities
    enums       slots, categories, wildcard effects
    mvc         FreeMarker page controllers
    repository  Spring Data repositories
    service     business logic and validation

## Features
- [ ] Catalog of weapons, attachments, gear, equipment, perks, and wildcards
- [ ] Pick 10 loadout builder with wildcard rules
- [ ] Accounts and saved loadouts
- [ ] Admin image uploads for catalog items
