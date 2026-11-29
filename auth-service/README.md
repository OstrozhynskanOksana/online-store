# auth-service

Registers and authenticates users (email/password and Google OAuth2) and issues JWTs. Port `8081`.

## API

| Method | Path | Description | Success |
|---|---|---|---|
| POST | `/auth/register` | Register with email and password | 201 |
| POST | `/auth/login` | Log in with email and password | 200 |
| GET | `/oauth2/authorization/google` | Start Google login | 302 |

Request for `register` and `login` (password is 8–100 characters on registration):

```json
{ "email": "user@example.com", "password": "password123" }
```

Response:

```json
{ "email": "user@example.com", "jwt": "<token>" }
```

After Google login the user is redirected to `OAUTH2_REDIRECT_URI?token=<jwt>`.

## Errors

| Status | Reason |
|---|---|
| 400 | Validation failed |
| 401 | Invalid email or password |
| 409 | Email already exists |

```json
{ "status": 401, "message": "Invalid email or password", "timestamp": "2026-01-01T12:00:00Z" }
```

## JWT

Signed with HMAC, valid for 1 hour.

| Claim | Value |
|---|---|
| `sub` | user id |
| `user` | email |
| `role` | `USER`, `ADMIN` |
| `tier` | `REGULAR`, `PREMIUM`, `VIP` |

## Configuration

Set in `.env` (not committed):

| Variable | Description |
|---|---|
| `GOOGLE_CLIENT_ID` | Google OAuth2 client id |
| `GOOGLE_CLIENT_SECRET` | Google OAuth2 client secret |
| `JWT_SECRET` | Base64 key, at least 32 bytes |
| `OAUTH2_REDIRECT_URI` | Frontend URL that receives the token |
| `AUTH_DB_PASSWORD` | Database password |
| `AUTH_DB_URL` | Optional, default `jdbc:postgresql://localhost:5432/auth_db` |
| `AUTH_DB_USERNAME` | Optional, default `onlinestore` |

Google redirect URI: `http://localhost:8081/login/oauth2/code/google`

## Database

PostgreSQL `auth_db`, table `credentials`. Migrations: `src/main/resources/db/migration`.

## Events

| Topic | Key | Payload |
|---|---|---|
| `user-registered` | user id | `userId`, `email`, `provider`, `createdAt` |

## Running locally

From the project root:

```
docker compose up -d postgres kafka
./gradlew :auth-service:bootRun
```

## TODO.....

- Kafka JSON serializer is not configured
- Email is not verified; Google accounts are linked by email without checking `email_verified`
- JWT is passed in the URL after Google login
- No tests yet
