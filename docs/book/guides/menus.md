---
name: Menus and pause menus
index: 100
---

# Menus and pause menus

Buttons, switches, sliders and choices are ready-made sprites. Players can use
them with the mouse, the keyboard or a controller. You only say what each one
does.

## A settings menu

Click the stage. Then use the mouse, or the arrow keys and Enter:

:::codebude{height="440px"}

```java Settings.java
import org.openpatch.scratch.*;
import org.openpatch.scratch.ui.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Settings());
}

class Settings extends Stage {
  public Settings() {
    this.setColor(30, 30, 60);

    Slider music = new Slider("Music", 0, 100, 50) {
      public void whenChanged(double value) {
        Window.getInstance().setMusicVolume(value);
      }
    };
    music.setPosition(0, 120);

    Toggle sound = new Toggle("Sounds", true) {
      public void whenChanged(boolean on) {
        Window.getInstance().setSoundVolume(on ? 100 : 0);
      }
    };
    sound.setPosition(0, 50);

    Choice level = new Choice("Difficulty", "Easy", "Normal", "Hard");
    level.setPosition(0, -20);

    Button start = new Button("Start") {
      public void whenPressed() {
        this.setLabel("Starting: " + level.getSelected());
      }
    };
    start.setPosition(0, -110);

    this.add(music);
    this.add(sound);
    this.add(level);
    this.add(start);
    music.focus();
  }
}
```

:::

Each widget is made with `new`, and the code in `{ … }` right after it says what
happens:

| Widget | Changed by | You write |
| --- | --- | --- |
| `Button("Start")` | click, Enter, Space, A | `whenPressed()` |
| `Toggle("Sounds", true)` | click, Enter, Space, A | `whenChanged(boolean on)` |
| `Slider("Music", 0, 100, 50)` | left and right, click or drag | `whenChanged(double value)` |
| `Choice("Difficulty", "Easy", …)` | left and right, or a click | `whenChanged(String option)` |

- The arrow keys (or the D-pad) move the highlight to the nearest widget in that
  direction. `focus()` says where it starts.
- `getSelected()`, `getValue()` and `isOn()` ask for the current setting.
- They are sprites: `setPosition`, `hide` and `remove` work as usual.
- `setLabel` changes the text, `setEnabled(false)` greys one out.
- `setBackgroundColor`, `setFocusColor` and `setTextColor` change the colours.

## A pause menu

A pause menu is a stage of its own. `pauseWith(menu)` shows it over the game.
The game stands still and shows through, darkened. `close()` on the menu lets
the game go on where it stopped. Click the stage and press Escape:

:::codebude{height="440px"}

```java Pause.java
import org.openpatch.scratch.*;
import org.openpatch.scratch.actions.*;
import org.openpatch.scratch.ui.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Level());
}

class Level extends Stage implements ActionListener {
  public Level() {
    this.addBackdrop("background");
    this.add(new Runner());
    this.display("Escape: pause");
  }

  public void whenActionPressed(String action) {
    if (action.equals("ui_back")) {
      this.pauseWith(new PauseMenu());
    }
  }
}

class Runner extends Sprite {
  public Runner() {
    this.addAnimation("walk", "alienGreen_walk%d", 2);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setY(-80);
  }

  public void run() {
    this.playAnimation("walk");
    this.move(3);
    this.ifOnEdgeBounce();
  }
}

class PauseMenu extends Stage implements ActionListener {
  public PauseMenu() {
    Button resume = new Button("Resume") {
      public void whenPressed() {
        this.getStage().close();
      }
    };
    resume.setPosition(0, 30);

    Button restart = new Button("Restart") {
      public void whenPressed() {
        Window.getInstance().setStage(new Level());
      }
    };
    restart.setPosition(0, -40);

    this.add(resume);
    this.add(restart);
    resume.focus();
  }

  public void whenActionPressed(String action) {
    if (action.equals("ui_back")) {
      this.close();
    }
  }
}
```

:::

- `ui_back` is Escape, Backspace or B on a controller. It is one of the
  [actions](/guides/input#actions) every game has.
- While the menu is open, only the menu runs and hears keys. Music, sounds and
  timers go on.
- `getPausedStage()` on the menu gives you the game it paused.
- `setStage` with another stage, as in "Restart", closes the menu too.
- Only one menu at a time.

## Next

- [Pause menu example](/examples/pause-menu): a whole game with options, key
  settings and full screen
- [Saving](/guides/saving): keep the settings for the next time
- [Button](/reference/ui/Button), [Slider](/reference/ui/Slider) and
  [pauseWith](/reference/Stage/pauseWith) in the reference
