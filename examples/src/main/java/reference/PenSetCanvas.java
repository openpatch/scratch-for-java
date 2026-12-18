package reference;
import org.openpatch.scratch.*;

public class PenSetCanvas {
  public PenSetCanvas() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);

    // paint and ink on canvases of their own: ink was named second, so it lies on top
    Pen paint = new Pen();
    myStage.add(paint);
    paint.setLayer(Layer.MAIN);
    paint.setCanvas("paint");
    Pen ink = new Pen();
    myStage.add(ink);
    ink.setLayer(Layer.MAIN);
    ink.setCanvas("ink");

    ink.setColor(new Color(0, 0, 0));
    ink.setSize(4);
    ink.setPosition(-200, 0);
    ink.down();
    ink.setPosition(200, 0);
    ink.up();

    paint.setColor(new Color(240, 120, 0));
    paint.setSize(60);
    paint.setPosition(-150, 0);
    paint.down();
    paint.setPosition(150, 0);
    paint.up();

    // wiping the paint leaves the ink
    paint.setErasing(true);
    paint.setSize(30);
    paint.setPosition(0, -60);
    paint.down();
    paint.setPosition(0, 60);
    paint.up();
    myStage.display("The ink line stays above the paint and through the wiped stripe");
  }

  public static void main(String[] args) {
    new PenSetCanvas();
  }
}
