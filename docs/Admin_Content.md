# Administrarea sporturilor și competițiilor afișate (SCRUM-37 / US25)

## Ce s-a implementat

| Criteriu de acceptare | Implementare | Verificare |
|---|---|---|
| AC1 – pagina este accesibilă doar rolului ADMIN | `/admin/content` are `adminGuard`; `PUT/DELETE /api/admin/...` răspund 401 vizitatorilor și 403 celorlalți utilizatori. Rolul ADMIN vine din `ADMIN_EMAILS` (SCRUM-38). | `AdminControllerTests`, `auth.guard.spec.ts`, `ContentSettingsIntegrationTests` |
| AC2 – activare/dezactivare sport | Comutator per sport. Un sport dezactivat dispare din meniu (cine îl avea selectat trece la primul sport activ), iar `/api/fixtures`, `/api/matches`, `/api/standings`, `/api/teams` răspund 404 pentru el **fără cerere către API-Sports**. Cel puțin un sport rămâne activ. | `ContentSettingsServiceTests`, `FixturesControllerTests`, `site-settings.service.spec.ts`, `admin-content.spec.ts`, `app.spec.ts` |
| AC3 – competiții „populare”, afișate primele | Se marchează din pagina de administrare (ID API-Sports + nume) sau din lista de meciuri, cu butonul „Populară” vizibil doar administratorilor. În lista de meciuri apar primele, în ordinea în care au fost marcate; restul își păstrează ordinea. | `home-popular.spec.ts`, `admin-content.spec.ts`, `ContentSettingsIntegrationTests` |
| AC4 – modificările se văd fără redeploy | Setările sunt în MongoDB (`sport_settings`, `popular_competitions`) și sunt citite prin `GET /api/settings` la încărcarea aplicației. Pe server există un cache de 30 de secunde, golit la fiecare modificare. Administratorul vede modificarea imediat; ceilalți utilizatori la următoarea încărcare a paginii. | `ContentSettingsServiceTests`, `ContentSettingsIntegrationTests` |

## Comportament la erori

- Dacă setările nu pot fi citite din baza de date, toate sporturile rămân active și nu există competiții populare (aplicația nu se blochează).
- Maximum 50 de competiții populare.

## Navigare

Linkul „Admin” din meniu duce la `/admin/content`; filele „Conținut” și „Consum API” leagă cele două pagini de administrare.
