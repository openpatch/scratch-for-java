package reference;
import org.openpatch.scratch.*;

/** @example.online false */
public class WindowUsePenResolution {
  public WindowUsePenResolution() {
    // pen lines keep two pixels per stage pixel: sharp on a screen twice the stage's size
    Window.usePenResolution(2);
    Window myWindow = new Window(480, 360);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    Pen myPen = new Pen();
    myStage.add(myPen);
    myPen.setColor(new Color(40, 90, 220));
    myPen.setSize(6);
    myPen.down();
    for (int i = 0; i < 360; i += 5) {
      myPen.setPosition(Math.cos(Math.toRadians(i)) * 150, Math.sin(Math.toRadians(i * 3)) * 120);
    }
    myPen.up();
    myStage.display("Pen pixels per stage pixel: " + Window.getPenResolution());
    while (true) {}
  }

  public static void main(String[] args) {
    new WindowUsePenResolution();
  }
}
