---
name: Figuren und Kostüme
translationOf: 42b8086003
---

# Figuren und Kostüme

Eine Figur (englisch *Sprite*) ist etwas, das auf der Bühne zu sehen ist. In
Scratch hat jede Figur ihre eigenen Skripte. In Java bekommt jede Art von Figur
ihre eigene Klasse.

## Eine Figurenklasse

Diese Klasse beschreibt einen Hasen. Der Konstruktor läuft einmal, wenn ein Hase
erzeugt wird. `run()` läuft immer wieder, etwa 60-mal pro Sekunde.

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

`new Bunny()` erzeugt einen Hasen, und `this.add(...)` stellt ihn auf die Bühne.
Zweimal `new` ergibt zwei Hasen. Jeder hat seine eigene Position.

**Probier es aus:** Füge einen dritten Hasen bei x: 0, y: 100 hinzu.

## Positionen

Die Mitte der Bühne ist x: 0, y: 0. Eine Bühne mit 480 × 360 reicht von x: -240
links bis 240 rechts und von y: -180 unten bis 180 oben. Wie in Scratch wächst y
nach oben.

| Scratch | Java |
| --- | --- |
| :scratchblock[gehe zu x: (0) y: (0)] | `setPosition(x, y)` |
| :scratchblock[ändere x um (10)] | `changeX(10)` |
| :scratchblock[setze y auf (0)] | `setY(0)` |
| :scratchblock[(x-Position)] | `getX()` |

## Kostüme

Eine Figur kann viele Kostüme haben. Gib jedem einen Namen und wechsle dann über
den Namen:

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

Klicke auf die Bühne und halte dann die Leertaste gedrückt.

- `addCostume("alienGreen_stand")` benutzt ein [eingebautes Bild](/sprites)
  und dessen Namen.
- `addCostume("stand", "alienGreen_stand")` gibt dem Kostüm einen eigenen
  Namen.
- `nextCostume()` wechselt zum nächsten Kostüm, wie in Scratch.

### Eigene Bilder

Gib einen Dateipfad statt eines eingebauten Namens an. Alles mit einer
Dateiendung wie `.png` ist eine Datei:

```java
this.addCostume("hero", "assets/hero.png");
```

Probiere es mit der Anleitung für [eigene Bilder, Klänge und Schriften](/guides/assets) aus.

Lege die Datei in Studio in den Ordner `assets` des Projekts. Zeichne eigene
Kostüme **nach rechts schauend**: Eine Figur mit Richtung 90 schaut nach rechts,
wie in Scratch. So bewegt `move` sie in die Richtung, in die sie schaut.

Kostenlose Bilder: [Kenney](https://kenney.nl/assets),
[OpenGameArt](https://opengameart.org). Kostenlose Programme zum Zeichnen:
[Aseprite](https://www.aseprite.org) für Pixel-Art,
[Inkscape](https://inkscape.org) und [GIMP](https://www.gimp.org).

## Animationen

Eine Animation ist eine Reihe von Kostümen, die von selbst wechseln. Eingebaute
Bilder, die zusammengehören, sind nummeriert, zum Beispiel `alienGreen_walk1`
und `alienGreen_walk2`. `%d` steht für die Nummer:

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

- `addAnimation("walk", "alienGreen_walk%d", 2)` fügt `alienGreen_walk1` und
  `alienGreen_walk2` hinzu.
- `setAnimationInterval(0.15)` zeigt jedes Bild 0,15 Sekunden lang.
- `playAnimation("walk")` in `run()` hält die Animation am Laufen.

## Größe und Richtung

| Scratch | Java |
| --- | --- |
| :scratchblock[setze Größe auf (50)] | `setSize(50)` |
| :scratchblock[setze Richtung auf (90) Grad] | `setDirection(90)` |
| :scratchblock[drehe dich @turnRight um (15) Grad] | `turnRight(15)` |
| :scratchblock[drehe dich zu [Mauszeiger v]] | `pointTowardsMousePointer()` |
| :scratchblock[setze Drehtyp auf [links-rechts v]] | `setRotationStyle(RotationStyle.LEFT_RIGHT)` |

Bewege die Maus über die Bühne:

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

`RotationStyle.LEFT_RIGHT` dreht die Figur nur nach links oder rechts. So steht
eine laufende Figur nie auf dem Kopf. `RotationStyle.DONT` dreht sie gar nicht.

## Vorne und hinten

Figuren, die später hinzugefügt werden, sind vorne. So änderst du das:

- `goToFrontLayer()` und `goToBackLayer()`, wie in Scratch,
- `goLayersForwards(1)` und `goLayersBackwards(1)`.

Eine Bühne hat außerdem vier große Ebenen: `Layer.BACKGROUND`, `Layer.MAIN` (wo
die Figuren sind), `Layer.FOREGROUND` und `Layer.UI`. `setLayer(Layer.UI)` hält
eine Figur über allem, etwa für den Punktestand oder eine Herzanzeige.

In einem Spiel, das von oben gezeigt wird, soll eine Figur weiter unten vor einer
Figur weiter oben stehen. Rufe einmal `this.sortByY()` im Konstruktor der Bühne
auf. Dann sortiert die Bühne ihre Figuren in jedem Bild nach ihrer y-Position.

## Verstecken

`hide()` und `show()` funktionieren wie in Scratch. Eine versteckte Figur führt
ihr `run()` weiter aus, berührt aber nichts.

Um eine Figur für immer von der Bühne zu nehmen, benutze `remove()`.

## Viele Figuren derselben Art

Dafür brauchst du keine Klone. Erzeuge Objekte mit `new` in einer Schleife:

```java
for (int i = 0; i < 5; i++) {
  Coin coin = new Coin();
  coin.setPosition(-200 + i * 100, 0);
  this.add(coin);
}
```

Klone gibt es auch, siehe [Klone](/coming-from-scratch/differences#klone).

## Figuren auf der Bühne finden

Die Bühne kennt jede Figur auf ihr. Frag sie mit einer Klasse:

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
    this.showVariable("Fische", () -> fish);
    this.display("Leertaste: umdrehen, F: noch ein Fisch, C: alle fangen");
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

Warum steht `goToRandomPosition()` in `whenAddedToStage()`? Erst wenn die
Figur auf der Bühne ist, kennt sie die Grenzen für die Zufallsposition.

| Methode | Gibt dir |
| --- | --- |
| `find(Fish.class)` | eine Liste aller Fische, die du mit einer `for`-Schleife durchgehst |
| `count(Fish.class)` | wie viele Fische es gibt |
| `getAll()` | eine Liste aller Figuren |
| `remove(Fish.class)` | entfernt alle Fische |
| `removeAll()` | entfernt alles von der Bühne |

Eine Figur fragt ihre Bühne genauso: `this.getStage().count(Fish.class)`.

## Figuren, die sich kennen

Oft braucht eine Figur eine andere: Eine Biene jagt den Hasen, eine Karotte
meldet der Bühne, dass sie gefressen wurde. Dafür gibt es drei Wege.

**Im Konstruktor übergeben.** Die Biene bekommt den Hasen, wenn sie erzeugt wird,
und merkt ihn sich in einem :t[Attribut]{#field}.

**Die Bühne fragen.** `getStage()` gibt dir die Bühne, auf der die Figur steht.
Um eine Methode deiner eigenen Bühnenklasse aufzurufen, sagst du Java, welche
Klasse sie hat: `(Garden) this.getStage()`. Das heißt *Cast* (Typumwandlung).

**Eine [Nachricht](/guides/time-and-events#nachrichten) senden.** Das passt am
besten, wenn viele Figuren reagieren sollen und es dem Absender egal ist, wer.

Die ersten beiden in einem Programm. Bewege den Hasen mit der Maus:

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
    this.showVariable("Punkte", () -> points);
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
**`getStage()` ist im Konstruktor `null`.** Eine Figur steht erst auf einer
Bühne, wenn `add` sie dorthin stellt. Benutze `getStage()` in `run()` und in den
`when…`-Methoden.
:::

## Weiter

- [Alle eingebauten Bilder](/sprites): Klicke auf eines, um seine Zeile zu
  kopieren
- [Sprite in der Referenz](/reference/Sprite): jede Methode mit einem Beispiel
- [Berühren](/guides/touching): wenn sich Figuren treffen
