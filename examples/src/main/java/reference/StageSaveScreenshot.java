package reference;
import org.openpatch.scratch.*;


public class StageSaveScreenshot {
  public StageSaveScreenshot() {
    class MyStage extends Stage {
      public MyStage() {
        this.setColor(40, 40, 70);
        this.display("Press S to save a screenshot");
      }

      public void whenKeyPressed(KeyCode key) {
        if (key == KeyCode.S) {
          this.saveScreenshot("screenshots/stage.png", () -> this.display("Saved screenshots/stage.png"));
        }
      }
    }

    Window myWindow = new Window(600, 240);
    myWindow.setStage(new MyStage());
  }

  public static void main(String[] args) {
    new StageSaveScreenshot();
  }
}
