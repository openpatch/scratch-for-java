package reference;
import java.io.IOException;
import org.openpatch.scratch.*;

public class SnapshotOf {
  public SnapshotOf() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    myStage.usePensInWorld(1200, 480);
    Pen myPen = new Pen();
    myStage.add(myPen);
    myPen.setLayer(Layer.MAIN);
    myPen.setColor(new Color(0, 120, 255));
    myPen.setSize(30);
    myPen.setPosition(-550, -200);
    myPen.down();
    myPen.setPosition(550, 200); // far beyond what the camera shows
    myPen.up();
    Sprite mySprite = new Sprite("slime", "slimeGreen");
    myStage.add(mySprite);

    // the whole drawing, without the slime, at half its size: the camera stays where it is
    Pixels drawing = Snapshot.of(myStage)
        .area(-600, -240, 1200, 480)
        .size(600, 240)
        .layers(Layer.MAIN)
        .withoutSprites()
        .take();
    try {
      drawing.save("drawings/whole-world.png");
      myStage.display("Saved drawings/whole-world.png");
    } catch (IOException e) {
      myStage.display("Could not save: " + e.getMessage());
    }
  }

  public static void main(String[] args) {
    new SnapshotOf();
  }
}
