---
name: Bühnen und das Fenster
translationOf: 4995478528
---

# Bühnen und das Fenster

Das Fenster ist, was die Spieler sehen. Die Bühne ist, was darin gezeigt wird:
ein Bühnenbild, Figuren und Texte. Ein Spiel hat meist mehrere Bühnen, zum
Beispiel einen Titelbildschirm, Level und einen „Game Over“-Bildschirm.

## Das Fenster

```java
Window window = new Window(480, 360);
window.setStage(new Level());
```

`new Window(480, 360)` öffnet ein Fenster, 480 Pixel breit und 360 hoch. Das ist
das Erste, was ein Programm in `main` tut. Es gibt nur ein Fenster. Überall sonst
bekommst du es mit `Window.getInstance()`.

## Bühnenbilder

Eine Bühne zeigt ein Bühnenbild oder eine Farbe:

```java
this.addBackdrop("background");            // ein eingebautes Bild
this.addBackdrop("sky", "assets/sky.png"); // deine eigene Datei, mit Namen
this.setColor(30, 30, 60);                 // Rot, Grün, Blau von 0 bis 255
```

`switchBackdrop("sky")`, `nextBackdrop()` und `previousBackdrop()` funktionieren
wie in Scratch.

## Bühnen wechseln

Jede Bühne ist eine eigene Klasse. `setStage` wechselt sofort zu einer anderen.
`transitionToStage` blendet über oder schiebt die neue Bühne herein:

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
    this.display("Leertaste: Start");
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
    this.display("Escape: zurück");
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.ESCAPE) {
      Window.getInstance().transitionToStage(() -> new Title(), Transition.SLIDE_RIGHT, 1);
    }
  }
}
```

:::

Klicke auf die Bühne und drücke dann die Leertaste.

- `transitionToStage(new Level(), 1)` blendet in 1 Sekunde zur neuen Bühne über.
- `transitionToStage(() -> new Title(), Transition.SLIDE_RIGHT, 1)` bestimmt,
  wie: `SLIDE_LEFT`, `SLIDE_RIGHT`, `SLIDE_UP`, `SLIDE_DOWN`, `FADE` oder
  `CROSSFADE`. `() -> new Title()` heißt „erzeuge eine neue Titelbühne, wenn es
  so weit ist“.
- `new Title()` erzeugt eine frische Bühne. Um zur selben Bühne zurückzukehren,
  wie sie war, speichere sie in einer Variablen und übergib die.

## Die Skripte der Bühne

Eine Bühne hat auch `run()` und die `when…`-Methoden, wie eine Figur. Schreib
dort hinein, was zum ganzen Level gehört: einen Countdown, neue Gegner, den
Punktestand.

## Die Kamera

Ein Level kann größer als das Fenster sein. Die Kamera bestimmt, welchen Teil du
siehst. Benutze die Pfeiltasten:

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

`getCamera().setPosition(x, y)` rückt diesen Punkt in die Mitte des Fensters.
Das Ufo bleibt immer in der Mitte, und die Sterne ziehen vorbei.

- `getCamera().setZoom(200)` zeigt alles doppelt so groß.
- Figuren auf `Layer.UI` bewegen sich nicht mit der Kamera. Nimm diese Ebene für
  den Punktestand.
- `getMouseX()` und `getMouseY()` berücksichtigen die Kamera schon.

## Weiter

- [Zeit und Ereignisse](/guides/time-and-events): das `run()` der Bühne und
  Nachrichten
- [Pixel-Art und Vollbild](/guides/pixel-art): Fenstergrößen und Skalierung
- [Stage](/reference/Stage), [Window](/reference/Window) und
  [Camera](/reference/Camera) in der Referenz
