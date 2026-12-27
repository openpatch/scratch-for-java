---
name: Coin Collector
---

# Coin Collector

A small game built entirely from the assets that ship with Scratch for Java.
Look into the project folder: there is no images or sounds folder. Every
costume, backdrop and sound is written as a plain name.

![coin collector example](/assets/coin-collector.gif)

Walk with the left and right arrow keys, jump with space, and collect all six
coins.

## Assets by name

The alien, the coins, the grass and the sky all come from the library:

```java
this.addCostume("alienGreen_stand");
this.addAnimation("walk", "alienGreen_walk%d", 2);
this.addSound("handleCoins");
```

The backdrop works the same way:

```java
this.addBackdrop("background");
```

You can look up every available name here:

- [Built-in Sprites](/sprites)
- [Built-in Sounds](/sounds)

## Run it here

Click the stage so it takes the keyboard, then walk with the left and right
arrow keys, jump with space, and collect all six coins.

<!-- demo: coinCollector -->
:::codebude{height="640px"}

```java CoinCollector.java
import org.openpatch.scratch.Stage;
import org.openpatch.scratch.Text;
import org.openpatch.scratch.TextAlign;
import org.openpatch.scratch.Window;

/**
 * A small game that only uses assets built into Scratch for Java.
 *
 * <p>
 * There is no images or sounds folder next to these files. Every costume,
 * backdrop and sound is addressed by its name, for example
 * {@code addCostume("coinGold")}. All available names are listed at
 * https://scratch4j.openpatch.org/sprites and
 * https://scratch4j.openpatch.org/sounds
 */
public class CoinCollector extends Stage {

  // begin stage designer
  private Player player;
  // end stage designer

  /** The height the ground reaches up to. Sprites stand on this line. */
  public static final double GROUND_TOP = -176;

  private static final int COINS = 6;

  private Text score;
  private int collected = 0;

  public CoinCollector() {

    // A backdrop and a sound, by name - no files needed.

    // A row of grass tiles along the bottom.
    for (int x = -400; x < 400; x += 64) {
      this.add(new Ground(x + 32));
    }

    // A few coins to collect, spread across the level. They start to the right
    // of the player, so none of them is picked up right away.
    for (int i = 0; i < COINS; i++) {
      this.add(new Coin(-240 + i * 112, GROUND_TOP + 45));
    }

    // begin stage designer
    this.addBackdrop("background");
    this.addSound("jingles_NES00");
    player = new Player();
    this.add(player);
    // end stage designer

    this.score = new Text();
    this.score.setPosition(-380, 200);
    this.score.setAlign(TextAlign.LEFT);
    this.score.setTextSize(28);
    this.score.showText("Coins: 0 / " + COINS);
    this.add(this.score);
  }

  /** Called by a coin when the player picks it up. */
  public void collect() {
    this.collected += 1;
    this.score.showText("Coins: " + this.collected + " / " + COINS);

    if (this.collected == COINS) {
      this.playSound("jingles_NES00");

      Text won = new Text();
      won.setPosition(0, 60);
      won.setTextSize(48);
      won.showText("You got them all!");
      this.add(won);
    }
  }

  public static void main(String[] args) {
    Window myWindow = new Window(800, 480);
    myWindow.setStage(new CoinCollector());
  }
}
```

```java Player.java
import org.openpatch.scratch.KeyCode;
import org.openpatch.scratch.RotationStyle;
import org.openpatch.scratch.Sprite;

/** The alien you steer with the arrow keys. */
public class Player extends Sprite {

  private static final int SIZE = 45;

  /** How far the middle of the costume sits above the feet. */
  private static final double FEET = 128 * SIZE / 100.0;

  private static final double SPEED = 3;
  private static final double JUMP_STRENGTH = 9;
  private static final double GRAVITY = 0.5;

  private double fallSpeed = 0;

  public Player() {
    // Costumes, animations and sounds by name. "alienGreen_walk%d" stands for
    // alienGreen_walk1 and alienGreen_walk2.
    // begin sprite editor
    this.addCostume("alienGreen_stand");
    this.addCostume("alienGreen_jump");
    this.addAnimation("walk", "alienGreen_walk%d", 2);
    this.setAnimationInterval(0.12);
    this.addSound("handleCoins");
    this.addSound("footstep_grass_000");
    // end sprite editor

    this.setSize(SIZE);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setX(-350);
    this.setY(CoinCollector.GROUND_TOP + FEET);
  }

  private boolean isOnGround() {
    return this.getY() <= CoinCollector.GROUND_TOP + FEET;
  }

  public void whenKeyPressed(KeyCode keyCode) {
    if (keyCode == KeyCode.SPACE && this.isOnGround()) {
      this.fallSpeed = JUMP_STRENGTH;
      this.playSound("footstep_grass_000");
    }
  }

  public void run() {
    boolean walking = false;

    if (this.isKeyPressed(KeyCode.LEFT)) {
      this.setDirection(-90);
      this.changeX(-SPEED);
      walking = true;
    } else if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.setDirection(90);
      this.changeX(SPEED);
      walking = true;
    }

    // Fall down until the feet are back on the ground.
    this.fallSpeed -= GRAVITY;
    this.changeY(this.fallSpeed);
    if (this.isOnGround()) {
      this.setY(CoinCollector.GROUND_TOP + FEET);
      this.fallSpeed = 0;
    }

    if (!this.isOnGround()) {
      this.switchCostume("alienGreen_jump");
    } else if (walking) {
      this.playAnimation("walk");
    } else {
      this.switchCostume("alienGreen_stand");
    }

    // Stay inside the stage.
    if (this.getX() < -380) {
      this.setX(-380);
    }
    if (this.getX() > 380) {
      this.setX(380);
    }

    Coin coin = this.getTouchingSprite(Coin.class);
    if (coin != null) {
      this.playSound("handleCoins");
      coin.remove();
      ((CoinCollector) this.getStage()).collect();
    }
  }
}
```

```java Ground.java
import org.openpatch.scratch.Sprite;

/** One grass tile of the ground. */
public class Ground extends Sprite {

  public Ground(double x) {
    // begin sprite editor
    this.addCostume("grassMid");
    // end sprite editor
    this.setSize(50);
    this.setX(x);
    // The tile is 128 pixels high, so its middle sits 32 below its top edge.
    this.setY(CoinCollector.GROUND_TOP - 32);
  }
}
```

```java Coin.java
import org.openpatch.scratch.Sprite;

/** A coin the player can pick up. It bobs up and down a little. */
public class Coin extends Sprite {

  private final double startY;
  private double angle = 0;

  public Coin(double x, double y) {
    // begin sprite editor
    this.addCostume("coinGold");
    // end sprite editor
    this.setSize(50);
    this.setX(x);
    this.setY(y);
    this.startY = y;
  }

  public void run() {
    this.angle += 3;
    this.setY(this.startY + Math.sin(Math.toRadians(this.angle)) * 8);
  }
}
```

:::

## Source Code:

- Java: https://github.com/openpatch/scratch-for-java/tree/main/examples/src/main/java/demos/coinCollector
