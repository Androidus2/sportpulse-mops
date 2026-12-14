# Monitorizarea consumului API (SCRUM-38 / US26)

## Acces

Pagina `/admin/api-usage` și endpoint-ul `GET /api/admin/api-usage` sunt disponibile doar administratorilor. Decizie (14.12.2026): administratorii sunt conturile ale căror emailuri apar în setarea `ADMIN_EMAILS` (separate prin virgulă, fără diferență între litere mari și mici). Vizitatorii primesc 401 și sunt trimiși la autentificare; utilizatorii obișnuiți primesc 403 și sunt trimiși la pagina principală. Linkul „Admin” din meniu apare doar administratorilor. Rolul ADMIN poate fi refolosit de SCRUM-37 (US25).

Pentru a deveni administrator: adăugați emailul în `ADMIN_EMAILS` (local în `backend/.env`, pe Render în *Environment*) și reporniți serviciul.

## Ce s-a implementat

| Criteriu de acceptare | Implementare | Verificare |
|---|---|---|
| AC1 – cereri folosite / rămase per sport, azi și ultimele 7 zile | Contorul intern din `api_request_usage` (US20), pe zile UTC; rămase = limită − cereri folosite | `ApiUsageReportServiceTests`, `api-usage.spec.ts` |
| AC2 – avertisment peste 80% din limita zilnică | Prag 80%, calculat cu valoarea mai mare dintre contorul intern și API-Sports; mesaj în pagină și card marcat | `ApiUsageReportServiceTests`, `api-usage.spec.ts` |
| AC3 – contor intern comparat cu `/status` | Pentru fiecare sport se citește `/status` (nu consumă din limita zilnică și nu este numărat intern), cel mult o dată pe minut. Pagina arată ambele valori și explică diferențele | `ApiUsageReportServiceTests`, `api-usage.spec.ts` |

Limita zilnică vine din `/status` (`limit_day`). Dacă `/status` nu răspunde, se folosește `API_SPORTS_DAILY_LIMIT` (implicit 100) și pagina spune de ce (cont inactiv/suspendat, cheie refuzată, cheie lipsă, furnizor indisponibil).

## Limitări

- Pe 14.12.2026 contul API-Sports al echipei era suspendat; comparația cu `/status` a fost testată doar cu răspunsuri de exemplu.
- Contorul intern numără doar cererile făcute de această aplicație; dacă aceeași cheie este folosită și în altă parte, API-Sports raportează mai mult.
