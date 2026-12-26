# java-swing-2d-rpg-engine

A database-driven 2D top-down RPG engine prototype built with **Java Swing** and **SQLite**, inspired by *Undertale*.

> **Note:** This is a personal/academic prototype focused on engine fundamentals (game loop, collision detection, camera tracking, room transitions, and data-driven world loading). All *Undertale*-inspired sprites and artwork are used for educational purposes only.

## Features

- **30 FPS Game Loop:** Built with a Swing `Timer` running safely on the Event Dispatch Thread.
- **Movement & Directional Animations:** Smooth 4-directional movement (`UP`, `DOWN`, `LEFT`, `RIGHT`) with idle sprites and cycling walk animations.
- **Hitbox Collision Detection:** Rectangular wall collision checks across multiple rooms (`ruins1`, `ruins2`, `ruins3`).
- **Room Transitions:** Trigger zones that smoothly fade out/in via a custom glass-pane overlay and transfer the player between connected rooms (forward and return paths, plus an end screen).
- **Camera Tracking & Viewport Scaling:** Camera follows the player inside configurable room borders while maintaining a centered 4:3 aspect ratio on window resize, using pre-scaled compatible images for smooth rendering.
- **Database-Driven World (SQLite + JDBC):** Entities, animations, frames, rooms, backgrounds, collisions, and transitions are stored in a normalized 7-table SQLite schema (`data/game.db`) and automatically initialized from `data/init.sql` if missing.
- **Unit Tests:** Core logic tests written with JUnit 4 (`src/GameTests.java`).

## Screenshots

| Starting Room (`ruins1`) | Archway Room (`ruins2`) | Leaf Pile Room (`ruins3`) |
| :---: | :---: | :---: |
| ![ruins1](report_images/screenshot1_ruins1.png) | ![ruins2](report_images/screenshot2_ruins2.png) | ![ruins3](report_images/screenshot3_ruins3.png) |

## Tech Stack

- **Java** (Swing, AWT, JDBC, NIO)
- **SQLite** (`sqlite-jdbc-3.55.0.0.jar`)
- **JUnit 4**

## How to Run

### Prerequisites
- JDK 17+ (or the version installed in your environment)
- `lib/sqlite-jdbc-3.55.0.0.jar` included in the repository

### Command Line
Make sure you run the commands from the **project root** so the app can locate `data/` and `assets/`.

```bash
javac -cp "lib/sqlite-jdbc-3.55.0.0.jar" -d out src/*.java
java -cp "out:lib/sqlite-jdbc-3.55.0.0.jar" Main
```

On Windows, replace `:` with `;` in the `-cp` argument:
```powershell
java -cp "out;lib/sqlite-jdbc-3.55.0.0.jar" Main
```

### Controls
| Key | Action |
| :--- | :--- |
| Arrow Keys | Move character |
| `Z` / `Enter` | Confirm (mapped for future use) |
| `X` / `Shift` | Cancel (mapped for future use) |
| `C` / `Ctrl` | Menu (mapped for future use) |
| `Esc` | Escape (mapped for future use) |

## Project Structure

```text
src/
  Main.java             # Game loop, movement, transitions, and camera logic
  GameWindow.java       # JFrame, 4:3 ViewportPanel, FadeOverlay, and input handling
  GameDatabase.java     # SQLite connection, schema init, and world/player loading
  Room.java             # Room container for backgrounds, collisions, and transitions
  RoomTransition.java   # Hitbox trigger for transferring between rooms
  Hitbox.java           # Rectangle-based collision detection
  CameraBorders.java    # Camera boundary coordinates per room
  Sprite.java           # Image loading and pre-scaled viewport rendering
  SpriteObject.java     # Positioned sprite wrapper
  BackgroundObject.java # Camera-relative background sprite
  Animation.java        # Frame-cycling animation controller
  Direction.java        # Enum for LEFT, RIGHT, UP, DOWN
  GameTests.java        # JUnit 4 unit tests (commented out by default if JUnit isn't on classpath)
data/
  init.sql              # Database schema and seed data
  game.db               # SQLite database file
assets/                 # Sprite and background images
lib/                    # SQLite JDBC driver
```

## Database Schema

The SQLite database uses 7 relational tables with foreign keys enabled:
- `entities` — player/entity sprite paths, scale, and hitbox dimensions
- `animations` — directional animation definitions and frame delays
- `animation_frames` — ordered image paths per animation
- `rooms` — spawn coordinates and camera borders
- `room_backgrounds` — background images and layering per room
- `room_collisions` — rectangular wall hitboxes per room
- `room_transitions` — doorway triggers and destination coordinates

## Limitations / Future Work

- No combat system, NPCs, or dialogue boxes yet
- No audio/music
- No save/load state for player progress
