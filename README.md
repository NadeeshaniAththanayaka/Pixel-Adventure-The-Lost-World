# 🎮 PIXEL ADVENTURE: THE LOST WORLD

A Java 11 compatible 2D pixel-art platform adventure game developed using Java Swing and Graphics2D.

## 🌟 About the Project

Pixel Adventure: The Lost World is an exciting 2D platform adventure game where players explore different worlds, overcome enemies, collect coins, and battle powerful bosses.

## 🛠️ Technologies Used

- Java 11
- Java Swing
- Java AWT
- Graphics2D

## ✨ Features

- Main Menu, Level Selection and Settings
- Three Unique Worlds:
  - Green Forest
  - Crystal Caves
  - Lava Castle
- Platforming, Coins, Enemies, Lives and Score
- Boss Fight with Boss Health Bar
- Pause, Game Over, Victory and Replay Screens
- Sound Effects
- Normal and Hard Difficulty Modes
- Saved Unlocked Worlds and High Scores
- Pixel-Art Graphics Created Using Java

## 🎮 Controls

| Action | Controls |
|---|---|
| Move Left | Left Arrow / A |
| Move Right | Right Arrow / D |
| Jump | Space / W / Up |
| Attack | X / Ctrl |
| Pause | P / Esc |
| Navigate Menus | Mouse |

## ▶️ How to Run

**Requirements:** Java 11 or newer.

1. Download and extract the project ZIP.
2. Keep `PixelAdventure.jar` and `Run-Game.bat` in the same folder.
3. Double-click `Run-Game.bat`.

## 💾 Save Data

Game progress, unlocked worlds, high scores and settings are stored in:

`%USERPROFILE%\.pixeladventure\progress.properties`

## 🎬 Gameplay Demo

[▶ Watch Gameplay Video](./Pixel%20Adventure%20-%20The%20Lost%20World.mp4)

## 📂 Source Code

`src/main/java/game/PixelAdventure.java`

## 🔨 Build Instructions

Using JDK 11 or newer:

**Step 1 – Compile the Java source code**

```bash
javac --release 11 -d out src/main/java/game/PixelAdventure.java
```

**Step 2 – Create the executable JAR file**

```bash
jar cfe PixelAdventure.jar game.PixelAdventure -C out .
```

After building, run `PixelAdventure.jar` using Java 11 or newer.

## 👩‍💻 Developer

Developed as a Java 2D Game Development Project.
