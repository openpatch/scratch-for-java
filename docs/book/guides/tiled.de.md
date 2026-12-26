---
name: Karten mit Tiled
translationOf: 50d1f1d0d6
---

# Karten mit Tiled

[Tiled](https://www.mapeditor.org) ist ein kostenloser Editor für Spielkarten. Du
malst ein Level aus kleinen quadratischen Bildern, den **Kacheln** (englisch
*tiles*), und markierst Orte mit **Objekten**: Wände, Wasser, wo der Spieler
startet. Scratch for Java zeigt die Karte und macht aus den Objekten Figuren.

## Eine Karte in Tiled

Eine Karte hat Ebenen, wie ein Zeichenprogramm:

- **Kachelebenen** sind, was man sieht: den Boden, Wände, Bäume.
- **Objektebenen** enthalten unsichtbare Formen mit einem Namen und einer
  **Klasse** (in älteren Tiled-Versionen „Typ“), zum Beispiel `Wall` oder
  `Player`.

Speichere die Karte als `.tmx` in deinem Projekt, neben den Kachelbildern, die
sie benutzt.

## Die Karte zeigen

Die Karte unten hat die Kachelebenen `Floor`, `FloorObjects` und `Walls`, eine
Objektebene `Objects` mit Wänden und Wasser und eine Objektebene `Start` mit
einem Objekt, wo der Spieler startet. Benutze die Pfeiltasten:

:::codebude{height="480px"}

::file{path="Level1.tmx" src="/examples/tiled/Level1.tmx"}
::file{path="assets/TilesetField.png" src="/examples/tiled/assets/TilesetField.png"}
::file{path="assets/TilesetFloor.png" src="/examples/tiled/assets/TilesetFloor.png"}
::file{path="assets/TilesetWater.png" src="/examples/tiled/assets/TilesetWater.png"}

```java Map.java
import org.openpatch.scratch.*;
import org.openpatch.scratch.tiled.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Level());
}

class Level extends Stage {
  private Player player;

  public Level() {
    TiledMap map = new TiledMap("Level1.tmx", this);
    map.showLayer("Floor", Layer.BACKGROUND);
    map.showLayer("FloorObjects", Layer.BACKGROUND);
    map.showLayer("Walls", Layer.BACKGROUND);

    // jedes Objekt der Klasse Wall oder Water wird zu dieser Figur
    map.spawn("Objects", Wall.class, Water.class);

    MapObject start = map.getObjectsFromLayer("Start")[0];
    this.player = new Player();
    this.player.setPosition(start.x, start.y);
    this.add(this.player);
  }

  public void run() {
    this.getCamera().setPosition(this.player.getX(), this.player.getY());
  }
}

// static, weil spawn diese Figuren erzeugt
static class Wall extends Sprite {
}

static class Water extends Sprite {
}

class Player extends Sprite {
  public Player() {
    this.addCostume("alienGreen_stand");
    this.setSize(30);
  }

  public void run() {
    double x = this.getX();
    double y = this.getY();
    if (this.isKeyPressed(KeyCode.LEFT)) this.changeX(-3);
    if (this.isKeyPressed(KeyCode.RIGHT)) this.changeX(3);
    if (this.isKeyPressed(KeyCode.UP)) this.changeY(3);
    if (this.isKeyPressed(KeyCode.DOWN)) this.changeY(-3);
    // Wände und Wasser halten den Spieler auf: zurück
    if (this.isTouchingSprite(Wall.class) || this.isTouchingSprite(Water.class)) {
      this.setPosition(x, y);
    }
  }
}
```

:::

- `new TiledMap("Level1.tmx", this)` lädt die Karte für diese Bühne.
- `showLayer("Floor", Layer.BACKGROUND)` zeichnet eine Kachelebene hinter den
  Figuren. Nimm `Layer.FOREGROUND` für Baumkronen, unter denen der Spieler
  durchläuft.
- `spawn("Objects", Wall.class, Water.class)` erzeugt eine Figur für jedes
  Objekt, dessen Klasse `Wall` oder `Water` ist. Eine Figur aus einem Rechteck
  bekommt das Rechteck als Hitbox. Wände brauchen also kein Kostüm.
- `getObjectsFromLayer("Start")` gibt dir die Objekte selbst. `x` und `y` sind
  schon Positionen auf der Bühne.

Schalte mit F12 den Debug-Modus ein, um die Hitboxen der Wände zu sehen.

## Eigenschaften

In Tiled kannst du einer Karte oder einem Objekt eigene Eigenschaften geben, zum
Beispiel den Namen des nächsten Levels. Lies sie mit `getProperty("next")`,
`getPropertyInt("coins")` und `getPropertyBoolean("locked")`, auf der Karte oder
auf einem `MapObject`.

Auch eine erzeugte Figur kann die Eigenschaften ihres Objekts lesen. Gib ihrer
Klasse einen Konstruktor, der das `MapObject` bekommt:

```java
import org.openpatch.scratch.*;
import org.openpatch.scratch.tiled.*;

class Door extends Sprite {
  private String next;

  public Door(MapObject object) {
    this.next = object.getProperty("next");
  }
}
```

## Weiter

- [Tiled-Beispiel](/examples/tiled): zwei Level, Gegenstände, Gegner und
  Speichern
- [TiledMap](/reference/tiled/TiledMap) in der Referenz
