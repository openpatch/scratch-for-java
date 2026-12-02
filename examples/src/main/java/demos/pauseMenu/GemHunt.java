package demos.pauseMenu;

import org.openpatch.scratch.KeyCode;
import org.openpatch.scratch.Window;
import org.openpatch.scratch.actions.Actions;
import org.openpatch.scratch.gamepad.GamepadAxis;
import org.openpatch.scratch.gamepad.GamepadButton;

/** The controls first, then the window: keyboard and controller do the same. */
public class GemHunt {
  /** Where the keys a player chooses are saved, as SaveData saves. */
  public static final String GAME_ID = "org.openpatch.gemhunt";

  public static void main(String[] args) {
    Actions.bind("left", KeyCode.LEFT, KeyCode.A);
    Actions.bind("left", GamepadAxis.LEFT_STICK_LEFT);
    Actions.bind("right", KeyCode.RIGHT, KeyCode.D);
    Actions.bind("right", GamepadAxis.LEFT_STICK_RIGHT);
    Actions.bind("up", KeyCode.UP, KeyCode.W);
    Actions.bind("up", GamepadAxis.LEFT_STICK_UP);
    Actions.bind("down", KeyCode.DOWN, KeyCode.S);
    Actions.bind("down", GamepadAxis.LEFT_STICK_DOWN);
    Actions.bind("hurry", KeyCode.SHIFT);
    Actions.bind("hurry", GamepadButton.B);
    Actions.bind("menu", KeyCode.ESCAPE, KeyCode.P);
    Actions.bind("menu", GamepadButton.START);
    // the keys the player chose last time, if any
    Actions.loadBindings(GAME_ID);

    Window window = new Window(640, 480);
    window.setMusicVolume(40);
    window.playMusic("jingles_NES00");
    window.setStage(new GemStage());
  }
}
