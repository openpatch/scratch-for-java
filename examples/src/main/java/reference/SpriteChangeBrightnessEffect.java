package reference;
import org.openpatch.scratch.*;

public class SpriteChangeBrightnessEffect {
  public SpriteChangeBrightnessEffect() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    Sprite mySprite = new Sprite("slime", "slimeBlue");
    myStage.add(mySprite);
    // a hit flash: white at once, then back to the costume in small steps
    while (true) {
      mySprite.setBrightnessEffect(100);
      for (int i = 0; i < 20; i++) {
        myStage.waitSeconds(0.02);
        mySprite.changeBrightnessEffect(-5);
      }
      myStage.waitSeconds(1);
    }
  }

  public static void main(String[] args) {
    new SpriteChangeBrightnessEffect();
  }
}
