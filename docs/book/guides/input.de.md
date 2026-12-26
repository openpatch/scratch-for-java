---
name: Tastatur, Maus und Controller
translationOf: 6b161da155
---

# Tastatur, Maus und Controller

Im Browser gilt: **Klicke zuerst auf die Bühne.** Erst dann bekommt sie die
Tasten.

## Tasten

Es gibt zwei Arten, nach Tasten zu fragen:

- `isKeyPressed(KeyCode.RIGHT)` in `run()` fragt: *Ist die Taste gerade
  gedrückt?* Das brauchst du zum Laufen.
- `whenKeyPressed(KeyCode key)` wird **einmal** pro Tastendruck aufgerufen. Das
  brauchst du zum Springen, Schießen oder um ein Menü zu öffnen.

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
      this.say("Hopp!", 0.5);
    }
  }
}
```

:::

Namen der Tasten: `KeyCode.A` bis `KeyCode.Z`, `KeyCode.DIGIT_0` bis `DIGIT_9`,
`LEFT`, `RIGHT`, `UP`, `DOWN`, `SPACE`, `ENTER`, `ESCAPE` und weitere. Tippe
`KeyCode.` im Editor, um alle zu sehen.

## Die Maus

| Scratch | Java |
| --- | --- |
| :scratchblock[(Maus x-Position)] :scratchblock[(Maus y-Position)] | `getMouseX()`, `getMouseY()` |
| :scratchblock[<Maustaste gedrückt?>] | `isMouseDown()` |
| :scratchblock[Wenn diese Figur angeklickt wird] | `whenClicked()` |
| :scratchblock[<wird [Mauszeiger v] berührt?>] | `isTouchingMousePointer()` |
| :scratchblock[gehe zu [Mauszeiger v]] | `goToMousePointer()` |

`whenMouseClicked(MouseCode button)` wird bei einem Klick irgendwo auf der Bühne
aufgerufen. `button` ist `MouseCode.LEFT` oder `MouseCode.RIGHT`.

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
    this.showVariable("Punkte", () -> points);
  }

  public void whenClicked() {
    this.points = this.points + 1;
    this.goToRandomPosition();
  }
}
```

:::

## Ziehen und Ablegen

Eine Figur, die man mit der Maus verschieben kann, wie mit :scratchblock[setze Ziehbarkeit auf [ziehbar v]]:

```java
public class Card extends Sprite {
  public Card() {
    this.addCostume("gemBlue");
    this.setDraggable(true);
  }

  public void whenDropped() {
    this.say("Abgelegt bei " + this.getX() + ", " + this.getY(), 1);
  }
}
```

Wer selbst ziehen will, nimmt `whenReleased()`: Es wird aufgerufen, wenn die
Maustaste losgelassen wird, mit der die Figur angeklickt wurde, auch wenn der
Mauszeiger sie inzwischen verlassen hat. `whenMouseReleased(MouseCode button)`
wird bei jedem Loslassen irgendwo auf der Bühne aufgerufen. In beiden geben
`getMouseX()` und `getMouseY()` an, wo losgelassen wurde.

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

## Kopieren und Einfügen

`setClipboard(text)` kopiert Text, den man woanders einfügen kann, und
`getClipboard()` gibt den Text, den man kopiert hat, `""` wenn keiner da ist.
Beide gibt es auf der Bühne und im Fenster. In die Antwort auf `ask` kann man
mit Strg+V (Cmd+V auf einem Mac) einfügen.

```java
public class LevelStage extends Stage {
  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.C) {
      this.setClipboard("LEVEL-7");
    } else if (key == KeyCode.V) {
      this.display("Eingefügt: " + this.getClipboard());
    }
  }
}
```

Im Browser darf eine Seite nur lesen, was man in sie einfügt: `getClipboard()`
gibt den zuletzt eingefügten Text (Strg+V oder Cmd+V) oder den, den das Spiel
kopiert hat, und kopieren klappt direkt nach einem Klick oder Tastendruck.

## Controller

Schließ einen Controller an und drücke eine Taste darauf. Dann findet das Spiel
ihn. Die Namen sind die eines Xbox-Controllers: `A`, `B`, `X`, `Y`, `DPAD_UP`,
`START`, …

```java
if (Gamepad.isButtonPressed(GamepadButton.A)) {
  this.say("A!");
}
Vector2 stick = Gamepad.getStick(GamepadStick.LEFT); // x und y von -1 bis 1
this.changeX(5 * stick.getX());
```

`whenGamepadButtonPressed(GamepadButton button)` funktioniert wie
`whenKeyPressed`, in einer Figur oder Bühne mit `implements GamepadListener`.

Die meisten Spiele brauchen das aber gar nicht. Aktionen erledigen Tastatur und
Controller auf einmal.

## Aktionen

Eine Aktion gibt etwas, das der Spieler tut, einen Namen, zum Beispiel
`"jump"`. Du ordnest ihr einmal Tasten und Controllerknöpfe zu. Danach fragt das
Spiel nur noch nach dem Namen:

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
    // -1 für links, 1 für rechts, dazwischen bei einem Stick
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

- `Actions.bind(name, …)` fügt Tasten, Maustasten, Controllerknöpfe oder
  Stickrichtungen hinzu. Jeder Aufruf ergänzt, was schon da ist.
- `Actions.isPressed("jump")` ist das `isKeyPressed` der Aktion.
- `Actions.getAxis("left", "right")` gibt eine Zahl von -1 bis 1. Ein wenig
  gedrückter Stick gibt eine kleine Zahl, und die Figur geht langsam.
- `whenActionPressed` und `whenActionReleased` werden auf der Bühne und auf
  jeder Figur mit `implements ActionListener` aufgerufen.

Sechs Aktionen gibt es schon, ohne dass du sie zuordnest: `ui_up`, `ui_down`,
`ui_left`, `ui_right` (Pfeiltasten, WASD, Steuerkreuz, linker Stick),
`ui_accept` (Enter, Leertaste, A) und `ui_back` (Escape, Rücktaste, B).
[Menüs](/guides/menus) benutzen sie.

### Spieler wählen ihre Tasten

`Actions.rebind("jump")` wartet auf die nächste Taste oder den nächsten Knopf
und ordnet sie `"jump"` zu. Eine Taste ersetzt die Tasten, ein Controllerknopf
die Knöpfe. Escape bricht ab.

`Actions.getBindingName("jump")` gibt den Namen der Taste, den du dem Spieler
zeigen kannst, zum Beispiel `"Space"`, oder `"A"`, solange er einen Controller
benutzt.

Speichere die Wahl des Spielers und lade sie beim Start des Spiels. Der Text ist
eine ID für dein Spiel, wie beim [Speichern](/guides/saving):

```java
Actions.saveBindings("org.example.jumper"); // nachdem der Spieler gewählt hat
Actions.loadBindings("org.example.jumper"); // in main, nach Actions.bind
```

Das [Pausemenü-Beispiel](/examples/pause-menu) hat ein Menü dafür.

## Weiter

- [Menüs und Pausemenüs](/guides/menus)
- [Actions](/reference/actions/Actions),
  [KeyCode](/reference/Sprite/isKeyPressed) und
  [Gamepad](/reference/gamepad/Gamepad) in der Referenz
