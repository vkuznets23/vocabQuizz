# Vocab Quiz — Telegram vocabulary bot

Telegram bot for **personal vocabulary** and **poll-based quizzes**. Words live in **decks** (topics or languages); each user gets a default **General** deck. Users maintain lists in chat, run manual lessons with `/quiz`, or enable **scheduled auto-quizzes** (interval, daily time window, question count). Answers are stored for basic statistics.

## [Watch demo](https://vimeo.com/1236153988?share=copy&fl=sv&fe=ci)

### Screenshots

<table>
  <tr>
    <td align="center" width="50%">
      <img src="./vocab-quizz/demo_imgs/settings.jpg" width="280" alt="Settings for scheduled quizzes" /><br />
      <sub>Settings</sub>
    </td>
    <td align="center" width="50%">
      <img src="./vocab-quizz/demo_imgs/stats.jpg" width="280" alt="Quiz statistics" /><br />
      <sub>Statistics</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="./vocab-quizz/demo_imgs/word.jpg" width="280" alt="Word lookup" /><br />
      <sub>Word lookup</sub>
    </td>
    <td align="center" width="50%">
      <img src="./vocab-quizz/demo_imgs/words.jpg" width="280" alt="Word list" /><br />
      <sub>Word list</sub>
    </td>
  </tr>
</table>

## Highlights

- **Developed** end-to-end bot flows: decks, add/edit/delete words, paginated word list, lookup, stats.
- **Designed** PostgreSQL schema with **Flyway** migrations; **JPA** entities for users, **decks**, words, attempts, and per-user quiz settings (1:1).
- **Implemented** quiz engine with distractors, in-memory **multi-step sessions** (add/edit/quiz), and a **cron scheduler** for eligibility-based auto-lessons.
- **Stack:** Kotlin, Java 21, Spring Boot 3, Telegram Bots API (long polling), PostgreSQL, Docker Compose.

## Tech stack

| Area        | Choices                                         |
| ----------- | ----------------------------------------------- |
| Language    | Kotlin                                          |
| Framework   | Spring Boot 3 (JPA, validation, scheduling)     |
| Database    | PostgreSQL 17, Flyway                           |
| Integration | Telegram Bots Java library (long polling)       |
| Tests       | JUnit 5, Mockito, H2 (unit + Spring smoke test) |
| Run         | Gradle, Docker Compose                          |

## Architecture (short)

```
Telegram → TelegramBot → BotDispatcher → Handlers
                              ↓
                    Services → Repositories → PostgreSQL
                    Formatters / TelegramGateway

QuizScheduler (@Scheduled) → enabled users → QuizHandler (same flow as /quiz)
```

Session state for `/add`, `/edit`, `/renamedeck`, and active quizzes lives in memory (single-instance bot). Persistent data: users, decks, words (per deck), attempts, settings.

**Decks:** each user has one or more named decks; **General** is the default and cannot be deleted or renamed. The same word text may exist in different decks, but not twice in the same deck (unique per `deck_id`). `/quiz` currently uses **all words across all decks** for that user.

More detail: [vocab-quizz/docs/flow.md](vocab-quizz/docs/flow.md), [vocab-quizz/docs/database.md](vocab-quizz/docs/database.md), [vocab-quizz/docs/challenges-jpa-user-settings.md](vocab-quizz/docs/challenges-jpa-user-settings.md)

## Prerequisites

- **JDK 21**
- **Docker** (recommended) or a local PostgreSQL instance
- A **Telegram bot token** from [@BotFather](https://t.me/BotFather) (`/newbot`)

All setup commands below assume the **Gradle project root** — the `vocab-quizz/` folder (where `docker-compose.yml` and `gradlew` live). From the git repo root: `cd vocab-quizz` first.

## Quick start (run the bot + first chat)

**A. Create a bot (once)**

1. Open [@BotFather](https://t.me/BotFather) → **`/newbot`** → pick a name and `@…_bot` username.
2. Copy the **token** — this is your `TELEGRAM_BOT_TOKEN` (one token per bot; every user chats with the same bot, data is separated by Telegram user id in the DB).

**B. Run backend locally**

```bash
cd vocab-quizz
docker compose up -d postgres

export TELEGRAM_BOT_TOKEN="your-token-from-botfather"
export TELEGRAM_BOT_USERNAME="your_bot_username"   # optional
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/vocab_quiz
./gradlew bootRun
```

Wait until the app finishes starting. **Flyway** applies SQL migrations automatically — you do not run them by hand.

Run **only one** app instance per token (do not use `bootRun` and Docker `app` at the same time).

**C. First chat in Telegram**

1. Search for your bot by `@username` → tap **Start** (or send **`/start`**) — creates your user + default settings in the DB.
2. Optional: **`/newdeck Travel`** — create a deck; **`/decks`** — list your decks (includes **General** once you have decks or add a word).
3. **`/add apple`** — guided flow: definition → example (`/skip` for none) → deck name (`/skip` for **General**). You need **at least 4 words** (any decks) before **`/quiz`**.
4. **`/quiz`** — try a lesson. **`/help`** — command list (deck commands: see table below).

Optional: put `TELEGRAM_BOT_TOKEN` in `vocab-quizz/.env` for Docker Compose (file is gitignored).

## Configuration

| Variable                | Required | Description                                                 |
| ----------------------- | -------- | ----------------------------------------------------------- |
| `TELEGRAM_BOT_TOKEN`    | yes      | Bot token from BotFather                                    |
| `TELEGRAM_BOT_USERNAME` | no       | Default: `vocabquizzz_bot` (must match your bot’s username) |

Optional overrides for local runs (see below):

| Variable                     | Example                                       |
| ---------------------------- | --------------------------------------------- |
| `SPRING_DATASOURCE_URL`      | `jdbc:postgresql://localhost:5433/vocab_quiz` (Docker maps host **5433** → container 5432) |
| `SPRING_DATASOURCE_USERNAME` | `postgres`                                    |
| `SPRING_DATASOURCE_PASSWORD` | `postgres`                                    |

Default `application.yaml` points the datasource at host `postgres` (Docker Compose service name). Override URL when running the app on the host.

Auto-quiz schedule: `quiz.cron` in `src/main/resources/application.yaml` (default: every hour at `:00`). Scheduler uses 6-field Spring cron.

## Database & migrations

- **Schema:** PostgreSQL; versioned SQL in `vocab-quizz/src/main/resources/db/migration/` (V1–V7).
- **When:** **Flyway** runs on **application startup** (local `bootRun` or Docker app) — creates/updates tables; no separate migrate step.
- **Users, decks & words:** created when people use the bot (`/start` → user + settings; decks and words via `/newdeck`, `/add`, etc.), not by migrations. **V4** adds `decks`; **V7** adds `words.deck_id` and unique `(deck_id, lower(word))`. See [database.md](vocab-quizz/docs/database.md) for tables (note: doc may lag behind migrations).
- **Empty DB for testing:** `docker compose down -v` removes the Postgres volume; next start is a clean schema (handy for testing “new user” flow).
- **Inspect data:** `docker compose exec postgres psql -U postgres -d vocab_quiz` then `\dt` / `SELECT * FROM users;`

## Run locally (recommended for development)

Same as [Quick start](#quick-start-run-the-bot--first-chat) **B** — Postgres in Docker, app on the host with `SPRING_DATASOURCE_URL` pointing at `localhost:5433`.

## Run with Docker Compose (app + database)

Build the JAR first (the Dockerfile copies `build/libs/*.jar`):

```bash
cd vocab-quizz
export TELEGRAM_BOT_TOKEN="your-token-from-botfather"
./gradlew bootJar
docker compose up --build
```

Stop: `docker compose down`.

## Bot commands

| Command              | Description                                                       |
| -------------------- | ----------------------------------------------------------------- |
| `/start`             | Welcome text                                                      |
| `/help`              | Command list and your question count per lesson                   |
| `/decks`             | List your decks (ensures **General** exists if the list was empty) |
| `/newdeck <name>`    | Create a deck (name unique per user, case-insensitive)            |
| `/deletedeck <name>` | Delete a deck and its words (**General** cannot be deleted)       |
| `/renamedeck <old>`  | Rename a deck: enter new name on the next message (**General** cannot be renamed) |
| `/add <word>`        | Add a word: definition → example (`/skip`) → deck (`/skip` = General) |
| `/edit <word>`       | Edit an existing word                                             |
| `/delete <word>`     | Delete a word (across user vocabulary)                            |
| `/word <word>`       | Look up one word                                                  |
| `/words`             | Paginated list of all your words                                  |
| `/words <deck>`      | Paginated list for one deck (pagination buttons = all-words mode) |
| `/quiz`              | Start a poll-based lesson (all decks)                             |
| `/settings`          | Auto-quiz and lesson preferences                                  |
| `/stat`              | Statistics (overall or `/stat <word>`)                              |
| `/cancel`            | Cancel active add/edit/rename-deck/quiz session                   |

You need at least **4 words** before `/quiz` works. Question count per lesson comes from settings (default 5, range 5–10).

## Tests

```bash
cd vocab-quizz
./gradlew test
```

Force a full re-run (ignore cache): `./gradlew test --rerun-tasks`  
HTML report: `vocab-quizz/build/reports/tests/test/index.html`

**Setup:** H2 in-memory DB for `@SpringBootTest` only; Flyway off; Telegram and scheduler disabled in `src/test/resources/application.yaml`. Most tests are **unit tests** with Mockito mocks (no real Postgres or bot token).

**Mocking style:** we use the **Java Mockito API**, not mockito-kotlin helpers:

```kotlin
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

private val wordService: WordService = mock(WordService::class.java)

`when`(wordService.countWords(user)).thenReturn(25)
```

Use backticks on `` `when` `` because `when` is a Kotlin keyword. `verify(...)` comes from `org.mockito.Mockito.verify` where needed.

| Test class                   | What it checks                                  |
| ---------------------------- | ----------------------------------------------- |
| `VocabQuizzApplicationTests` | Spring context loads                            |
| `WordServiceTest`            | Words (per deck): validation, CRUD, lookup      |
| `QuizServiceTest`            | Quiz generation (options, types)                |
| `QuizFlowServiceTest`        | Start/finish quiz flow, attempts, settings mock |
| `StatisticServiceTest`       | User and per-word stats                         |

**Not covered yet:** settings service rules, scheduler, handlers, Flyway against PostgreSQL.

## Project layout

```
src/main/kotlin/.../
  bot/          handlers, formatters, gateway, scheduler, dispatcher
  service/      business logic (decks, words, quiz flow, settings, stats, sessions)
  repository/   Spring Data JPA
  entity/       JPA models
  model/        DTOs, session state, quiz types
  config/       Telegram client, Jackson
src/main/resources/
  application.yaml
  db/migration/ Flyway SQL (V1–V7)
vocab-quizz/docs/  flow, database, JPA notes, test troubleshooting
```

## CI

Tests run automatically via [GitHub Actions](.github/workflows/test.yml):

| Trigger          | When                     |
| ---------------- | ------------------------ |
| **push**         | Every push to any branch |
| **pull_request** | PRs targeting **`main`** |

The workflow uses **Ubuntu**, **JDK 21** (Temurin), and runs from the Gradle module:

```bash
cd vocab-quizz && ./gradlew test --no-daemon
```
