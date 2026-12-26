---
name: Movement
index: 45
---

# Movement

`changeX(4)` moves a sprite at the same speed all the time. Games feel more
alive when sprites speed up, slow down, fall and bounce. The trick is always
the same: keep the speed in a :t[field]{#field} and change the position by the
speed in every frame.

## Speed in a variable

The arrow keys change the ship's **speed**, not its position. Let go, and it
slowly comes to a stop:

:::codebude{height="440px"}

```java Slide.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.setColor(20, 20, 50);
  stage.add(new Ship());
  window.setStage(stage);
}

class Ship extends Sprite {
  private double xSpeed = 0;

  public Ship() {
    this.addCostume("playerShip1_blue");
    this.setSize(60);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.LEFT)) xSpeed = xSpeed - 0.5;
    if (this.isKeyPressed(KeyCode.RIGHT)) xSpeed = xSpeed + 0.5;

    xSpeed = xSpeed * 0.95;
    this.changeX(xSpeed);
    this.setX(Operators.constrain(this.getX(), -210, 210));
  }
}
```

:::

- `xSpeed * 0.95` takes away a little speed in every frame, like friction.
- `Operators.constrain(value, low, high)` keeps a value between two limits.
  Here it keeps the ship on the stage.

**Try it:** change `0.95` to `0.99`. Now the ship slides like on ice. With
`0.8` it moves through mud.

## Falling and jumping

Gravity is a speed downwards that grows a little in every frame. A jump sets
the speed upwards once. Use the arrow keys:

:::codebude{height="440px"}

```java Jump.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.setColor(150, 200, 255);
  stage.add(new Ground());
  stage.add(new Jumper());
  window.setStage(stage);
}

class Ground extends Sprite {
  public Ground() {
    this.addCostume("ground_grass");
    this.setY(-150);
  }
}

class Jumper extends Sprite {
  private double ySpeed = 0;

  public Jumper() {
    this.addCostume("alienGreen_stand");
    this.addCostume("alienGreen_jump");
    this.setSize(60);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setY(100);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.LEFT)) {
      this.setDirection(-90);
      this.changeX(-4);
    }
    if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.setDirection(90);
      this.changeX(4);
    }

    ySpeed = ySpeed - 0.6;
    this.changeY(ySpeed);

    if (this.isTouchingSprite(Ground.class)) {
      this.changeY(-ySpeed);
      ySpeed = 0;
      this.switchCostume("alienGreen_stand");
      if (this.isKeyPressed(KeyCode.UP)) {
        ySpeed = 12;
      }
    } else {
      this.switchCostume("alienGreen_jump");
    }

    if (this.getY() < -250) {
      this.setPosition(0, 100);
      ySpeed = 0;
    }
  }
}
```

:::

In every frame:

1. `ySpeed - 0.6` pulls the alien down a bit harder. That is gravity.
2. `changeY(ySpeed)` moves it.
3. If it now touches the ground, `changeY(-ySpeed)` takes the step back and the
   speed becomes `0`. It stands on the ground.
4. Only on the ground does the up arrow set `ySpeed = 12`. So it cannot jump in
   the air.

Walk off the edge, and it falls off the stage and starts again at the top.

**Try it:** change `0.6` and `12`. What feels like the moon?

## Bouncing

A speed for x and one for y let a sprite fly in any direction. To bounce, turn a
speed around: `ySpeed = -ySpeed`.

:::codebude{height="440px"}

```java Bounce.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.setColor(240, 240, 255);
  stage.add(new Bubble());
  window.setStage(stage);
}

class Bubble extends Sprite {
  private double xSpeed = 3;
  private double ySpeed = 0;

  public Bubble() {
    this.addCostume("bubble");
    this.setPosition(-150, 150);
  }

  public void run() {
    ySpeed = ySpeed - 0.5;
    this.changeX(xSpeed);
    this.changeY(ySpeed);

    if (this.getY() < -150) {
      this.setY(-150);
      ySpeed = -ySpeed * 0.8;
    }
    if (this.getX() > 210 || this.getX() < -210) {
      xSpeed = -xSpeed;
    }
  }
}
```

:::

`* 0.8` makes each bounce lower, because the bubble loses some speed on the
floor.

For a sprite that moves with `move()` in its direction, `ifOnEdgeBounce()` does
the bouncing for you, as in Scratch.

## Following smoothly

`Operators.lerp(from, to, 0.05)` gives a value 5 % of the way from one number
to another. Do this in every frame, and a sprite glides to its target: fast when
it is far away, slow when it is close. Move the mouse over the stage:

:::codebude{height="440px"}

```java Follow.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.setColor(40, 90, 160);
  stage.add(new SmoothFish());
  stage.add(new SteadyFish());
  window.setStage(stage);
}

class SmoothFish extends Sprite {
  public SmoothFish() {
    this.addCostume("fishGreen");
  }

  public void run() {
    this.setX(Operators.lerp(this.getX(), this.getMouseX(), 0.05));
    this.setY(Operators.lerp(this.getY(), this.getMouseY(), 0.05));
  }
}

class SteadyFish extends Sprite {
  public SteadyFish() {
    this.addCostume("fishPink");
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
  }

  public void run() {
    if (this.distanceToMousePointer() > 5) {
      this.pointTowardsMousePointer();
      this.move(3);
    }
  }
}
```

:::

- The **green** fish uses `lerp`. It slows down when it comes close.
- The **pink** fish turns towards the mouse and moves with a steady speed.
  Without the `distanceToMousePointer() > 5`, it would wiggle on the spot when it
  reaches the mouse.

The same `lerp` makes a [camera](/guides/stages#the-camera) follow the player
smoothly:

```java
Camera camera = this.getCamera();
camera.setX(Operators.lerp(camera.getX(), player.getX(), 0.1));
camera.setY(Operators.lerp(camera.getY(), player.getY(), 0.1));
```

## Next

- [Touching](/guides/touching): walls, coins and enemies
- [Maps with Tiled](/guides/tiled): whole levels to run and jump through
- [Cat Platformer example](/examples/cat-platformer): a complete platform game
- [Operators in the reference](/reference/Operators): `map`, `constrain`, `lerp`
  and more
