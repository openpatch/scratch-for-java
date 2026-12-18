package reference;
import org.openpatch.scratch.*;
import org.openpatch.scratch.ui.*;

public class UiExample {
  public UiExample() {
    Window window = new Window(480, 360);
    Stage settings = new Stage();
    settings.setColor(new Color(60, 90, 140));
    settings.addSound("metalClick");

    // arrow keys, WASD, a controller or the mouse move the focus; Enter, Space or A press
    Slider music = new Slider("Music", 0, 100, window.getMusicVolume()) {
      @Override
      public void whenChanged(double value) {
        Window.getInstance().setMusicVolume(value);
      }

      @Override
      public void whenChangeFinished(double value) {
        settings.playSound("metalClick"); // once the player lets go, not at every step
      }
    };
    music.setPosition(0, 100);
    Toggle full = new Toggle("Fullscreen", window.isFullScreen()) {
      @Override
      public void whenChanged(boolean on) {
        Window.getInstance().setFullScreen(on);
      }
    };
    full.setPosition(0, 40);
    Choice level = new Choice("Difficulty", "Easy", "Normal", "Hard");
    level.setPosition(0, -20);
    Button done = new Button("Done") {
      @Override
      public void whenPressed() {
        this.setLabel("Saved: " + level.getSelected());
      }
    };
    done.setPosition(0, -100);

    settings.add(music);
    settings.add(full);
    settings.add(level);
    settings.add(done);
    music.focus();
    window.setStage(settings);
    window.playMusic("jingles_NES00");
  }

  public static void main(String[] args) {
    new UiExample();
  }
}
