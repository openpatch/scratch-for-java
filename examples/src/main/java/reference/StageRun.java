package reference;
import org.openpatch.scratch.*;

public class StageRun {
  class CustomStage extends Stage {
    public CustomStage() {
      this.setColor(255, 0, 0);
    }

    public void run() {
      Color color = this.getColor();
      this.setColor(color.withHue(color.getHue() + 0.5));
    }
  }

  public StageRun() {
    Window myWindow = new Window(600, 240);
    myWindow.setStage(new CustomStage());
  }

  public static void main(String[] args) {
    new StageRun();
  }
}
