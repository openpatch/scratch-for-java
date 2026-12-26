---
name: UI
---

# UI

An example which changes the mouse pointer and demonstrates the 9-slice scaling of sprites.

## Run it here

The panel and the bars are stretched from small pictures without distorting their
corners, and the mouse pointer is a crosshair. Click the stage and hold the left or
right arrow key to shrink or grow the green bar.

<!-- demo: ui -->
:::codebude{height="560px"}

::file{path="bar_round_gloss_large.png" src="/examples/ui/bar_round_gloss_large.png"}
::file{path="bar_round_gloss_large_gray.png" src="/examples/ui/bar_round_gloss_large_gray.png"}
::file{path="crosshair_color_c.png" src="/examples/ui/crosshair_color_c.png"}
::file{path="metalPanel_greenCorner.png" src="/examples/ui/metalPanel_greenCorner.png"}

```java UI.java
import org.openpatch.scratch.KeyCode;
import org.openpatch.scratch.Layer;
import org.openpatch.scratch.Sprite;
import org.openpatch.scratch.Stage;
import org.openpatch.scratch.Window;

public class UI extends Stage {

  // begin stage designer
  private Panel panel;
  private Bar backgroundBar;
  private Bar bar;
  // end stage designer

  public UI() {

    this.setCursor("crosshair_color_c.png");

    // begin stage designer
    panel = new Panel();
    panel.setWidth(600);
    panel.setHeight(480);
    this.add(panel);
    backgroundBar = new Bar();
    backgroundBar.switchCostume("bar-gray");
    backgroundBar.setPosition(0, 100);
    backgroundBar.setWidth(600);
    backgroundBar.setHeight(40);
    this.add(backgroundBar);
    bar = new Bar();
    bar.setPosition(0, 100);
    bar.setSize(70);
    bar.setWidth(100);
    bar.setHeight(40);
    this.add(bar);
    // end stage designer
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.LEFT)) {
      bar.changeWidth(-1);
    } else if (this.isKeyPressed(KeyCode.RIGHT)) {
      bar.changeWidth(+1);
    }
  }

  public static void main(String[] args) {
    Window myWindow = new Window(800, 600);
    myWindow.setStage(new UI());
  }
}

class Panel extends Sprite {
  public Panel() {
    super();
    this.setLayer(Layer.UI);
    this.addCostume("metal-panel-green-corner", "metalPanel_greenCorner.png");
    this.setNineSlice(30, 25, 30, 70);
  }

  @Override
  public void run() {
    // Logic for button interaction can be added here
  }
}

class Bar extends Sprite {
  public Bar() {
    super();
    this.setLayer(Layer.UI);
    this.addCostume("bar", "bar_round_gloss_large.png");
    this.addCostume("bar-gray", "bar_round_gloss_large_gray.png");
    this.setNineSlice(12, 24, 12, 24);
  }

  @Override
  public void run() {
    // Logic for progress bar can be added here
  }
}
```

:::

To run it on your own computer, put the pictures of the
[source code](https://github.com/openpatch/scratch-for-java/tree/main/examples/src/main/java/demos/ui) next to the program.

## Source Code:

- Java: https://github.com/openpatch/scratch-for-java/tree/main/examples/src/main/java/demos/ui

