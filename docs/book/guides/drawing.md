---
name: Drawing
index: 80
---

# Drawing

There are three ways to draw: with the **pen**, which leaves a line where a
sprite moves, with **stamps**, which copy a sprite's picture onto the stage,
and with **drawing sprites**, which draw themselves again in every frame.

## The pen

Every sprite has a pen that follows it. Put it down, and the sprite draws while
it moves:

:::codebude{height="440px"}

```java Spiral.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new Painter());
  window.setStage(stage);
}

class Painter extends Sprite {
  private double step = 1;

  public Painter() {
    this.addCostume("fishGreen");
    this.setSize(30);
    this.getPen().setSize(3);
    this.getPen().down();
  }

  public void run() {
    this.getPen().changeColor(0.5);
    this.move(this.step);
    this.turnRight(15);
    this.step = this.step + 0.05;
    if (this.step > 20) {
      this.getPen().eraseAll();
      this.setPosition(0, 0);
      this.step = 1;
    }
  }
}
```

:::

| Scratch | Java |
| --- | --- |
| :scratchblock[pen down] :scratchblock[pen up] | `getPen().down()`, `getPen().up()` |
| :scratchblock[set pen color to [#ff0000]] | `getPen().setColor(255, 0, 0)` (red, green, blue) |
| :scratchblock[change pen (color v) by (10)] | `getPen().changeColor(10)` |
| :scratchblock[set pen size to (4)] | `getPen().setSize(4)` |
| :scratchblock[erase all] | `getPen().eraseAll()` or `eraseAll()` on the stage |

The lines are drawn behind the sprites.

## Stamps

`stamp()` leaves a copy of the sprite's picture where it is now, like Scratch's
stamp block. Click to stamp a star at the mouse:

:::codebude{height="440px"}

```java Stamps.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.setColor(20, 20, 50);
  stage.add(new Stamper());
  window.setStage(stage);
}

class Stamper extends Sprite {
  public Stamper() {
    this.addCostume("star");
  }

  public void run() {
    this.goToMousePointer();
  }

  public void whenMouseClicked(MouseCode button) {
    this.setSize(Random.random(20, 80));
    this.stamp();
  }
}
```

:::

Stamps are cheap. A wall of 100 bricks can be one sprite that stamps itself 100
times.

## Sprites that draw themselves

A `DrawingSprite` has a `draw` method instead of costumes. It is called in every
frame, and draws shapes and pictures around the sprite's position:

:::codebude{height="440px"}

```java Bars.java
import org.openpatch.scratch.*;
import org.openpatch.scratch.drawing.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new HealthBar());
  window.setStage(stage);
}

class HealthBar extends DrawingSprite {
  private double health = 100;

  public void run() {
    this.health = this.health - 0.3;
    if (this.health < 0) {
      this.health = 100;
    }
  }

  public void draw(Drawing drawing) {
    drawing.rectangle(0, 0, 204, 24, new Color(40, 40, 40));
    double width = 2 * this.health;
    drawing.rectangle(-100 + width / 2, 0, width, 20, new Color(200, 40, 40));
    drawing.image("hudHeart_full", -125, 0);
  }
}
```

:::

- `rectangle(x, y, width, height, color)`: x and y are the middle of the
  rectangle.
- `polygon(xs, ys, color)` fills a shape through the corners.
- `image(name, x, y)` draws a built-in picture or a file.

The sprite's position, size, direction and layer apply to all of it. A drawing
sprite has no hitbox until you give it one with `setHitbox`.

## Next

- [Effects](/guides/effects): colours, transparency and shaders
- [Custom drawing example](/examples/custom-drawing): a road in 3D and a
  pixel font
- [Pen](/reference/Pen) and [DrawingSprite](/reference/drawing/DrawingSprite) in
  the reference
