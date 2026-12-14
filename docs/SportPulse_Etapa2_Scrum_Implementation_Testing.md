# SportPulse – Sprint Planning, implementare și documentație tehnică

**Proiect de laborator MOPS – Etapa a II-a (Săptămânile 7–8)**  
Aplicație web pentru urmărirea meciurilor din mai multe sporturi  
**Versiune:** 0.5 · 14.12.2026 · raport consolidat cu toate cele 20 de puncte  
**Document anterior:** [SportPulse – Requirements Document și Product Backlog inițial](SportPulse_Etapa1_Requirements_Backlog.md)

## Cuprins

1. [Obiectivul Etapei a II-a](#1-obiectivul-etapei-a-ii-a)
2. [Refinement și actualizarea Product Backlog-ului](#2-refinement-și-actualizarea-product-backlog-ului)
3. [Estimarea efortului – Planning Poker](#3-estimarea-efortului--planning-poker)
4. [Sprint Planning și Sprint Backlog](#4-sprint-planning-și-sprint-backlog)
5. [Definition of Done](#5-definition-of-done)
6. [Managementul proiectului în Jira](#6-managementul-proiectului-în-jira)
7. [Workflow-ul de dezvoltare](#7-workflow-ul-de-dezvoltare)
8. [Modelul datelor și diagrama bazei de date](#8-modelul-datelor-și-diagrama-bazei-de-date)
9. [Diagrama Gantt](#9-diagrama-gantt)
10. [Matricea de trasabilitate](#10-matricea-de-trasabilitate)
11. [Implementarea și stadiul incrementului](#11-implementarea-și-stadiul-incrementului)
12. [Testarea și code coverage](#12-testarea-și-code-coverage)
13. [TDD și Pair Programming](#13-tdd-și-pair-programming)
14. [Version Control System și integrarea modificărilor](#14-version-control-system-și-integrarea-modificărilor)
15. [Daily Scrum și comunicarea echipei](#15-daily-scrum-și-comunicarea-echipei)
16. [Sprint Review și Sprint Retrospective](#16-sprint-review-și-sprint-retrospective)
17. [Contribuția membrilor echipei](#17-contribuția-membrilor-echipei)
18. [Jurnalul utilizării instrumentelor AI](#18-jurnalul-utilizării-instrumentelor-ai)
19. [Checklist pentru verificarea Etapei a II-a](#19-checklist-pentru-verificarea-etapei-a-ii-a)
20. [Surse și documente asociate](#20-surse-și-documente-asociate)

## 1. Obiectivul Etapei a II-a

Etapa a II-a urmărește livrarea unui increment utilizabil și implementarea a cel puțin o treime din scope-ul asumat. Product Backlog-ul din Etapa I cuprinde 27 de User Stories. Scope-ul Must + Should este de 20 de Stories, cu 82 de Story Points propuse inițial. Pragul Etapei II este de **7 din 20**. Ținta inițială pentru verificare include cele 8 Stories Must, iar pragul Etapei III este de 14 din 20. [Cerințele și scope-ul Etapei I](SportPulse_Etapa1_Requirements_Backlog.md)

La data verificării, **7 din 20 de Stories sunt marcate Done în Jira (35%)**. Patru alte Stories asumate au implementări integrate în main și tichete în Code Review: pagina echipei, înregistrarea, autentificarea și favoritele. Implementarea US22 pentru cont a fost integrată prin PR #13, iar tichetul aferent SCRUM-25 este în Code Review. Acesta acoperă AC4 din US22 și nu se numără ca Story suplimentară. [Backlog SportPulse](https://mariaadinad.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog?epics=visible)

Numărul din Jira atinge pragul nominal. Validarea completă pentru laborator rămâne deschisă în [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42). În particular, documentația proiectului consemnează suspendarea contului API-Sports la 14.12.2026, astfel că programul cu date reale rămâne o verificare distinctă de acceptarea pe date controlate. [Pagina echipei și limitările API](Team_Page.md)

## 2. Refinement și actualizarea Product Backlog-ului

### 2.1 Aplicarea principiilor INVEST

Pornind de la User Stories și criteriile din Etapa I (§10–11), documentul urmărește verificarea orientată pe funcționalitățile din increment, dependențe și comportamentul la indisponibilitatea datelor. Product Owner-ul decide ordinea backlog-ului împreună cu informațiile furnizate de Developers; estimarea aparține Developers.

| Principiu | Aplicare în SportPulse |
| --- | --- |
| Independent | Delimitarea valorii livrate și identificarea dependențelor inevitabile (ex. US06 depinde de US02). |
| Negotiable | Păstrarea nevoii utilizatorului; tehnologia de cache, componentele UI și implementarea rămân negociabile în limitele cerințelor. |
| Valuable | Legarea fiecărei Story de beneficiul vizitatorului, utilizatorului autentificat sau administratorului. |
| Estimable | Clarificarea datelor API-Sports, a criteriilor, riscurilor și dependențelor înainte de Planning Poker. |
| Small | Toate estimările inițiale sunt ≤8 SP; dacă o Story este reestimată la ≥13 SP se propune împărțirea conform Etapei I. |
| Testable | Criteriile de acceptare trebuie verificabile; se separă succesul, lipsa datelor, eroarea și stările de acces. |

### 2.2 Analiza celor 27 de User Stories

Tabelul păstrează ordinea și prioritățile din Etapa I. Ultima coloană reprezintă observații de verificare raportate la criteriile existente. Nu se reduc criteriile doar pentru a închide o Story.

| # | ID | User Story | MoSCoW | SP propuși | Dependențe din Etapa I | Puncte de clarificat / verificat (INVEST) |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | US20 | Încărcare rapidă a datelor (cache server-side) | Must | 8 | — | E,S,T: separarea TTL, fallback, contor și latență; verificare cu furnizor simulat. |
| 2 | US01 | Selectarea sportului | Must | 2 | — | I,T: verificarea izolării listelor pentru fiecare sport și persistenței selecției. |
| 3 | US02 | Programul meciurilor din ziua curentă | Must | 5 | US01, US20 | T: diferențiere între răspuns gol și eroare; grupare, sortare și statusuri observabile. |
| 4 | US22 | Ore afișate în fusul orar local | Must | 2 | US02 | I,E,T: separarea conversiei locale de setarea manuală pentru utilizator autentificat (AC4). |
| 5 | US03 | Navigarea între zile | Must | 3 | US02 | S,T: bară ±3 zile, calendar ±7 zile, marcaj Azi și răspunsuri întârziate. |
| 6 | US06 | Pagina meciului – informații de bază | Must | 3 | US02 | S,T: date opționale, link direct și contract separat de statistici/evenimente. |
| 7 | US04 | Scoruri live actualizate automat | Must | 5 | US02, US20 | E,T: polling la 60 s, evidențiere 5 s, trecere la Final și cotă API. |
| 8 | US10 | Clasamentul competiției | Must | 5 | US01, US20 | E,T: coloane, grupe, zone de calificare și diferențe de structură între sporturi. |
| 9 | US05 | Filtrare după țară și competiție | Should | 3 | US02 | I,T: selecție multiplă, combinație cu Live și ziua, reset. |
| 10 | US11 | Pagina echipei | Should | 5 | US06 | S,T: profilul, ultimele/următoarele 5 meciuri; linkuri de acces dependente de alte Stories. |
| 11 | US12 | Lotul echipei | Should | 3 | US11 | I,T: listă pe posturi; linkul spre profil depinde de US13. |
| 12 | US13 | Profilul jucătorului | Should | 5 | US12 | E,T: sezoane disponibile, statistici specifice sportului și date lipsă. |
| 13 | US07 | Cronologia evenimentelor din meci | Should | 5 | US06, US04 | I,T: evenimente ordonate, actualizare live și secțiune ascunsă când furnizorul nu oferă date. |
| 14 | US14 | Căutare echipe, jucători, competiții | Should | 5 | US11, US13 | E,T: min. 3 caractere, max. 10 rezultate/tip, debounce 400 ms, cache. |
| 15 | US15 | Înregistrare cont | Should | 3 | — | T: email unic și valid, politică parolă, bcrypt, autentificare automată. |
| 16 | US16 | Autentificare și delogare | Should | 3 | US15 | T: JWT 7 zile, mesaj generic, blocare 5 minute după 5 eșecuri. |
| 17 | US17 | Echipe și competiții favorite | Should | 3 | US16, US11 | I,T: favorite per cont, adăugare/eliminare și redirecționare a vizitatorului. |
| 18 | US18 | Tab-ul „Meciurile mele” | Should | 3 | US17 | I,T: feed multi-sport, zi selectată, sortare și lipsa favoritelor. |
| 19 | US23 | Meciuri recomandate – Interest Score | Should | 8 | US02, US10 | E,S,T: formulă 0–100, top 5, bonus favorite, explicație și date incomplete. |
| 20 | US24 | Export meci în calendar (.ics) | Should | 3 | US06 | I,T: export distinct de selectorul datei; format RFC 5545, durată și fus orar. |
| 21 | US08 | Statisticile meciului | Could | 3 | US06 | T: comparație gazde/oaspeți și lipsa datelor înaintea meciului. |
| 22 | US21 | Istoric direct (head-to-head) | Could | 3 | US06 | T: ultimele 10 întâlniri, sumar V/E/Î, criteriu pentru date insuficiente. |
| 23 | US09 | Formațiile de start | Could | 5 | US06, US13 | I,T: sistem, titulari, rezerve, antrenor; lipsa formațiilor și link profil. |
| 24 | US19 | Notificări pentru meciurile favorite | Could | 8 | US17, US04 | E,S,T: permisiuni browser, start/gol/final, max. 2 minute, deduplicare. |
| 25 | US25 | Administrare sporturi și competiții afișate | Could | 5 | US16, US20 | V,T: autorizare ADMIN, activare sport și popularitate fără redeploy. |
| 26 | US26 | Monitorizarea consumului API | Could | 3 | US20, US25 | I,T: contor intern vs. dashboard, istoric 7 zile, avertizare 80%. |
| 27 | US27 | Temă întunecată / luminoasă | Won’t | 2 | — | V,T: schimbare și persistență; rămâne în backlog pentru o versiune viitoare. |

### 2.3 Decizii documentate

| Decizie | Rezultat documentat | Dovadă |
| --- | --- | --- |
| Separarea programului de navigare și fus orar | Cerința generală de vizualizare a meciurilor a fost împărțită în selecția sportului (US01), program (US02), navigarea pe zile (US03) și fus orar (US22). | [Etapa I, §10.2](SportPulse_Etapa1_Requirements_Backlog.md#102-exemple-de-refinement) |
| Delimitarea paginii de meci | Datele de bază sunt US06. Cronologia, statisticile, formațiile și istoricul direct au Stories distincte (US07, US08, US09, US21). | [Etapa I, §10.2](SportPulse_Etapa1_Requirements_Backlog.md#102-exemple-de-refinement), [detalii meci](Match_Details.md) |
| Separarea funcțiilor de cont | Înregistrarea (US15) precedă autentificarea (US16), iar pagina echipei și autentificarea sunt dependențe în Jira pentru favorite (US17). Feed-ul „Meciurile mele” (US18) este separat. | [Etapa I](SportPulse_Etapa1_Requirements_Backlog.md), [SCRUM-31](https://mariaadinad.atlassian.net/browse/SCRUM-31), [SCRUM-32](https://mariaadinad.atlassian.net/browse/SCRUM-32) |
| Criterii măsurabile pentru program | Latența este tratată ca cerință nefuncțională NFR-01. Cache-ul și contorizarea sunt în US20. Filtrul Live al listei și actualizarea automată a scorurilor sunt urmăribile separat în US05 și US04. | [Etapa I](SportPulse_Etapa1_Requirements_Backlog.md), [cache și contor](API_Cache_Usage.md), [filtre](Match_Filters.md) |
| Salvarea fusului orar în cont, 14.12.2026 | Valoarea din cont are prioritate la conectare. Dacă lipsește, preferința locală este importată. Modificările autentificate se salvează în cont, iar delogarea păstrează alegerea locală. | [Decizia pentru SCRUM-25](Timezone_Preference.md#scrum-25--preferința-pentru-utilizatorii-autentificați), [PR #13](https://github.com/Androidus2/sportpulse-mops/pull/13) |
| Accesul administratorilor, 14.12.2026 | Rolul ADMIN este atribuit conform setării `ADMIN_EMAILS`. Pagina de consum și administrarea de conținut refolosesc același rol. | [Monitorizarea API](API_Usage_Monitoring.md), [administrare](Admin_Content.md) |
| Separarea obiectivelor pe termene | Verificările didactice sunt în epic-ul MOPS, cu pragurile de 7/20 și 14/20. Programarea Jira folosește ferestre interne și păstrează scopul inițial de 20 Stories. | [SCRUM-40](https://mariaadinad.atlassian.net/browse/SCRUM-40), [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42), [SCRUM-43](https://mariaadinad.atlassian.net/browse/SCRUM-43) |

Etapa I consemnează cele șase criterii INVEST, dependențele și criteriile de acceptare din backlog. Diferența de numerotare FR13/FR14 pentru fusul orar rămâne în documentația istorică. SCRUM-12 și SCRUM-25 sunt referințele operaționale folosite în acest raport. [Etapa I, §10–11](SportPulse_Etapa1_Requirements_Backlog.md#10-user-stories-inițiale-și-refinement)

## 3. Estimarea efortului – Planning Poker

### 3.1 Estimările de referință

[Etapa I](SportPulse_Etapa1_Requirements_Backlog.md#13-estimarea-efortului--planning-poker) documentează scala Fibonacci modificată, US06 ca referință de 3 SP și regula de discutare a diferențelor. Coloana **SP inițiali (CSV)** provine din [backlog-ul inițial](product_backlog_jira.csv). **SP în Jira** și **Status Jira** reproduc situația verificată la 14.12.2026.

### 3.2 Rezultatele reestimării propuse

**Reestimare propusă, 14.12.2026.** D1–D4 reprezintă patru perspective tehnice simulate de OpenAI Codex: D1 integrare/backend, D2 interfață, D3 testare/acceptare și D4 dependențe și riscuri. Voturile istorice individuale nu s-au păstrat. Coloana **Final propus** este rezultatul reestimării, supus validării echipei.

S-a folosit scala 1, 2, 3, 5, 8, 13, 21 SP și scope-ul complet al criteriilor fiecărei Story. Dacă voturile diferă cu cel mult o treaptă, punctajul final este valoarea superioară dintre cele două valori centrale. Pentru o diferență mai mare s-a refăcut evaluarea în runda 2 și s-a aplicat aceeași regulă. Coloanele D1–D4 arată prima rundă. Runda 2 apare în observații.

| ID | User Story | Jira | MoSCoW | SP inițiali (CSV) | SP în Jira | Status Jira | D1 | D2 | D3 | D4 | Final propus | Observații / runde suplimentare |
| --- | --- | --- | --- | ---: | ---: | --- | ---: | ---: | ---: | ---: | ---: | --- |
| US20 | Încărcare rapidă a datelor (cache server-side) | [SCRUM-7](https://mariaadinad.atlassian.net/browse/SCRUM-7) | Must | 8 | 5 | Done | 8 | 5 | 8 | 13 | 8 | R2: 8 / 8 / 8 / 8. Cache, expirare, contorizare și fallback pe trei sporturi. |
| US01 | Selectarea sportului | [SCRUM-8](https://mariaadinad.atlassian.net/browse/SCRUM-8) | Must | 2 | 1 | Done | 1 | 2 | 2 | 2 | 2 | Selector reutilizabil și persistarea opțiunii. |
| US02 | Programul meciurilor din ziua curentă | [SCRUM-9](https://mariaadinad.atlassian.net/browse/SCRUM-9) | Must | 5 | 1 | Done | 5 | 5 | 8 | 5 | 5 | Normalizarea răspunsurilor, gruparea și stările de eroare. |
| US22 | Ore afișate în fusul orar local | [SCRUM-12](https://mariaadinad.atlassian.net/browse/SCRUM-12) | Must | 2 | 1 | Done | 3 | 2 | 5 | 5 | 5 | R2: 3 / 3 / 5 / 5. Conversie DST și sincronizare în cont pentru întregul AC4. |
| US03 | Navigarea între zile | [SCRUM-10](https://mariaadinad.atlassian.net/browse/SCRUM-10) | Must | 3 | 1 | Done | 2 | 3 | 3 | 3 | 3 | Calendar, limite de dată și schimbarea rapidă a selecției. |
| US06 | Pagina meciului – informații de bază | [SCRUM-16](https://mariaadinad.atlassian.net/browse/SCRUM-16) | Must | 3 | Fără estimare | Done | 3 | 3 | 3 | 3 | 3 | Story de referință. Detalii, rută directă și câmpuri lipsă. |
| US04 | Scoruri live actualizate automat | [SCRUM-15](https://mariaadinad.atlassian.net/browse/SCRUM-15) | Must | 5 | 5 | To Do | 8 | 5 | 8 | 13 | 8 | R2: 8 / 8 / 8 / 8. Polling, cote API, schimbări de scor și tranziție la Final. |
| US10 | Clasamentul competiției | [SCRUM-17](https://mariaadinad.atlassian.net/browse/SCRUM-17) | Must | 5 | 5 | To Do | 5 | 5 | 8 | 8 | 8 | Clasamente pe grupe, diferențe între sporturi și acces din paginile relevante. |
| US05 | Filtrare după țară și competiție | [SCRUM-11](https://mariaadinad.atlassian.net/browse/SCRUM-11) | Should | 3 | 1 | Done | 2 | 3 | 3 | 3 | 3 | Filtre combinate, selecție multiplă și resetare. |
| US11 | Pagina echipei | [SCRUM-19](https://mariaadinad.atlassian.net/browse/SCRUM-19) | Should | 5 | 5 | Code Review | 5 | 5 | 8 | 5 | 5 | Profil și două liste de meciuri, cu fallback la date parțiale. |
| US12 | Lotul echipei | [SCRUM-20](https://mariaadinad.atlassian.net/browse/SCRUM-20) | Should | 3 | 3 | To Do | 3 | 3 | 5 | 3 | 3 | Lot pe posturi și legături spre profil. |
| US13 | Profilul jucătorului | [SCRUM-21](https://mariaadinad.atlassian.net/browse/SCRUM-21) | Should | 5 | 5 | To Do | 5 | 5 | 8 | 5 | 5 | Statistici pe sezoane și date lipsă de la furnizor. |
| US07 | Cronologia evenimentelor din meci | [SCRUM-18](https://mariaadinad.atlassian.net/browse/SCRUM-18) | Should | 5 | 5 | To Do | 5 | 5 | 8 | 5 | 5 | Evenimente ordonate și actualizări pentru meciurile live. |
| US14 | Căutare echipe, jucători, competiții | [SCRUM-13](https://mariaadinad.atlassian.net/browse/SCRUM-13) | Should | 5 | 5 | To Do | 8 | 5 | 8 | 5 | 8 | Căutare în trei tipuri de entități, debounce și limitarea cererilor. |
| US15 | Înregistrare cont | [SCRUM-30](https://mariaadinad.atlassian.net/browse/SCRUM-30) | Should | 3 | 3 | Code Review | 3 | 3 | 5 | 5 | 5 | Validări, unicitatea emailului, persistare și sesiune inițială. |
| US16 | Autentificare și delogare | [SCRUM-31](https://mariaadinad.atlassian.net/browse/SCRUM-31) | Should | 3 | 3 | Code Review | 5 | 3 | 5 | 8 | 5 | R2: 5 / 5 / 5 / 5. Sesiune, expirare, delogare și blocare temporară. |
| US17 | Echipe și competiții favorite | [SCRUM-32](https://mariaadinad.atlassian.net/browse/SCRUM-32) | Should | 3 | 3 | Code Review | 3 | 3 | 5 | 3 | 3 | Izolarea favoritelor pe cont și adăugare/eliminare. |
| US18 | Tab-ul „Meciurile mele” | [SCRUM-33](https://mariaadinad.atlassian.net/browse/SCRUM-33) | Should | 3 | 3 | To Do | 3 | 3 | 5 | 5 | 5 | Agregare pe mai multe sporturi și filtrare după zi. |
| US23 | Meciuri recomandate – Interest Score (inovare) | [SCRUM-35](https://mariaadinad.atlassian.net/browse/SCRUM-35) | Should | 8 | 8 | To Do | 8 | 8 | 13 | 8 | 8 | Formula de scor, bonusul pentru favorite și explicația rezultatului. |
| US24 | Export meci în calendar (.ics) (inovare) | [SCRUM-36](https://mariaadinad.atlassian.net/browse/SCRUM-36) | Should | 3 | 3 | To Do | 2 | 3 | 3 | 3 | 3 | Fișier .ics, fus orar și verificarea importului. |
| US08 | Statisticile meciului | [SCRUM-22](https://mariaadinad.atlassian.net/browse/SCRUM-22) | Could | 3 | 3 | To Do | 3 | 3 | 5 | 3 | 3 | Statistici comparabile și indicatori pentru date lipsă. |
| US21 | Istoric direct (head-to-head) | [SCRUM-24](https://mariaadinad.atlassian.net/browse/SCRUM-24) | Could | 3 | 3 | To Do | 3 | 3 | 5 | 3 | 3 | Istoric direct, agregare și tratarea eșantionului incomplet. |
| US09 | Formațiile de start | [SCRUM-23](https://mariaadinad.atlassian.net/browse/SCRUM-23) | Could | 5 | 5 | To Do | 5 | 5 | 8 | 5 | 5 | Titulari, rezerve, roluri și date nepublicate. |
| US19 | Notificări pentru meciurile favorite | [SCRUM-34](https://mariaadinad.atlassian.net/browse/SCRUM-34) | Could | 8 | 8 | To Do | 8 | 8 | 13 | 13 | 13 | Permisiuni, latență și deduplicare; se recomandă divizarea înainte de sprint. |
| US25 | Administrare sporturi și competiții afișate | [SCRUM-37](https://mariaadinad.atlassian.net/browse/SCRUM-37) | Could | 5 | 5 | Code Review | 5 | 5 | 8 | 5 | 5 | Administrare, persistență și propagarea configurării. |
| US26 | Monitorizarea consumului API | [SCRUM-38](https://mariaadinad.atlassian.net/browse/SCRUM-38) | Could | 3 | 3 | Code Review | 5 | 3 | 5 | 8 | 5 | R2: 5 / 5 / 5 / 5. Contor, istoric, prag și reconciliere cu furnizorul. |
| US27 | Temă întunecată / luminoasă | [SCRUM-39](https://mariaadinad.atlassian.net/browse/SCRUM-39) | Wont | 2 | 2 | To Do | 2 | 2 | 3 | 2 | 2 | Comutator și persistare; story amânată. |

| Scope | Stories | Total inițial (CSV) | Total reestimat propus |
| --- | ---: | ---: | ---: |
| Must | 8 | 33 | 42 |
| Should | 12 | 49 | 58 |
| Could | 6 | 27 | 34 |
| Won't | 1 | 2 | 2 |
| **Product Backlog** | **27** | **111** | **136** |
| **Scope asumat (Must + Should)** | **20** | **82** | **100** |

Totalurile reprezintă suma valorilor din coloana **Final propus**. Reestimarea evaluează efortul întregului scope și nu reprezintă efortul rămas. Jira păstrează estimările înregistrate. Pragul Etapei II se calculează în Stories, respectiv 7 din 20.

## 4. Sprint Planning și Sprint Backlog

### 4.1 Obiective și selecție în Jira

| Element în Jira | Dovezi la 14.12.2026 |
| --- | --- |
| Sprintul 1 · 02.11–04.12.2026 | 8 tichete Done. 7 sunt Stories, iar SCRUM-6 este configurarea inițială. Obiectivul din Jira acoperă alegerea sportului, navigarea programului, filtrarea, detaliile, fusul local și cache-ul. |
| Sprintul 2 · 14.12.2026–15.01.2027 | 3 tichete To Do, 13 SP: SCRUM-15 (live), SCRUM-17 (clasament), SCRUM-36 (export). Obiectivul menționează și conturile, iar implementarea acestora este integrată pe main cu tichetele SCRUM-30 și SCRUM-31 în Code Review. |
| Etapa I | [SCRUM-41](https://mariaadinad.atlassian.net/browse/SCRUM-41) · 22.11.2026 · cerințe, backlog și dovada aprobării. |
| Etapa II | [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42) · 20.12.2026 · minimum 7 din 20. |
| Etapa III | [SCRUM-43](https://mariaadinad.atlassian.net/browse/SCRUM-43) · 17.01.2027 · minimum 14 din 20. |
| Etapa IV | [SCRUM-44](https://mariaadinad.atlassian.net/browse/SCRUM-44) · 31.01.2027 · prezentare finală și dovezi. |

Datele sunt ferestre de planificare internă. Jira afișează comanda Start sprint pentru ambele containere. Din acest snapshot nu se pot stabili datele ședințelor Scrum sau capacitatea efectivă a echipei. [Board și backlog](https://mariaadinad.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog?epics=visible)

### 4.2 Planul inițial pentru cele 20 de Stories asumate

Tabelul păstrează ordinea inițială și lucrările din documentul de etapă. Selecția observată în sprinturi este în §4.1, iar statusul pe Story este în §3.

| ID | User Story | SP propuși | Lucrări din planul inițial | Dependențe | Țintă inițială | Tichet Jira |
| --- | --- | --- | --- | --- | --- | --- |
| US20 | Încărcare rapidă a datelor (cache server-side) | 8 | Contract API, configurare secret, cache/TTL, contor, fallback, teste unitare și măsurarea latenței. | — | Etapa II | [SCRUM-7](https://mariaadinad.atlassian.net/browse/SCRUM-7) |
| US01 | Selectarea sportului | 2 | Selector sport, context frontend, preferință locală, conectarea la serviciile sportive. | — | Etapa II | [SCRUM-8](https://mariaadinad.atlassian.net/browse/SCRUM-8) |
| US02 | Programul meciurilor din ziua curentă | 5 | Serviciu program, grupare/sortare, stări loading/empty/error și integrare API/cache. | US01, US20 | Etapa II | [SCRUM-9](https://mariaadinad.atlassian.net/browse/SCRUM-9) |
| US22 | Ore afișate în fusul orar local | 2 | Conversie fus orar, dată locală, test DST/trecerea zilei, AC4 în context autentificat. | US02 | Etapa II | [SCRUM-12](https://mariaadinad.atlassian.net/browse/SCRUM-12) |
| US03 | Navigarea între zile | 3 | Bară de zile, calendar ±7, încărcare pe dată și testarea limitelor. | US02 | Etapa II | [SCRUM-10](https://mariaadinad.atlassian.net/browse/SCRUM-10) |
| US06 | Pagina meciului – informații de bază | 3 | Rută de detalii, contract date, câmpuri lipsă, acces direct și testare. | US02 | Etapa II | [SCRUM-16](https://mariaadinad.atlassian.net/browse/SCRUM-16) |
| US04 | Scoruri live actualizate automat | 5 | Polling, filtru Live, actualizare scor/minut, evidențiere și final. | US02, US20 | Etapa II | [SCRUM-15](https://mariaadinad.atlassian.net/browse/SCRUM-15) |
| US10 | Clasamentul competiției | 5 | Date clasament, grupe/coloane, zone de calificare, navigare și cache. | US01, US20 | Etapa II | [SCRUM-17](https://mariaadinad.atlassian.net/browse/SCRUM-17) |
| US05 | Filtrare după țară și competiție | 3 | Filtre țară/competiții, selecție multiplă, combinații și reset. | US02 | Etapa III | [SCRUM-11](https://mariaadinad.atlassian.net/browse/SCRUM-11) |
| US11 | Pagina echipei | 5 | Profil echipă, istoric/program și navigare din celelalte pagini. | US06 | Etapa III | [SCRUM-19](https://mariaadinad.atlassian.net/browse/SCRUM-19) |
| US12 | Lotul echipei | 3 | Lot, grupare pe posturi, date individuale și legături spre profil. | US11 | Etapa III | [SCRUM-20](https://mariaadinad.atlassian.net/browse/SCRUM-20) |
| US13 | Profilul jucătorului | 5 | Profil, statistici sezon, alegerea sezonului și lipsa datelor. | US12 | Etapa III | [SCRUM-21](https://mariaadinad.atlassian.net/browse/SCRUM-21) |
| US07 | Cronologia evenimentelor din meci | 5 | Cronologie, date opționale, actualizare live. | US06, US04 | Etapa III | [SCRUM-18](https://mariaadinad.atlassian.net/browse/SCRUM-18) |
| US14 | Căutare echipe, jucători, competiții | 5 | Căutare, debounce/cache, rezultate grupate, linkuri. | US11, US13 | Etapa III | [SCRUM-13](https://mariaadinad.atlassian.net/browse/SCRUM-13) |
| US15 | Înregistrare cont | 3 | Înregistrare, validări, persistență, hash parolă. | — | Etapa IV | [SCRUM-30](https://mariaadinad.atlassian.net/browse/SCRUM-30) |
| US16 | Autentificare și delogare | 3 | Login/logout, JWT, blocare temporară, protecția rutelor. | US15 | Etapa IV | [SCRUM-31](https://mariaadinad.atlassian.net/browse/SCRUM-31) |
| US17 | Echipe și competiții favorite | 3 | Favorite per cont, UI și operații de adăugare/eliminare. | US16, US11 | Etapa IV | [SCRUM-32](https://mariaadinad.atlassian.net/browse/SCRUM-32) |
| US18 | Tab-ul „Meciurile mele” | 3 | Feed multi-sport filtrat pe favorite și zi. | US17 | Etapa IV | [SCRUM-33](https://mariaadinad.atlassian.net/browse/SCRUM-33) |
| US23 | Meciuri recomandate – Interest Score | 8 | Definirea formulei, calcul, top 5, tooltip și bonus. | US02, US10 | Etapa IV | [SCRUM-35](https://mariaadinad.atlassian.net/browse/SCRUM-35) |
| US24 | Export meci în calendar (.ics) | 3 | Generare .ics și verificarea importului în calendare. | US06 | Etapa IV | [SCRUM-36](https://mariaadinad.atlassian.net/browse/SCRUM-36) |

### 4.3 Dependențe și riscuri cunoscute

US04 depinde de programul US02 și cache-ul US20. SCRUM-25 depinde de autentificare, iar SCRUM-36 de detaliile US06. Disponibilitatea API-Sports afectează demonstrația pe date reale. Testele controlate și configurarea fallback-ului sunt documentate separat. [Cache](API_Cache_Usage.md) · [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42)

## 5. Definition of Done

Reperul SCRUM-42 cere demo, rezultate ale testelor și acceptare de către un coleg diferit de implementator. Tabelul reunește criteriile de verificare din documentul Etapei II. Nu am identificat în sursele consultate dovada că echipa a adoptat formal această listă integrală. [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42)

| # | Criteriu DoD | Dovadă minimă |
| --- | --- | --- |
| 1 | Criteriile de acceptare ale Story sunt îndeplinite integral pentru scope-ul aprobat. | Rezultate AC în Jira sau raport de testare. |
| 2 | Codul este integrat în ramura convenită a repository-ului. | PR/commit și hash al buildului verificat. |
| 3 | Modificările au trecut prin code review. | Review și observații rezolvate în PR. |
| 4 | Build-ul relevant și pipeline-ul configurat sunt verzi. | Link CI / output build. |
| 5 | Testele unitare și de integrare relevante trec, inclusiv regresiile. | Rapoarte de test pentru commit-ul integrat. |
| 6 | Criteriile de acceptare sunt verificate de un Developer diferit de implementator. | Nume verificator, dată, rezultat și build. |
| 7 | Sunt tratate cazurile de eroare și datele indisponibile, dacă se aplică. | Teste cu răspunsuri controlate și fallback. |
| 8 | Nu există defecte blocante/critice neadresate pentru Story; limitările sunt documentate. | Tichete Bug și decizia de remediere. |
| 9 | Cerințele nefuncționale aplicabile sunt verificate (securitate, latență, accesibilitate, localizare etc.). | Teste sau măsurători adecvate. |
| 10 | Coverage-ul backend-ului pe logica de business este măsurat și evaluat față de ținta inițială de 70%. | Raport cu metrică, scope și rezultat; neatingerea țintei se discută, nu se declară conformitate. |
| 11 | Documentația, matricea de trasabilitate și dovezile TDD/Pair Programming sunt actualizate, după caz. | Linkuri documente, teste, PR-uri și jurnal AI. |
| 12 | Story este actualizată în Jira cu statusul real și poate fi demonstrată ca parte a incrementului. | Tichet cu criterii, rezultate și legături către dovezi. |

**Dovezi disponibile:** PR-uri integrate și CI reușit pentru commitul auditat (§12 și §14), tichete Jira și traseu de acceptare (§6). Rezultatele verificării încrucișate rămân de confirmat pentru fiecare Story.

## 6. Managementul proiectului în Jira

### 6.1 Configurare și structură observată

[Proiectul SportPulse](https://mariaadinad.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog?epics=visible) folosește cheia SCRUM. Cele 27 de User Stories sunt tichete cu identificatori US în titlu. Șase epic-uri grupează funcționalitățile, iar epic-ul de etape grupează verificările didactice. [SCRUM-40](https://mariaadinad.atlassian.net/browse/SCRUM-40)

### 6.2 Tichete de documentare și predare în Jira

| Tichet | Dovadă urmărită |
| --- | --- |
| [SCRUM-41](https://mariaadinad.atlassian.net/browse/SCRUM-41) | Cerințe, Product Goal, backlog, prioritizare și estimare. |
| [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42) | Pragul de 7/20, demo, teste și verificare încrucișată. |
| [SCRUM-43](https://mariaadinad.atlassian.net/browse/SCRUM-43) | Pragul de 14/20 și progresul incrementului. |
| [SCRUM-44](https://mariaadinad.atlassian.net/browse/SCRUM-44) | Prezentarea, documentația și dovezile finale. |

### 6.3 Progresul din Jira la 14.12.2026

Sprintul 1 afișează 8 tichete Done (7 Stories și configurarea inițială SCRUM-6). Sprintul 2 afișează 3 Stories To Do, cu 13 SP în Jira. Situația completă pentru cele 27 Stories este în §3. La data auditului, sprinturile afișau comanda Start sprint, deci nu există în acest snapshot o viteză măsurată pe baza unui Sprint închis.

### 6.4 Trasabilitatea deciziilor

SCRUM-12 și SCRUM-25 urmăresc separat incrementul din browser și integrarea preferinței în cont. SCRUM-30 și SCRUM-31 urmăresc înregistrarea și autentificarea, iar SCRUM-37 și SCRUM-38 documentează cele două funcții administrative. Legăturile cu PR-urile și testele sunt în §10 și §14.

## 7. Workflow-ul de dezvoltare

Workflow-ul observat include To Do, Code Review și Done. Tichetele pentru autentificare, favorite și administrare demonstrează că integrarea unui PR poate preceda închiderea tichetului. SCRUM-42 cere demo, rezultate ale testelor și acceptare de către un coleg diferit de implementator. Rularea CI, integrarea în main și verificarea încrucișată sunt dovezi distincte. [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42)

```mermaid
flowchart LR
    todo["To Do · SCRUM-15, SCRUM-17, SCRUM-36"]
    review["Code Review · SCRUM-30, SCRUM-31, SCRUM-25"]
    done["Done · SCRUM-7, SCRUM-11, SCRUM-16"]
    todo -. progres urmărit în Jira .-> review
    review -. verificarea criteriilor și DoD .-> done
```

Diagrama redă statusurile observate în tichetele auditate și ordinea de lucru descrisă în raport. Regulile de tranziție și permisiunile din configurarea Jira nu au fost auditate.

## 8. Modelul datelor și diagrama bazei de date

### 8.1 Arhitectura logică

Versiunea Etapei I din repo indică Angular și MongoDB. Codul verificat la `4f39a3e` folosește frontend Angular/TypeScript, backend Spring Boot/Java 21 și MongoDB pentru cache, contorizare, conturi, favorite și administrare. Browserul vorbește cu API-ul SportPulse; backend-ul gestionează apelurile la API-Sports.

```mermaid
flowchart LR
    U[Browser] --> F[Angular]
    F -->|HTTP REST| B[Spring Boot]
    B --> C[(MongoDB)]
    B -->|Cereri server-side| A[API-Sports]
```

*Figura 2 – Fluxul implementat.*

### 8.2 Colecțiile MongoDB și modelul logic

```mermaid
flowchart LR
    api[Backend Spring Boot]
    cache["Cache: program, detalii, clasament și echipe"]
    usage["api_request_usage"]
    account["users"]
    favorites["favorites"]
    revoked["revoked_tokens"]
    settings["sport_settings / popular_competitions"]
    api --> cache
    api --> usage
    api --> account
    api --> revoked
    api --> settings
    account -->|asociere logică| favorites
```

| Colecție | Rol | Model în cod |
| --- | --- | --- |
| `api_request_usage` | Contor pe sport și zi UTC | [ApiRequestUsage.java](https://github.com/Androidus2/sportpulse-mops/blob/4f39a3ed3f9818fb25586201aca243177ff54d66/backend/src/main/java/com/sportpulse/model/ApiRequestUsage.java) |
| `cached_fixtures` | Cache program | [CachedFixtures.java](https://github.com/Androidus2/sportpulse-mops/blob/4f39a3ed3f9818fb25586201aca243177ff54d66/backend/src/main/java/com/sportpulse/model/CachedFixtures.java) |
| `cached_match_details` | Cache detalii | [CachedMatchDetails.java](https://github.com/Androidus2/sportpulse-mops/blob/4f39a3ed3f9818fb25586201aca243177ff54d66/backend/src/main/java/com/sportpulse/model/CachedMatchDetails.java) |
| `cached_standings_responses` | Cache clasament | [CachedStandings.java](https://github.com/Androidus2/sportpulse-mops/blob/4f39a3ed3f9818fb25586201aca243177ff54d66/backend/src/main/java/com/sportpulse/model/CachedStandings.java) |
| `cached_teams` | Cache echipă | [CachedTeam.java](https://github.com/Androidus2/sportpulse-mops/blob/4f39a3ed3f9818fb25586201aca243177ff54d66/backend/src/main/java/com/sportpulse/model/CachedTeam.java) |
| `users` | Conturi și preferință de fus orar | [UserAccount.java](https://github.com/Androidus2/sportpulse-mops/blob/4f39a3ed3f9818fb25586201aca243177ff54d66/backend/src/main/java/com/sportpulse/model/UserAccount.java) |
| `revoked_tokens` | Sesiuni revocate | [RevokedToken.java](https://github.com/Androidus2/sportpulse-mops/blob/4f39a3ed3f9818fb25586201aca243177ff54d66/backend/src/main/java/com/sportpulse/model/RevokedToken.java) |
| `favorites` | Favorite asociate contului | [Favorite.java](https://github.com/Androidus2/sportpulse-mops/blob/4f39a3ed3f9818fb25586201aca243177ff54d66/backend/src/main/java/com/sportpulse/model/Favorite.java) |
| `sport_settings` | Activare și dezactivare sporturi | [SportSetting.java](https://github.com/Androidus2/sportpulse-mops/blob/4f39a3ed3f9818fb25586201aca243177ff54d66/backend/src/main/java/com/sportpulse/model/SportSetting.java) |
| `popular_competitions` | Competiții marcate populare | [PopularCompetition.java](https://github.com/Androidus2/sportpulse-mops/blob/4f39a3ed3f9818fb25586201aca243177ff54d66/backend/src/main/java/com/sportpulse/model/PopularCompetition.java) |

### 8.3 Politica de cache

Programul este păstrat o oră, detaliile live 60 s, celelalte detalii o oră și clasamentele șase ore. Cache-ul paginii echipei este de o oră pentru răspunsul complet și zece minute pentru răspunsuri parțiale. Documentele expirate pot rămâne disponibile pentru fallback. TTL-ul detaliilor live nu dovedește polling-ul cerut de US04. [Cache](API_Cache_Usage.md) · [Detalii](Match_Details.md) · [Pagina echipei](Team_Page.md)

## 9. Diagrama Gantt

Calendarul folosește exclusiv datele interne din Jira. Ferestrele și reperele planificate nu atestă datele efective ale ședințelor Scrum sau ale evaluărilor.

```mermaid
gantt
    title SportPulse – calendarul din Jira
    dateFormat YYYY-MM-DD
    axisFormat %d.%m
    section Sprinturi
    Sprintul 1                       :s1, 2026-11-02, 2026-12-04
    Sprintul 2                       :s2, 2026-12-14, 2027-01-15
    section Evaluări
    Etapa I · SCRUM-41               :milestone, 2026-11-22, 0d
    Etapa II · SCRUM-42              :milestone, 2026-12-20, 0d
    Etapa III · SCRUM-43             :milestone, 2027-01-17, 0d
    Etapa IV · SCRUM-44              :milestone, 2027-01-31, 0d
```

Legăturile către tichete și regulile de numărare a Stories sunt în §4 și §6.

## 10. Matricea de trasabilitate

Matricea face legătura între cerințele Etapei I, Stories, implementarea documentată și testele propuse. Identificatorii testelor TC sunt creați pentru această documentație; nu sunt denumiri ale unor teste automate deja existente. Legăturile către fișierele automate verificate sunt în §10.1. Testele manuale end-to-end rămân consemnate separat.

**Legendă:** D = comportament descris în documente sau UI (nu dovadă de acceptare completă); P = implementare documentată parțial/criterii neconfirmate; V = necesită verificare; A = amânat conform backlog-ului inițial. Aceste coduri nu sunt statusuri Jira.

### 10.1 Cerințe funcționale – Stories – implementare – teste

| Story | Cerință | Jira | Implementare / dovadă disponibilă | Test asociat | Stare documentară |
| --- | --- | --- | --- | --- | --- |
| US20 | FR16; NFR-01/02/03/06 | [SCRUM-7](https://mariaadinad.atlassian.net/browse/SCRUM-7) | Cache, contor și fallback implementate; controlul cotei înainte de apel și măsurarea pentru întregul flux rămân de verificat. | TC-20 | P |
| US01 | FR1 | [SCRUM-8](https://mariaadinad.atlassian.net/browse/SCRUM-8) | Selector multisport cu fotbal implicit, persistare în browser și teste pentru schimbarea sportului. | TC-01 | D |
| US02 | FR2 | [SCRUM-9](https://mariaadinad.atlassian.net/browse/SCRUM-9) | Program multisport, grupare, sortare și stări distincte de eroare/listă goală; în producție cererea observată a returnat HTTP 502 (§11.2). | TC-02 | D |
| US22 | FR13 (FR14 în Etapa I, de clarificat) | [SCRUM-12](https://mariaadinad.atlassian.net/browse/SCRUM-12) | Conversie locală și DST; sincronizare în cont integrată prin SCRUM-25, tichet în Code Review. | TC-22 | P |
| US03 | FR2 | [SCRUM-10](https://mariaadinad.atlassian.net/browse/SCRUM-10) | Calendar, navigare și interval ±7, adaptate la ziua din fusul orar ales. | TC-03 | D |
| US06 | FR5 | [SCRUM-16](https://mariaadinad.atlassian.net/browse/SCRUM-16) | Rută directă pe sport și ID, detalii și tratarea câmpurilor lipsă; PR #4 și teste incluse. | TC-06 | D |
| US04 | FR3; NFR-03 | [SCRUM-15](https://mariaadinad.atlassian.net/browse/SCRUM-15) | Filtru local și scoruri la ultima încărcare; actualizarea automată din US04 rămâne de implementat. | TC-04 | P |
| US10 | FR6 | [SCRUM-17](https://mariaadinad.atlassian.net/browse/SCRUM-17) | Clasament de fotbal Liga I, sezonul implicit 2023, cu grupe și cache; acoperirea tuturor AC rămâne deschisă. | TC-10 | P |
| US05 | FR4 | [SCRUM-11](https://mariaadinad.atlassian.net/browse/SCRUM-11) | Filtre pe țară, competiții și Live, inclusiv reset și teste de integrare Angular. | TC-05 | D |
| US11 | FR7 | [SCRUM-19](https://mariaadinad.atlassian.net/browse/SCRUM-19) | Pagină de echipă și rezultate/program integrate în PR #12; accesul din căutare rămâne deschis. | TC-11 | P |
| US12 | FR7 | [SCRUM-20](https://mariaadinad.atlassian.net/browse/SCRUM-20) | De verificat în cod. | TC-12 | V |
| US13 | FR8 | [SCRUM-21](https://mariaadinad.atlassian.net/browse/SCRUM-21) | De verificat în cod. | TC-13 | V |
| US07 | FR5 | [SCRUM-18](https://mariaadinad.atlassian.net/browse/SCRUM-18) | De verificat în cod. | TC-07 | V |
| US14 | FR9 | [SCRUM-13](https://mariaadinad.atlassian.net/browse/SCRUM-13) | De verificat în cod. | TC-14 | V |
| US15 | FR10; NFR-04/09 | [SCRUM-30](https://mariaadinad.atlassian.net/browse/SCRUM-30) | Înregistrare, validare, persistență și sesiune inițială integrate în PR #10. | TC-15 | D |
| US16 | FR10; NFR-04 | [SCRUM-31](https://mariaadinad.atlassian.net/browse/SCRUM-31) | Autentificare, delogare și protecția paginilor private integrate în PR #10. | TC-16 | D |
| US17 | FR11 | [SCRUM-32](https://mariaadinad.atlassian.net/browse/SCRUM-32) | Favorite asociate contului, integrate în PR #11. | TC-17 | D |
| US18 | FR11 | [SCRUM-33](https://mariaadinad.atlassian.net/browse/SCRUM-33) | Feed-ul „Meciurile mele” este To Do; favoritele sunt o funcție separată. | TC-18 | V |
| US23 | FR17 | [SCRUM-35](https://mariaadinad.atlassian.net/browse/SCRUM-35) | Inovare propusă în Etapa I; implementare neconfirmată. | TC-23 | V |
| US24 | FR18 | [SCRUM-36](https://mariaadinad.atlassian.net/browse/SCRUM-36) | Exportul .ics este planificat în Sprint 2; selectorul de dată are alt scop. | TC-24 | V |
| US08 | FR5 | [SCRUM-22](https://mariaadinad.atlassian.net/browse/SCRUM-22) | De verificat dacă a intrat în scope. | TC-08 | V |
| US21 | FR5 (propus; FR13 în Etapa I) | [SCRUM-24](https://mariaadinad.atlassian.net/browse/SCRUM-24) | De verificat dacă a intrat în scope. | TC-21 | V |
| US09 | FR5 | [SCRUM-23](https://mariaadinad.atlassian.net/browse/SCRUM-23) | De verificat dacă a intrat în scope. | TC-09 | V |
| US19 | FR12 | [SCRUM-34](https://mariaadinad.atlassian.net/browse/SCRUM-34) | De verificat dacă a intrat în scope. | TC-19 | V |
| US25 | FR15 | [SCRUM-37](https://mariaadinad.atlassian.net/browse/SCRUM-37) | Administrarea sporturilor și a competițiilor integrate în PR #15. | TC-25 | D |
| US26 | FR15; NFR-02 | [SCRUM-38](https://mariaadinad.atlassian.net/browse/SCRUM-38) | Monitorizarea consumului și comparația pe date controlate integrate în PR #14. | TC-26 | D |
| US27 | NFR-05 | [SCRUM-39](https://mariaadinad.atlassian.net/browse/SCRUM-39) | Tema întunecată vizibilă; comutarea nu este demonstrată. | TC-27 | A |

**Legături către teste automate pe commitul auditat**

| Story | Fișier de test | Ce verifică |
| --- | --- | --- |
| US20 | [FixturesServiceTests.java](https://github.com/Androidus2/sportpulse-mops/blob/bb4370e7647410b3f3f9729c7459101540861433/backend/src/test/java/com/sportpulse/service/FixturesServiceTests.java) | Cache, eroare furnizor și fallback |
| US01 | [sport-selection.service.spec.ts](https://github.com/Androidus2/sportpulse-mops/blob/bb4370e7647410b3f3f9729c7459101540861433/frontend/src/app/services/sport-selection.service.spec.ts) | Sport implicit și persistare |
| US02 / US03 / US05 | [home.spec.ts](https://github.com/Androidus2/sportpulse-mops/blob/bb4370e7647410b3f3f9729c7459101540861433/frontend/src/app/pages/home/home.spec.ts) | Program, zile și filtre |
| US22 | [zoned-date.spec.ts](https://github.com/Androidus2/sportpulse-mops/blob/bb4370e7647410b3f3f9729c7459101540861433/frontend/src/app/models/zoned-date.spec.ts) | Miezul nopții și DST; AC4 rămâne separat |
| US06 | [match-details.spec.ts](https://github.com/Androidus2/sportpulse-mops/blob/bb4370e7647410b3f3f9729c7459101540861433/frontend/src/app/pages/match-details/match-details.spec.ts) | Rută directă, valori lipsă și retry |
| US10 | [StandingsServiceTests.java](https://github.com/Androidus2/sportpulse-mops/blob/bb4370e7647410b3f3f9729c7459101540861433/backend/src/test/java/com/sportpulse/service/StandingsServiceTests.java) | Grupe, cache și sporturi încă nesuportate |

### 10.2 Cerințe nefuncționale

| ID | Ținta din Etapa I | Stories / domeniu | Verificare propusă | Dovezi / rezultat |
| --- | --- | --- | --- | --- |
| NFR-01 | Pagini principale <2 s cu date în cache; backend cache <500 ms | US20, US02, US06, US10 | NF-01: măsurători repetate pe cache cald, cu mediu și volum documentate | Analiza anterioară menționa 46–160 ms pentru cereri repetate; nu dovedește toate paginile sau condițiile. |
| NFR-02 | Respectarea limitei planului API-Sports (100/zi per sport în Etapa I) | US20, US26 | NF-02: mock cotă, contor per sport, cache hit fără apel și fallback | Contor descris; limitarea strictă și planul curent de verificat. |
| NFR-03 | Live ≤60 s, program ≤1 h, clasamente ≤6 h | US04, US02, US10, US20 | NF-03: teste cu ceas controlat pentru TTL și polling | TTL descris; polling automat neconfirmat. |
| NFR-04 | Cheie pe server, bcrypt, JWT, HTTPS | US15, US16, infrastructură | NF-04: analiză secrete, hash, expirare sesiune, acces protejat, HTTPS | Configurarea secretelor este documentată; autentificarea a fost integrată în PR #10. |
| NFR-05 | Responsive de la 360 px, contrast WCAG 2.1 AA, maximum 2 click-uri la detalii (TBD în Etapa I) | UI, US06, US27 | NF-05: rezoluții, contrast, tastatură, număr click-uri | Verificare mobilă menționată anterior; conformitatea completă nu este confirmată. |
| NFR-06 | Fallback cu ultimele date și indicator de vechime la eroare API | US20, US02, US06, US10 | NF-06: mock eroare cu/fără cache | Fallback verificat cu date controlate. Producția a răspuns 502 la 13.12; suspendarea contului este consemnată la 14.12. |
| NFR-07 | Arhitectură pe straturi și coverage ≥70% pe logica de business backend | Backend și teste | NF-07: raport JaCoCo sau instrumentul configurat, scope și metrică | Măsurat cu JaCoCo pe service + client; rezultatul este în §12.5. |
| NFR-08 | Interfață în română, format dată/oră local | US03, US22, UI | NF-08: locale ro-RO, fusuri și browser | Etichete românești vizibile; calendarul numeric 12/13/2026 necesită verificare. |
| NFR-09 | Date minime (email/preferințe), ștergere cont și date asociate | US15–US18, profil | NF-09: verificarea datelor și a ștergerii în mediu de test | Cerință inițială; mecanismul de ștergere nu este confirmat. |
| NFR-10 | Chrome, Firefox și Edge – versiuni curente la testare | UI | NF-10: smoke test pe fiecare browser, versiuni consemnate | Chrome menționat în analiza anterioară; celelalte de verificat. |

## 11. Implementarea și stadiul incrementului

### 11.1 Incrementul integrat

| Componentă | Implementare și verificare documentate | Dovadă |
| --- | --- | --- |
| Program și cache (US02, US03, US20) | Program multisport, navigare calendaristică, cache, contor și răspuns diferențiat la eroare. Teste de serviciu pentru cache și fallback. | [Program multisport](Multisport_Schedules.md), [cache](API_Cache_Usage.md), PR #1, #2, #5 |
| Detalii și filtre (US06, US05) | Rută pe sport și ID, tratarea câmpurilor lipsă și filtre pe țară/competiție/Live. | [Detalii meci](Match_Details.md), [filtre](Match_Filters.md), PR #3 și #4 |
| Fus orar (US22) | Conversie locală și UTC/DST, plus sincronizarea preferinței în cont prin SCRUM-25. | [Fus orar](Timezone_Preference.md), PR #6 și #13 |
| Cont (US15, US16) | Înregistrare, autentificare, delogare și protecția paginilor private. Teste unitare, de integrare și frontend sunt identificate în documentație. | [Autentificare](Authentication.md), PR #10 |
| Favorite și pagina echipei (US17, US11) | Favorite asociate contului și pagina echipei cu rezultate și program. Căutarea generală nu este disponibilă, astfel că accesul din căutare rămâne deschis pentru US11. | PR #11, [pagina echipei](Team_Page.md), PR #12 |
| Administrare (US25, US26) | Setări de sporturi și competiții populare, dashboard de consum pe sport și comparație cu furnizorul pe date controlate. Aceste Stories Could sunt în afara scope-ului de 20. | [Administrare](Admin_Content.md), [monitorizare API](API_Usage_Monitoring.md), PR #14 și #15 |
| Scoruri live, clasament complet, export (US04, US10, US24) | US04 cere actualizare automată. Codul pentru clasamentul fotbalului este parțial față de întreaga Story. Exportul este To Do în Jira pe versiunea auditată. | [SCRUM-15](https://mariaadinad.atlassian.net/browse/SCRUM-15), [SCRUM-17](https://mariaadinad.atlassian.net/browse/SCRUM-17), [SCRUM-36](https://mariaadinad.atlassian.net/browse/SCRUM-36) |

Frontend-ul este Angular, backend-ul folosește Spring Boot, iar MongoDB persistă cache-ul programului, detaliilor, clasamentelor și echipelor, contorul API, conturile, tokenurile revocate, favoritele și setările administratorilor. Modelele care declară colecțiile sunt disponibile în commitul auditat. [Modelele MongoDB](https://github.com/Androidus2/sportpulse-mops/tree/4f39a3ed3f9818fb25586201aca243177ff54d66/backend/src/main/java/com/sportpulse/model)

### 11.2 Aplicația publică și furnizorul

La verificarea din 13.12.2026, `GET /api/health` a răspuns UP, iar smoke testul rutei și resurselor a trecut. Cererea pentru programul de fotbal a răspuns HTTP 502. Raportul din 14.12.2026 consemnează suspendarea contului API-Sports și verificarea paginii echipei pe date controlate. Cele două observații sunt datate separat. [Pagina echipei](Team_Page.md) · [Monitorizare API](API_Usage_Monitoring.md)

### 11.3 Pragul Etapei II

Jira afișează 7 Stories Done din 20, adică 35%, pe snapshot-ul din 14.12.2026. US22 este una dintre cele șapte, iar AC4 a fost integrat ulterior prin SCRUM-25, aflat în Code Review la audit. Reperul Etapei II rămâne To Do și cere demonstrație, rezultate de test și verificare de către un coleg diferit de implementator. [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42) · [PR #13](https://github.com/Androidus2/sportpulse-mops/pull/13)

## 12. Testarea și code coverage

### 12.1 Strategia de testare

Testarea este parte a dezvoltării, nu o echipă QA separată. Developers folosesc teste automate pentru logica de business, integrarea cu API-Sports și cache, plus teste de acceptare orientate spre utilizator. Se simulează răspunsurile furnizorului pentru scenarii deterministe și se execută smoke tests pe deployment când datele reale sunt disponibile. Pentru fiecare Story, un alt Developer verifică criteriile de acceptare.

| Nivel | Scop | Instrumente orientative (de confirmat în configurația reală) |
| --- | --- | --- |
| Unitar backend | Cache hit/miss, TTL, contor, mapping, fusuri, calcul Interest Score, validări | JUnit 5 / Mockito |
| Integrare backend | Endpoint-uri REST, răspunsuri API simulate, persistență, acces neautorizat | Spring Boot Test / mock HTTP / bază de date de test |
| Frontend | Selector, calendar, filtre, stări loading/empty/error, componente detalii | Runner-ul configurat în proiectul Angular, dacă această tehnologie este confirmată |
| Acceptare / end-to-end | Fluxuri complete conform AC, navigare și retry | Browser, date controlate, checklist; automatizare unde este relevantă |
| Nefuncțional | Latență, coverage, securitate, localizare, responsive și compatibilitate | Instrumentele și rapoartele reale ale proiectului |

### 12.2 Catalogul testelor de acceptare

Catalogul păstrează cele 27 de scenarii din documentul de etapă și indică dovada disponibilă. Rularea CI nu validează singură toate criteriile manuale.

| Test | Story | Scenariu / rezultat așteptat | Rezultat real |
| --- | --- | --- | --- |
| TC-20 | US20 | Cerere identică în TTL, cache miss, expirare, API indisponibil, contor per sport și latență < 500 ms; cheia nu ajunge în frontend. | Teste de cache, fallback și contor |
| TC-01 | US01 | Fotbal implicit; selectare baschet/hochei; lista se schimbă fără reload; selecția persistă la revenire. | Teste ale selectorului și persistenței |
| TC-02 | US02 | Date controlate cu meciuri nesortate: grupare țară/competiție, sortare, echipe/scor/status; răspuns valid gol separat de eroare. | Teste pe date controlate; verificarea live a răspuns 502 |
| TC-22 | US22 | Detectare din browser; 21:00 UTC în UTC+3 devine 00:00 a doua zi; verificare DST și setare manuală ca utilizator autentificat. | Teste de fus local și sincronizare în cont |
| TC-03 | US03 | Selectare ieri/azi/mâine; ±7 acceptate, ±8 dezactivate; lista și eticheta corespund datei selectate. | Teste pentru calendar și navigare |
| TC-06 | US06 | Click pe meci, URL direct, echipe/scor/status, detalii; câmpurile absente afișate cu „—”; ID invalid tratat. | Teste de detalii și acces direct |
| TC-04 | US04 | Simulare meci live, schimbare scor/minut în ≤60 s, highlight 5 s, finalul scoate meciul din filtrul Live. | Rezultat de acceptare nedocumentat |
| TC-10 | US10 | Clasament cu grupe, coloane și zone de calificare; acces din meci/competiție; lipsa datelor tratată. | Teste pentru clasament de fotbal; criteriile complete rămân deschise |
| TC-05 | US05 | Selectare țară și două competiții; combinare cu Live și ziua; reset la lista completă. | Teste pentru filtre și reset; Chrome izolat consemnat |
| TC-11 | US11 | Profil echipă, stadion, ultimele 5 și următoarele 5; acces din meci/clasament/căutare când sunt disponibile. | Teste pe date controlate; căutarea rămâne deschisă |
| TC-12 | US12 | Lot grupat pe posturi, fotografie/nume/număr/vârstă, acces la profil. | Rezultat de acceptare nedocumentat |
| TC-13 | US13 | Profil, statistici de sezon, schimbare sezon accesibil, mesaj explicit când statisticile lipsesc. | Rezultat de acceptare nedocumentat |
| TC-07 | US07 | Evenimente cu minute diferite, gol cu pasă decisivă, actualizare live, sport fără evenimente. | Rezultat de acceptare nedocumentat |
| TC-14 | US14 | 2/3 caractere, tastare rapidă, rezultate grupate, limită per tip, link și lipsă rezultate. | Rezultat de acceptare nedocumentat |
| TC-15 | US15 | Email invalid/duplicat, parolă sub 8 caractere/fără cifră, cont valid și verificare hash în mediu de test. | Teste de autentificare integrate în PR #10 |
| TC-16 | US16 | Login valid/invalid, expirare JWT, logout, acces protejat, 5 încercări eșuate și deblocare. | Teste de autentificare integrate în PR #10 |
| TC-17 | US17 | Adăugare echipă/competiție, relogare, eliminare, acces din alt cont și vizitator fără cont. | Implementare integrată în PR #11; acceptarea manuală neconfirmată |
| TC-18 | US18 | Favorite din două sporturi, filtrare pe zi, ordine cronologică, mesaj și link când nu există favorite. | Rezultat de acceptare nedocumentat |
| TC-23 | US23 | Set de date determinist, scoruri 0–100, top 5, bonus la favorite și tooltip explicativ. | Rezultat de acceptare nedocumentat |
| TC-24 | US24 | Meci programat, titlu/descriere/oră/durată în fișier .ics, import Google Calendar și Outlook. | Rezultat de acceptare nedocumentat |
| TC-08 | US08 | Statistici cu valori cunoscute, bare comparative, meci neînceput cu mesaj. | Rezultat de acceptare nedocumentat |
| TC-21 | US21 | Istoric 10 meciuri, dată/competiție/scor, sumar și acces din tab-ul meciului. | Rezultat de acceptare nedocumentat |
| TC-09 | US09 | Date complete ale formațiilor, navigare la profil și mesaj când nu sunt publicate. | Rezultat de acceptare nedocumentat |
| TC-19 | US19 | Permisiune acordată/refuzată, tipuri activate/dezactivate, eveniment în ≤2 min, click către meci. | Rezultat de acceptare nedocumentat |
| TC-25 | US25 | Acces admin/non-admin, activare/dezactivare sport, competiție populară vizibilă fără redeploy. | Teste de administrare și control acces |
| TC-26 | US26 | Cererile per sport/zi, istoric, prag 80%, comparare cu /status, cache hit nu incrementează. | Teste pe răspunsuri controlate; furnizor suspendat |
| TC-27 | US27 | Schimbare temă și persistență după reload, numai dacă se aprobă includerea. | Rezultat de acceptare nedocumentat |

### 12.3 Test cases detaliate pentru incrementul Etapei II

| ID / cerință | Precondiții / date de test | Pași | Rezultat așteptat | Rezultat actual |
| --- | --- | --- | --- | --- |
| TC-01-01 / US01 AC1–AC4 | Browser fără preferință salvată; răspunsuri mock pe trei sporturi | Accesare; selectare Baschet, Hochei; reload | Fotbal implicit; sporturile active sunt vizibile; lista se schimbă fără reload complet; preferința persistă | Rezultat manual nedocumentat |
| TC-02-01 / US02 AC1–AC4 | Meciuri în două competiții, ore nesortate, statusuri diferite | Selectare sport/data; verificare grupuri și rânduri; repetare cu răspuns gol | Grupare țară/competiție, sigle, ore, echipe/scor/status, sortare; mesaj „Nu există meciuri pentru această zi” la răspuns valid gol | Rezultat manual nedocumentat |
| TC-02-02 / US02, US20, NFR-06 | Backend disponibil; API mock eroare, fără cache; apoi răspuns valid | Deschidere program; observare eroare; Reîncearcă după revenire | Eroarea diferă de lista goală; retry reîncarcă programul; incidentul observat în producție se verifică separat | Rezultat manual nedocumentat |
| TC-20-01 / US20 AC2, AC3, AC5 | Mock cu răspuns valid, ceas controlat, cache inițial gol | Cerere inițială; repetare în TTL; inspectare contor și latență | Prima cerere poate apela API; repetarea reutilizează cache fără apel suplimentar; backend cache <500 ms în condițiile documentate | Rezultat manual nedocumentat |
| TC-20-02 / US20 AC4 | Cache populat și expirare logică; mock eroare sau cotă epuizată | Solicitare după expirare, în condiții de eroare | Datele vechi utilizabile sunt păstrate, marcate „actualizat la HH:MM”; răspunsul de eroare nu corupe cache-ul | Rezultat manual nedocumentat |
| TC-20-03 / US20 AC1 | Repository și build frontend accesibile echipei | Inspecție configurație, bundle și cereri browser; scanare de secrete fără afișarea lor | Cheia API nu apare în frontend sau repository | Rezultat manual nedocumentat |
| TC-22-01 / US22 AC1–AC3 | Meci la 21:00 UTC, fus UTC+3 în data testului (de ex. vară Europe/Bucharest) | Deschidere program; schimbare fus; verificare date și DST | Ora devine 00:00 în ziua următoare; lista reflectă data locală; nu se aplică offset fix tuturor datelor | Rezultat manual nedocumentat |
| TC-22-02 / US22 AC4 | Utilizator de test autentificat | Selectare manuală a unui fus diferit; navigare între pagini | Utilizatorul autentificat poate schimba fusul conform AC4; persistența în cont se verifică separat dacă a fost aprobată | Rezultat manual nedocumentat |
| TC-03-01 / US03 AC1–AC4 | Dată curentă fixată în test | Verificare bară -3/+3; selectare ieri/mâine; testare ±7/±8 | Azi evidențiat; lista corectă; ±7 permis, ±8 dezactivat | Rezultat manual nedocumentat |
| TC-06-01 / US06 AC1–AC3 | Meci valid, scor 0, câmp stadion/arbitru lipsă | Click pe rând; verificare detalii; acces URL direct | Pagină dedicată, detalii corecte; 0 nu este tratat ca valoare lipsă; câmpuri absente afișate „—” | Rezultat manual nedocumentat |
| TC-04-01 / US04 AC1–AC4 | Ceas simulat; răspunsuri succesive Live → scor nou → Final | Activare Live; avans timp; observare fără refresh manual | Numai meciuri live; scor/minut în max. 60 s, evidențiere 5 s; Final dispare din filtrul Live | Rezultat manual nedocumentat |
| TC-10-01 / US10 AC1–AC4 | Clasament mock cu grupe și descriere calificare | Acces din meci și competiție; inspectare tabele și coloane | Coloane și grupe corecte; zone colorate conform API; acces din ambele locuri | Rezultat manual nedocumentat |
| TC-05-01 / US05 AC1–AC4 | Program valid cu mai multe țări și competiții | Selectare țară, două competiții, Live; schimbare zi; Reset | Numai meciurile eligibile, selecție multiplă și combinații corecte; Reset reface lista | Rezultat manual nedocumentat |

Pentru fiecare test executat se adaugă: data, mediul, commit/build, datele folosite (mock sau live), rezultatul actual, Pass/Fail/Blocked, link la defect dacă există și numele Developer-ului verificator. Rezultatele testelor automate asociate sunt consemnate în §10.1 și §12.5.

### 12.4 Rezultate istorice raportate

Valorile de mai jos sunt preluate din documentația incrementelor din repo. Rezultatele rulării curente sunt în §12.5. Suitele sunt cumulative sau suprapuse; rezultatele nu se adună și nu echivalează cu coverage.

| Increment / document | Backend | Frontend | Limitare |
| --- | ---: | ---: | --- |
| Football Schedule | 11 teste raportate trecute | 13 teste raportate trecute | Verificarea manuală încrucișată de confirmat |
| Match Details | 31 teste raportate trecute | 32 teste raportate trecute | Testul linkului a eșuat înainte de implementare; etapa Refactor rămâne neconfirmată |
| API Cache Usage | 55 teste raportate trecute | 38 teste raportate trecute | Nu confirmă polling automat sau dashboard admin |
| Timezone Preference | Fără modificări backend raportate în increment | 58 teste raportate trecute | AC4 necesită verificare |

### 12.5 Rulare de verificare și code coverage

[CI pentru main la `4f39a3e`](https://github.com/Androidus2/sportpulse-mops/actions/runs/49250057315) are concluzia success. Tabelul următor consemnează măsurătorile istorice realizate pe `bb4370e`. Numărul de teste și coverage-ul nu se transferă asupra unui commit diferit.

**Bază verificată:** `bb4370e7647410b3f3f9729c7459101540861433`, la 13.12.2026.

| Verificare | Rezultat |
| --- | --- |
| Frontend, Node 24, `npm test -- --watch=false` | 58/58 teste trecute, 10 fișiere. |
| Build frontend de producție | Reușit. Avertisment preexistent: `home.scss` 6,41 kB, peste bugetul de 4 kB. |
| Backend, Java 21 | Maven verify: 67 teste raportate, 0 eșecuri, 0 erori, 0 omise. |
| [GitHub Actions](https://github.com/Androidus2/sportpulse-mops/actions/runs/43938151842) | Joburile frontend, backend, Docker build și smoke test au concluzia success. |
| Render, `tools/smoke_deployment.py` | Trecut pentru health, opt rute Angular și resurse. Cererea live de program a returnat 502 (§11.2). |

Raportul JaCoCo 0.8.13 a fost generat prin invocare explicită, fără schimbarea POM-ului. Scope-ul de business folosit aici cuprinde pachetele `service` și `client`; controller-ele, DTO-urile și configurarea sunt în afara metricii de prag.

| Componentă / metrică | Țintă | Coverage măsurat | Scope / concluzie |
| --- | --- | --- | --- |
| Backend, business: linii | ≥70% | 95.1% (271/285) | Peste țintă pentru metrica și scope-ul declarate |
| Backend, business: ramuri | Diagnostic | 69.9% (130/186) | Bază: service + client |
| Backend, toate pachetele: linii | Informativ | 90.6% (348/384) | Include codul din afara metricii de prag |

Pentru reproducere cu JDK 21, Node 24 și dependențele proiectului:

```bash
git rev-parse HEAD
(cd backend && sh ./mvnw -B -ntp org.jacoco:jacoco-maven-plugin:0.8.13:prepare-agent verify org.jacoco:jacoco-maven-plugin:0.8.13:report)
(cd frontend && npm ci && npm test -- --watch=false && npm run build -- --configuration production)
```

JaCoCo scrie în `backend/target/site/jacoco/`. Rezultatele suitei automate, coverage-ul și smoke testul se raportează separat de acceptarea manuală a fiecărei Story.

## 13. TDD și Pair Programming

### 13.1 Dovezi privind abordarea folosită

| Story | Succesiune documentată | Sursă |
| --- | --- | --- |
| US05 – filtre | Primele trei teste eșuau înaintea implementării. Documentul consemnează 22 de teste frontend trecute, build și verificare în Chrome izolat. | [Match_Filters.md](Match_Filters.md), [PR #3](https://github.com/Androidus2/sportpulse-mops/pull/3) |
| US06 – detalii | Testul linkului din program a eșuat înainte de implementare. Documentul consemnează 31 de teste backend și 32 frontend trecute în incrementul său. | [Match_Details.md](Match_Details.md), [PR #4](https://github.com/Androidus2/sportpulse-mops/pull/4) |
| US22 – fusul orar | Testele utilitare de dată au fost introduse înainte de implementare și eșecul lor a fost observat. Documentul consemnează 58 de teste frontend trecute. | [Timezone_Preference.md](Timezone_Preference.md), [PR #6](https://github.com/Androidus2/sportpulse-mops/pull/6) |

### 13.2 Red, Green și Refactor

Pentru cele trei incrementuri există mențiuni explicite privind eșecul inițial și rularea ulterioară cu succes. Sursele consultate nu izolează pentru toate trei un pas de refactorizare separat, astfel că raportul nu atestă un ciclu complet pentru fiecare Story.

### 13.3 Pair Programming

PR-urile și Jira evidențiază autori, responsabili și integrarea schimbărilor. Sursele consultate nu conțin înregistrări ale sesiunilor cu driver, navigator, durată și schimburi de rol. Verificarea unui PR nu dovedește desfășurarea unei sesiuni de Pair Programming.

### 13.4 Comparație între abordări

Rezultatele CI și numărul testelor sunt raportate pe commit sau increment, fără o defalcare pe abordări de lucru. Datele disponibile susțin analiza acoperirii automate și a criteriilor verificate. Nu permit calcularea comparativă a efortului, defectelor sau proporției de Stories realizate prin fiecare metodă.

## 14. Version Control System și integrarea modificărilor

[Repository-ul GitHub](https://github.com/Androidus2/sportpulse-mops) confirmă integrarea următoarelor PR-uri în main. Datele sunt din GitHub în UTC. Pentru dovada unui reviewer distinct sau a verificării manuale se folosește review-ul sau rezultatul atașat, acolo unde echipa îl are.

| PR | Branch | Commit integrat | Dată UTC |
| --- | --- | --- | --- |
| [PR #1](https://github.com/Androidus2/sportpulse-mops/pull/1) | `feature/football-match-schedule` | `8fb21bf` | 2026-11-08 |
| [PR #2](https://github.com/Androidus2/sportpulse-mops/pull/2) | `feature/multisport-schedules` | `c0900b8` | 2026-11-09 |
| [PR #3](https://github.com/Androidus2/sportpulse-mops/pull/3) | `feature/match-filters` | `3767b1c` | 2026-11-09 |
| [PR #4](https://github.com/Androidus2/sportpulse-mops/pull/4) | `feature/match-details` | `7497842` | 2026-11-09 |
| [PR #5](https://github.com/Androidus2/sportpulse-mops/pull/5) | `feature/api-cache-monitoring` | `2ed8476` | 2026-11-09 |
| [PR #6](https://github.com/Androidus2/sportpulse-mops/pull/6) | `feature/timezone-preference` | `f555298` | 2026-11-09 |
| [PR #7](https://github.com/Androidus2/sportpulse-mops/pull/7) | `setup-ci-cd` | `ce59e53` | 2026-11-16 |
| [PR #8](https://github.com/Androidus2/sportpulse-mops/pull/8) | `test/visible-deployment-marker` | `bb4370e` | 2026-11-16 |

| PR | Branch / rezultat | Commit integrat | Dată UTC |
| --- | --- | --- | --- |
| [PR #10](https://github.com/Androidus2/sportpulse-mops/pull/10) | Conturi și sesiune | `a46e0fa` | 2026-12-14 |
| [PR #11](https://github.com/Androidus2/sportpulse-mops/pull/11) | Favorite | `3a234c4` | 2026-12-14 |
| [PR #12](https://github.com/Androidus2/sportpulse-mops/pull/12) | Pagina echipei | `b27f83c` | 2026-12-14 |
| [PR #13](https://github.com/Androidus2/sportpulse-mops/pull/13) | Fus orar în cont | `49e9518` | 2026-12-14 |
| [PR #14](https://github.com/Androidus2/sportpulse-mops/pull/14) | Monitorizarea API | `d8a752f` | 2026-12-14 |
| [PR #15](https://github.com/Androidus2/sportpulse-mops/pull/15) | Administrarea conținutului | `4f39a3e` | 2026-12-14 |

Verificările automate ale incrementului sunt în §12. Integrarea documentației se poate urmări în [PR #9](https://github.com/Androidus2/sportpulse-mops/pull/9) și [PR #16](https://github.com/Androidus2/sportpulse-mops/pull/16).

## 15. Daily Scrum și comunicarea echipei

Echipa SportPulse a desfășurat sesiuni de Daily Scrum pentru a urmări progresul, a discuta blocajele și a stabili următorii pași. La începutul sprintului, discuțiile s-au concentrat pe accesul la Jira, clarificarea tichetelor și pregătirea mediului de dezvoltare.

- **2 noiembrie 2026 – Acces la Jira.** Echipa a verificat accesul la SCRUM-3 și SCRUM-6. Colegii au confirmat că pot edita tichetul de configurare inițială și au verificat drepturile de editare pentru epic-ul părinte. Pentru tichetele care cereau acces suplimentar, echipa a discutat dacă mai erau necesare și a propus eliminarea celor provizorii.
- **3 noiembrie 2026 – Configurarea aplicației.** Echipa a clarificat că tehnologiile trecute inițial în tichete erau provizorii și a convenit să actualizeze descrierile din Jira în funcție de cerințe și de implementare. Colegii au confirmat finalizarea configurării inițiale cu Spring Boot, Angular și MongoDB și au discutat ce trebuie configurat local în backend pentru conectarea la MongoDB și API-Sports.

**Subiecte propuse pentru următoarele trei zile**

- **4 noiembrie 2026 – Pornirea locală a aplicației.** Verificarea pornirii frontend-ului și backend-ului, a conexiunii la MongoDB și a eventualelor diferențe de configurare între mediile colegilor.
- **5 noiembrie 2026 – Integrarea programului de fotbal.** Clarificarea datelor necesare pentru afișarea meciurilor și a modului de tratare a unui răspuns gol sau a unei erori de la API-Sports.
- **6 noiembrie 2026 – Verificarea primului flux.** Parcurgerea fluxului de selectare a datei și încărcare a meciurilor. Consemnarea problemelor identificate și stabilirea priorităților pentru următoarea săptămână.

## 16. Sprint Review și Sprint Retrospective

### 16.1 Sprint Review

SCRUM-42 cere demonstrația incrementului și verificarea criteriilor de către un coleg diferit de implementator. Tichetul era To Do la audit. Nu există în sursele consultate un proces-verbal cu feedback al Product Owner-ului sau acceptarea pe Story. [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42)

### 16.2 Sprint Retrospective

Conform enunțului, retrospectiva are loc în ultima zi a sprintului didactic și durează maximum 20 de minute. Planificarea din Jira nu dovedește desfășurarea ei. Sursele consultate nu consemnează concluzii aprobate sau acțiuni atribuite în urma unei retrospective.

## 17. Contribuția membrilor echipei

Echipa `mops_team` are patru membri în snapshot-ul Jira. Contribuțiile pot fi urmărite prin autorii din GitHub, responsabilii tichetelor și dovezile de acceptare. Cele trei tipuri de dovezi sunt distincte. Rolurile Scrum confirmate și procentele de contribuție cerute la predarea finală nu sunt documentate în sursele consultate. [Istoricul PR](https://github.com/Androidus2/sportpulse-mops/pulls?q=is%3Apr+is%3Amerged) · [Backlog](https://mariaadinad.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog?epics=visible)

## 18. Jurnalul utilizării instrumentelor AI

| Utilizare documentată | Dovadă și limită |
| --- | --- |
| Asistență la cerințe, diagrama de cazuri de utilizare și backlog-ul inițial | Documentată în jurnalul Etapei I. [Etapa I](SportPulse_Etapa1_Requirements_Backlog.md) |
| Asistență la filtre, detalii de meci, cache și fus orar | Descrisă în documentele incrementelor împreună cu verificările raportate. [Filtre](Match_Filters.md) · [Detalii](Match_Details.md) · [Cache](API_Cache_Usage.md) · [Fus orar](Timezone_Preference.md) |
| Auditul Etapei II | OpenAI Codex a confruntat sursele GitHub și Jira, a verificat trasabilitatea și a separat rezultatele CI de acceptarea manuală. [PR #9](https://github.com/Androidus2/sportpulse-mops/pull/9) |
| Reestimarea și reconsolidarea raportului | OpenAI Codex a elaborat reestimarea propusă din §3 și a reunit punctele din documentul de etapă. Validarea umană a estimărilor și a deciziilor de echipă rămâne distinctă. [PR #16](https://github.com/Androidus2/sportpulse-mops/pull/16) |

## 19. Checklist pentru verificarea Etapei a II-a

| Punct de verificare | Stadiu documentat |
| --- | --- |
| Scope, priorități, dependențe și refinement | 27 Stories mapate, 20 asumate și decizii cu surse legate în §2–4. |
| Estimare | Valori istorice CSV/Jira și reestimare D1–D4 propusă pentru toate cele 27 Stories. Voturile istorice individuale nu sunt documentate. |
| Sprint, Jira, workflow și Gantt | Scope-ul observat, statusurile și datele interne sunt în §4, §6, §7 și §9. |
| Implementare, ERD, trasabilitate, teste și coverage | Dovezi pe commituri identificate, catalog de acceptare și limitări în §8 și §10–14. |
| Pragul de 7/20 și demonstrație | 7 Done nominal în Jira. Validarea de laborator și verificarea încrucișată rămân în SCRUM-42. |
| Practici Scrum, TDD, Pair Programming și contribuții | Dovezi disponibile și limite consemnate în §13 și §15–18. |

## 20. Surse și documente asociate

- Enunțul *Proiect de laborator MOPS*, cerințele 1–14, termenele I–IV și regulile privind utilizarea AI (PDF-ul echipei).
- [Etapa I](SportPulse_Etapa1_Requirements_Backlog.md) și [CSV-ul backlog-ului inițial](product_backlog_jira.csv).
- [Repozitoriul la commitul auditat](https://github.com/Androidus2/sportpulse-mops/tree/bb4370e7647410b3f3f9729c7459101540861433), [execuția CI](https://github.com/Androidus2/sportpulse-mops/actions/runs/43938151842) și [Jira SportPulse](https://mariaadinad.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog?epics=visible).
- Documente de increment: [fotbal](Football_Schedule_Increment.md), [program multisport](Multisport_Schedules.md), [filtre](Match_Filters.md), [detalii meci](Match_Details.md), [cache și contor](API_Cache_Usage.md), [fus orar](Timezone_Preference.md), [CI/CD și Render](CI_CD_Render.md).
