---
name: Zeichnen
translationOf: fc92f57094
---

# Zeichnen

Es gibt drei Arten zu zeichnen: mit dem **Stift**, der eine Linie hinterlässt,
wo eine Figur sich bewegt, mit **Abdrücken**, die das Bild einer Figur auf die
Bühne kopieren, und mit **Zeichenfiguren**, die sich in jedem Bild neu
zeichnen.

## Der Stift

Jede Figur hat einen Stift, der ihr folgt. Setz ihn ab, und die Figur zeichnet,
während sie sich bewegt:

:::codebude{height="440px"}

```java Spiral.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new Painter());
  window.setStage(stage);
}

class Painter extends Sprite {
  private double step = 1;

  public Painter() {
    this.addCostume("fishGreen");
    this.setSize(30);
    this.getPen().setSize(3);
    this.getPen().down();
  }

  public void run() {
    this.getPen().changeColor(0.5);
    this.move(this.step);
    this.turnRight(15);
    this.step = this.step + 0.05;
    if (this.step > 20) {
      this.getPen().eraseAll();
      this.setPosition(0, 0);
      this.step = 1;
    }
  }
}
```

:::

| Scratch | Java |
| --- | --- |
| :scratchblock[schalte Stift ein] :scratchblock[schalte Stift aus] | `getPen().down()`, `getPen().up()` |
| :scratchblock[setze Stiftfarbe auf [#ff0000]] | `getPen().setColor(255, 0, 0)` (Rot, Grün, Blau) |
| :scratchblock[ändere Stift (Farbe v) um (10)] | `getPen().changeColor(10)` |
| :scratchblock[setze Stiftdicke auf (4)] | `getPen().setSize(4)` |
| :scratchblock[lösche alles] | `getPen().eraseAll()` oder `eraseAll()` auf der Bühne |

Die Linien liegen hinter den Figuren.

## Abdrücke

`stamp()` hinterlässt eine Kopie des Bildes der Figur, wo sie gerade ist, wie
der Block „hinterlasse Abdruck“ in Scratch. Klicke, um einen Stern an der Maus
abzudrücken:

:::codebude{height="440px"}

```java Stamps.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.setColor(20, 20, 50);
  stage.add(new Stamper());
  window.setStage(stage);
}

class Stamper extends Sprite {
  public Stamper() {
    this.addCostume("star");
  }

  public void run() {
    this.goToMousePointer();
  }

  public void whenMouseClicked(MouseCode button) {
    this.setSize(Random.random(20, 80));
    this.stamp();
  }
}
```

:::

Abdrücke kosten wenig. Eine Wand aus 100 Ziegeln kann eine einzige Figur sein,
die sich 100-mal abdrückt.

## Figuren, die sich selbst zeichnen

Eine `DrawingSprite` hat statt Kostümen eine Methode `draw`. Sie wird in jedem
Bild aufgerufen und zeichnet Formen und Bilder um die Position der Figur:

:::codebude{height="440px"}

```java Bars.java
import org.openpatch.scratch.*;
import org.openpatch.scratch.drawing.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new HealthBar());
  window.setStage(stage);
}

class HealthBar extends DrawingSprite {
  private double health = 100;

  public void run() {
    this.health = this.health - 0.3;
    if (this.health < 0) {
      this.health = 100;
    }
  }

  public void draw(Drawing drawing) {
    drawing.rectangle(0, 0, 204, 24, new Color(40, 40, 40));
    double width = 2 * this.health;
    drawing.rectangle(-100 + width / 2, 0, width, 20, new Color(200, 40, 40));
    drawing.image("hudHeart_full", -125, 0);
  }
}
```

:::

- `rectangle(x, y, width, height, color)`: x und y sind die Mitte des
  Rechtecks.
- `polygon(xs, ys, color)` füllt eine Form durch die Ecken.
- `image(name, x, y)` zeichnet ein eingebautes Bild oder eine Datei.

Position, Größe, Richtung und Ebene der Figur gelten für alles. Eine
Zeichenfigur hat keine Hitbox, bis du ihr mit `setHitbox` eine gibst.

## Weiter

- [Effekte](/guides/effects): Farben, Durchsichtigkeit und Shader
- [Beispiel „Custom drawing“](/examples/custom-drawing): eine Straße in 3D und
  eine Pixelschrift
- [Pen](/reference/Pen) und [DrawingSprite](/reference/drawing/DrawingSprite) in
  der Referenz
