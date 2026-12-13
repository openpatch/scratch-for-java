package reference;
import org.openpatch.scratch.*;

public class StageUsePensInWorld {
  public StageUsePensInWorld() {
    Window myWindow = new Window(480, 360);
    Stage myStage = new Stage();
    // the trail lies on the ground of a world four times the stage: it stays there when the
    // camera follows the slime
    myStage.usePensInWorld(960, 720);
    myWindow.setStage(myStage);

    Sprite mySprite = new Sprite("slime", "slimeGreen");
    mySprite.setSize(50);
    myStage.add(mySprite);
    Pen myPen = mySprite.getPen();
    myPen.setColor(new Color(40, 90, 220));
    myPen.setSize(8);
    myPen.down();
    Camera myCamera = myStage.getCamera();
    double angle = 0;
    while (true) {
      angle += 2;
      mySprite.setPosition(Math.cos(Math.toRadians(angle)) * 400, Math.sin(Math.toRadians(angle * 2)) * 300);
      myCamera.setPosition(mySprite.getX(), mySprite.getY());
      myStage.waitSeconds(1.0 / 60);
    }
  }

  public static void main(String[] args) {
    new StageUsePensInWorld();
  }
}
