package reference;
import java.io.IOException;
import org.openpatch.scratch.*;

public class PixelsSave {
  public PixelsSave() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    Pen myPen = new Pen();
    myStage.add(myPen);
    myPen.setColor(new Color(0, 120, 255));
    myPen.setSize(20);
    myPen.setPosition(-200, -50);
    myPen.down();
    myPen.setPosition(0, 80);
    myPen.setPosition(200, -50);
    myPen.up();
    try {
      Pixels.of(myStage).save("drawings/my-drawing.png");
      System.out.println("Saved drawings/my-drawing.png");
    } catch (IOException e) {
      System.out.println("Could not save the drawing: " + e.getMessage());
    }
    while (true) {}
  }

  public static void main(String[] args) {
    new PixelsSave();
  }
}
