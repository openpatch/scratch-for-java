---
name: Pause Menu
---

# Gem Hunt: controls, a pause menu and music

Collect gems with the arrow keys, WASD or a controller's left stick; hold
**Shift** (or **B**) to hurry. Press **Escape**, **P** or **Start** to pause: the
hunt stands still and shows through a menu.

In the menu the arrow keys, a controller or the mouse choose, and **Enter**,
**Space** or **A** press. The sliders set how loud the music and the sounds are,
the choice changes the gems' colour, and the last button lets you choose your own
key for hurrying. Choose one, reload this page and it is still yours: the game
saves it with `Actions.saveBindings` and loads it with `Actions.loadBindings`.

The game uses three things that make a game feel finished; the page
[Finishing a game](/guides/menus) explains each of them:

- **Actions** (`GemHunt`): what the player does has a name, and keys and
  controller buttons are bound to it, so the game asks for `"hurry"` instead of
  for Shift.
- **A pause menu** (`GemStage.whenActionPressed`): `pauseWith` puts a menu stage
  over the game, `close()` lets the game run on.
- **Widgets and music** (`GemMenu`): buttons, sliders and a choice that work
  with keyboard, mouse and controller, and music that loops on its own.

<!-- demo: pauseMenu -->
:::codebude{height="640px"}

```java GemHunt.java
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
```

```java GemStage.java
import org.openpatch.scratch.Sprite;
import org.openpatch.scratch.Stage;
import org.openpatch.scratch.Text;
import org.openpatch.scratch.actions.ActionListener;
import org.openpatch.scratch.actions.Actions;

/** Collect gems; the menu action pauses the hunt under a menu. */
public class GemStage extends Stage implements ActionListener {
  private Sprite player = new Sprite("player", "alienGreen_stand");
  private Sprite gem = new Sprite();
  private Text score = new Text();
  private Text help = new Text();
  private int gems = 0;
  private String colour = "Blue";

  public GemStage() {
    this.addBackdrop("background");
    this.addSound("handleCoins");
    this.gem.addCostume("Blue", "gemBlue");
    this.gem.addCostume("Green", "gemGreen");
    this.gem.addCostume("Red", "gemRed");
    this.gem.addCostume("Yellow", "gemYellow");
    this.player.setSize(40);
    this.gem.setSize(60);
    this.add(this.gem);
    this.add(this.player);
    this.score.setPosition(0, 200);
    this.score.setTextSize(20);
    this.add(this.score);
    this.help.setPosition(0, -215);
    this.add(this.help);
    this.placeGem();
  }

  public void run() {
    // keys give -1, 0 or 1; a stick everything between
    double speed = Actions.isPressed("hurry") ? 8 : 4;
    this.player.changeX(speed * Actions.getAxis("left", "right"));
    this.player.changeY(speed * Actions.getAxis("down", "up"));
    this.player.ifOnEdgeBounce();
    if (this.player.isTouchingSprite(this.gem)) {
      this.gems++;
      this.playSound("handleCoins");
      this.placeGem();
    }
    this.score.showText("Gems: " + this.gems);
    // the keys the player chose, or the controller's buttons while one is used
    this.help.showText("Arrows: move   " + Actions.getBindingName("hurry") + ": hurry   "
        + Actions.getBindingName("menu") + ": menu");
  }

  public void whenActionPressed(String action) {
    if (action.equals("menu")) {
      // the hunt stands still and shows through until the menu closes
      this.pauseWith(new GemMenu(this));
    }
  }

  public String getColour() {
    return this.colour;
  }

  public void setColour(String colour) {
    this.colour = colour;
    this.gem.switchCostume(colour);
  }

  private void placeGem() {
    this.gem.setPosition(this.pickRandom(-280, 280), this.pickRandom(-170, 160));
  }
}
```

```java GemMenu.java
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
```

:::

## Source Code:

- Java: https://github.com/openpatch/scratch-for-java/tree/main/examples/src/main/java/demos/pauseMenu
