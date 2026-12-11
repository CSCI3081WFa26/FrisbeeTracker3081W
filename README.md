# Fracker (FrisbeeTracker3081W)

Fracker is an Android app for tracking ultimate frisbee stats during a game. It records individual and team stats, such as throw attempts, completions, goals, assists, blocks, turnovers, and drops, with as few taps as possible on the sideline.

## Status

In progress. The database layer (Room) is written. The roster screen, game screen, stats screen, and line management are not built yet.

## Tech

- Language: Java
- IDE: Android Studio (Empty Views Activity template, XML layouts)
- Storage: Room (SQLite)
- Architecture: ViewModel + LiveData (planned)
- Testing target: Medium Phone emulator

## How stat tracking works

The app logs catches, not throws. Each catch tells the app who threw (the previous holder of the disc) and who caught, so one tap records several stats. Everything is stored as a log of events, and all stats are counted from that log.

| Tap | What gets recorded |
|---|---|
| Set disc (pull catch, or pickup after a block or turnover) | Sets who holds the disc. No stats. |
| Catch by B (A held the disc) | A: throw attempt and completion. B: catch. Team: +1 attempt, +1 completion. |
| Goal by B | B: goal. A: assist, plus an attempt and completion. |
| Drop by B | B: drop and turnover. The thrower gets nothing. |
| Throwaway by A | A: throw attempt (incomplete) and turnover. |
| Block by a defender | That player gets a block. Then the disc is set again. |

### Rules

- The player who catches the pull does not get a catch. The center's first throw counts as a normal throw.
- A drop counts only against the receiver. A bad throw is just an incomplete pass.
- A **Huck** toggle (over 40 yards) is pressed before the next tap and resets after one event. Normal throws need no extra tap.
- Completion percentage is completions divided by attempts. Throws are never tapped directly.
- **Undo** deletes the most recent event.

## Data model

- `Player`: id, name, line (`O`, `D`, `D2`, or `NONE`)
- `Game`: id, opponent, date
- `Event`: id, gameId, type (`CATCH`, `GOAL`, `DROP`, `THROWAWAY`, `BLOCK`), playerId, throwerId, isHuck, timestamp

Because stats are derived from `Event` rows, undo is just deleting the last row, and new stats can be added later without changing how events are recorded.

## Planned features

1. **Roster:** import or add players and store them.
2. **Game screen:** 7 player buttons, a Huck toggle, Goal / Drop / Throwaway / Block buttons, and Undo.
3. **Stats screen:** per-player and team totals computed from the event log.
4. **Lines:** O line, D line, and D2 line groups that fill the field automatically. Players can be swapped by tapping one player and then another, or by drag and drop.
5. **Per-point records:** save who was on the field for each point, for points played, O/D splits, and plus/minus.
6. **Export:** share stats as CSV.

## Project layout (so far)

```
app/src/main/java/<package>/
  Player.java       entity
  Game.java         entity
  Event.java        entity
  PlayerDao.java    queries for players
  GameDao.java      queries for games
  EventDao.java     queries for events
  AppDatabase.java  Room database and single background executor
```

## Setup

1. Open the project in Android Studio.
2. Make sure the Room dependencies are in `app/build.gradle`, then run Gradle sync:
   ```
   implementation "androidx.room:room-runtime:2.6.1"
   annotationProcessor "androidx.room:room-compiler:2.6.1"
   ```
3. Build with **Build > Make Project** (`Ctrl+F9` on Windows/Linux, `Cmd+F9` on Mac).
4. Run on the Medium Phone emulator with the green Run button.

Note: all database writes must run off the main thread, for example `AppDatabase.dbExecutor.execute(() -> ...)`.