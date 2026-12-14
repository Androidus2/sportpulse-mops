# Lotul echipei, profilul jucătorului și formațiile (US12 / US13 / formații)

## Ce s-a implementat

### Lotul echipei (US12)

| Criteriu de acceptare | Implementare | Verificare |
|---|---|---|
| AC1 – jucători grupați pe posturi | `GET /api/teams/{sport}/{id}/squad` din `/players/squads?team=`. Pozițiile API-Football sunt grupate în ordinea Portari, Fundași, Mijlocași, Atacanți (+ „Alții” dacă poziția lipsește); în fiecare grupă, sortare după număr. | `SquadServiceTests`, `team-squad.spec.ts` |
| AC2 – fotografie, nume, număr, vârstă | Card pentru fiecare jucător; valorile lipsă apar ca „—”. | `team-squad.spec.ts` |
| AC3 – navigare la profil | Fiecare card este link către `/players/{sport}/{id}`. | `team-squad.spec.ts` |

Secțiunea apare la finalul paginii echipei (US11) și se încarcă separat, deci o eroare a lotului nu ascunde restul paginii.

### Profilul jucătorului (US13)

| Criteriu de acceptare | Implementare | Verificare |
|---|---|---|
| AC1 – nume, vârstă, naționalitate, înălțime, poziție, fotografie | `GET /api/players/{sport}/{id}` din `/players/profiles?player=`. | `PlayerServiceTests`, `player.spec.ts` |
| AC2 – meciuri, minute, goluri, pase decisive, cartonașe | `/players?id=&season=`: totaluri pe sezon plus tabel pe competiții (competițiile fără meciuri jucate sunt omise). Cartonașele roșii includ și dublul galben. | `PlayerServiceTests`, `player.spec.ts` |
| AC3 – selectarea sezonului | Sezoanele vin din `/players/seasons?player=`. Implicit: cel mai recent sezon început. Sezonul ales este în URL (`?season=2023`), deci pagina poate fi distribuită; la schimbare profilul rămâne vizibil și doar statisticile se reîncarcă. | `player.spec.ts`, `PlayerControllerTests` |
| AC4 – date indisponibile | Dacă planul refuză sezonul sau nu există statistici, profilul rămâne afișat cu un mesaj explicit („Nu există statistici pentru sezonul …” / mesajul de plan). Jucător inexistent → „Jucătorul nu a fost găsit.” | `PlayerServiceTests`, `player.spec.ts` |

### Formațiile meciului

| Criteriu de acceptare | Implementare | Verificare |
|---|---|---|
| AC1 – sistem de joc, titulari cu număr și poziție, rezerve, antrenor | `GET /api/matches/{sport}/{id}/lineups` din `/fixtures/lineups?fixture=`. Pentru fiecare echipă: insigna cu sistemul (ex. 4-3-3), teren desenat din câmpul `grid` (portarul jos), lista titularilor, rezervele și antrenorul. | `LineupsServiceTests`, `match-lineups.spec.ts` |
| AC2 – navigare la profil | Numele jucătorilor (titulari și rezerve) sunt linkuri către `/players/{sport}/{id}`. | `match-lineups.spec.ts` |
| AC3 – formații nepublicate | Răspuns gol → „Formațiile nu sunt disponibile încă”. | `LineupsServiceTests`, `match-lineups.spec.ts` |

## Cache și consum API (reutilizează US20)

- Toate cererile noi trec prin `ProviderCache`, care salvează răspunsul brut API-Sports în colecția `cached_provider_responses` (cheie: sport + endpoint + parametri sortați). Erorile nu se salvează.
- Dacă furnizorul nu răspunde, se folosește ultima copie salvată, marcată ca neactualizată.
- Durate: lot 24 h; profil și listă de sezoane 24 h; statistici 1 h pentru sezonul curent, 24 h pentru sezoane trecute; formații 6 h, sau 5 minute dacă încă nu sunt publicate.
- Un profil necachet costă 3 cereri (profil, sezoane, statistici); schimbarea sezonului costă o singură cerere nouă.

## Limitări

- **Doar fotbal.** API-Sports nu oferă loturi, profiluri sau formații pentru baschet și hochei în aceeași formă; pentru acestea se afișează un mesaj explicit, fără apel extern.
- **Neverificat pe API-ul real:** implementarea urmează formatul documentat al răspunsurilor API-Football, iar testele folosesc răspunsuri de exemplu.
- Lista de sezoane provine de la API; planul gratuit poate refuza unele dintre ele. În acest caz secțiunea de statistici afișează mesajul de plan, iar utilizatorul poate alege alt sezon.
