package reference;
import org.openpatch.scratch.*;


public class SpriteSetDraggable {
  public SpriteSetDraggable() {
    class Card extends Sprite {
      public Card(double x) {
        this.addCostume("slime", "slimeGreen");
        this.setPosition(x, 0);
        this.setDraggable(true);
      }

      public void whenDropped() {
        if (this.getX() > 0) {
          this.say("On the right", 1);
        } else {
          this.say("On the left", 1);
        }
      }
    }

    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    myStage.add(new Card(-100));
    myStage.add(new Card(100));
  }

  public static void main(String[] args) {
    new SpriteSetDraggable();
  }
}
