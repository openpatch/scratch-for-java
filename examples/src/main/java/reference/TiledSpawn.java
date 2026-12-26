package reference;

import org.openpatch.scratch.*;
import org.openpatch.scratch.tiled.*;

public class TiledSpawn {
  public TiledSpawn() {
    Window window = new Window(400, 240);
    window.setStage(new TiledSpawnStage());
  }

  class TiledSpawnStage extends Stage {
    TiledSpawnStage() {
      TiledMap map = new TiledMap("assets/tiled-data.tmx", this);
      map.spawn("Objects", TiledSpawnPlayer.class, TiledSpawnWall.class);
    }
  }

  // static, because spawn makes these sprites. In a file of its own a class
  // does not need it.
  static class TiledSpawnPlayer extends Sprite {
    TiledSpawnPlayer(MapObject object) {
      this.addCostume("slimeGreen");
      this.say(object.getProperty("message"));
    }
  }

  static class TiledSpawnWall extends Sprite {
    // The rectangle in Tiled supplies this sprite's hitbox.
  }

  public static void main(String[] args) {
    new TiledSpawn();
  }
}
