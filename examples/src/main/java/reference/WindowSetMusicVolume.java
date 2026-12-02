package reference;
import org.openpatch.scratch.*;

public class WindowSetMusicVolume {
  class CustomStage extends Stage {
    public CustomStage() {
      this.addSound("hit", "jingles_HIT00");
      Window.getInstance().playMusic("jingles_NES00");
      this.display("Up/down: music volume. Left/right: sound volume. Space: a sound.");
    }

    @Override
    public void whenKeyPressed(KeyCode keyCode) {
      Window window = Window.getInstance();
      if (keyCode == KeyCode.UP) {
        window.setMusicVolume(window.getMusicVolume() + 10);
      } else if (keyCode == KeyCode.DOWN) {
        window.setMusicVolume(window.getMusicVolume() - 10);
      } else if (keyCode == KeyCode.RIGHT) {
        window.setSoundVolume(window.getSoundVolume() + 10);
      } else if (keyCode == KeyCode.LEFT) {
        window.setSoundVolume(window.getSoundVolume() - 10);
      } else if (keyCode == KeyCode.SPACE) {
        this.playSound("hit");
      }
      this.display("Music: " + window.getMusicVolume() + "  Sounds: " + window.getSoundVolume());
    }
  }

  public WindowSetMusicVolume() {
    Window myWindow = new Window(600, 240);
    myWindow.setStage(new CustomStage());
  }

  public static void main(String[] args) {
    new WindowSetMusicVolume();
  }
}
