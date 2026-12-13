package reference;
import org.openpatch.scratch.*;


public class SpriteWhenReleased {
  public SpriteWhenReleased() {
    class Card extends Sprite {
      private boolean dragging;

      public Card() {
        this.addCostume("slime", "slimeGreen");
      }

      public void whenClicked() {
        this.dragging = true;
        this.goToFrontLayer();
      }

      public void run() {
        if (this.dragging) {
          this.goToMousePointer();
        }
      }

      // Called even if the pointer has left the sprite.
      public void whenReleased() {
        this.dragging = false;
        this.say("Dropped at " + Math.round(this.getMouseX()) + ", " + Math.round(this.getMouseY()), 1);
      }
    }

    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    myStage.add(new Card());
  }

  public static void main(String[] args) {
    new SpriteWhenReleased();
  }
}
