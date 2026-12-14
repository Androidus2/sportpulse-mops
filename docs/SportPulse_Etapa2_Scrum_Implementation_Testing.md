# SportPulse – Raport pentru Etapa a II-a

**Proiect MOPS, săptămânile 7–8**  
**Versiune:** 0.3 · 14.12.2026  
**Versiunea tehnică verificată:** `main`, commitul [`4f39a3e`](https://github.com/Androidus2/sportpulse-mops/tree/4f39a3ed3f9818fb25586201aca243177ff54d66)

## 1. Obiectivul și stadiul etapei

Etapa a II-a urmărește livrarea unui increment utilizabil și implementarea a cel puțin o treime din scope-ul asumat. Product Backlog-ul din Etapa I cuprinde 27 de User Stories. Scope-ul Must + Should este de 20 de Stories, cu 82 de Story Points propuse inițial. Pragul Etapei II este de **7 din 20**. Ținta inițială pentru verificare include cele 8 Stories Must, iar pragul Etapei III este de 14 din 20. [Cerințele și scope-ul Etapei I](SportPulse_Etapa1_Requirements_Backlog.md)

La data verificării, **7 din 20 de Stories sunt marcate Done în Jira (35%)**. Patru alte Stories asumate au implementări integrate în main și tichete în Code Review: pagina echipei, înregistrarea, autentificarea și favoritele. Implementarea US22 pentru cont a fost integrată prin PR #13, iar tichetul aferent SCRUM-25 este în Code Review. Acesta acoperă AC4 din US22 și nu se numără ca Story suplimentară. [Backlog SportPulse](https://mariaadinad.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog?epics=visible)

Numărul din Jira atinge pragul nominal. Validarea completă pentru laborator rămâne deschisă în [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42). În particular, documentația proiectului consemnează suspendarea contului API-Sports la 14.12.2026, astfel că programul cu date reale rămâne o verificare distinctă de acceptarea pe date controlate. [Pagina echipei și limitările API](Team_Page.md)

## 2. Decizii de refinement consemnate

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

## 3. Planning Poker și estimările înregistrate

Etapa I documentează scala Fibonacci modificată, US06 ca referință de 3 SP propuși și regula de discutare a diferențelor. Tabelul public al sesiunii are coloanele cu voturi individuale și valoarea finală necompletate. Tichetele Jira consultate expun valorile Story Points, fără voturi individuale sau runde verificabile. **Dovada Planning Poker rămâne incompletă din sursele disponibile.** [Metoda și registrul Etapei I](SportPulse_Etapa1_Requirements_Backlog.md#13-estimarea-efortului--planning-poker)

Tabelul compară valorile reale publicate în [CSV](product_backlog_jira.csv) cu estimările și statusurile observate în Jira la 14.12.2026. Diferențele, de exemplu US20 (8/5) și US02 (5/1), sunt observații. Motivele schimbărilor și rezultatele pe votant nu sunt documentate în sursele consultate.

| ID | User Story | Jira | MoSCoW | SP inițiali (CSV) | SP în Jira | Status Jira |
| --- | --- | --- | --- | ---: | ---: | --- |
| US20 | Încărcare rapidă a datelor (cache server-side) | [SCRUM-7](https://mariaadinad.atlassian.net/browse/SCRUM-7) | Must | 8 | 5 | Done |
| US01 | Selectarea sportului | [SCRUM-8](https://mariaadinad.atlassian.net/browse/SCRUM-8) | Must | 2 | 1 | Done |
| US02 | Programul meciurilor din ziua curentă | [SCRUM-9](https://mariaadinad.atlassian.net/browse/SCRUM-9) | Must | 5 | 1 | Done |
| US22 | Ore afișate în fusul orar local | [SCRUM-12](https://mariaadinad.atlassian.net/browse/SCRUM-12) | Must | 2 | 1 | Done |
| US03 | Navigarea între zile | [SCRUM-10](https://mariaadinad.atlassian.net/browse/SCRUM-10) | Must | 3 | 1 | Done |
| US06 | Pagina meciului – informații de bază | [SCRUM-16](https://mariaadinad.atlassian.net/browse/SCRUM-16) | Must | 3 | Fără estimare | Done |
| US04 | Scoruri live actualizate automat | [SCRUM-15](https://mariaadinad.atlassian.net/browse/SCRUM-15) | Must | 5 | 5 | To Do |
| US10 | Clasamentul competiției | [SCRUM-17](https://mariaadinad.atlassian.net/browse/SCRUM-17) | Must | 5 | 5 | To Do |
| US05 | Filtrare după țară și competiție | [SCRUM-11](https://mariaadinad.atlassian.net/browse/SCRUM-11) | Should | 3 | 1 | Done |
| US11 | Pagina echipei | [SCRUM-19](https://mariaadinad.atlassian.net/browse/SCRUM-19) | Should | 5 | 5 | Code Review |
| US12 | Lotul echipei | [SCRUM-20](https://mariaadinad.atlassian.net/browse/SCRUM-20) | Should | 3 | 3 | To Do |
| US13 | Profilul jucătorului | [SCRUM-21](https://mariaadinad.atlassian.net/browse/SCRUM-21) | Should | 5 | 5 | To Do |
| US07 | Cronologia evenimentelor din meci | [SCRUM-18](https://mariaadinad.atlassian.net/browse/SCRUM-18) | Should | 5 | 5 | To Do |
| US14 | Căutare echipe, jucători, competiții | [SCRUM-13](https://mariaadinad.atlassian.net/browse/SCRUM-13) | Should | 5 | 5 | To Do |
| US15 | Înregistrare cont | [SCRUM-30](https://mariaadinad.atlassian.net/browse/SCRUM-30) | Should | 3 | 3 | Code Review |
| US16 | Autentificare și delogare | [SCRUM-31](https://mariaadinad.atlassian.net/browse/SCRUM-31) | Should | 3 | 3 | Code Review |
| US17 | Echipe și competiții favorite | [SCRUM-32](https://mariaadinad.atlassian.net/browse/SCRUM-32) | Should | 3 | 3 | Code Review |
| US18 | Tab-ul „Meciurile mele” | [SCRUM-33](https://mariaadinad.atlassian.net/browse/SCRUM-33) | Should | 3 | 3 | To Do |
| US23 | Meciuri recomandate – Interest Score (inovare) | [SCRUM-35](https://mariaadinad.atlassian.net/browse/SCRUM-35) | Should | 8 | 8 | To Do |
| US24 | Export meci în calendar (.ics) (inovare) | [SCRUM-36](https://mariaadinad.atlassian.net/browse/SCRUM-36) | Should | 3 | 3 | To Do |
| US08 | Statisticile meciului | [SCRUM-22](https://mariaadinad.atlassian.net/browse/SCRUM-22) | Could | 3 | 3 | To Do |
| US21 | Istoric direct (head-to-head) | [SCRUM-24](https://mariaadinad.atlassian.net/browse/SCRUM-24) | Could | 3 | 3 | To Do |
| US09 | Formațiile de start | [SCRUM-23](https://mariaadinad.atlassian.net/browse/SCRUM-23) | Could | 5 | 5 | To Do |
| US19 | Notificări pentru meciurile favorite | [SCRUM-34](https://mariaadinad.atlassian.net/browse/SCRUM-34) | Could | 8 | 8 | To Do |
| US25 | Administrare sporturi și competiții afișate | [SCRUM-37](https://mariaadinad.atlassian.net/browse/SCRUM-37) | Could | 5 | 5 | Code Review |
| US26 | Monitorizarea consumului API | [SCRUM-38](https://mariaadinad.atlassian.net/browse/SCRUM-38) | Could | 3 | 3 | Code Review |
| US27 | Temă întunecată / luminoasă | [SCRUM-39](https://mariaadinad.atlassian.net/browse/SCRUM-39) | Wont | 2 | 2 | To Do |

## 4. Sprint Planning, workflow și termene

| Element în Jira | Dovezi la 14.12.2026 |
| --- | --- |
| Sprintul 1 · 02.11–04.12.2026 | 8 tichete Done. 7 sunt Stories, iar SCRUM-6 este configurarea inițială. Obiectivul din Jira acoperă alegerea sportului, navigarea programului, filtrarea, detaliile, fusul local și cache-ul. |
| Sprintul 2 · 14.12.2026–15.01.2027 | 3 tichete To Do, 13 SP: SCRUM-15 (live), SCRUM-17 (clasament), SCRUM-36 (export). Obiectivul menționează și conturile, iar implementarea acestora este integrată pe main cu tichetele SCRUM-30 și SCRUM-31 în Code Review. |
| Etapa I | [SCRUM-41](https://mariaadinad.atlassian.net/browse/SCRUM-41) · 22.11.2026 · cerințe, backlog și dovada aprobării. |
| Etapa II | [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42) · 20.12.2026 · minimum 7 din 20. |
| Etapa III | [SCRUM-43](https://mariaadinad.atlassian.net/browse/SCRUM-43) · 17.01.2027 · minimum 14 din 20. |
| Etapa IV | [SCRUM-44](https://mariaadinad.atlassian.net/browse/SCRUM-44) · 31.01.2027 · prezentare finală și dovezi. |

Datele sunt ferestre de planificare internă. Jira afișează comanda Start sprint pentru ambele containere. Din acest snapshot nu se pot stabili datele ședințelor Scrum sau capacitatea efectivă a echipei. [Board și backlog](https://mariaadinad.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog?epics=visible)

Workflow-ul observat include To Do, Code Review și Done. Tichetele pentru autentificare, favorite și administrare demonstrează că integrarea unui PR poate preceda închiderea tichetului. SCRUM-42 cere demo, rezultate ale testelor și acceptare de către un coleg diferit de implementator. Rularea CI, integrarea în main și verificarea încrucișată sunt dovezi distincte. [SCRUM-42](https://mariaadinad.atlassian.net/browse/SCRUM-42)

## 5. Incrementul și trasabilitatea tehnică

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

## 6. Testare și controlul versiunilor

[Rularea GitHub Actions pentru main, la `4f39a3e`](https://github.com/Androidus2/sportpulse-mops/actions/runs/49250057315) are concluzia **success**. Documentele incrementelor asociază criteriile de acceptare cu suitele reale, inclusiv `AuthFlowIntegrationTests`, `TeamServiceTests`, `ContentSettingsIntegrationTests` și testele frontend. Rezultatele măsurate anterior, la `bb4370e` pe 13.12.2026, au fost 67 de teste backend trecute, 58 de teste frontend trecute și 95,1% acoperire de linii JaCoCo pentru `service` și `client` (271/285). Acele cifre aparțin exclusiv commitului anterior. [CI pentru commitul anterior](https://github.com/Androidus2/sportpulse-mops/actions/runs/43938151842)

| PR-uri integrate | Rezultat |
| --- | --- |
| #1–#6 | Program fotbal și multisport, filtre, detalii, cache și fus orar în browser. |
| #7–#8 | CI/CD și verificarea publicării automate. |
| #10–#13 | Conturi, favorite, pagina echipei și sincronizarea fusului în cont. |
| #14–#15 | Monitorizarea consumului API și administrarea conținutului. |

[Istoricul pull requesturilor SportPulse](https://github.com/Androidus2/sportpulse-mops/pulls?q=is%3Apr+is%3Amerged) și [rulările CI](https://github.com/Androidus2/sportpulse-mops/actions) permit verificarea integrării.

## 7. Dovezi încă indisponibile

- Înregistrarea cu participanții, voturile individuale, rundele și consensul din Planning Poker nu apare completată în Etapa I și nu este stabilită de valorile Story Points din Jira.
- În sursele consultate nu sunt consemnate datele și participanții la toate evenimentele Scrum, distribuția reală TDD/Pair Programming sau verificatorul independent pentru fiecare Story. Existența testelor și statusul unui tichet nu stabilesc singure aceste activități.
- Rămân de confirmat în SCRUM-42 acceptarea pentru laborator și demonstrația programului pe date reale. Testele controlate verifică funcționalitatea software chiar și atunci când furnizorul este indisponibil.

**Trasabilitatea reviziei:** OpenAI Codex a confruntat documentația din repository cu tichetele Jira și cu rezultatul CI pentru commitul auditat. Revizia prezintă estimările, deciziile și statusurile pe care aceste surse le susțin.
