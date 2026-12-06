PIXEL ADVENTURE: THE LOST WORLD
================================
A Java 11 compatible 2D pixel-art platform adventure built with Swing and Graphics2D.

RUN ON WINDOWS
1. Extract the complete ZIP file.
2. Keep PixelAdventure.jar and Run-Game.bat in the same folder.
3. Double-click Run-Game.bat (Java 11 or newer required).

CONTROLS
Left / A       Move left
Right / D      Move right
Space / W / Up Jump
X / Ctrl       Attack
P / Esc        Pause
Mouse          Navigate menus

FEATURES
- Main menu, level select, settings
- Three worlds: Green Forest, Crystal Caves, Lava Castle
- Platforming, coins, enemies, lives and score
- Boss fight in World 3 with boss health bar
- Pause, game over, victory and replay screens
- Sound effects (toggle in Settings)
- Normal and Hard difficulty
- Saved unlocked worlds, high score and settings
- Pixel-art graphics drawn in Java (no external assets required)

SAVE DATA
Stored in: %USERPROFILE%\.pixeladventure\progress.properties

SOURCE
src/main/java/game/PixelAdventure.java

BUILD (JDK 11+)
  javac --release 11 -d out src/main/java/game/PixelAdventure.java
  jar cfe PixelAdventure.jar game.PixelAdventure -C out .
