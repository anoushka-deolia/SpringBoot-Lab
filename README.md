# DevConnect API — Spring Boot Lab 01

**Group:** A (built on the starter `ayushsharmasst/DevConnect-2`)

A REST API for developers and their projects. Both modules (Developer and Project) work end to end:
controller → service → JPA repository → PostgreSQL, with DTOs at the API boundary.

## Tech

Java 17 · Spring Boot 4.1.2 · Spring Data JPA (Hibernate 7) · PostgreSQL

## Setup

### 1. Create the database (once)

In `psql` as the `postgres` user:

```sql
CREATE USER devconnect_a WITH PASSWORD 'your-password';
CREATE DATABASE devconnecta OWNER devconnect_a;
```

### 2. Set the password as an environment variable

The password is **not** stored in the code. `application.properties` reads it from `DB_PASSWORD`
(and the username from `DB_USERNAME`, which defaults to `devconnect_a`).

PowerShell (Windows):

```powershell
$env:DB_PASSWORD="your-password"
```

macOS / Linux:

```bash
export DB_PASSWORD=your-password
```

### 3. Run

```bash
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```

The app starts on `http://localhost:8080`. `ddl-auto=update` creates the tables on first run and keeps the data between restarts.

## Endpoints

Base URL: `http://localhost:8080/api/v1`

### Developers

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/developers` | CreateDeveloperRequestDTO | 201 | 409 duplicate email/phone, 400 invalid body |
| GET | `/developers` | — | 200 (list, may be `[]`) | |
| GET | `/developers/{id}` | — | 200 | 404 |
| PUT | `/developers/{id}` | UpdateDeveloperRequestDTO | 200 | 404, 409, 400 |
| PATCH | `/developers/{id}` | PatchDeveloperRequestDTO | 200 | 404, 409 |
| GET | `/developers/search?skill=Java` | — | 200 (list, may be `[]`) | |

### Projects

| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/projects` | CreateProjectRequestDTO | 201 | 404 unknown owner/member, 409 duplicate title, 400 |
| GET | `/projects` | — | 200 (list, may be `[]`) | |
| GET | `/projects/{id}` | — | 200 | 404 |
| PUT | `/projects/{id}` | UpdateProjectRequestDTO | 200 | 404, 409, 400 |
| PATCH | `/projects/{id}` | PatchProjectRequestDTO | 200 | 404, 409 |
| GET | `/projects/search?skill=Java` | — | 200 (list, may be `[]`) | |
| GET | `/projects/developers/{developerId}` | — | 200 (list, may be `[]`) | 404 unknown developer |

Error responses include a `message`, e.g. `"Developer not found with id 9"`.

## Request / response fields

`id`, `createdAt` and `updatedAt` are always set by the server and are never accepted in request bodies.

### Developer requests

| Field | Type | POST / PUT | PATCH |
|---|---|---|---|
| `name` | string | required, 2–100 chars | optional |
| `email` | string | required, valid email, unique | optional |
| `phoneNumber` | string | required, E.164 (e.g. `+919876543210`), unique | optional |
| `bio` | string | required, ≤ 2000 chars | optional |
| `githubUrl` | string | optional URL | optional |
| `linkedInUrl` | string | optional URL | optional |
| `yearsOfExperience` | number | required, 0–60 | optional |
| `skills` | string[] | optional skill names, e.g. `["Java","Spring Boot"]` | optional |

### DeveloperResponseDTO

`id, name, email, phoneNumber, bio, githubUrl, linkedinUrl, yearsOfExperience, skills (names, sorted), activeProjectCount (projects owned), createdAt, updatedAt`

### Project requests

| Field | Type | POST | PUT | PATCH |
|---|---|---|---|---|
| `projectTitle` | string | required, ≤ 200 | required | optional |
| `description` | string | required | required | optional |
| `githubUrl` | string | optional URL | optional URL | optional |
| `techStack` | string[] | optional skill names | optional | optional |
| `ownerId` | number | required, existing developer | — | — |
| `members` | `[{developerId, role}]` | optional; role is `OWNER`/`ADMIN`/`MENTOR`/`CONTRIBUTOR`, default `CONTRIBUTOR` | — | — |

### ProjectResponseDTO

```json
{
  "id": 1,
  "projectTitle": "DevConnect",
  "description": "Dev network",
  "githubUrl": "https://github.com/a/dc",
  "techStack": ["Java", "Spring Boot"],
  "owner": { "id": 1, "name": "Anoushka D" },
  "members": [
    { "developerId": 1, "name": "Anoushka D", "role": "OWNER", "joinedAt": "..." },
    { "developerId": 2, "name": "Rahul K", "role": "MENTOR", "joinedAt": "..." }
  ],
  "createdAt": "..."
}
```

Related records are shown as IDs or small summaries, never as nested entities, so there is no recursive JSON.

## Update rules (PUT vs PATCH)

- **PUT** replaces every editable field. Optional fields that are left out or sent as `null` (`githubUrl`, `linkedInUrl`, `skills`, `techStack`) are **cleared**.
- **PATCH** changes only the fields that are sent with a value. **Omitted fields and fields sent as explicit `null` are both left unchanged.** To clear a value, use PUT.
  Sending an empty list (`"skills": []`) replaces the list with an empty one.
- A project's owner and members are set when it is created and are not changed by PUT or PATCH.

## Business rules

- **Developer duplicates:** email and phone number must be unique (409 on create and on update).
- **Project duplicates:** one owner cannot have two projects with the same title, case-insensitive (409).
- **Skills** are matched by name, case-insensitive. A new name creates a skill with category `General`. Duplicate names in one request are ignored.
- **Project members:** the owner is automatically added as an `OWNER` member.
- **Projects by developer** returns projects the developer owns **or** is a member of, without duplicates.
- **Search** is case-insensitive and returns `200 []` when nothing matches.

## Repository queries

- Derived methods: `existsByEmailOrPhoneNumber`, `existsByEmailAndDeveloperIdNot`, `existsByPhoneNumberAndDeveloperIdNot`, `existsByProjectTitleIgnoreCaseAndOwner_DeveloperId`, `findFirstByNameIgnoreCase`.
- JPQL with parameter binding and `DISTINCT` (no duplicate rows from joins):
  - developers by skill: `JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)`
  - projects by skill: `JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)`
  - projects by developer: `LEFT JOIN p.members m WHERE p.owner.developerId = :id OR m.developer.developerId = :id`

## Changes to the starter

- `ProjectMember`: `developer` and `project` were `@ManyToMany` with a `@JoinColumn`, which stopped the app from starting. Changed them to `@ManyToOne`.
- `Developer.getActiveProjectCount()` threw a NullPointerException for new developers. It now returns 0.
- `Project.setTechStack()` appended instead of replacing. It now replaces the list. Added `Developer.setSkills()`.
- The skill search JPQL compared the whole `Skill` entity. It now compares `s.name`.
- Removed a broken native query (`findByEmailAndPhoneNumber`) that used wrong column names and was never called.
- Database credentials moved to environment variables.

## Checks performed

Every check was run against PostgreSQL. The full set is in `postman/DevConnect.postman_collection.json`; import it into Postman and run it in order on an empty database.

- Create and retrieve a developer and a project (201, then 200 with the same data)
- List all developers and all projects (200)
- PUT on a developer and a project: all fields replaced, `id` and `createdAt` unchanged
- PATCH with one field: only that field changed, all others kept
- Skill search with a matching skill (results) and a non-matching skill (`[]`)
- Projects for a developer who is a member, not the owner (both projects returned once)
- Unknown developer or project ID → 404, including PUT and projects-by-developer
- Duplicate email → 409, email of another developer on PATCH → 409, duplicate project title → 409, unknown owner → 404
- Invalid body (empty name) → 400
- Restarted the application: all developers and projects were still there
- Response JSON checked: only DTO fields, no nested entities, no recursion

## Incomplete work

None. Both modules are complete. Out of scope for this lab: global exception handling, authentication, pagination and delete endpoints.
