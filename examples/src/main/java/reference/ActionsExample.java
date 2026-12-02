package reference;
import org.openpatch.scratch.*;
import org.openpatch.scratch.actions.ActionListener;
import org.openpatch.scratch.actions.Actions;
import org.openpatch.scratch.gamepad.GamepadAxis;
import org.openpatch.scratch.gamepad.GamepadButton;

public class ActionsExample {
  public ActionsExample() {
    // what the player can do, and every key and button that does it
    Actions.bind("left", KeyCode.LEFT, KeyCode.A);
    Actions.bind("left", GamepadAxis.LEFT_STICK_LEFT, GamepadAxis.RIGHT_STICK_LEFT);
    Actions.bind("right", KeyCode.RIGHT, KeyCode.D);
    Actions.bind("right", GamepadAxis.LEFT_STICK_RIGHT, GamepadAxis.RIGHT_STICK_RIGHT);
    Actions.bind("jump", KeyCode.SPACE, KeyCode.W);
    Actions.bind("jump", GamepadButton.A);
    Actions.bind("rebind", KeyCode.R);
    Actions.bind("rebind", GamepadButton.Y);
    // the player's own keys from last time, if they chose any
    Actions.loadBindings("org.openpatch.examples.actions");

    Window myWindow = new Window(480, 360);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    myStage.add(new ActionsPlayer());
  }

  public static void main(String[] args) {
    new ActionsExample();
  }
}

class ActionsPlayer extends Sprite implements ActionListener {
  boolean choosing;

  ActionsPlayer() {
    this.addCostume("player", "alienGreen_stand");
  }

  @Override
  public void run() {
    // a stick walks slowly when pushed a little, keys walk at full speed
    this.changeX(5 * Actions.getAxis("left", "right"));
    if (Actions.isRebinding()) {
      this.choosing = true;
      this.say("Press a new key or button for jump (Escape: keep it)");
    } else {
      if (this.choosing) {
        // chosen: keep it for the next time the game starts
        this.choosing = false;
        Actions.saveBindings("org.openpatch.examples.actions");
      }
      this.say("Jump: " + Actions.getBindingName("jump") + "   New jump key: "
          + Actions.getBindingName("rebind"));
    }
  }

  @Override
  public void whenActionPressed(String action) {
    if (action.equals("jump")) {
      this.changeY(40);
    } else if (action.equals("rebind")) {
      Actions.rebind("jump");
    }
  }

  @Override
  public void whenActionReleased(String action) {
    if (action.equals("jump")) {
      this.changeY(-40);
    }
  }
}
