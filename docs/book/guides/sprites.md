---
name: Sprites and costumes
index: 10
---

# Sprites and costumes

A sprite is a figure on the stage. In Scratch every sprite has its own scripts.
In Java every kind of sprite gets its own class.

## A sprite class

This class describes a bunny. The constructor runs once, when a bunny is made.
`run()` runs again and again, about 60 times a second.

:::codebude{height="440px"}

```java Meadow.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Meadow());
}

class Meadow extends Stage {
  public Meadow() {
    this.addBackdrop("background");
    Bunny left = new Bunny();
    left.setPosition(-120, -60);
    this.add(left);

    Bunny right = new Bunny();
    right.setPosition(120, -60);
    this.add(right);
  }
}

class Bunny extends Sprite {
  public Bunny() {
    this.addCostume("bunny1_stand");
    this.setSize(60);
  }

  public void run() {
    this.turnRight(2);
  }
}
```

:::

`new Bunny()` makes a bunny, and `this.add(...)` puts it on the stage. Two
`new` give two bunnies. Each one has its own position.

**Try it:** add a third bunny at x: 0, y: 100.

## Positions

The middle of the stage is x: 0, y: 0. A stage of 480 × 360 goes from x: -240
on the left to 240 on the right, and from y: -180 at the bottom to 180 at the
top. As in Scratch, y grows upwards.

| Scratch | Java |
| --- | --- |
| :scratchblock[go to x: (0) y: (0)] | `setPosition(x, y)` |
| :scratchblock[change x by (10)] | `changeX(10)` |
| :scratchblock[set y to (0)] | `setY(0)` |
| :scratchblock[(x position)] | `getX()` |

## Costumes

A sprite can have many costumes. Give each one a name, then switch by name:

:::codebude{height="440px"}

```java Jumper.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new Jumper());
  window.setStage(stage);
}

class Jumper extends Sprite {
  public Jumper() {
    this.addCostume("stand", "alienGreen_stand");
    this.addCostume("jump", "alienGreen_jump");
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.SPACE)) {
      this.switchCostume("jump");
    } else {
      this.switchCostume("stand");
    }
  }
}
```

:::

Click the stage, then hold the space bar.

- `addCostume("alienGreen_stand")` uses a [built-in picture](/sprites) and
  its name.
- `addCostume("stand", "alienGreen_stand")` gives the costume a name of your
  own.
- `nextCostume()` switches to the next one, as in Scratch.

### Your own pictures

Give a file path instead of a built-in name. Anything with a file ending, like
`.png`, is a file:

```java
this.addCostume("hero", "assets/hero.png");
```

Try the [step-by-step guide to your own pictures, sounds and fonts](/guides/assets).

In Studio, put the file into the project's `assets` folder. Draw your own
costumes **facing right**: a sprite with direction 90 looks right, as in
Scratch, so `move` takes it the way it looks.

Free pictures: [Kenney](https://kenney.nl/assets),
[OpenGameArt](https://opengameart.org). Free tools to draw them:
[Aseprite](https://www.aseprite.org) for pixel art,
[Inkscape](https://inkscape.org) and [GIMP](https://www.gimp.org).

## Animations

An animation is a list of costumes that change by themselves. Built-in
pictures that belong together are numbered, like `alienGreen_walk1` and
`alienGreen_walk2`. `%d` stands for the number:

:::codebude{height="440px"}

```java Walker.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.addBackdrop("background");
  stage.add(new Walker());
  window.setStage(stage);
}

class Walker extends Sprite {
  public Walker() {
    this.addAnimation("walk", "alienGreen_walk%d", 2);
    this.setAnimationInterval(0.15);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
  }

  public void run() {
    this.playAnimation("walk");
    this.move(3);
    this.ifOnEdgeBounce();
  }
}
```

:::

- `addAnimation("walk", "alienGreen_walk%d", 2)` adds `alienGreen_walk1` and
  `alienGreen_walk2`.
- `setAnimationInterval(0.15)` shows each picture for 0.15 seconds.
- `playAnimation("walk")` in `run()` keeps the animation going.

## Size and direction

| Scratch | Java |
| --- | --- |
| :scratchblock[set size to (50) %] | `setSize(50)` |
| :scratchblock[point in direction (90)] | `setDirection(90)` |
| :scratchblock[turn cw (15) degrees] | `turnRight(15)` |
| :scratchblock[point towards [mouse-pointer v]] | `pointTowardsMousePointer()` |
| :scratchblock[set rotation style [left-right v]] | `setRotationStyle(RotationStyle.LEFT_RIGHT)` |

Move the mouse over the stage:

:::codebude{height="440px"}

```java Ship.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.setColor(20, 20, 40);
  stage.add(new Ship());
  window.setStage(stage);
}

class Ship extends Sprite {
  public Ship() {
    this.addCostume("playerShip1_blue");
    this.setSize(50);
  }

  public void run() {
    this.pointTowardsMousePointer();
    if (this.distanceToMousePointer() > 10) {
      this.move(2);
    }
  }
}
```

:::

`RotationStyle.LEFT_RIGHT` only flips the sprite left or right, so a walking
figure never stands on its head. `RotationStyle.DONT` never turns it.

## In front and behind

Sprites added later are drawn in front. To change that:

- `goToFrontLayer()` and `goToBackLayer()`, as in Scratch,
- `goLayersForwards(1)` and `goLayersBackwards(1)`.

A stage also has four big layers: `Layer.BACKGROUND`, `Layer.MAIN` (where
sprites are), `Layer.FOREGROUND` and `Layer.UI`. `setLayer(Layer.UI)` keeps a
sprite above everything, for a score or a heart display.

In a game seen from above, a sprite further down should stand in front of one
further up. Call `this.sortByY()` once in the stage's constructor, and the stage
sorts its sprites by their y position in every frame.

## Hiding

`hide()` and `show()` work as in Scratch. A hidden sprite still runs its
`run()`, but it does not touch anything.

To take a sprite off the stage for good, use `remove()`.

## Many sprites of the same kind

You do not need clones for that. Make objects with `new` in a loop:

```java
for (int i = 0; i < 5; i++) {
  Coin coin = new Coin();
  coin.setPosition(-200 + i * 100, 0);
  this.add(coin);
}
```

Clones work too, see [Clones](/coming-from-scratch/differences#clones).

## Finding sprites on the stage

The stage knows every sprite on it. Ask it with a class:

:::codebude{height="440px"}

```java Pond.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Pond());
}

class Pond extends Stage {
  private int fish = 0;

  public Pond() {
    this.setColor(40, 90, 160);
    for (int i = 0; i < 5; i++) {
      this.add(new Fish());
    }
    this.showVariable("fish", () -> fish);
    this.display("Space: turn around, F: one more fish, C: catch them all");
  }

  public void run() {
    fish = this.count(Fish.class);
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.SPACE) {
      for (Fish f : this.find(Fish.class)) {
        f.turnRight(180);
      }
    }
    if (key == KeyCode.F) {
      this.add(new Fish());
    }
    if (key == KeyCode.C) {
      this.remove(Fish.class);
    }
  }
}

class Fish extends Sprite {
  public Fish() {
    this.addCostume("fishGreen");
    this.setSize(60);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setDirection(90);
  }

  public void whenAddedToStage() {
    this.goToRandomPosition();
  }

  public void run() {
    this.move(2);
    this.ifOnEdgeBounce();
  }
}
```

:::

Why call `goToRandomPosition()` in `whenAddedToStage()`? The fish needs to
be on the stage before it knows the limits for its random position.

| Method | Gives you |
| --- | --- |
| `find(Fish.class)` | a list of all fish, to go through with a `for` loop |
| `count(Fish.class)` | how many fish there are |
| `getAll()` | a list of all sprites |
| `remove(Fish.class)` | removes all fish |
| `removeAll()` | removes everything from the stage |

A sprite asks its stage the same way: `this.getStage().count(Fish.class)`.

## Sprites that know each other

Often one sprite needs another one: a bee chases the bunny, a carrot tells the
stage that it was eaten. There are three ways.

**Pass it in the constructor.** The bee gets the bunny when it is made and keeps
it in a :t[field]{#field}.

**Ask the stage.** `getStage()` gives you the stage the sprite is on. To call a
method of your own stage class, tell Java which class it is:
`(Garden) this.getStage()`. This is called a *cast*.

**Send a [message](/guides/time-and-events#messages).** That is best when many
sprites should react and the sender does not care who.

The first two in one program. Move the bunny with the mouse:

:::codebude{height="440px"}

```java Garden.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Garden());
}

class Garden extends Stage {
  private int points = 0;

  public Garden() {
    this.setColor(120, 200, 120);
    Bunny bunny = new Bunny();
    this.add(bunny);
    this.add(new Bee(bunny));
    for (int i = 0; i < 3; i++) {
      this.add(new Carrot());
    }
    this.showVariable("points", () -> points);
  }

  public void addPoint() {
    points = points + 1;
  }
}

class Bunny extends Sprite {
  public Bunny() {
    this.addCostume("bunny1_stand");
    this.setSize(40);
  }

  public void run() {
    this.goToMousePointer();
  }
}

class Bee extends Sprite {
  private Bunny bunny;

  public Bee(Bunny bunny) {
    this.bunny = bunny;
    this.addCostume("bee");
    this.setSize(50);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setPosition(200, 150);
  }

  public void run() {
    this.pointTowards(bunny);
    this.move(1.5);
  }
}

class Carrot extends Sprite {
  public Carrot() {
    this.addCostume("carrot");
    this.setSize(60);
  }

  public void whenAddedToStage() {
    this.goToRandomPosition();
  }

  public void run() {
    if (this.isTouchingSprite(Bunny.class)) {
      Garden garden = (Garden) this.getStage();
      garden.addPoint();
      this.goToRandomPosition();
    }
  }
}
```

:::

:::alert{warn}
**`getStage()` is `null` in the constructor.** A sprite is on no stage until
`add` puts it there. Use `getStage()` in `run()` and in the `when…` methods.
:::

## Next

- [All built-in pictures](/sprites), click one to copy its line
- [Sprite in the reference](/reference/Sprite), every method with an example
- [Touching](/guides/touching): when sprites meet
