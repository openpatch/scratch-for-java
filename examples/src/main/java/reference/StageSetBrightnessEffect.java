package reference;
import org.openpatch.scratch.*;

public class StageSetBrightnessEffect {
  public StageSetBrightnessEffect() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    myStage.addBackdrop("forest", "background");
    // night falls slowly, then it is day again at once
    while (true) {
      myStage.setBrightnessEffect(0);
      for (int i = 0; i < 30; i++) {
        myStage.waitSeconds(0.05);
        myStage.changeBrightnessEffect(-2);
      }
      myStage.waitSeconds(1);
    }
  }

  public static void main(String[] args) {
    new StageSetBrightnessEffect();
  }
}
