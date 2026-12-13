---
name: Saving
index: 110
---

# Saving

When a game ends, its variables are gone. To keep a high score, a level or the
player's settings for next time, save them.

## Keep a high score

Collect three coins with the arrow keys. Stop the game and press **▶** again.
The score starts at 0. The best score stays at 3 or higher.

Open **Progress.java** in the example. It holds just the value the game should
remember. Java starts `highScore` at 0. Both the class and its field are
`public` so `SaveData` can read and write the value. Keep the class in its
own file. With no constructor of your own, Java supplies one that takes no
arguments.

:::onlineide{height="440px" libraries="scratch"}

```java HighScore.java

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Game());
}

class Game extends Stage {
  private SaveData<Progress> saves = new SaveData<>("org.example.coins", "main", Progress.class);
  private Progress progress;
  private int score = 0;
  private boolean canSave = true;

  public Game() {
    this.setColor(30, 50, 30);
    try {
      this.progress = this.saves.loadOrDefault(() -> new Progress());
    } catch (IOException e) {
      System.out.println("Could not load: " + e.getMessage());
      this.progress = new Progress();
      this.canSave = false;
    }
    this.showVariable("score", () -> score);
    this.showVariable("best", () -> progress.highScore);
    Coin coin = new Coin();
    this.add(coin);
    coin.goToRandomPosition();
    this.add(new Collector());
  }

  public void addPoint() {
    score = score + 1;
    if (score > progress.highScore) {
      progress.highScore = score;
      if (!canSave) return;
      try {
        this.saves.save(progress);
      } catch (IOException e) {
        System.out.println("Could not save: " + e.getMessage());
      }
    }
  }
}

class Coin extends Sprite {
  public Coin() {
    this.addCostume("coinGold");
    this.setSize(50);
  }
}

class Collector extends Sprite {
  public Collector() {
    this.addCostume("alienBlue_front");
    this.setSize(50);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.LEFT)) this.changeX(-4);
    if (this.isKeyPressed(KeyCode.RIGHT)) this.changeX(4);
    if (this.isKeyPressed(KeyCode.UP)) this.changeY(4);
    if (this.isKeyPressed(KeyCode.DOWN)) this.changeY(-4);
    Coin coin = this.getTouchingSprite(Coin.class);
    if (coin != null) {
      coin.goToRandomPosition();
      ((Game) this.getStage()).addPoint();
    }
  }
}
```

```java Progress.java
public class Progress {
  public int highScore = 0;
}
```

:::

- `new SaveData<>("org.example.coins", "main", Progress.class)`:
  - `"org.example.coins"` is an ID for your game. Keep the same ID so the game
    can find your scores. A different ID opens a separate set of saves.
  - `"main"` is the slot. Use `"slot1"`, `"slot2"`, … for several save games.
  - `Progress.class` is the class of what is saved.
- `loadOrDefault(() -> new Progress())` loads the save, or makes a new
  `Progress` when there is none yet.
- `save(progress)` writes it. Save at moments that matter, like a new high
  score or the end of a level, not in every frame.

### If loading fails

A missing save starts a new game. If the file is damaged, the `catch` block
reports the error. You can still play. Setting `canSave` to `false` keeps the
next point from overwriting the old save.

### In VS Code

With Java 25, copy both files into the same folder. Add these three lines at
the top of `HighScore.java`. The [online editor](/install) already knows
these classes.

```java
import org.openpatch.scratch.*;
import org.openpatch.scratch.save.SaveData;
import java.io.IOException;
```

## Where the saves are

Add this line inside the `public Game()` constructor and read the output.

```java
System.out.println(this.saves.getLocation());
```

- **Studio and VS Code** show the path to `main.json` in your user data
  folder. Collect a coin, close the game and open the file in a text editor.
  Can you find your best score? To reset it, rename your file to
  `main-backup.json`. The slot will be empty next time you play.
- **The online editor** shows an identifier in browser storage. To start with
  a fresh high score, change the slot from `"main"` to `"group2"`. Switch
  back to see the old record.

**In class**, give each group using the same computer and user profile a
different slot. When you hand in the project folder, the saves stay behind.

Settings like volume or full screen are saved the same way, in a class of their
own and a slot like `"settings"`. Chosen keys have their own method, see
[Players choose their keys](/guides/input#players-choose-their-keys).

## Reading your own data files

Use Studio or VS Code with `import org.openpatch.scratch.save.File;`.
This example requires desktop file access.

`File.load` reads a JSON file of your project into an object, for example a
list of levels or questions:

```java
Quiz quiz = File.load("assets/quiz.json", Quiz.class);
```

`File.save("results.json", quiz)` writes one. Use it for files you make
yourself. For a player's progress, use `SaveData`.

## Next

- [Save slots example](/examples/save-slots): three save games and a menu to
  choose one
- [SaveData](/reference/save/SaveData) and [File](/reference/save/File) in the
  reference
