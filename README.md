# Academic Tetris

[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Build](https://img.shields.io/badge/build-Maven-c71a36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![Tests](https://img.shields.io/badge/tests-JUnit%205-25a162?logo=junit5&logoColor=white)](https://junit.org/junit5/)
[![UI](https://img.shields.io/badge/UI-Swing-6db33f)](#)
[![Course](https://img.shields.io/badge/BME-Programming%203-1f6feb)](https://www.bme.hu/)

Desktop Tetris as a **BME Programming 3** coursework example: game loop, collections, serialization, a small Swing UI, and unit tests.

Not a commercial product. *Tetris* is a trademark of its respective owners.

---

## What this project demonstrates

| Topic | Where it shows up |
| --- | --- |
| Object-oriented design | `Board`, `ActivePiece`, `ShapeLibrary`, `TetrisGame` |
| Collections | piece cells, high-score list, shape import |
| Java serialization | save / load game, scores, exported shapes |
| Swing UI | playfield, menus, designer, high-score dialog |
| JUnit 5 | wall kicks, rotation, collisions, line clears |

Full write-up: [docs/documentation.pdf](docs/documentation.pdf)

---

## Features

- 10×20 well, next-piece preview, score / level / lines
- Ghost piece, soft drop, hard drop, rotate
- Line-clear explosion animation
- Pause, save and load
- Persistent high scores (`~/.academic-tetris-scores.ser`)
- Piece designer: create, import and export custom shapes

```mermaid
flowchart LR
  App[TetrisApp] --> Frame[TetrisFrame]
  Frame --> Game[TetrisGame]
  Game --> Board[Board]
  Game --> Lib[ShapeLibrary]
  Frame --> Storage[Storage]
  Storage --> Disk[(saved game / scores / shapes)]
```

---

## Requirements

- **JDK 21**
- **Maven 3.9+**

## Run

```bash
cd academic-project-tetris   # or ~/Desktop/PROGPROJ
mvn test
mvn exec:java
```

Entry point: `tetris.TetrisApp`

## Controls

| Key | Action |
| :---: | --- |
| **←** **→** | Move |
| **↑** | Rotate |
| **↓** | Soft drop |
| **Space** | Hard drop |
| **Enter** | Start |
| **P** | Pause |

---

## Layout

```text
src/main/java/tetris/          start-up and serialization
src/main/java/tetris/model/    board, pieces, scoring
src/main/java/tetris/ui/       Swing window and dialogs
src/test/java/tetris/model/    JUnit tests
docs/documentation.pdf         course documentation
```

## Academic note

Submitted as a Programming 3 project at Budapest University of Technology and Economics (BME). Shared here as a portfolio / learning example.
