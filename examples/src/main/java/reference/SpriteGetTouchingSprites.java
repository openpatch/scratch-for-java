package reference;
import org.openpatch.scratch.*;


public class SpriteGetTouchingSprites {
  public SpriteGetTouchingSprites() {
    class Coin extends Sprite {
      public Coin() {
        this.addCostume("coin", "coinGold");
      }

      // It needs a stage to know where it can go.
      public void whenAddedToStage() {
        this.goToRandomPosition();
      }
    }

    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    for (int i = 0; i < 12; i++) {
      myStage.add(new Coin());
    }

    Sprite player = new Sprite("player", "slimeGreen");
    player.setSize(200);
    myStage.add(player);

    // Every coin the player is on at once, which a big player may well be
    // several of.
    while (true) {
      player.goToMousePointer();
      player.say("touching " + player.getTouchingSprites(Coin.class).size() + " coins");
      myStage.waitSeconds(0.02);
    }
  }

  public static void main(String[] args) {
    new SpriteGetTouchingSprites();
  }
}
