package reference;
import org.openpatch.scratch.*;

public class SpriteSetBrightnessEffect {
  public SpriteSetBrightnessEffect() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    Sprite mySprite = new Sprite("slime", "slimeBlue");
    myStage.add(mySprite);
    // -100 is a black silhouette, 0 the costume as drawn, 100 a white silhouette
    while (true) {
      mySprite.setBrightnessEffect(-100);
      myStage.waitSeconds(1);
      mySprite.setBrightnessEffect(0);
      myStage.waitSeconds(1);
      mySprite.setBrightnessEffect(100);
      myStage.waitSeconds(1);
    }
  }

  public static void main(String[] args) {
    new SpriteSetBrightnessEffect();
  }
}
