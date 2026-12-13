package reference;
import org.openpatch.scratch.*;

public class StageIsMouseDownButton {
  public StageIsMouseDownButton() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    while (true) {
      myStage.display("Left: " + myStage.isMouseDown(MouseCode.LEFT) + ", right: " + myStage.isMouseDown(MouseCode.RIGHT));
    }
  }

  public static void main(String[] args) {
    new StageIsMouseDownButton();
  }
}
