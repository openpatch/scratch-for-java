---
name: Saving
index: 110
---

# Saving

When a game ends, its variables are gone. To keep a high score, a level or the
player's settings for next time, save them.

## What to save: a data class

Put everything you want to keep into a class of its own, with `public` fields:

```java
public class Progress {
  public int level = 1;
  public int highScore = 0;
}
```

The values after `=` are what a new player starts with.

## Saving and loading

`SaveData` saves one such object for your game. Collect coins with the arrow
keys, then press ▶ again: the high score is still there.

:::onlineide{height="440px" libraries="scratch"}

```java HighScore.java

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Game());
}

class Progress {
  public int highScore = 0;
}

class Game extends Stage {
  private SaveData<Progress> saves = new SaveData<>("org.example.coins", "main", Progress.class);
  private Progress progress;
  private int score = 0;

  public Game() {
    this.setColor(30, 50, 30);
    try {
      this.progress = this.saves.loadOrDefault(() -> new Progress());
    } catch (IOException e) {
      this.progress = new Progress(); // could not read it: start fresh
    }
    this.showVariable("score", () -> score);
    this.showVariable("best", () -> progress.highScore);
    this.add(new Coin());
    this.add(new Collector());
  }

  public void addPoint() {
    score = score + 1;
    if (score > progress.highScore) {
      progress.highScore = score;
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
    this.goToRandomPosition();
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

:::

- `new SaveData<>("org.example.coins", "main", Progress.class)`:
  - `"org.example.coins"` is an ID for your game. Choose it once and never
    change it, or the old saves are lost. Use your own name or school in it.
  - `"main"` is the slot. Use `"slot1"`, `"slot2"`, … for several save games.
  - `Progress.class` is the class of what is saved.
- `loadOrDefault(() -> new Progress())` loads the save, or makes a new
  `Progress` when there is none yet.
- `save(progress)` writes it. Save at moments that matter, like a new high
  score or the end of a level, not in every frame.

### When saving fails

A disk can be full, or a file broken. That is why Java wants `try` and `catch`
around `loadOrDefault` and `save`: the code in `catch` runs only when it went
wrong. On your own computer, add `import java.io.IOException;` at the top of the
file.

## Where the saves are

- **In the browser:** in the browser's storage, on this computer only.
  Clearing the browser data deletes them.
- **On a computer:** in the user's data folder, not in the project. The save
  stays when the game is updated or moved.

Settings like volume or full screen are saved the same way, in a class of their
own and a slot like `"settings"`. Chosen keys have their own method, see
[Players choose their keys](/guides/input#players-choose-their-keys).

## Reading your own data files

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
