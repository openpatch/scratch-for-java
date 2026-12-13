package reference;
import org.openpatch.scratch.*;


public class StageWhenMouseReleased {
  public StageWhenMouseReleased() {
    class MyStage extends Stage {
      public MyStage() {
      }

      public void whenMouseReleased(MouseCode mouseCode) {
        this.display("released at " + this.getMouseX() + ", " + this.getMouseY());
      }
    }

    Window myWindow = new Window(600, 240);
    myWindow.setStage(new MyStage());
  }

  public static void main(String[] args) {
    new StageWhenMouseReleased();
  }
}
