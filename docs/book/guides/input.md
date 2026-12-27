---
name: Keys, mouse and controllers
index: 40
---

# Keys, mouse and controllers

In the browser, **click the stage first**. Only then does it get the keys.

## Keys

There are two ways to ask for keys:

- `isKeyPressed(KeyCode.RIGHT)` in `run()` asks: *is the key held down right
  now?* Use it for walking.
- `whenKeyPressed(KeyCode key)` is called **once** per press. Use it for jumping,
  shooting, or opening a menu.

:::codebude{height="440px"}

```java Keys.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.addBackdrop("background");
  stage.add(new Player());
  window.setStage(stage);
}

class Player extends Sprite {
  public Player() {
    this.addCostume("alienGreen_stand");
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setY(-80);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.LEFT)) {
      this.setDirection(-90);
      this.move(4);
    }
    if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.setDirection(90);
      this.move(4);
    }
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.SPACE) {
      this.say("Hop!", 0.5);
    }
  }
}
```

:::

Key names: `KeyCode.A` to `KeyCode.Z`, `KeyCode.DIGIT_0` to `DIGIT_9`, `LEFT`,
`RIGHT`, `UP`, `DOWN`, `SPACE`, `ENTER`, `ESCAPE` and more. Type `KeyCode.` in
the editor to see them all.

## The mouse

| Scratch | Java |
| --- | --- |
| :scratchblock[(mouse x)] :scratchblock[(mouse y)] | `getMouseX()`, `getMouseY()` |
| :scratchblock[<mouse down?>] | `isMouseDown()` |
| :scratchblock[when this sprite clicked] | `whenClicked()` |
| :scratchblock[<touching [mouse-pointer v]?>] | `isTouchingMousePointer()` |
| :scratchblock[go to [mouse-pointer v]] | `goToMousePointer()` |

`whenMouseClicked(MouseCode button)` is called for a click anywhere on the stage.
`button` is `MouseCode.LEFT` or `MouseCode.RIGHT`.

:::codebude{height="440px"}

```java Catch.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.setColor(40, 40, 70);
  stage.add(new Gem());
  window.setStage(stage);
}

class Gem extends Sprite {
  private int points = 0;

  public Gem() {
    this.addCostume("gemBlue");
    this.showVariable("points", () -> points);
  }

  public void whenClicked() {
    this.points = this.points + 1;
    this.goToRandomPosition();
  }
}
```

:::

## Drag and drop

A sprite the player can move with the mouse, as with :scratchblock[set drag mode [draggable v]]:

```java
public class Card extends Sprite {
  public Card() {
    this.addCostume("gemBlue");
    this.setDraggable(true);
  }

  public void whenDropped() {
    this.say("Dropped at " + this.getX() + ", " + this.getY(), 1);
  }
}
```

For your own dragging, use `whenReleased()`: it is called when the button that
clicked the sprite is let go, even if the pointer has left it meanwhile.
`whenMouseReleased(MouseCode button)` is called for every release anywhere on
the stage. In both, `getMouseX()` and `getMouseY()` are where the button was
released.

```java
public class Tile extends Sprite {
  private boolean dragging;

  public void whenClicked() {
    this.dragging = true;
    this.goToFrontLayer();
  }

  public void run() {
    if (this.dragging) {
      this.goToMousePointer();
    }
  }

  public void whenReleased() {
    this.dragging = false;
  }
}
```

## Copy and paste

`setClipboard(text)` copies text for the player to paste somewhere else, and
`getClipboard()` gives the text the player copied, `""` if there is none. Both
are on the stage and the window. Players can also paste into the answer of
`ask` with Ctrl+V (Cmd+V on a Mac).

```java
public class LevelStage extends Stage {
  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.C) {
      this.setClipboard("LEVEL-7");
    } else if (key == KeyCode.V) {
      this.display("Pasted: " + this.getClipboard());
    }
  }
}
```

In a browser, a page may only read what the player pastes into it:
`getClipboard()` gives the text pasted last (Ctrl+V or Cmd+V) or copied by the
game, and copying works right after a click or key press.

## Game controllers

Plug in a controller and press a button, then the game finds it. The names are
those of an Xbox controller: `A`, `B`, `X`, `Y`, `DPAD_UP`, `START`, …

```java
if (Gamepad.isButtonPressed(GamepadButton.A)) {
  this.say("A!");
}
Vector2 stick = Gamepad.getStick(GamepadStick.LEFT); // x and y from -1 to 1
this.changeX(5 * stick.getX());
```

`whenGamepadButtonPressed(GamepadButton button)` works like `whenKeyPressed`, in
a sprite or stage that `implements GamepadListener`.

Most games do not need any of this, though. Actions cover keys and controllers
at once.

## Actions

An action gives a name to something the player does, like `"jump"`. You bind
keys and controller buttons to it once. The game then only asks for the name:

:::codebude{height="440px"}

```java Jumper.java
import org.openpatch.scratch.*;
import org.openpatch.scratch.actions.*;
import org.openpatch.scratch.gamepad.*;

void main() {
  Actions.bind("left", KeyCode.LEFT, KeyCode.A);
  Actions.bind("left", GamepadAxis.LEFT_STICK_LEFT);
  Actions.bind("right", KeyCode.RIGHT, KeyCode.D);
  Actions.bind("right", GamepadAxis.LEFT_STICK_RIGHT);
  Actions.bind("jump", KeyCode.SPACE, KeyCode.W);
  Actions.bind("jump", GamepadButton.A);

  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.addBackdrop("background");
  stage.add(new Jumper());
  window.setStage(stage);
}

class Jumper extends Sprite implements ActionListener {
  public Jumper() {
    this.addCostume("alienGreen_stand");
    this.setY(-80);
  }

  public void run() {
    // -1 for left, 1 for right, in between for a stick
    this.changeX(5 * Actions.getAxis("left", "right"));
  }

  public void whenActionPressed(String action) {
    if (action.equals("jump")) {
      this.changeY(60);
    }
  }

  public void whenActionReleased(String action) {
    if (action.equals("jump")) {
      this.changeY(-60);
    }
  }
}
```

:::

- `Actions.bind(name, …)` adds keys, mouse buttons, controller buttons or stick
  directions. Each call adds to what is there.
- `Actions.isPressed("jump")` is the action's `isKeyPressed`.
- `Actions.getAxis("left", "right")` gives one number from -1 to 1. A stick
  pushed a little gives a small number, so the player walks slowly.
- `whenActionPressed` and `whenActionReleased` are called on the stage and on
  every sprite that `implements ActionListener`.

Six actions are there without binding: `ui_up`, `ui_down`, `ui_left`,
`ui_right` (arrow keys, WASD, D-pad, left stick), `ui_accept` (Enter, Space, A)
and `ui_back` (Escape, Backspace, B). [Menus](/guides/menus) use them.

### Players choose their keys

`Actions.rebind("jump")` waits for the next key or button and binds it to
`"jump"`. A key replaces the keys, a controller button the buttons. Escape
cancels.

`Actions.getBindingName("jump")` gives the key to show the player, like
`"Space"`, or `"A"` while they use a controller.

Save the player's choice, and load it when the game starts. The text is an ID
for your game, like for [saving](/guides/saving):

```java
Actions.saveBindings("org.example.jumper"); // after the player chose
Actions.loadBindings("org.example.jumper"); // in main, after Actions.bind
```

The [pause menu example](/examples/pause-menu) has a menu for this.

## Next

- [Menus and pause menus](/guides/menus)
- [Actions](/reference/actions/Actions), [KeyCode](/reference/Sprite/isKeyPressed)
  and [Gamepad](/reference/gamepad/Gamepad) in the reference
