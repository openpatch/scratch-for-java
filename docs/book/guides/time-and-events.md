---
name: Time and events
index: 30
---

# Time and events

Your code runs at two kinds of moments: **every frame**, in `run()`, and **when
something happens**, in the `when…` methods.

## Every frame: `run()`

`run()` is called about 60 times a second, for the stage and for every sprite.
It is Scratch's `forever` loop:

```java
public void run() {
  this.move(2);   // 2 steps per frame, about 120 steps per second
}
```

Each call does one frame's work and then ends. Never write `while (true)` in
`run()`: the next frame would never be drawn, and the game freezes.

## Timers instead of `wait`

A sprite cannot wait, because `run()` has to end every frame. Ask a timer
instead whether enough time has passed. Every sprite and stage has one:

:::codebude{height="440px"}

```java Blink.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new Blinker());
  window.setStage(stage);
}

class Blinker extends Sprite {
  public Blinker() {
    this.addCostume("closed", "alienGreen_stand");
    this.addCostume("open", "alienGreen_front");
  }

  public void run() {
    if (this.getTimer().every(1)) {
      this.nextCostume();
    }
  }
}
```

:::

| Timer method | is true |
| --- | --- |
| `every(1)` | once every second, false in the frames between |
| `after(3)` | from 3 seconds on |
| `during(3)` | for the first 3 seconds, then never again |
| `interval(0.5)` | half a second true, half a second false, and so on |
| `getSeconds()` | (gives the seconds since the start or the last `reset()`) |

`reset()` starts the timer again from 0. For several timers in one sprite, make
your own with `new Timer()`.

Times are in **seconds**, as in Scratch. Timers count game time, so they stop
while the game is paused.

## Things that take time

`say("Hi!", 2)`, `glide(1, 100, 0)` and `ask("Name?")` start something and return
at once. The next line does not wait. To do things one after another, remember
which step you are at in a variable:

:::codebude{height="440px"}

```java Steps.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new Guide());
  window.setStage(stage);
}

class Guide extends Sprite {
  private int step = 0;

  public Guide() {
    this.addCostume("alienPink_stand");
    this.setPosition(-150, 0);
  }

  public void run() {
    if (this.step == 0) {
      this.say("Watch this!", 1.5);
      this.step = 1;
    } else if (this.step == 1 && this.getTimer().after(1.5)) {
      this.glide(1, 150, 0);
      this.step = 2;
    } else if (this.step == 2 && !this.isGliding()) {
      this.say("Ta-da!");
      this.step = 3;
    }
  }
}
```

:::

## When something happens

Write one of these methods in a sprite or stage, and the library calls it at the
right moment:

| Scratch | Java |
| --- | --- |
| :scratchblock[when [space v] key pressed] | `whenKeyPressed(KeyCode key)` |
| :scratchblock[when this sprite clicked] | `whenClicked()` |
| :scratchblock[when I receive [message v]] | `whenIReceive(String message)` |
| :scratchblock[when backdrop switches to [night v]] | `whenBackdropSwitches(String name)` |
| :scratchblock[when I start as a clone] | `whenStartsAsClone()` |

The name and the parameter must be exactly right. Otherwise Java sees a new
method of yours, and nobody calls it. Write `@Override` on the line above: then
Java tells you when the name is wrong.

## Messages

`broadcast("start")` sends a message to the stage and every sprite on it. Their
`whenIReceive` runs at once:

:::codebude{height="440px"}

```java Party.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Party());
}

class Party extends Stage {
  public Party() {
    for (int i = 0; i < 3; i++) {
      Dancer dancer = new Dancer();
      dancer.setPosition(-150 + i * 150, -50);
      this.add(dancer);
    }
    this.display("Click the stage, then press space");
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.SPACE) {
      this.broadcast("dance");
    }
  }
}

class Dancer extends Sprite {
  public Dancer() {
    this.addCostume("bee");
  }

  public void whenIReceive(String message) {
    if (message.equals("dance")) {
      this.turnRight(30);
      this.say("Yay!", 1);
    }
  }
}
```

:::

Compare texts with `equals`, not with `==`.

Often you do not need a message. A sprite can call a method of another object
directly, like `this.getStage()`, or a method of a sprite it keeps in a variable.

## Asking a question

`ask` shows a box to type in. `isAsking()` is true until the player presses
Enter, then `getAnswer()` has the text:

:::codebude{height="440px"}

```java Hello.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new Asker());
  window.setStage(stage);
}

class Asker extends Sprite {
  private boolean asked = false;

  public Asker() {
    this.addCostume("alienBlue_stand");
  }

  public void run() {
    if (!this.asked) {
      this.ask("What is your name?");
      this.asked = true;
    } else if (!this.isAsking() && this.getAnswer() != null) {
      this.say("Hello, " + this.getAnswer() + "!");
    }
  }
}
```

:::

`Integer.parseInt(this.getAnswer())` turns the answer into a number.
[Guess the Number](/tutorials/guess-the-number) builds a game on it.

## Next

- [Keys, mouse and controllers](/guides/input)
- [Timer](/reference/Timer) in the reference
