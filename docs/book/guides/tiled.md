---
name: Maps with Tiled
index: 120
---

# Maps with Tiled

[Tiled](https://www.mapeditor.org) is a free editor for game maps. You paint a
level from small square pictures, the **tiles**, and mark places with
**objects**: walls, water, where the player starts. Scratch for Java shows the
map and turns the objects into sprites.

## A map in Tiled

A map has layers, like a drawing program:

- **Tile layers** are what you see: the floor, walls, trees.
- **Object layers** hold invisible shapes with a name and a **class** (called
  "type" in older Tiled versions), like `Wall` or `Player`.

Save the map as `.tmx` in your project, next to the tileset pictures it uses.

## Showing the map

The map below has the tile layers `Floor`, `FloorObjects` and `Walls`, an object
layer `Objects` with walls and water, and an object layer `Start` with one
object, where the player starts. Use the arrow keys:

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

    // every object of the class Wall or Water becomes that sprite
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

// static, because spawn makes these sprites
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
    // walls and water stop the player: go back
    if (this.isTouchingSprite(Wall.class) || this.isTouchingSprite(Water.class)) {
      this.setPosition(x, y);
    }
  }
}
```

:::

- `new TiledMap("Level1.tmx", this)` loads the map for this stage.
- `showLayer("Floor", Layer.BACKGROUND)` draws a tile layer behind the sprites.
  Use `Layer.FOREGROUND` for treetops the player walks under.
- `spawn("Objects", Wall.class, Water.class)` makes a sprite for every object
  whose class is `Wall` or `Water`. A sprite made from a rectangle gets the
  rectangle as its hitbox, so walls need no costume.
- `getObjectsFromLayer("Start")` gives you the objects themselves. `x` and `y`
  are already stage positions.

Turn on debug mode with F12 to see the walls' hitboxes.

## Properties

In Tiled you can give a map or an object your own properties, like the name of
the next level. Read them with `getProperty("next")`, `getPropertyInt("coins")`
and `getPropertyBoolean("locked")`, on the map or on a `MapObject`.

A spawned sprite can read its object's properties too. Give its class a
constructor that takes the `MapObject`:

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

## Next

- [Tiled example](/examples/tiled): two levels, items, enemies and saving
- [TiledMap](/reference/tiled/TiledMap) in the reference
