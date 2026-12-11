package reference;
import org.openpatch.scratch.*;

/** @example.online false */
public class PenSetErasing {
  public PenSetErasing() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    Pen myPen = new Pen();
    myStage.add(myPen);
    myPen.setColor(new Color(200, 0, 120));
    myPen.setSize(60);
    myPen.setPosition(-200, 0);
    myPen.down();
    myPen.setPosition(200, 0);
    myPen.up();

    // the same pen now wipes a path through the line
    myPen.setErasing(true);
    myPen.setSize(20);
    myPen.setPosition(-100, -100);
    myPen.down();
    myPen.setPosition(100, 100);
    myPen.up();
    while (true) {}
  }

  public static void main(String[] args) {
    new PenSetErasing();
  }
}
