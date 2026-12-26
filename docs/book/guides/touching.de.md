---
name: Berühren
translationOf: 8412210c3b
---

# Berühren

Die meisten Spiele müssen wissen, wann sich zwei Dinge treffen: der Spieler und
eine Münze, ein Schuss und ein Gegner, ein Ball und der Rand.

## Eine andere Figur berühren

Frag mit der Klasse der anderen Figur. Sammle die Edelsteine mit den
Pfeiltasten ein:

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
    this.showVariable("Edelsteine", () -> gems);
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

- `isTouchingSprite(Gem.class)` fragt: Berührt sie **irgendeinen** Edelstein?
- `getTouchingSprite(Gem.class)` gibt dir **den** Edelstein, den sie berührt,
  oder `null`. Dann kannst du ihn bewegen, verstecken oder mit `remove()`
  entfernen.
- `isTouchingSprite(otherSprite)` fragt nach einer bestimmten Figur.
- `getTouchingSprites(Gem.class)` gibt alle als Liste.

:::alert{warn}
**`run()` fragt 60-mal pro Sekunde.** Solange der Spieler einen Edelstein
berührt, ist die Frage in jedem Bild wahr. Sorg dafür, dass die Berührung
aufhört: Bewege den Edelstein weg, versteck oder entferne ihn. Sonst zählt eine
Berührung viele Male.
:::

## Rand und Farben

| Scratch | Java |
| --- | --- |
| :scratchblock[<wird [Rand v] berührt?>] | `isTouchingEdge()` |
| :scratchblock[pralle vom Rand ab] | `ifOnEdgeBounce()` |
| :scratchblock[<wird Farbe [#ff0000] berührt?>] | `isTouchingColor(new Color(255, 0, 0))` |
| :scratchblock[<Farbe [#ff0000] berührt [#0000ff]?>] | `isColorTouchingColor(a, b)` |
| :scratchblock[(Entfernung von [Sprite1 v])] | `distanceToSprite(other)` |

## Hitboxen

Eine Figur berührt mit ihrer **Hitbox**: normalerweise dem Rechteck um die
sichtbaren Pixel ihres Kostüms. Versteckte Figuren berühren nichts.

Schalte den **Debug-Modus** ein, um die Hitboxen zu sehen: Drücke F12 oder rufe
`Window.getInstance().setDebug(true)` auf. Probier es hier:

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
      this.say("Autsch!");
    } else {
      this.say("");
    }
  }
}
```

:::

Wenn das Rechteck zu groß ist, gib der Figur mit `setHitbox` eine kleinere
Hitbox. Sie wird in Pixeln des Kostüms gemessen, von der linken oberen Ecke aus:

```java
this.setHitbox(new Rectangle(10, 20, 60, 40)); // x, y, Breite, Höhe
```

`Circle`, `Ellipse`, `Triangle` und `Polygon` gehen auch.

## Weiter

- [Beispiel „Sensing“](/examples/sensing): die Maus und eigene Hitboxen
- [isTouchingSprite](/reference/Sprite/isTouchingSprite) in der Referenz
