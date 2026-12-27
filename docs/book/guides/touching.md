---
name: Touching
index: 70
---

# Touching

Most games need to know when two things meet: the player and a coin, a bullet
and an enemy, a ball and the edge.

## Touching another sprite

Ask with the class of the other sprite. Use the arrow keys to collect the gems:

:::codebude{height="440px"}

```java Collect.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Field());
}

class Field extends Stage {
  public Field() {
    this.setColor(30, 60, 40);
    for (int i = 0; i < 5; i++) {
      Gem gem = new Gem();
      this.add(gem);
      gem.goToRandomPosition();
    }
    this.add(new Collector());
  }
}

class Gem extends Sprite {
  public Gem() {
    this.addCostume("gemYellow");
    this.setSize(60);
  }
}

class Collector extends Sprite {
  private int gems = 0;

  public Collector() {
    this.addCostume("ufoGreen");
    this.setSize(40);
    this.showVariable("gems", () -> gems);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.LEFT)) this.changeX(-4);
    if (this.isKeyPressed(KeyCode.RIGHT)) this.changeX(4);
    if (this.isKeyPressed(KeyCode.UP)) this.changeY(4);
    if (this.isKeyPressed(KeyCode.DOWN)) this.changeY(-4);

    Gem gem = this.getTouchingSprite(Gem.class);
    if (gem != null) {
      gem.goToRandomPosition();
      gems = gems + 1;
    }
  }
}
```

:::

- `isTouchingSprite(Gem.class)` asks: does it touch **any** gem?
- `getTouchingSprite(Gem.class)` gives you **the** gem it touches, or `null`.
  Then you can move it, hide it or `remove()` it.
- `isTouchingSprite(otherSprite)` asks about one particular sprite.
- `getTouchingSprites(Gem.class)` gives all of them, as a list.

:::alert{warn}
**`run()` asks 60 times a second.** While the player touches a gem, the
question is true in every frame. Make sure the touch ends: move the gem away,
hide it or remove it. Otherwise one touch counts many times.
:::

## Edges and colours

| Scratch | Java |
| --- | --- |
| :scratchblock[<touching [edge v]?>] | `isTouchingEdge()` |
| :scratchblock[if on edge, bounce] | `ifOnEdgeBounce()` |
| :scratchblock[<touching color [#ff0000]?>] | `isTouchingColor(new Color(255, 0, 0))` |
| :scratchblock[<color [#ff0000] is touching [#0000ff]?>] | `isColorTouchingColor(a, b)` |
| :scratchblock[(distance to [Sprite1 v])] | `distanceToSprite(other)` |

## Hitboxes

A sprite touches with its **hitbox**: by default the rectangle around the
visible pixels of its costume. Hidden sprites touch nothing.

Turn on **debug mode** to see the hitboxes. Press F12, or call
`Window.getInstance().setDebug(true)`. Try it here:

:::codebude{height="440px"}

```java Boxes.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new Spinner());
  window.setStage(stage);
  window.setDebug(true);
}

class Spinner extends Sprite {
  public Spinner() {
    this.addCostume("playerShip1_red");
  }

  public void run() {
    this.turnRight(1);
    if (this.isTouchingMousePointer()) {
      this.say("Ouch!");
    } else {
      this.say("");
    }
  }
}
```

:::

When the rectangle is too large, give the sprite a smaller hitbox with
`setHitbox`. It is measured in the costume's pixels, from its top left corner:

```java
this.setHitbox(new Rectangle(10, 20, 60, 40)); // x, y, width, height
```

`Circle`, `Ellipse`, `Triangle` and `Polygon` work too.

## Next

- [Sensing example](/examples/sensing): the mouse and own hitboxes
- [isTouchingSprite](/reference/Sprite/isTouchingSprite) in the reference
