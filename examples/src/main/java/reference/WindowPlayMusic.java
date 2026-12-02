package reference;
import org.openpatch.scratch.*;

public class WindowPlayMusic {
  class CustomStage extends Stage {
    public CustomStage() {
      this.display("1 and 2: change the music. S: stop it.");
    }

    @Override
    public void whenKeyPressed(KeyCode keyCode) {
      Window window = Window.getInstance();
      if (keyCode == KeyCode.DIGIT_1) {
        // loops until it is stopped, also when the stage changes
        window.playMusic("jingles_NES00");
      } else if (keyCode == KeyCode.DIGIT_2) {
        // fades from the old music to the new one in 2 seconds
        window.playMusic("jingles_NES01", 2);
      } else if (keyCode == KeyCode.S && window.isMusicPlaying()) {
        window.stopMusic();
      }
    }
  }

  public WindowPlayMusic() {
    Window myWindow = new Window(600, 240);
    myWindow.setStage(new CustomStage());
  }

  public static void main(String[] args) {
    new WindowPlayMusic();
  }
}
