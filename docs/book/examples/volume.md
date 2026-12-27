---
name: Volume
---

# Volume

Turning sounds up and down with `setVolume()` and `changeVolume()`.

Press space to play a sound, and the up and down arrow keys to change how loud
it is. The volume is a percentage, as in Scratch, and stays between 0 and 100
however far you push it.

```java
this.addSound("handleCoins");
this.setVolume(100);
...
this.changeVolume(-10);
```

The sound is one of the [built-in sounds](/sounds), so there is no file to find
first.

## Run it here

Click the stage so it takes the keyboard, then press space for the sound and
the up and down arrows to change how loud it is.

<!-- demo: volume -->
:::codebude{height="480px"}

```java Volume.java
import org.openpatch.scratch.*;

/**
 * Turning sounds up and down with setVolume() and changeVolume().
 *
 * <p>
 * Press space to play a sound, the up and down arrows to change how loud it is.
 * The sound is one of the ones built into Scratch for Java, so there is no file
 * to find.
 */
public class Volume extends Stage {

  // begin stage designer
  private Sprite speaker;
  // end stage designer

  private final Text label = new Text();

  public Volume() {

    this.setVolume(100);

    this.label.setPosition(0, 40);
    this.label.setTextSize(20);
    this.add(this.label);

    // begin stage designer
    this.addBackdrop("background");
    this.addSound("handleCoins");
    speaker = new Sprite();
    speaker.addCostume("hudCoin");
    speaker.setPosition(0, -40);
    speaker.setSize(60);
    this.add(speaker);
    // end stage designer

    this.showVolume();
  }

  private void showVolume() {
    this.label.showText("Volume: " + Math.round(this.getVolume())
        + "%\nspace = play, up/down = louder/quieter");
  }

  public void whenKeyPressed(KeyCode keyCode) {
    if (keyCode == KeyCode.SPACE) {
      this.playSound("handleCoins");
    }
    if (keyCode == KeyCode.UP) {
      this.changeVolume(10);
      this.showVolume();
    }
    if (keyCode == KeyCode.DOWN) {
      this.changeVolume(-10);
      this.showVolume();
    }
  }

  public static void main(String[] args) {
    Window myWindow = new Window(480, 260);
    myWindow.setStage(new Volume());
  }
}
```

:::

## Source Code:

- Java: https://github.com/openpatch/scratch-for-java/tree/main/examples/src/main/java/demos/volume
