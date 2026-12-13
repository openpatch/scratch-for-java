package reference;
import org.openpatch.scratch.*;


public class StageClipboard {
  public StageClipboard() {
    class MyStage extends Stage {
      private final int seed = Random.randomInt(1000, 9999);

      public MyStage() {
        this.display("Seed " + this.seed + ". C copies it, V shows what is on the clipboard.");
      }

      public void whenKeyPressed(KeyCode key) {
        if (key == KeyCode.C) {
          this.setClipboard("SEED-" + this.seed);
          this.display("Copied SEED-" + this.seed);
        } else if (key == KeyCode.V) {
          this.display("On the clipboard: " + this.getClipboard());
        }
      }
    }

    Window myWindow = new Window(600, 240);
    myWindow.setStage(new MyStage());
  }

  public static void main(String[] args) {
    new StageClipboard();
  }
}
