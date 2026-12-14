# Pagina echipei (SCRUM-19 / US11)

## Ce s-a implementat

| Criteriu de acceptare | Implementare | Verificare |
|---|---|---|
| AC1 – nume, siglă, țară, an înființare, stadion | `GET /api/teams/{sport}/{id}` din `/teams?id=`. Câmpurile lipsă apar ca „—”. Anul înființării și stadionul vin de obicei doar pentru fotbal. | `TeamServiceTests`, `team.spec.ts` |
| AC2 – ultimele 5 rezultate cu V/E/Î | Fotbal: `/fixtures?team=&last=5`. Baschet și hochei: `/games?team=&season=` din sezonul curent, filtrat după meciurile terminate. Rezultatul este calculat din perspectiva echipei (acasă sau în deplasare). | `TeamServiceTests`, `team.spec.ts` |
| AC3 – următoarele 5 meciuri, cu dată și adversar | Fotbal: `/fixtures?team=&next=5`; baschet/hochei: meciurile neîncepute din același răspuns. Data este afișată în fusul orar ales. | `TeamServiceTests`, `team.spec.ts` |
| AC4 – acces din pagina meciului, clasament, căutare | Numele echipelor din pagina meciului și din clasament sunt linkuri către `/teams/{sport}/{id}`. **Căutarea (SCRUM-13 / US14) nu există încă**; linkul se adaugă odată cu ea. | `match-details.spec.ts` |

Pagina are și steaua de favorite (SCRUM-32).

## Cache și consum API

- O echipă necachetă costă 3 cereri la fotbal (echipă, ultimele, următoarele) și 2 la baschet/hochei.
- Răspunsul complet se păstrează o oră în `cached_teams`; un răspuns parțial (o secțiune refuzată) doar 10 minute.
- Dacă furnizorul nu răspunde, se afișează ultima copie salvată, marcată ca neactualizată.
- Fiecare secțiune are propriul mesaj dacă planul API-Sports o refuză, iar restul paginii rămâne vizibil.

## Limitări

- **Neverificat pe API-ul real:** pe 14.12.2026 contul API-Sports al echipei era suspendat. Implementarea urmează formatul documentat al răspunsurilor, iar testele folosesc răspunsuri de exemplu.
- Planul gratuit restricționează sezoanele și intervalul de date; dacă refuză `last`/`next` sau sezonul curent, secțiunea respectivă afișează mesajul de plan.
- Sezonul la baschet/hochei este calculat ca an de start august–iulie („2026-2027”, respectiv „2026”).
