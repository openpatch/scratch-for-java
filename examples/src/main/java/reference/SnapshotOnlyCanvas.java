package reference;
import org.openpatch.scratch.*;

public class SnapshotOnlyCanvas {
  public SnapshotOnlyCanvas() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    Pen hints = new Pen();
    myStage.add(hints);
    hints.setCanvas("hints");
    hints.setColor(new Color(200, 200, 200));
    hints.setSize(80);
    hints.setPosition(0, 0);
    hints.down();
    hints.up();
    Pen drawing = new Pen();
    myStage.add(drawing);
    drawing.setCanvas("drawing");
    drawing.setColor(new Color(220, 0, 80));
    drawing.setSize(10);
    drawing.setPosition(-100, -50);
    drawing.down();
    drawing.setPosition(100, 50);
    drawing.up();

    // the drawing alone: transparent where nothing is drawn
    Pixels onlyDrawing = Snapshot.of(myStage).onlyCanvas("drawing").take();
    // everything but the hints, and no stage colour behind it
    Pixels withoutHints = Snapshot.of(myStage).withoutCanvas("hints").withoutBackdrop().take();
    myStage.display("centre: " + onlyDrawing.getColor(300, 120) + " / beside: alpha "
        + withoutHints.getColor(300, 160).getAlpha());
  }

  public static void main(String[] args) {
    new SnapshotOnlyCanvas();
  }
}
