package reference;
import org.openpatch.scratch.*;


public class SpriteWhenClickedButton {
  public SpriteWhenClickedButton() {
    class Lamp extends Sprite {
      public Lamp() {
        this.addCostume("slime", "slimeGreen");
      }

      // The left button switches the lamp on, the right one only asks.
      public void whenClicked(MouseCode button) {
        if (button == MouseCode.LEFT) {
          this.setBrightnessEffect(60);
        } else if (button == MouseCode.RIGHT) {
          this.say("Left click to switch me on", 1);
        }
      }

      // Called once for each button that clicked the lamp.
      public void whenReleased(MouseCode button) {
        if (button == MouseCode.LEFT) {
          this.setBrightnessEffect(0);
        }
      }
    }

    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    myStage.add(new Lamp());
  }

  public static void main(String[] args) {
    new SpriteWhenClickedButton();
  }
}
