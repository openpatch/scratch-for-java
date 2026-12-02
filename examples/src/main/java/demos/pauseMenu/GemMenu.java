package demos.pauseMenu;

import org.openpatch.scratch.Stage;
import org.openpatch.scratch.Text;
import org.openpatch.scratch.Window;
import org.openpatch.scratch.actions.ActionListener;
import org.openpatch.scratch.actions.Actions;
import org.openpatch.scratch.ui.Button;
import org.openpatch.scratch.ui.Choice;
import org.openpatch.scratch.ui.Slider;
import org.openpatch.scratch.ui.Widget;

/**
 * The pause menu: arrow keys, a controller or the mouse choose, Enter, Space or
 * A press, left and right change a slider or choice.
 */
public class GemMenu extends Stage implements ActionListener {
  GemStage hunt; // not private: the colour choice reaches it
  private Button hurryKey;
  private boolean choosing = false;
  private double nextY = 120;

  public GemMenu(GemStage hunt) {
    this.hunt = hunt;
    Text title = new Text("Paused", 0, 180, 0);
    title.setTextSize(36);
    this.add(title);

    Button resume = new Button("Resume") {
      public void whenPressed() {
        this.getStage().close(); // the button sits on the menu
      }
    };
    Slider music = new Slider("Music", 0, 100, Window.getInstance().getMusicVolume()) {
      public void whenChanged(double value) {
        Window.getInstance().setMusicVolume(value);
      }
    };
    Slider sounds = new Slider("Sounds", 0, 100, Window.getInstance().getSoundVolume()) {
      public void whenChanged(double value) {
        Window.getInstance().setSoundVolume(value);
      }
    };
    Choice colour = new Choice("Gems", "Blue", "Green", "Red", "Yellow") {
      public void whenChanged(String option) {
        ((GemMenu) this.getStage()).hunt.setColour(option);
      }
    };
    colour.setSelected(hunt.getColour());
    this.hurryKey = new Button("") {
      public void whenPressed() {
        // the next key or controller button pressed hurries from now on
        Actions.rebind("hurry");
      }
    };
    this.place(resume);
    this.place(music);
    this.place(sounds);
    this.place(colour);
    this.place(this.hurryKey);
    resume.focus();
  }

  private void place(Widget widget) {
    widget.setWidth(320);
    widget.setPosition(0, this.nextY);
    this.nextY -= 54;
    this.add(widget);
  }

  public void run() {
    if (Actions.isRebinding()) {
      this.choosing = true;
      this.hurryKey.setLabel("Press a key or button (Esc: keep)");
    } else {
      if (this.choosing) {
        // chosen: kept for the next time the game starts
        this.choosing = false;
        Actions.saveBindings(GemHunt.GAME_ID);
      }
      this.hurryKey.setLabel("Hurry: " + Actions.getBindingName("hurry") + " (press to change)");
    }
  }

  public void whenActionPressed(String action) {
    if (action.equals("menu")) {
      this.close();
    }
  }
}
