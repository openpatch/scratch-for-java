package reference;
import org.openpatch.scratch.*;

public class WindowSetFullScreen {
  class CustomStage extends Stage {
    public CustomStage() {
      this.display("Press F to switch between full screen and a window.");
    }

    @Override
    public void whenKeyPressed(KeyCode keyCode) {
      if (keyCode == KeyCode.F) {
        Window window = Window.getInstance();
        window.setFullScreen(!window.isFullScreen());
      }
    }
  }

  public WindowSetFullScreen() {
    Window myWindow = new Window();
    myWindow.setStage(new CustomStage());
  }

  public static void main(String[] args) {
    new WindowSetFullScreen();
  }
}
