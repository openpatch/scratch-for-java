package reference;
import org.openpatch.scratch.*;

public class SpriteIsMouseDownButton {
  class Slime extends Sprite {
    public Slime() {
      this.addCostume("slime", "slimeGreen");
    }

    @Override
    public void run() {
      // the left button makes it grow, the right one shrink
      if (this.isMouseDown(MouseCode.LEFT)) this.changeSize(1);
      if (this.isMouseDown(MouseCode.RIGHT)) this.changeSize(-1);
    }
  }

  public SpriteIsMouseDownButton() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    myStage.add(new Slime());
  }

  public static void main(String[] args) {
    new SpriteIsMouseDownButton();
  }
}
