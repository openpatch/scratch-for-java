package reference;
import org.openpatch.scratch.Layer;
import org.openpatch.scratch.Stage;
import org.openpatch.scratch.tiled.TiledMap;
import org.openpatch.scratch.Window;

public class TiledMapRender {
  public TiledMapRender() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    var map = new TiledMap("assets/tiled-data.tmx", myStage);
    map.showLayer("Ground", Layer.BACKGROUND);
  }

  public static void main(String[] args) {
    new TiledMapRender();
  }
}
