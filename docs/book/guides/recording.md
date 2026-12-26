---
name: Screenshots and GIFs
index: 135
---

# Screenshots and GIFs

For a project submission, use a picture to show the final score or a short
animation to show how a sprite moves. Both capture just the stage.

## Press S to save a picture

Press **Run**, click the stage and wait until the bunny reaches the edge.
Press **S**. Where is the bunny in the picture?

:::codebude{height="460px"}

```java Photo.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new PhotoStage());
}

class PhotoStage extends Stage {
  private Sprite bunny = new Sprite();

  public PhotoStage() {
    this.addBackdrop("background");
    bunny.addCostume("bunny1_stand");
    bunny.setSize(50);
    this.add(bunny);
  }

  public void run() {
    bunny.move(3);
    bunny.ifOnEdgeBounce();
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.S) {
      this.saveScreenshot("pictures/bunny.png");
    }
  }
}
```

:::

[`saveScreenshot`](/reference/Stage/saveScreenshot) captures the next frame
at stage size, here 480 × 360 pixels. Text and menus appear in the picture too.

- **In the browser**, look for `bunny.png` in your browser downloads.
  This feature is unavailable on a web page exported from Studio.
- **In Studio or VS Code**, look in the new `pictures` folder inside the
  folder the game started from. Another photo replaces `bunny.png`. Rename
  it before your second attempt to compare the two pictures.

## Record a movement as a GIF

Use Studio or VS Code for this activity. Save the code in its own project as
`Film.java`. Run it, press **R**, move the bunny with **→** and press **S**
after a few seconds.

```java
import org.openpatch.scratch.*;
import org.openpatch.scratch.recorder.GifRecorder;

public class Film extends Stage {
  private GifRecorder recorder = new GifRecorder("bunny.gif");
  private Sprite bunny = new Sprite();

  public Film() {
    this.addBackdrop("background");
    bunny.addCostume("bunny1_stand");
    bunny.setSize(50);
    this.add(bunny);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.RIGHT)) {
      bunny.changeX(1);
    }
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.R) recorder.start();
    if (key == KeyCode.S) recorder.stop();
  }

  public static void main(String[] args) {
    System.out.println(new java.io.File("bunny.gif").getAbsolutePath());
    Window window = new Window(480, 360);
    window.setStage(new Film());
  }
}
```

`start()` begins recording. `stop()` finishes the file, so press **S**
before closing the window. Open `bunny.gif` in a browser. The program
prints the full path in the console.

**Work in pairs.** Change `changeX(1)` to `changeX(2)`. Record both versions
under different file names. How far does the bunny travel in two seconds
in each version?
