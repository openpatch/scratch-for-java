---
name: Stages and the window
index: 20
---

# Stages and the window

The window is what the player sees. The stage is what is shown in it: a
backdrop, sprites and texts. A game usually has several stages, such as a title
screen, levels and a "game over" screen.

## The window

```java
Window window = new Window(480, 360);
window.setStage(new Level());
```

`new Window(480, 360)` opens a window 480 pixels wide and 360 high. It is the
first thing a program does, in `main`. There is only one window. Anywhere else,
`Window.getInstance()` gives it to you.

## Backdrops

A stage shows a backdrop or a colour:

```java
this.addBackdrop("background");          // a built-in picture
this.addBackdrop("sky", "assets/sky.png"); // your own file, with a name
this.setColor(30, 30, 60);                // red, green, blue from 0 to 255
```

`switchBackdrop("sky")`, `nextBackdrop()` and `previousBackdrop()` work as in
Scratch.

## Switching stages

Each stage is a class of its own. `setStage` switches to another one at once.
`transitionToStage` fades or slides over:

:::codebude{height="440px"}

```java Game.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Title());
}

class Title extends Stage {
  public Title() {
    this.setColor(40, 40, 80);
    this.display("Press space to start");
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.SPACE) {
      Window.getInstance().transitionToStage(new Level(), 1);
    }
  }
}

class Level extends Stage {
  public Level() {
    this.addBackdrop("background");
    Sprite alien = new Sprite();
    alien.addCostume("alienGreen_stand");
    this.add(alien);
    this.display("Press Escape to go back");
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.ESCAPE) {
      Window.getInstance().transitionToStage(() -> new Title(), Transition.SLIDE_RIGHT, 1);
    }
  }
}
```

:::

Click the stage, then press space.

- `transitionToStage(new Level(), 1)` fades to the new stage in 1 second.
- `transitionToStage(() -> new Title(), Transition.SLIDE_RIGHT, 1)` chooses how:
  `SLIDE_LEFT`, `SLIDE_RIGHT`, `SLIDE_UP`, `SLIDE_DOWN`, `FADE` or `CROSSFADE`.
  `() -> new Title()` means "make a new title stage when it is time".
- `new Title()` makes a fresh stage. To come back to the same stage as it was,
  keep it in a variable and pass that instead.

## The stage's own scripts

A stage has `run()` and the `when…` methods too, like a sprite. Put things there
that belong to the whole level: a countdown, spawning enemies, the score.

## The camera

A level can be larger than the window. The camera decides which part you see.
Use the arrow keys:

:::codebude{height="440px"}

```java Space.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Space());
}

class Space extends Stage {
  private Sprite ufo;

  public Space() {
    this.setColor(10, 10, 30);
    for (int i = 0; i < 60; i++) {
      Sprite star = new Sprite();
      star.addCostume("star1");
      star.setSize(30);
      star.setPosition(Random.random(-1000, 1000), Random.random(-1000, 1000));
      this.add(star);
    }
    this.ufo = new Sprite();
    this.ufo.addCostume("ufoGreen");
    this.ufo.setSize(50);
    this.add(this.ufo);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.LEFT)) this.ufo.changeX(-5);
    if (this.isKeyPressed(KeyCode.RIGHT)) this.ufo.changeX(5);
    if (this.isKeyPressed(KeyCode.UP)) this.ufo.changeY(5);
    if (this.isKeyPressed(KeyCode.DOWN)) this.ufo.changeY(-5);
    this.getCamera().setPosition(this.ufo.getX(), this.ufo.getY());
  }
}
```

:::

`getCamera().setPosition(x, y)` puts that point in the middle of the window. The
UFO always stays in the middle, and the stars move past.

- `getCamera().setZoom(200)` shows everything twice as large.
- Sprites on `Layer.UI` do not move with the camera. Use it for the score.
- `getMouseX()` and `getMouseY()` already take the camera into account.

## Next

- [Time and events](/guides/time-and-events): the stage's `run()` and messages
- [Pixel art and full screen](/guides/pixel-art): window sizes and scaling
- [Stage](/reference/Stage), [Window](/reference/Window) and
  [Camera](/reference/Camera) in the reference
