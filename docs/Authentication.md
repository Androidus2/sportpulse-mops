# Conturi: înregistrare, autentificare și delogare (SCRUM-30 / US15, SCRUM-31 / US16)

## Ce s-a implementat

| Criteriu de acceptare | Implementare | Verificare |
|---|---|---|
| US15 AC1 – email valid și unic | Emailul este normalizat (spații eliminate, litere mici) și validat; index unic `email` în colecția `users`. Un email existent primește 409. | `AuthServiceTests`, `AuthFlowIntegrationTests` |
| US15 AC2 – parolă ≥ 8 caractere și o cifră | Verificată în pagină și pe server (400). Limita superioară este 72 de octeți, cât poate verifica BCrypt. | `AuthServiceTests`, `login.spec.ts` |
| US15 AC3 – doar hash bcrypt | `BCryptPasswordEncoder` (`spring-security-crypto`); parola nu este salvată și nu apare în răspunsuri. | `AuthServiceTests`, `AuthFlowIntegrationTests` |
| US15 AC4 – autentificare automată | `POST /api/auth/register` întoarce direct cookie-ul de sesiune. | `AuthControllerTests`, `login.spec.ts` |
| US16 AC1 – email + parolă, mesaj generic | Email greșit și parolă greșită primesc același mesaj („Email sau parolă incorecte.”) și același cost BCrypt. | `AuthServiceTests` |
| US16 AC2 – JWT valabil 7 zile | Token HS256 semnat cu `JWT_SECRET`, `exp` = 7 zile, în cookie `HttpOnly`, `SameSite=Strict`, `Path=/api`. | `JwtServiceTests`, `AuthControllerTests` |
| US16 AC3 – după delogare, paginile protejate nu mai sunt accesibile | `POST /api/auth/logout` trece tokenul în `revoked_tokens` (șters automat la expirare) și golește cookie-ul. `/favorites` are `authGuard`. | `AuthServiceTests`, `auth.guard.spec.ts`, `AuthFlowIntegrationTests` |
| US16 AC4 – blocare 5 minute după 5 eșecuri consecutive | `failedLoginAttempts` / `lockedUntil` pe cont; a 5-a încercare greșită blochează contul (429). O autentificare reușită resetează contorul. | `AuthServiceTests`, `AuthFlowIntegrationTests` |

## API

| Metodă | Cale | Răspuns |
|---|---|---|
| POST | `/api/auth/register` | 201 `{ email }` + cookie; 400 date invalide; 409 email existent |
| POST | `/api/auth/login` | 200 `{ email }` + cookie; 401 date incorecte; 429 cont blocat |
| POST | `/api/auth/logout` | 204, cookie golit |
| GET | `/api/auth/me` | 200 `{ email }` sau 401 |

Corpul cererilor: `{ "email": "...", "password": "..." }`.

## Configurare

- `JWT_SECRET` (minimum 32 de caractere). Local se poate lipsi: backend-ul generează o cheie temporară și sesiunile se pierd la repornire. Pe Render este generată automat (`render.yaml`).
- `AUTH_COOKIE_SECURE=true` în producție (HTTPS); implicit `false` pentru `http://localhost`.

## Limitări cunoscute

- Mesajul de blocare apare doar pentru conturi existente, deci după 5 încercări se poate afla că un email are cont.
- Contorul de eșecuri se actualizează prin citire și salvare, nu atomic; încercări simultane pot număra mai puțin.
- Delogarea închide sesiunea de pe dispozitivul curent, nu de pe toate.
