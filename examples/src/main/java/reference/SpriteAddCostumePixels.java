package reference;
import org.openpatch.scratch.*;

public class SpriteAddCostumePixels {
  public SpriteAddCostumePixels() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    Pen myPen = new Pen();
    myStage.add(myPen);
    myPen.setColor(new Color(220, 40, 120));
    myPen.setSize(16);
    myPen.setPosition(-40, -40);
    myPen.down();
    myPen.setPosition(40, 40);
    myPen.up();

    // the drawing becomes a costume: no file is written
    Pixels drawing = Snapshot.of(myStage).area(-50, -50, 100, 100).withoutBackdrop().take();
    myStage.eraseAll();
    Sprite picture = new Sprite();
    picture.addCostume("drawing", drawing);
    myStage.add(picture);
    while (true) {
      picture.turnRight(3);
      myStage.waitSeconds(0.02);
    }
  }

  public static void main(String[] args) {
    new SpriteAddCostumePixels();
  }
}
