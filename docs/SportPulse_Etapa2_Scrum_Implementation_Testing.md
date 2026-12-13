# SportPulse – Sprint Planning, implementare și documentație tehnică

**Proiect de laborator MOPS – Etapa a II-a (Săptămânile 7–8)**  
Aplicație web pentru urmărirea meciurilor din mai multe sporturi  
**Versiune:** 0.2 – 13.12.2026 · revizie pe baza dovezilor, pentru validarea echipei  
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

Etapa a II-a continuă definirea produsului și a Product Backlog-ului din Etapa I prin planificarea Sprintului, implementarea unui increment funcțional și documentarea procesului de dezvoltare. Conform enunțului MOPS, până la sfârșitul săptămânii 8 trebuie implementată cel puțin o treime din User Stories asumate pentru implementare. Progresul și backlog-ul sunt discutate cu cadrul didactic și pot fi ajustate în funcție de rezultatele obținute.

Documentul de referință al Etapei I prevede 27 User Stories, dintre care 20 (Must + Should) asumate inițial pentru implementare. Se păstrează identificatorii, ordinea, estimările propuse și criteriile de acceptare din acel document; nu se introduce un backlog paralel.

| Element | Valoare din planul inițial |
| --- | ---: |
| Product Backlog | 27 Stories / 111 SP propuși |
| Scope asumat inițial | 20 Stories / 82 SP propuși |
| Must (MVP) | 8 Stories / 33 SP propuși |
| Should | 12 Stories / 49 SP propuși |
| Could | 6 Stories / 27 SP propuși |
| Won’t (acum) | 1 Story / 2 SP propuși |
| Prag Etapa II | minimum 7 din 20 Stories (35%) |
| Ținta Etapa II din Etapa I | cele 8 Stories Must (40% dacă sunt implementate integral) |
| Prag Etapa III | minimum 14 din 20 Stories (70%) |

**Distincție importantă:** pragul minim de 7 nu modifică automat ținta de 8 Stories stabilită în Etapa I. Cele 20 de Stories reprezintă scope-ul inițial asumat, nu o confirmare a selecției finale din Sprint Planning. MOPS prevede un singur Sprint didactic de 5 zile lucrătoare (40 h), recomandat pe 5 săptămâni; etapele de verificare nu sunt Sprinturi separate. Story Points nu sunt ore și nu se folosesc pentru a calcula fracția de Stories implementate.

**Starea documentului:** revizie bazată pe codul din main la `bb4370e`, pe PR-urile integrate, [rularea CI](https://github.com/Androidus2/sportpulse-mops/actions/runs/43938151842), [backlog-ul Jira](https://mariaadinad.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog?epics=visible) și verificările din §12. Statusul Jira, implementarea tehnică și acceptarea de către echipă sunt raportate separat. La data verificării, 7 din 20 de Stories sunt marcate Done în Jira. Pentru US22, criteriul privind contul rămâne deschis, deci atingerea pragului integral nu este încă demonstrată.

## 2. Refinement și actualizarea Product Backlog-ului

### 2.1 Aplicarea principiilor INVEST

Pornind de la User Stories și criteriile din Etapa I (§10–11), se propune o verificare suplimentară orientată pe funcționalitățile din increment, dependențe și comportamentul la indisponibilitatea datelor. Product Owner-ul decide ordinea backlog-ului împreună cu informațiile furnizate de Developers; estimarea aparține Developers.

| Principiu | Aplicare în SportPulse |
| --- | --- |
| Independent | Delimitarea valorii livrate și identificarea dependențelor inevitabile (ex. US06 depinde de US02). |
| Negotiable | Păstrarea nevoii utilizatorului; tehnologia de cache, componentele UI și implementarea rămân negociabile în limitele cerințelor. |
| Valuable | Legarea fiecărei Story de beneficiul vizitatorului, utilizatorului autentificat sau administratorului. |
| Estimable | Clarificarea datelor API-Sports, a criteriilor, riscurilor și dependențelor înainte de Planning Poker. |
| Small | Toate estimările inițiale sunt ≤8 SP; dacă o Story este reestimată la ≥13 SP se propune împărțirea conform Etapei I. |
| Testable | Criteriile de acceptare trebuie verificabile; se separă succesul, lipsa datelor, eroarea și stările de acces. |

### 2.2 Analiza celor 27 de User Stories

Tabelul păstrează ordinea și prioritățile din versiunea recuperată a Etapei I. Ultima coloană reprezintă propuneri de refinement suplimentar, nu modificări aprobate ale criteriilor. Nu se reduc criteriile doar pentru a închide o Story.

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

### 2.3 Exemple de refinement propus pentru increment

| Story | Problemă / ambiguitate | Clarificare propusă | Motivație |
| --- | --- | --- | --- |
| US02 | O listă goală poate fi confundată cu indisponibilitatea furnizorului. | Păstrarea AC1–AC4; răspunsul valid gol afișează mesajul original, eroarea utilizează fallback sau mesaj de indisponibilitate și Reîncearcă. | T – scenarii de acceptare distincte; funcționalitatea centrală. |
| US20 | Cache hit, expirare, eroare de cotă și monitorizare pot fi confundate. | Teste independente pentru reutilizare în TTL, latență, fallback cu timestamp și contor; dashboard-ul rămâne US26. | I, E, T – reduce consumul și separă criteriile. |
| US22 | Preferința din browser nu demonstrează AC4 (utilizator autentificat poate seta manual fusul). | Verificare separată pentru AC1–AC3 și AC4; clarificarea persistenței în cont dacă este solicitată. Dacă este necesară divizarea, se aprobă explicit în Jira. | S, I, T – nu echivalează conversia locală cu acceptarea întregii Story. |
| US04 | Filtrul Live și TTL de 60 s nu demonstrează polling automat. | Test cu două răspunsuri succesive și ceas controlat; verificare refresh, evidențiere 5 s și tranziție Final. | T – cerința de prospețime trebuie demonstrată. |
| US10 | Coloanele și grupele pot diferi între sporturi. | Contract și criterii pentru fiecare sport din scope; lipsa datelor nu este clasificată automat ca suport complet. | E, T – diferențiază limitările API de defectele aplicației. |
| US05 | Filtre vizibile nu demonstrează selecția multiplă sau combinarea cu Live. | Verificare combinații țară/competiții/zi/Live și Reset; păstrarea priorității Should până la o decizie PO. | T – comportament observabil. |

### 2.4 Prioritizare și neconcordanțe de clarificat

- MoSCoW și ordinea inițială se păstrează: US20 reduce riscul integrării și cotei API, iar primele opt Stories formează MVP-ul. US05–US24 din categoria Should extind valoarea către personalizare, date despre echipe și jucători și inovare.
- În versiunea recuperată, FR13 descrie fusul orar, dar US22 și UC2 fac referire la FR14, care lipsește din lista cerințelor. Se propune asocierea US22 cu FR13, fără renumerotare înainte de aprobarea PO.
- US21 este asociat în Etapa I cu FR13, deși descrie istoricul întâlnirilor directe. Se propune FR5 (detalii meci) sau o cerință explicită nouă, după clarificare.
- FR4 enumeră țara, în timp ce US05 include și competițiile; prioritățile unor FR (de exemplu FR4, FR10, FR11, FR18) diferă de prioritățile Stories asociate. PO clarifică diferențele și documentează decizia; nu se schimbă automat prioritățile.
- Product Goal pe termen lung menționează minimum cinci discipline, în timp ce FR1 identifică trei pentru scope-ul de bază. Se clarifică obiectivul de produs versus incrementul curent.
- Versiunea Etapei I din repository și codul de pe main sunt aliniate pentru Angular, Spring Boot și MongoDB. Diferența rămasă privește ce date se persistă și modul de expirare a cache-ului (§8).

**Registru de decizii de refinement (de completat din întâlnirea reală):**

| Data | Story / cerință | Formulare sau prioritate anterioară | Decizie aprobată și justificare | Participanți / link Jira |
| --- | --- | --- | --- | --- |
| — | US22 / FR13–FR14 | Referință FR14; 2 SP propuși | — | — |
| — | US21 / FR13 | Asociere cu FR13 | — | — |
| — | US05 / FR4 | Should; FR4 Must | — | — |

Restul deciziilor se adaugă numai după discuția reală. Dacă nu există modificări, se consemnează confirmarea de către echipă și data. Orice actualizare aprobată se reflectă în documentul Etapei I, în sursa backlog-ului (de exemplu `tools/backlog.js`, dacă rămâne sursa curentă) și în Jira, păstrând istoricul.

## 3. Estimarea efortului – Planning Poker

### 3.1 Metodă

Se păstrează scala din Etapa I: 1, 2, 3, 5, 8, 13, 21, ?. Story de referință: **US06 = 3 SP propuși**. Developers estimează relativ complexitatea, efortul și incertitudinea, independent. După dezvăluirea simultană a voturilor, diferențele de peste o treaptă sunt discutate și se reia votul (maximum trei runde, conform procedurii inițiale). Dacă nu există consens, echipa aplică regula prudentă stabilită în Etapa I și documentează motivul. Story-urile ≥13 SP se rafinează înainte de selectarea în Sprint.

**Data și participanții sesiunii:** de confirmat din evidențele reale. D1–D4 reprezintă Developers, inclusiv Scrum Master dacă are și acest rol; coloanele neaplicabile se marchează N/A. PO clarifică cerințele, nu substituie voturile Developers.

### 3.2 Rezultatele estimării

Valorile SP propuse au fost confruntate cu CSV-ul din main. Estimările afișate în Jira se consemnează separat în §6.3. Voturile individuale, eventualele runde suplimentare și estimările finale nu sunt disponibile; `—` reprezintă informație de completat după o sesiune reală sau din înregistrările originale.

| ID | User Story | SP propus | D1 | D2 | D3 | D4 | Final | Observații / runde suplimentare |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| US20 | Încărcare rapidă a datelor (cache server-side) | 8 | — | — | — | — | — | — |
| US01 | Selectarea sportului | 2 | — | — | — | — | — | — |
| US02 | Programul meciurilor din ziua curentă | 5 | — | — | — | — | — | — |
| US22 | Ore afișate în fusul orar local | 2 | — | — | — | — | — | — |
| US03 | Navigarea între zile | 3 | — | — | — | — | — | — |
| US06 | Pagina meciului – informații de bază | 3 | — | — | — | — | — | — |
| US04 | Scoruri live actualizate automat | 5 | — | — | — | — | — | — |
| US10 | Clasamentul competiției | 5 | — | — | — | — | — | — |
| US05 | Filtrare după țară și competiție | 3 | — | — | — | — | — | — |
| US11 | Pagina echipei | 5 | — | — | — | — | — | — |
| US12 | Lotul echipei | 3 | — | — | — | — | — | — |
| US13 | Profilul jucătorului | 5 | — | — | — | — | — | — |
| US07 | Cronologia evenimentelor din meci | 5 | — | — | — | — | — | — |
| US14 | Căutare echipe, jucători, competiții | 5 | — | — | — | — | — | — |
| US15 | Înregistrare cont | 3 | — | — | — | — | — | — |
| US16 | Autentificare și delogare | 3 | — | — | — | — | — | — |
| US17 | Echipe și competiții favorite | 3 | — | — | — | — | — | — |
| US18 | Tab-ul „Meciurile mele” | 3 | — | — | — | — | — | — |
| US23 | Meciuri recomandate – Interest Score | 8 | — | — | — | — | — | — |
| US24 | Export meci în calendar (.ics) | 3 | — | — | — | — | — | — |
| US08 | Statisticile meciului | 3 | — | — | — | — | — | — |
| US21 | Istoric direct (head-to-head) | 3 | — | — | — | — | — | — |
| US09 | Formațiile de start | 5 | — | — | — | — | — | — |
| US19 | Notificări pentru meciurile favorite | 8 | — | — | — | — | — | — |
| US25 | Administrare sporturi și competiții afișate | 5 | — | — | — | — | — | — |
| US26 | Monitorizarea consumului API | 3 | — | — | — | — | — | — |
| US27 | Temă întunecată / luminoasă | 2 | — | — | — | — | — | — |

**Total propus:** 111 SP pentru Product Backlog; 82 SP pentru cele 20 Stories asumate inițial. Total final: de calculat exclusiv după completarea estimărilor reale.

### 3.3 Factori care influențează estimarea

| Story | Aspecte tehnice de discutat de Developers |
| --- | --- |
| US20 (8 SP) | Politica cache, chei, TTL, fallback, contor, măsurarea latenței și testarea erorilor furnizorului. |
| US02 / US10 (5 SP fiecare) | Contracte API diferite între sporturi, date incomplete și structură de clasamente. |
| US22 (2 SP) | Conversie IANA, DST, schimbarea zilei și AC4 pentru utilizator autentificat; valoarea poate necesita reestimare. |
| US04 (5 SP) | Polling, frecvența de actualizare, feedback vizual, cache și limite API. |
| US15 / US16 (3 SP fiecare) | Securitate, validări, sesiune, blocare temporară și testarea accesului. |
| US23 (8 SP) | Formula Interest Score, surse de date, explicația scorului și bonusul favoritelor. |

Dacă voturile istorice nu au fost salvate, se consemnează această limitare; nu se inventează voturi. Se poate organiza o sesiune reală de reestimare, identificată cu data ei, fără a o prezenta drept Planning Poker inițial.

## 4. Sprint Planning și Sprint Backlog

### 4.1 Sprint Goal propus

> Livrarea unui increment SportPulse prin care un vizitator poate selecta sportul, consulta programul și rezultatele, naviga între zile, vedea orele în fusul orar local, accesa detaliile meciului și clasamentul și urmări scorurile live, cu tratarea controlată a limitelor furnizorului API-Sports.

Acest Sprint Goal este construit din cele opt Stories Must ale Etapei I. Nu înseamnă că toate au fost finalizate sau că echipa l-a adoptat deja. Pentru a-l demonstra, trebuie verificat fluxul cap-coadă cu date controlate și cu date reale atunci când furnizorul este disponibil, inclusiv criteriile fiecărei Story selectate.

### 4.2 Sprint Backlog – planul de lucru

Tabelul păstrează cele 20 de Stories asumate în ordinea inițială. Primele opt constituie ținta documentară a Etapei II. Selecția înscrisă în Jira și statusurile sunt în §6.3.

| Element | Valoare |
| --- | --- |
| Sprint | Sprintul didactic MOPS se documentează separat de cele două containere de planificare Jira. |
| Durată | 5 zile lucrătoare (40 h), recomandat distribuite pe 5 săptămâni |
| Data Sprint Planning și intervalul efectiv | Procesul-verbal rămâne de atașat. Ferestrele planificate din Jira sunt în §9. |
| Product Owner / Scrum Master / Developers | De preluat din alocările reale ale echipei |
| Capacitate disponibilă | De calculat pe baza disponibilității reale; se rezervă timp pentru Scrum, review, integrare și teste |
| Forecast Sprint | Sprintul 2 din Jira are 5 tichete To Do și 19 SP la 13.12.2026. Capacitatea efectivă rămâne de validat de echipă. |

| ID | User Story | SP propuși | Plan de lucru propus | Dependențe | Țintă inițială | Tichet Jira |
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

### 4.3 Gestionarea scope-ului și a riscurilor

- Se folosesc date mock pentru validarea contractelor atunci când API-Sports este indisponibil sau planul nu permite accesul la sezonul dorit. Demo-ul cu date controlate se prezintă explicit ca atare.
- US20 și US02 se integrează devreme pentru a reduce riscul; US01 și partea de UI pot avansa în paralel. US04 și US10 se verifică fără a presupune că simpla existență a unui cache asigură funcționalitatea completă.
- Dacă există blocaje, echipa renegociază scope-ul Sprintului cu PO, păstrând Sprint Goal; se înregistrează data, motivul, Stories afectate și impactul asupra țintei didactice. Nu se reduce denominatorul de 20 retroactiv pentru a îmbunătăți artificial procentul.
- Pentru aproximativ jumătate dintre Stories implementate se documentează TDD; pentru restul, abordarea tradițională combinată cu Pair Programming, conform cerinței MOPS. Alocarea se consemnează înainte sau în timpul dezvoltării pe baza practicilor reale.

## 5. Definition of Done

Definition of Done (DoD) propusă pentru SportPulse definește un standard comun de calitate al incrementului. Criteriile de acceptare sunt specifice fiecărei User Story; DoD nu le înlocuiește. Checklist-ul se adoptă de Scrum Team și se aplică uniform, inclusiv Stories care par implementate dar nu au fost verificate.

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

**Adoptarea DoD:** data, versiunea și acordul echipei se consemnează în Jira / notițele Sprint Planning. Dacă un criteriu obligatoriu rămâne neîndeplinit, Story nu este considerată Done. Un criteriu N/A trebuie motivat (de exemplu o schimbare exclusiv de documentație nu presupune teste de cod noi). Evaluarea PO la Sprint Review nu înlocuiește verificarea încrucișată.

## 6. Managementul proiectului în Jira

### 6.1 Configurare și structură observată

Proiectul Jira este [SportPulse, cheia SCRUM](https://mariaadinad.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog?epics=visible). Cele 27 de User Stories sunt urmărite prin tichete de tip Task cu identificatori US în titlu. Șase epic-uri grupează funcționalitățile, iar [SCRUM-40](https://mariaadinad.atlassian.net/browse/SCRUM-40) grupează cele patru repere didactice. [CSV-ul inițial](product_backlog_jira.csv) și [sursa lui](../tools/backlog.js) păstrează estimările propuse. Valorile și prioritățile Jira reprezintă un snapshot distinct.

| Tip de tichet | Utilizare |
| --- | --- |
| Story | O funcționalitate orientată spre utilizator, cu AC, estimare și dependențe. |
| Task / Sub-task | Activitate tehnică sau de documentare asociată unei Story ori Sprintului. |
| Bug | Defect observat, cu reproducere, rezultat actual/așteptat, severitate și dovadă. |
| Epic (opțional) | Grupare funcțională, fără a modifica structura celor 27 Stories. |

Câmpuri recomandate: ID Story, Summary, Description, Acceptance Criteria, Story Points, Priority, Assignee, Sprint, Status, Issue Links, PR/commit, verificator și dovezi de test. MoSCoW se poate păstra într-un câmp sau label separat; prioritatea Jira nu se echivalează automat cu MoSCoW.

### 6.2 Exemplu de tichet pentru documentație

**Summary:** Create and validate SportPulse development workflow and Definition of Done  
**Type:** Task · **Labels propuse:** `documentation`, `scrum`, `mops`  
**Descriere:** Documentarea fluxului de dezvoltare și validarea Definition of Done față de workflow-ul Jira efectiv și cerințele MOPS.

**Acceptance criteria:**

- [ ] Diagrama workflow-ului include stările și tranzițiile efective, precum și revenirea după review/teste eșuate.
- [ ] DoD include verificarea de către un alt Developer, code review, testare și trasabilitate.
- [ ] Echipa aprobă versiunea și atașează dovada în Jira.

Nu se creează tichet dacă există deja unul echivalent; se actualizează cel existent.

### 6.3 Progresul din Jira la 13.12.2026

[Backlog-ul Jira](https://mariaadinad.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog?epics=visible) arată Sprintul 1 cu 8 tichete Done (7 Stories și configurarea inițială [SCRUM-6](https://mariaadinad.atlassian.net/browse/SCRUM-6)) și Sprintul 2 cu 5 tichete To Do, 19 SP. Ambele afișează comanda Start sprint. Datele setate în Jira sunt ferestre de planificare. Assignee-ul curent se vede în fiecare tichet, iar identitatea persoanei care a realizat verificarea încrucișată se preia din dovada de acceptare.

| Story | Jira | Status Jira | SP afișați în Jira | Dovadă / observație |
| --- | --- | --- | ---: | --- |
| US20 | [SCRUM-7](https://mariaadinad.atlassian.net/browse/SCRUM-7) | Done | 5 | 1, 2 și 5 |
| US01 | [SCRUM-8](https://mariaadinad.atlassian.net/browse/SCRUM-8) | Done | 1 | 2 |
| US02 | [SCRUM-9](https://mariaadinad.atlassian.net/browse/SCRUM-9) | Done | 1 | 1 și 2 |
| US22 | [SCRUM-12](https://mariaadinad.atlassian.net/browse/SCRUM-12) | Done | 1 | 6; AC4 în SCRUM-25 |
| US03 | [SCRUM-10](https://mariaadinad.atlassian.net/browse/SCRUM-10) | Done | 1 | 1, 2 și 6 |
| US06 | [SCRUM-16](https://mariaadinad.atlassian.net/browse/SCRUM-16) | Done | Fără estimare | 4 |
| US04 | [SCRUM-15](https://mariaadinad.atlassian.net/browse/SCRUM-15) | To Do | 5 | Polling deschis |
| US10 | [SCRUM-17](https://mariaadinad.atlassian.net/browse/SCRUM-17) | To Do | 5 | 5 pentru incrementul parțial |
| US05 | [SCRUM-11](https://mariaadinad.atlassian.net/browse/SCRUM-11) | Done | 1 | 3 |

Sprintul 2 cuprinde [SCRUM-15](https://mariaadinad.atlassian.net/browse/SCRUM-15), [SCRUM-17](https://mariaadinad.atlassian.net/browse/SCRUM-17), [SCRUM-30](https://mariaadinad.atlassian.net/browse/SCRUM-30), [SCRUM-31](https://mariaadinad.atlassian.net/browse/SCRUM-31) și [SCRUM-36](https://mariaadinad.atlassian.net/browse/SCRUM-36). Totalul de 7/20 în Done reflectă statusul Jira, inclusiv filtrarea US05 și fusul orar US22. Din cele opt Stories Must, șase apar ca Done, iar US04 și US10 sunt To Do. Dovezile tehnice și criteriul rămas deschis pentru US22 sunt în §11.3. Nu există o confirmare documentată aici a vitezei istorice sau a estimărilor finale votate.

### 6.4 Activități de documentare sugerate în Jira

| Task | Livrabil / criteriu de acceptare | Cerință MOPS |
| --- | --- | --- |
| Validate INVEST refinement and Planning Poker | Decizii și voturi reale, estimări finale sincronizate cu backlog-ul | 3–4 |
| Document Sprint Goal, Sprint Backlog and DoD | Scope real, plan de lucru și standard de calitate aprobat | 5 |
| Document Jira progress and development workflow | Board/export, diagrama validată și verificare încrucișată | 6–7 |
| Validate MongoDB data model | Diagramă actualizată după clase, colecții și indecși efectivi | 7 |
| Create Gantt and requirements traceability matrix | Calendar real, legături FR/NFR–US–Jira–implementare–test | 8 |
| Document test cases and measure code coverage | Rapoarte pe un commit identificabil și rezultate AC | 9 |
| Document TDD and Pair Programming | Istoric Red–Green–Refactor, sesiuni reale, comparație | 9 |
| Consolidate Scrum records and AI usage | Daily, Review/Retrospective când au loc, dovezi Slack și jurnal AI | 11–14 |

## 7. Workflow-ul de dezvoltare

Scrum Master-ul împreună cu Developers validează fluxul de lucru față de configurația Jira efectivă. Diagrama propusă include stări normale, revenirea în dezvoltare după review sau testare eșuată și un blocaj evidențiat fără a ascunde statusul activității.

```mermaid
flowchart TD
    PB[Product Backlog rafinat] --> SP[Sprint Planning]
    SP --> TD[To Do]
    TD --> IP[In Progress]
    IP --> CR[Code Review]
    CR --> C{Review și build / CI reușite?}
    C -->|Nu| IP
    C -->|Da| T[Testing - alt Developer]
    T --> AC{Criterii de acceptare și DoD îndeplinite?}
    AC -->|Nu| IP
    AC -->|Da| D[Done]
    IP -.-> B[Blocked / impediment semnalat în Jira]
    B -.-> IP
    D --> R[Sprint Review - evaluarea incrementului de către PO]
```

*Figura 1 – Workflow-ul propus al unei User Story SportPulse.* `Blocked` poate fi flag, nu neapărat status; Sprint Planning și Sprint Review sunt evenimente Scrum, nu stări obligatorii ale unui tichet.

| Tranziție | Condiție | Responsabil |
| --- | --- | --- |
| To Do → In Progress | Story selectată, AC suficient de clare, dezvoltator preia activitatea | Developer |
| In Progress → Code Review | Implementare și teste relevante, PR disponibil, auto-verificare | Implementator |
| Code Review → Testing | Review aprobat, build/teste automate trecute, build identificat | Reviewer / Developer |
| Code Review → In Progress | Observații, build sau teste eșuate | Implementator |
| Testing → Done | AC și DoD îndeplinite, verificare de către alt Developer, dovezi atașate | Developer verificator / echipă |
| Testing → In Progress | Criteriu eșuat sau defect care blochează acceptarea | Developer verificator semnalează; implementator remediază |

Dacă există o problemă descoperită ulterior, se deschide Bug asociat sau se redeschide tichetul conform workflow-ului real. Nu se șterge istoricul de implementare și testare. Sprint Review discută incrementul și modificările Product Backlog-ului.

## 8. Modelul datelor și diagrama bazei de date

### 8.1 Arhitectura logică

Versiunea Etapei I din repo indică Angular și MongoDB. Codul verificat la `bb4370e` folosește frontend Angular/TypeScript, backend Spring Boot/Java 21 și MongoDB pentru cache și contorizare. Browserul vorbește cu API-ul SportPulse; backend-ul gestionează apelurile la API-Sports.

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
erDiagram
    cached_fixtures {
        string id PK
        object data
        datetime expiresAt
    }
    cached_match_details {
        string id PK
        object data
        datetime expiresAt
    }
    cached_standings_responses {
        string id PK
        object data
        datetime expiresAt
    }
    api_request_usage {
        string id PK
        string sport
        string date
        long requests
        datetime lastRequestedAt
    }
```

*Figura 3 – Colecțiile declarate de modelele Java. Documentele cache conțin DTO-uri încorporate și nu au relații cu chei străine.*

| Colecție | Cheie logică / regulă | Dovadă |
| --- | --- | --- |
| `cached_fixtures` | Sport, dată și fus orar | [CachedFixtures.java](https://github.com/Androidus2/sportpulse-mops/blob/bb4370e7647410b3f3f9729c7459101540861433/backend/src/main/java/com/sportpulse/model/CachedFixtures.java) |
| `cached_match_details` | Sport și ID-ul meciului | [CachedMatchDetails.java](https://github.com/Androidus2/sportpulse-mops/blob/bb4370e7647410b3f3f9729c7459101540861433/backend/src/main/java/com/sportpulse/model/CachedMatchDetails.java) |
| `cached_standings_responses` | Sport, ligă și sezon | [CachedStandings.java](https://github.com/Androidus2/sportpulse-mops/blob/bb4370e7647410b3f3f9729c7459101540861433/backend/src/main/java/com/sportpulse/model/CachedStandings.java) |
| `api_request_usage` | Sport și zi UTC; incrementare atomică pentru apelurile efective către furnizor | [ApiRequestUsage.java](https://github.com/Androidus2/sportpulse-mops/blob/bb4370e7647410b3f3f9729c7459101540861433/backend/src/main/java/com/sportpulse/model/ApiRequestUsage.java), [analiza cache-ului](API_Cache_Usage.md) |

Datele expirate pot rămâne disponibile pentru fallback. Acesta este modelul din cod, iar configurația instanței Atlas și indecșii ei efectivi necesită o verificare separată. Conturile și favoritele din Etapa I rămân modele de produs. Preferința de fus orar actuală este locală în browser.

### 8.3 Politica de cache din Etapa I

| Tip de date | TTL țintă inițial | Comportament de validat |
| --- | --- | --- |
| Live | 60 s | Revalidare și actualizare automată conform US04; TTL singur nu demonstrează polling. |
| Program zilnic | 1 h | Cererile identice reutilizează datele; datele sunt corelate cu sport/data/fusul relevant. |
| Clasamente | 6 h | Reutilizarea datelor și fallback cu timestamp. |
| Echipe / jucători | 24 h | Revalidare conform politicii implementate. |

Implementarea curentă folosește 1 h pentru program, 60 s pentru detalii live, 1 h pentru celelalte detalii și 6 h pentru clasamente. TTL-ul aplicat la citire permite fallback; cache-ul pentru profiluri de echipe/jucători rămâne o țintă.

## 9. Diagrama Gantt

Gantt este un instrument complementar de planificare, nu un artefact Scrum. Reprezentarea folosește zile de proiect D1–D5 (recomandat câte una în fiecare săptămână), fără a inventa date calendaristice ale Sprintului. Marcajul `■` indică o activitate planificată, nu executată. Activitățile pot continua după checkpoint-ul Etapei II; ordinea se ajustează în funcție de Sprint Backlog-ul real.

| Activitate / rezultat | D1 | D2 | D3 | D4 | D5 | Dependențe / observații |
| --- | :---: | :---: | :---: | :---: | :---: | --- |
| Sprint Planning, scope, DoD | ■ | | | | | Backlog rafinat, estimare |
| Daily Scrum | ■ | ■ | ■ | ■ | ■ | În fiecare zi de proiect |
| Integrare API, cache și contor (US20) | ■ | ■ | ■ | | | Contract și date de test |
| Selector și program (US01, US02) | ■ | ■ | ■ | | | Integrare US20 |
| Fus orar și navigare (US22, US03) | | ■ | ■ | ■ | | US02; AC4 depinde de contextul de autentificare |
| Detalii meci (US06) | | ■ | ■ | ■ | | US02 |
| Live și clasament (US04, US10) | | | ■ | ■ | ■ | US02/US20, US01 |
| Extinderi Should, conform capacității | | | | ■ | ■ | Selecție reală și dependențe |
| TDD / Pair Programming, code review, CI | ■ | ■ | ■ | ■ | ■ | Transversal, per Story |
| Testare încrucișată și regresie | | ■ | ■ | ■ | ■ | Build-uri integrate |
| Documentație, Jira, trasabilitate și coverage | ■ | ■ | ■ | ■ | ■ | Actualizate pe parcurs |
| Sprint Review și Retrospective | | | | | ■ | La finalul Sprintului, retrospective ≤20 min |

*Figura 4 – Diagrama Gantt relativă a Sprintului didactic (plan propus).* Datele efective D1–D5 și intervalele de lucru se completează din planificarea echipei; marcajele nu demonstrează durata reală sau finalizarea unei activități.

| Checkpoint academic | Reper intern în Jira | Obiectiv |
| --- | --- | --- |
| Săpt. 3–4 | [SCRUM-41](https://mariaadinad.atlassian.net/browse/SCRUM-41) · 22.11.2026 | Requirements, Product Goal, backlog, prioritizare și estimare |
| Săpt. 7–8 | [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42) · 20.12.2026 | Minimum 7 din 20. Ținta inițială a planului este 8 Must |
| Săpt. 11–12 | [SCRUM-43](https://mariaadinad.atlassian.net/browse/SCRUM-43) · 17.01.2027 | Minimum 14 din 20 |
| Săpt. 13–14 | [SCRUM-44](https://mariaadinad.atlassian.net/browse/SCRUM-44) · 31.01.2027 | Prezentare finală și documentație |

Calendarul Jira folosește ferestrele planificate **02.11–04.12.2026** (Sprint 1) și **14.12.2026–15.01.2027** (Sprint 2). Reperele au fost calculate ancorând sfârșitul săptămânii 14 la 31 ianuarie, în intervalul comunicat de echipă. Datele efective de laborator și ale evenimentelor Scrum se verifică separat.

## 10. Matricea de trasabilitate

Matricea face legătura între cerințele Etapei I, Stories, implementarea documentată și testele propuse. Identificatorii testelor TC sunt creați pentru această documentație; nu sunt denumiri ale unor teste automate deja existente. Legăturile către fișierele automate verificate sunt în §10.1. Testele manuale end-to-end rămân consemnate separat.

**Legendă:** D = comportament descris în documente sau UI (nu dovadă de acceptare completă); P = implementare documentată parțial/criterii neconfirmate; V = necesită verificare; A = amânat conform backlog-ului inițial. Aceste coduri nu sunt statusuri Jira.

### 10.1 Cerințe funcționale – Stories – implementare – teste

| Story | Cerință | Jira | Implementare / dovadă disponibilă | Test asociat | Stare documentară |
| --- | --- | --- | --- | --- | --- |
| US20 | FR16; NFR-01/02/03/06 | [SCRUM-7](https://mariaadinad.atlassian.net/browse/SCRUM-7) | Cache, contor și fallback implementate; controlul cotei înainte de apel și măsurarea pentru întregul flux rămân de verificat. | TC-20 | P |
| US01 | FR1 | [SCRUM-8](https://mariaadinad.atlassian.net/browse/SCRUM-8) | Selector multisport cu fotbal implicit, persistare în browser și teste pentru schimbarea sportului. | TC-01 | D |
| US02 | FR2 | [SCRUM-9](https://mariaadinad.atlassian.net/browse/SCRUM-9) | Program multisport, grupare, sortare și stări distincte de eroare/listă goală; în producție cererea observată a returnat HTTP 502 (§11.2). | TC-02 | D |
| US22 | FR13 (FR14 în Etapa I, de clarificat) | [SCRUM-12](https://mariaadinad.atlassian.net/browse/SCRUM-12) | Preferință locală în browser și teste DST; AC4 rămâne deschis în [SCRUM-25](https://mariaadinad.atlassian.net/browse/SCRUM-25). | TC-22 | P |
| US03 | FR2 | [SCRUM-10](https://mariaadinad.atlassian.net/browse/SCRUM-10) | Calendar, navigare și interval ±7, adaptate la ziua din fusul orar ales. | TC-03 | D |
| US06 | FR5 | [SCRUM-16](https://mariaadinad.atlassian.net/browse/SCRUM-16) | Rută directă pe sport și ID, detalii și tratarea câmpurilor lipsă; PR #4 și teste incluse. | TC-06 | D |
| US04 | FR3; NFR-03 | [SCRUM-15](https://mariaadinad.atlassian.net/browse/SCRUM-15) | Filtru local și scoruri la ultima încărcare; actualizarea automată din US04 rămâne de implementat. | TC-04 | P |
| US10 | FR6 | [SCRUM-17](https://mariaadinad.atlassian.net/browse/SCRUM-17) | Clasament de fotbal Liga I, sezonul implicit 2023, cu grupe și cache; acoperirea tuturor AC rămâne deschisă. | TC-10 | P |
| US05 | FR4 | [SCRUM-11](https://mariaadinad.atlassian.net/browse/SCRUM-11) | Filtre pe țară, competiții și Live, inclusiv reset și teste de integrare Angular. | TC-05 | D |
| US11 | FR7 | [SCRUM-19](https://mariaadinad.atlassian.net/browse/SCRUM-19) | Dovadă de implementare neidentificată în materialele disponibile. | TC-11 | V |
| US12 | FR7 | [SCRUM-20](https://mariaadinad.atlassian.net/browse/SCRUM-20) | De verificat în cod. | TC-12 | V |
| US13 | FR8 | [SCRUM-21](https://mariaadinad.atlassian.net/browse/SCRUM-21) | De verificat în cod. | TC-13 | V |
| US07 | FR5 | [SCRUM-18](https://mariaadinad.atlassian.net/browse/SCRUM-18) | De verificat în cod. | TC-07 | V |
| US14 | FR9 | [SCRUM-13](https://mariaadinad.atlassian.net/browse/SCRUM-13) | De verificat în cod. | TC-14 | V |
| US15 | FR10; NFR-04/09 | [SCRUM-30](https://mariaadinad.atlassian.net/browse/SCRUM-30) | Ruta de login există ca pagină de prezentare; înregistrarea e planificată în Sprint 2. | TC-15 | V |
| US16 | FR10; NFR-04 | [SCRUM-31](https://mariaadinad.atlassian.net/browse/SCRUM-31) | Ruta de login este un placeholder; autentificarea și delogarea sunt planificate în Sprint 2. | TC-16 | V |
| US17 | FR11 | [SCRUM-32](https://mariaadinad.atlassian.net/browse/SCRUM-32) | Ruta Favorite este un placeholder; persistența în cont nu este implementată în baza verificată. | TC-17 | V |
| US18 | FR11 | [SCRUM-33](https://mariaadinad.atlassian.net/browse/SCRUM-33) | Pagina Favorite nu implementează feed-ul „Meciurile mele” în baza verificată. | TC-18 | V |
| US23 | FR17 | [SCRUM-35](https://mariaadinad.atlassian.net/browse/SCRUM-35) | Inovare propusă în Etapa I; implementare neconfirmată. | TC-23 | V |
| US24 | FR18 | [SCRUM-36](https://mariaadinad.atlassian.net/browse/SCRUM-36) | Exportul .ics este planificat în Sprint 2; selectorul de dată are alt scop. | TC-24 | V |
| US08 | FR5 | [SCRUM-22](https://mariaadinad.atlassian.net/browse/SCRUM-22) | De verificat dacă a intrat în scope. | TC-08 | V |
| US21 | FR5 (propus; FR13 în Etapa I) | [SCRUM-24](https://mariaadinad.atlassian.net/browse/SCRUM-24) | De verificat dacă a intrat în scope. | TC-21 | V |
| US09 | FR5 | [SCRUM-23](https://mariaadinad.atlassian.net/browse/SCRUM-23) | De verificat dacă a intrat în scope. | TC-09 | V |
| US19 | FR12 | [SCRUM-34](https://mariaadinad.atlassian.net/browse/SCRUM-34) | De verificat dacă a intrat în scope. | TC-19 | V |
| US25 | FR15 | [SCRUM-37](https://mariaadinad.atlassian.net/browse/SCRUM-37) | De verificat dacă a intrat în scope. | TC-25 | V |
| US26 | FR15; NFR-02 | [SCRUM-38](https://mariaadinad.atlassian.net/browse/SCRUM-38) | Contor backend descris; dashboard administrativ neconfirmat. | TC-26 | P |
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
| NFR-04 | Cheie pe server, bcrypt, JWT, HTTPS | US15, US16, infrastructură | NF-04: analiză secrete, hash, expirare sesiune, acces protejat, HTTPS | Configurarea secretelor a fost descrisă anterior; restul de verificat. |
| NFR-05 | Responsive de la 360 px, contrast WCAG 2.1 AA, maximum 2 click-uri la detalii (TBD în Etapa I) | UI, US06, US27 | NF-05: rezoluții, contrast, tastatură, număr click-uri | Verificare mobilă menționată anterior; conformitatea completă nu este confirmată. |
| NFR-06 | Fallback cu ultimele date și indicator de vechime la eroare API | US20, US02, US06, US10 | NF-06: mock eroare cu/fără cache | Fallback descris; captura arată indisponibilitate, cauza necunoscută. |
| NFR-07 | Arhitectură pe straturi și coverage ≥70% pe logica de business backend | Backend și teste | NF-07: raport JaCoCo sau instrumentul configurat, scope și metrică | Măsurat cu JaCoCo pe service + client; rezultatul este în §12.5. |
| NFR-08 | Interfață în română, format dată/oră local | US03, US22, UI | NF-08: locale ro-RO, fusuri și browser | Etichete românești vizibile; calendarul numeric 12/13/2026 necesită verificare. |
| NFR-09 | Date minime (email/preferințe), ștergere cont și date asociate | US15–US18, profil | NF-09: verificarea datelor și a ștergerii în mediu de test | Cerință inițială; mecanismul de ștergere nu este confirmat. |
| NFR-10 | Chrome, Firefox și Edge – versiuni curente la testare | UI | NF-10: smoke test pe fiecare browser, versiuni consemnate | Chrome menționat în analiza anterioară; celelalte de verificat. |

## 11. Implementarea și stadiul incrementului

### 11.1 Dovezi documentare din incrementuri

Documentele de increment din tabel au fost confruntate cu main și istoricul PR-urilor. Acceptarea completă cere verificarea criteriilor și a DoD.

| Document / dovadă | Ce este raportat sau observabil | Stories | Ce rămâne de verificat |
| --- | --- | --- | --- |
| `Football_Schedule_Increment.md` | Program de fotbal, calendar, cache și teste | US02, US03, US20 | Sporturile din scope, toate AC, verificare încrucișată |
| `Match_Details.md` | Rută de detalii `/api/matches/{sport}/{id}`, câmpuri opționale, teste | US06 | AC exacte, linkuri PR și testele pe ultimul build |
| `API_Cache_Usage.md` | Cache MongoDB, contor API și clasament de fotbal | US20, US10, US26 | Limita strictă, alte sporturi, dashboard administrativ |
| `Timezone_Preference.md` | Conversie fus orar și preferință locală | US22, US03 | AC4 pentru utilizator autentificat, toate scenariile DST |
| `CI_CD_Render.md` | Configurare CI/CD și smoke tests | Transversal | Starea efectivă a ultimului deployment și pipeline |
| [Verificare Render](https://sportpulse-mops.onrender.com/) | Health UP și smoke test trecut; programul testat a returnat HTTP 502 | US02, NFR-06 | Verificați logurile și cota API-Sports înainte de a atribui cauza. |

### 11.2 Verificare a aplicației publice

La 13.12.2026, `GET /api/health` a returnat `{"status":"UP"}`. Scriptul de smoke test al repo-ului a trecut pentru opt rute Angular, resursele generate și răspunsurile 404 așteptate. Cererea pentru programul de fotbal din 13.12.2026, fusul `Europe/Bucharest`, a returnat **HTTP 502**, cu mesajul „Programul meciurilor nu este disponibil momentan. Încercați din nou mai târziu.” Observația reproduce starea descrisă în draft. Cauza necesită loguri Render/API-Sports; un serviciu HTTP disponibil poate raporta o eroare pentru o funcționalitate dependentă de un furnizor.

### 11.3 Verificarea pragului Etapei II

| Story | Ce susțin codul și testele | Limită sau acțiune |
| --- | --- | --- |
| US20 | Cache reutilizat, contor zilnic per sport și fallback | Păstrați dovada criteriilor de performanță și cotei pe planul folosit. |
| US01 | Selector pentru trei sporturi, implicit fotbal și persistare locală | Atașați verificarea încrucișată. |
| US02 | Program, grupare și stări de eroare testate | Verificați demo-ul cu date controlate și investigați HTTP 502 în producție. |
| US22 | Conversie locală, schimbare zi și DST | AC4 pentru utilizator autentificat este deschis în [SCRUM-25](https://mariaadinad.atlassian.net/browse/SCRUM-25). |
| US03 | Navigarea între zile și limite calendaristice | Atașați verificarea încrucișată. |
| US06 | Detalii pe trei sporturi și rută directă | Atașați verificarea de către un coleg, cu build identificat. |
| US04 | Filtrul Live lucrează cu ultimul rezultat | Polling-ul prevăzut de criteriile originale rămâne To Do. |
| US10 | Clasamentul pentru fotbal, grupe și cache | Story rămâne To Do. Validați toate coloanele și căile de acces din AC. |
| US05 | Filtre combinate și reset, cu teste | Story Should numărată în cele 7 Done din Jira. |

**Concluzie:** Jira afișează 7/20 (35%) pe Done. După excluderea US22, al cărei AC4 este deschis, rămân **6 candidate** din scope-ul asumat, încă de însoțit de dovezile integrale de acceptare. Pragul de 7 implementate integral nu este demonstrat la data auditului. Reperul [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42) prevede validarea scope-ului US22 sau acceptarea unei alte Stories, de exemplu exportul [SCRUM-36](https://mariaadinad.atlassian.net/browse/SCRUM-36).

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

Testele de mai jos sunt propuneri asociate tuturor Stories, inclusiv cele rămase în Product Backlog. Rezultatul actual pentru fiecare este neînregistrat în acest document. Pentru testare, pregătiți date controlate și un build identificabil; păstrați toate criteriile originale, chiar dacă tabelul le sintetizează.

| Test | Story | Scenariu / rezultat așteptat | Rezultat real |
| --- | --- | --- | --- |
| TC-20 | US20 | Cerere identică în TTL, cache miss, expirare, API indisponibil, contor per sport și latență < 500 ms; cheia nu ajunge în frontend. | — |
| TC-01 | US01 | Fotbal implicit; selectare baschet/hochei; lista se schimbă fără reload; selecția persistă la revenire. | — |
| TC-02 | US02 | Date controlate cu meciuri nesortate: grupare țară/competiție, sortare, echipe/scor/status; răspuns valid gol separat de eroare. | — |
| TC-22 | US22 | Detectare din browser; 21:00 UTC în UTC+3 devine 00:00 a doua zi; verificare DST și setare manuală ca utilizator autentificat. | — |
| TC-03 | US03 | Selectare ieri/azi/mâine; ±7 acceptate, ±8 dezactivate; lista și eticheta corespund datei selectate. | — |
| TC-06 | US06 | Click pe meci, URL direct, echipe/scor/status, detalii; câmpurile absente afișate cu „—”; ID invalid tratat. | — |
| TC-04 | US04 | Simulare meci live, schimbare scor/minut în ≤60 s, highlight 5 s, finalul scoate meciul din filtrul Live. | — |
| TC-10 | US10 | Clasament cu grupe, coloane și zone de calificare; acces din meci/competiție; lipsa datelor tratată. | — |
| TC-05 | US05 | Selectare țară și două competiții; combinare cu Live și ziua; reset la lista completă. | — |
| TC-11 | US11 | Profil echipă, stadion, ultimele 5 și următoarele 5; acces din meci/clasament/căutare când sunt disponibile. | — |
| TC-12 | US12 | Lot grupat pe posturi, fotografie/nume/număr/vârstă, acces la profil. | — |
| TC-13 | US13 | Profil, statistici de sezon, schimbare sezon accesibil, mesaj explicit când statisticile lipsesc. | — |
| TC-07 | US07 | Evenimente cu minute diferite, gol cu pasă decisivă, actualizare live, sport fără evenimente. | — |
| TC-14 | US14 | 2/3 caractere, tastare rapidă, rezultate grupate, limită per tip, link și lipsă rezultate. | — |
| TC-15 | US15 | Email invalid/duplicat, parolă sub 8 caractere/fără cifră, cont valid și verificare hash în mediu de test. | — |
| TC-16 | US16 | Login valid/invalid, expirare JWT, logout, acces protejat, 5 încercări eșuate și deblocare. | — |
| TC-17 | US17 | Adăugare echipă/competiție, relogare, eliminare, acces din alt cont și vizitator fără cont. | — |
| TC-18 | US18 | Favorite din două sporturi, filtrare pe zi, ordine cronologică, mesaj și link când nu există favorite. | — |
| TC-23 | US23 | Set de date determinist, scoruri 0–100, top 5, bonus la favorite și tooltip explicativ. | — |
| TC-24 | US24 | Meci programat, titlu/descriere/oră/durată în fișier .ics, import Google Calendar și Outlook. | — |
| TC-08 | US08 | Statistici cu valori cunoscute, bare comparative, meci neînceput cu mesaj. | — |
| TC-21 | US21 | Istoric 10 meciuri, dată/competiție/scor, sumar și acces din tab-ul meciului. | — |
| TC-09 | US09 | Date complete ale formațiilor, navigare la profil și mesaj când nu sunt publicate. | — |
| TC-19 | US19 | Permisiune acordată/refuzată, tipuri activate/dezactivate, eveniment în ≤2 min, click către meci. | — |
| TC-25 | US25 | Acces admin/non-admin, activare/dezactivare sport, competiție populară vizibilă fără redeploy. | — |
| TC-26 | US26 | Cererile per sport/zi, istoric, prag 80%, comparare cu /status, cache hit nu incrementează. | — |
| TC-27 | US27 | Schimbare temă și persistență după reload, numai dacă se aprobă includerea. | — |

### 12.3 Test cases detaliate pentru incrementul Etapei II

| ID / cerință | Precondiții / date de test | Pași | Rezultat așteptat | Rezultat actual |
| --- | --- | --- | --- | --- |
| TC-01-01 / US01 AC1–AC4 | Browser fără preferință salvată; răspunsuri mock pe trei sporturi | Accesare; selectare Baschet, Hochei; reload | Fotbal implicit; sporturile active sunt vizibile; lista se schimbă fără reload complet; preferința persistă | Neexecutat în această analiză |
| TC-02-01 / US02 AC1–AC4 | Meciuri în două competiții, ore nesortate, statusuri diferite | Selectare sport/data; verificare grupuri și rânduri; repetare cu răspuns gol | Grupare țară/competiție, sigle, ore, echipe/scor/status, sortare; mesaj „Nu există meciuri pentru această zi” la răspuns valid gol | Neexecutat |
| TC-02-02 / US02, US20, NFR-06 | Backend disponibil; API mock eroare, fără cache; apoi răspuns valid | Deschidere program; observare eroare; Reîncearcă după revenire | Eroarea diferă de lista goală; retry reîncarcă programul; cauza capturii reale se investighează separat | Neexecutat |
| TC-20-01 / US20 AC2, AC3, AC5 | Mock cu răspuns valid, ceas controlat, cache inițial gol | Cerere inițială; repetare în TTL; inspectare contor și latență | Prima cerere poate apela API; repetarea reutilizează cache fără apel suplimentar; backend cache <500 ms în condițiile documentate | Neexecutat |
| TC-20-02 / US20 AC4 | Cache populat și expirare logică; mock eroare sau cotă epuizată | Solicitare după expirare, în condiții de eroare | Datele vechi utilizabile sunt păstrate, marcate „actualizat la HH:MM”; răspunsul de eroare nu corupe cache-ul | Neexecutat |
| TC-20-03 / US20 AC1 | Repository și build frontend accesibile echipei | Inspecție configurație, bundle și cereri browser; scanare de secrete fără afișarea lor | Cheia API nu apare în frontend sau repository | Neexecutat |
| TC-22-01 / US22 AC1–AC3 | Meci la 21:00 UTC, fus UTC+3 în data testului (de ex. vară Europe/Bucharest) | Deschidere program; schimbare fus; verificare date și DST | Ora devine 00:00 în ziua următoare; lista reflectă data locală; nu se aplică offset fix tuturor datelor | Neexecutat |
| TC-22-02 / US22 AC4 | Utilizator de test autentificat | Selectare manuală a unui fus diferit; navigare între pagini | Utilizatorul autentificat poate schimba fusul conform AC4; persistența în cont se verifică separat dacă a fost aprobată | Neexecutat |
| TC-03-01 / US03 AC1–AC4 | Dată curentă fixată în test | Verificare bară -3/+3; selectare ieri/mâine; testare ±7/±8 | Azi evidențiat; lista corectă; ±7 permis, ±8 dezactivat | Neexecutat |
| TC-06-01 / US06 AC1–AC3 | Meci valid, scor 0, câmp stadion/arbitru lipsă | Click pe rând; verificare detalii; acces URL direct | Pagină dedicată, detalii corecte; 0 nu este tratat ca valoare lipsă; câmpuri absente afișate „—” | Neexecutat |
| TC-04-01 / US04 AC1–AC4 | Ceas simulat; răspunsuri succesive Live → scor nou → Final | Activare Live; avans timp; observare fără refresh manual | Numai meciuri live; scor/minut în max. 60 s, evidențiere 5 s; Final dispare din filtrul Live | Neexecutat |
| TC-10-01 / US10 AC1–AC4 | Clasament mock cu grupe și descriere calificare | Acces din meci și competiție; inspectare tabele și coloane | Coloane și grupe corecte; zone colorate conform API; acces din ambele locuri | Neexecutat |
| TC-05-01 / US05 AC1–AC4 | Program valid cu mai multe țări și competiții | Selectare țară, două competiții, Live; schimbare zi; Reset | Numai meciurile eligibile, selecție multiplă și combinații corecte; Reset reface lista | Neexecutat |

Pentru fiecare test executat se adaugă: data, mediul, commit/build, datele folosite (mock sau live), rezultatul actual, Pass/Fail/Blocked, link la defect dacă există și numele Developer-ului verificator. `Neexecutat` se referă la prezenta analiză, nu afirmă că echipa nu a efectuat testul anterior.

### 12.4 Rezultate istorice raportate

Valorile de mai jos sunt preluate din documentația incrementelor din repo. Rezultatele rulării curente sunt în §12.5. Suitele sunt cumulative sau suprapuse; rezultatele nu se adună și nu echivalează cu coverage.

| Increment / document | Backend | Frontend | Limitare |
| --- | ---: | ---: | --- |
| Football Schedule | 11 teste raportate trecute | 13 teste raportate trecute | Verificarea manuală încrucișată de confirmat |
| Match Details | 31 teste raportate trecute | 32 teste raportate trecute | Exemplu test eșuat înainte de implementare; ciclul TDD complet necesită dovezi |
| API Cache Usage | 55 teste raportate trecute | 38 teste raportate trecute | Nu confirmă polling automat sau dashboard admin |
| Timezone Preference | Fără modificări backend raportate în increment | 58 teste raportate trecute | AC4 necesită verificare |

### 12.5 Rulare de verificare și code coverage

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

### 13.1 Alocarea abordărilor

MOPS solicită aproximativ jumătate dintre Stories implementate folosind TDD și restul prin dezvoltare tradițională combinată cu Pair Programming. Pentru ținta inițială de opt Stories Must, o posibilă repartizare de lucru este 4 TDD și 4 tradiționale cu Pair Programming. Aceasta este o propunere didactică pentru activități rămase, nu o clasificare retroactivă a muncii deja efectuate. Dacă sunt implementate șapte Stories, o împărțire 3/4 sau 4/3 poate fi adecvată, în funcție de activitățile reale.

| Story | Abordare propusă | Motivație / dovadă așteptată | Abordare reală și dovezi |
| --- | --- | --- | --- |
| US20 | TDD | Logică deterministă cache, TTL, contor și fallback; Red–Green–Refactor | — |
| US02 | TDD | Transformarea datelor, sortarea și scenariile empty/error | — |
| US22 | TDD | Conversie fus orar, trecerea zilei și DST | — |
| US06 | TDD | Contract detalii și navigare; în analiza anterioară apare un test eșuat înainte de implementare | De confirmat întregul ciclu |
| US01 | Tradițional + Pair Programming | Integrarea selectorului și preferinței în interfață | — |
| US03 | Tradițional + Pair Programming | Interacțiuni calendar, stări și navigare | — |
| US04 | Tradițional + Pair Programming | Integrare polling / UI și verificări cu ceas simulat | — |
| US10 | Tradițional + Pair Programming | Integrare date clasament, grupe și UI | — |

### 13.2 Exemplu de ciclu TDD (scenariu propus)

**US20 – Reutilizarea cache-ului în perioada TTL**

1. **Red:** se scrie un test care cere de două ori aceleași date înainte de expirare și verifică un singur apel extern. Testul trebuie să eșueze din motivul funcțional așteptat înainte de implementare.
2. **Green:** se implementează comportamentul minim pentru reutilizarea cache-ului; testul trece.
3. **Refactor:** se îmbunătățește structura codului (de exemplu separarea cheii de cache și a politicii TTL), fără a modifica comportamentul; testul și regresia trec.
4. **Dovezi:** hash-uri sau PR, output-ul real Red/Green, descrierea refactorizării și verificarea finală.

Acest exemplu nu este un istoric efectiv. Pentru o Story deja implementată, se folosesc dovezile din Git/PR și logurile disponibile. Existența testelor sau faptul că AI a generat cod/teste nu constituie singure dovadă TDD.

### 13.3 Registrul TDD și Pair Programming

| Story | Metodă efectivă | Red (commit/log) | Green (commit/log) | Refactor (commit/log) | Verificator |
| --- | --- | --- | --- | --- | --- |
| — | TDD | — | — | — | — |

| Data / Story | Driver | Navigator | Activitate / schimb roluri | Durată reală | PR / commit / dovadă |
| --- | --- | --- | --- | --- | --- |
| — | — | — | — | — | — |

În Pair Programming, driver scrie codul, navigator urmărește soluția, edge cases și designul; rolurile se schimbă periodic. O sesiune de review ulterioară nu se declară automat Pair Programming. Se consemnează doar sesiuni desfășurate efectiv. Se compară și activitățile individuale observate real, fără a schimba retroactiv metoda.

### 13.4 Comparație între abordări

| Aspect | TDD – efecte așteptate de analizat | Tradițional + Pair Programming – efecte așteptate de analizat |
| --- | --- | --- |
| Momentul testării | Test înainte de cod; feedback imediat pentru cerințe verificabile | Implementare înaintea testelor sau în paralel; feedback continuu între colegi |
| Avantaje posibile | Design testabil, clarificarea contractului, regresie timpurie | Împărtășirea cunoștințelor, identificarea problemelor de design și UI în timp real |
| Limite posibile | Cost inițial, mock-uri excesive, dificultate în UI exploratoriu | Necesită sincronizarea celor doi Developers; testele pot fi amânate dacă nu sunt în DoD |
| Măsurare reală | Timp până la test verde, defecte, rework, coverage pe scope comparabil | Durată totală și person-hours, defecte/rework, coverage pe scope comparabil |

| Grup / abordare reală | Stories implementate | Defecte observate | Efort documentat | Coverage și scope | Concluzie bazată pe date |
| --- | --- | --- | --- | --- | --- |
| TDD | — | — | — | — | — |
| Tradițional + Pair Programming | — | — | — | — | — |
| Activități individuale comparabile (dacă există) | — | — | — | — | — |

Concluziile proiectului se formulează după colectarea datelor. Diferențele de complexitate, scope și tip de cod pot influența rezultatele; un procent de coverage mai mare nu dovedește singur calitate superioară.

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

[CI pentru commitul bb4370e](https://github.com/Androidus2/sportpulse-mops/actions/runs/43938151842) a trecut. Corelarea între Stories, PR-uri și teste este în §6, §10 și §12. Dacă au existat conflicte, echipa atașează un exemplu din istoricul real.

## 15. Daily Scrum și comunicarea echipei

Daily Scrum se desfășoară în fiecare dintre cele cinci zile de proiect. Se discută progresul către Sprint Goal, activitatea planificată și impedimentele; se adaptează Sprint Backlog-ul. Scrum Master facilitează când este necesar. Slack este canalul de comunicare prevăzut de MOPS și trebuie demonstrată utilizarea reală.

| Zi de proiect / data reală | Progres raportat | Plan până la următorul Daily | Impedimente / acțiune / responsabil | Dovadă Jira / Slack |
| --- | --- | --- | --- | --- |
| D1 / — | — | — | — | — |
| D2 / — | — | — | — | — |
| D3 / — | — | — | — | — |
| D4 / — | — | — | — | — |
| D5 / — | — | — | — | — |

Se completează pe baza notițelor întâlnirilor și discuțiilor reale, nu a planului Gantt. Dacă o întâlnire nu a avut loc, se consemnează acest fapt. Dovezile Slack pot include coordonarea unui PR, clarificarea unui AC, investigarea unei erori API și decizii de scope. Capturile/linkurile trebuie să respecte accesul și să nu expună secrete sau conversații fără legătură cu proiectul.

## 16. Sprint Review și Sprint Retrospective

Aceste evenimente sunt prevăzute pentru ultima zi a Sprintului didactic; Etapa II este un checkpoint intermediar, nu presupune că Sprintul s-a încheiat. Dacă au avut loc deja, se completează cu dovezile reale. Altfel secțiunea rămâne plan de verificare pentru final.

### 16.1 Sprint Review

Se prezintă incrementul funcțional, Stories finalizate, AC și DoD; PO evaluează valoarea și se discută backlog-ul ulterior. Demo-ul propus: selectarea sportului, navigare calendaristică, program, detalii, clasament, scoruri live și comportament la date indisponibile, numai pentru funcționalitățile efectiv livrate.

| Data / participanți | Story demonstrată | AC verificate / DoD | Feedback PO / stakeholder | Acțiune în backlog |
| --- | --- | --- | --- | --- |
| — | — | — | — | — |

### 16.2 Sprint Retrospective

Durata maximă conform enunțului: 20 de minute, facilitată de Scrum Master. Se analizează colaborarea, calitatea incrementului, impedimentele și utilizarea AI.

| Întrebare | Subiecte propuse pentru discuție (nu concluzii reale) |
| --- | --- |
| Ce a funcționat bine? | Reutilizarea cache-ului, testele automate, integrarea, comunicarea și claritatea Stories. |
| Ce probleme au apărut? | Limite API, date indisponibile, dependențe și lipsa dovezilor unor criterii. |
| Ce putem îmbunătăți? | Teste cu mock-uri, tracking Jira, acoperire a erorilor, verificare încrucișată și documentare pe parcurs. |
| Cum a ajutat AI? | Corectitudinea drafturilor, economii de timp, verificări umane și riscul de rezultate inventate. |

| Decizie de îmbunătățire convenită | Responsabil | Termen / Task Jira | Măsură de succes |
| --- | --- | --- | --- |
| — | — | — | — |

## 17. Contribuția membrilor echipei

La finalul proiectului, echipa declară procentele de contribuție individuală, însumând 100%, susținute prin activități reale. Echipa mops_team din Jira are patru membri. Rolurile Scrum și contribuțiile declarate se validează cu echipa. Nu se deduc procentele automat din numărul de commit-uri sau volumul de text generat cu AI.

| Membru | Rol Scrum | Contribuții documentate (Stories, teste, documente, facilitare etc.) | Dovezi | Procent final |
| --- | --- | --- | --- | ---: |
| — | Product Owner | — | — | — |
| — | Developer + Scrum Master | — | — | — |
| — | Developer | — | — | — |
| — | Developer | — | — | — |
| **Total** | | | | **De confirmat: 100%** |

## 18. Jurnalul utilizării instrumentelor AI

Enunțul MOPS cere instrumentul, scopul, promptul/solicitarea, rezultatul, modificările echipei și modul de verificare pentru fiecare utilizare semnificativă. Tabelul consolidează utilizările cunoscute din materialele disponibile; cele din celelalte incrementuri se adaugă pe baza jurnalelor și discuțiilor reale.

| ID | Instrument | Scop | Solicitare / descriere | Rezultat | Modificări efectuate de echipă | Verificare și validare |
| --- | --- | --- | --- | --- | --- | --- |
| AI-01 (Etapa I) | Claude Code | Draft requirements, Use Case Diagram și backlog inițial | Pregătirea livrabilelor săptămânilor 3–4 pentru o aplicație multi-sport cu API-Sports | Requirements Document, diagramă și CSV Jira, conform documentului Etapei I | De preluat din jurnalul original; neconfirmate | De preluat din jurnalul original |
| AI-02 (analiză documentație) | ChatGPT | Identificarea documentației lipsă și trasabilitate | Compararea repository-ului, capturii și cerințelor MOPS | Draft Requirements_Traceability_Matrix.md, propuneri de tichete | — | — |
| AI-03 (planificare Scrum) | ChatGPT | Elaborarea secțiunilor INVEST, Planning Poker, Sprint, DoD, Jira și workflow | Pregătirea documentației și tichetelor aferente celor șase secțiuni selectate | Drafturi Scrum_Planning_and_Workflow și Jira_Documentation_Tickets | — | — |
| AI-04 (Etapa II) | ChatGPT | Consolidarea documentației lipsă într-un singur fișier Markdown | Întocmirea documentului Etapa II în stilul Etapei I, acoperind golurile identificate | Acest document: estimări inițiale recuperate, plan, diagrame, matrice, test cases și registre de dovezi | Validarea echipei rămâne deschisă. | Comparația tehnică este documentată în revizia AI-05. |
| AI-05 (audit Etapa II) | OpenAI Codex | Revizie pe bază de dovezi | Verificarea și completarea documentului Etapa II | Reconciliere main/Jira, trasabilitate, rezultate CI și teste, inventar MongoDB și calendar | Revizuire umană în așteptare | Comparație la commitul bb4370e, [CI](https://github.com/Androidus2/sportpulse-mops/actions/runs/43938151842), teste locale și verificare a backlog-ului |

Se adaugă intrări pentru utilizările semnificative ale AI în implementare și testare, inclusiv exemple acceptate, modificate sau respinse. Această documentație asistată de AI nu constituie dovadă a desfășurării evenimentelor Scrum, a estimării sau a contribuțiilor individuale.

## 19. Checklist pentru verificarea Etapei a II-a

- [x] Scope-ul inițial de 20 Stories, CSV-ul și cheile Jira sunt reconciliate. Estimările inițiale sunt distincte de valorile afișate în Jira.
- [x] Modelul MongoDB este confruntat cu codul. Gantt include reperele planificate din Jira.
- [x] PR-urile, implementarea, testele automate și [rularea CI](https://github.com/Androidus2/sportpulse-mops/actions/runs/43938151842) sunt asociate unui commit identificabil.
- [ ] Confirmați implementarea integrală a minimum șapte Stories în [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42). Jira afișează șapte Done, dar US22 are un criteriu deschis.
- [ ] Atașați voturile reale de Planning Poker, deciziile de refinement, confirmarea Sprint Goal și DoD și dovezile de acceptare încrucișată.
- [ ] Atașați dovezile reale TDD, Pair Programming, Daily Scrum și Slack existente până la checkpoint și validați jurnalul AI.
- [ ] Investigați răspunsul 502 pentru program și pregătiți un demo verificabil inclusiv pe date controlate.

Pentru ultima zi a sprintului didactic se consemnează Sprint Review și Sprint Retrospective. Procentele individuale și comparația metodelor de lucru se completează pe baza activităților efective.

## 20. Surse și documente asociate

- Enunțul *Proiect de laborator MOPS*, cerințele 1–14, termenele I–IV și regulile privind utilizarea AI (PDF-ul echipei).
- [Etapa I](SportPulse_Etapa1_Requirements_Backlog.md) și [CSV-ul backlog-ului inițial](product_backlog_jira.csv).
- [Repozitoriul la commitul auditat](https://github.com/Androidus2/sportpulse-mops/tree/bb4370e7647410b3f3f9729c7459101540861433), [execuția CI](https://github.com/Androidus2/sportpulse-mops/actions/runs/43938151842) și [Jira SportPulse](https://mariaadinad.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog?epics=visible).
- Documente de increment: [fotbal](Football_Schedule_Increment.md), [program multisport](Multisport_Schedules.md), [filtre](Match_Filters.md), [detalii meci](Match_Details.md), [cache și contor](API_Cache_Usage.md), [fus orar](Timezone_Preference.md), [CI/CD și Render](CI_CD_Render.md).
