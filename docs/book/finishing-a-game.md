---
name: Finishing a game
index: 7.5
---

# Finishing a game

A game that works is not yet a game that feels finished. Players expect to use a
controller as well as the keyboard, to choose their own keys, to pause, to turn
the music down and to play in full screen. Scratch for Java has a piece for each
of these. The [Gem Hunt example](/examples/pause-menu) uses all of them in one
small game: play it first, then read how it is made.

## Controls with names: actions

In the tutorials a sprite asks for keys: `isKeyPressed(KeyCode.SPACE)`. That
works until a player has a controller, or wants a different key. **Actions**
give what the player does a name. You bind keys and controller buttons to the
name once, and the game only ever asks for the name:

```java
import org.openpatch.scratch.*;
import org.openpatch.scratch.actions.*;
import org.openpatch.scratch.gamepad.*;

public class Jumper extends Sprite implements ActionListener {
  public Jumper() {
    this.addCostume("alien", "alienGreen_stand");
  }

  public void run() {
    // keys give -1, 0 or 1; a stick everything in between
    this.changeX(5 * Actions.getAxis("left", "right"));
  }

  public void whenActionPressed(String action) {
    if (action.equals("jump")) {
      this.changeY(60);
    }
  }

  public void whenActionReleased(String action) {
    if (action.equals("jump")) {
      this.changeY(-60);
    }
  }

  public static void main(String[] args) {
    Actions.bind("left", KeyCode.LEFT, KeyCode.A);
    Actions.bind("left", GamepadAxis.LEFT_STICK_LEFT);
    Actions.bind("right", KeyCode.RIGHT, KeyCode.D);
    Actions.bind("right", GamepadAxis.LEFT_STICK_RIGHT);
    Actions.bind("jump", KeyCode.SPACE, KeyCode.W);
    Actions.bind("jump", GamepadButton.A);

    Window window = new Window();
    Stage stage = new Stage();
    stage.add(new Jumper());
    window.setStage(stage);
  }
}
```

- `Actions.bind(name, …)` adds keys, mouse buttons, controller buttons or stick
  directions (`GamepadAxis`) to an action. Call it as often as you like: each call
  adds to what is there.
- `Actions.isPressed("jump")` asks, like `isKeyPressed`. A stick counts once it
  is pushed more than half-way.
- `Actions.getAxis("left", "right")` gives one direction from two actions, from
  -1 to 1. On a stick it is everything in between, so a little push walks slowly.
- `whenActionPressed` and `whenActionReleased` are told when an action starts and
  ends, on the stage and on every sprite that `implements ActionListener`.

Every game also has six actions for menus, which you do not need to bind:
`ui_up`, `ui_down`, `ui_left`, `ui_right` (arrow keys, WASD, the D-pad and the left
stick), `ui_accept` (Enter, Space, A) and `ui_back` (Escape, Backspace, B).

### Letting players choose their keys

`Actions.rebind("jump")` waits for the next key or button the player presses and
binds it to the action. A key replaces the keys, a controller button the
controller's buttons, so the other device keeps working. Escape cancels. While it
waits, no action is pressed, so a menu does not jump around when the player
presses the new key.

To show players what to press, ask for the name of the key: `Actions.getBindingName("jump")`
is `"Space"` while the player uses the keyboard, and `"A"` once they pick up a
controller (`Actions.isUsingGamepad()` tells which).

The player's choice should survive the end of the game. Save it with an ID for
your game, the same kind of ID [`SaveData`](/reference/save/SaveData) uses, and
load it when the game starts:

```java
Actions.saveBindings("org.example.jumper");   // after the player chose
Actions.loadBindings("org.example.jumper");   // in main, before or after binding
```

## Menus

Buttons, sliders, switches and choices are sprites on the UI layer. Players use
them with the mouse, the keyboard or a controller: the arrow keys (or the D-pad
or stick) move a highlight to the nearest one in that direction, Enter, Space or A
press it, and left and right change a slider or choice. You only say what each one
does:

```java
import org.openpatch.scratch.*;
import org.openpatch.scratch.ui.*;

public class Settings extends Stage {
  public Settings() {
    Slider music = new Slider("Music", 0, 100, 50) {
      public void whenChanged(double value) {
        Window.getInstance().setMusicVolume(value);
      }
    };
    music.setPosition(0, 60);
    Toggle full = new Toggle("Fullscreen", false) {
      public void whenChanged(boolean on) {
        Window.getInstance().setFullScreen(on);
      }
    };
    Choice level = new Choice("Difficulty", "Easy", "Normal", "Hard");
    level.setPosition(0, -60);
    Button start = new Button("Start") {
      public void whenPressed() {
        this.setLabel("Starting " + level.getSelected());
      }
    };
    start.setPosition(0, -140);

    this.add(music);
    this.add(full);
    this.add(level);
    this.add(start);
    music.focus(); // where the highlight starts
  }

  public static void main(String[] args) {
    Window window = new Window();
    window.setStage(new Settings());
  }
}
```

| Widget | Pressed or changed | You override |
| --- | --- | --- |
| `Button(text)` | click, Enter, Space, A | `whenPressed()` |
| `Toggle(text, on)` | click, Enter, Space, A | `whenChanged(boolean on)` |
| `Slider(text, min, max, value)` | left and right in steps, click or drag on the bar | `whenChanged(double value)` |
| `Choice(text, options…)` | left and right, or a click for the next one | `whenChanged(String option)` |

They are sprites, so `setPosition`, `setWidth`, `setHeight`, `hide` and `remove`
work as usual. `setLabel` changes the text, `setEnabled(false)` greys a widget
out, and `setBackgroundColor`, `setFocusColor` and `setTextColor` change the
colours. `setValue`, `setOn` and `setSelected` change a widget without calling
`whenChanged`, e.g. to show a setting loaded from a save.

## Pause menus

A pause menu is a stage of its own. `pauseWith` opens it over the game: from then
on only the menu runs and hears keys, and the game stands still and shows through,
darkened. `close()` on the menu lets the game run on where it stopped.

```java
import org.openpatch.scratch.*;
import org.openpatch.scratch.actions.*;
import org.openpatch.scratch.ui.*;

public class Level extends Stage implements ActionListener {
  public void whenActionPressed(String action) {
    if (action.equals("ui_back")) {
      this.pauseWith(new PauseMenu());
    }
  }
}

class PauseMenu extends Stage implements ActionListener {
  public PauseMenu() {
    Button resume = new Button("Resume") {
      public void whenPressed() {
        this.getStage().close(); // the button sits on the menu
      }
    };
    this.add(resume);
    resume.focus();
  }

  public void whenActionPressed(String action) {
    if (action.equals("ui_back")) {
      this.close(); // Escape again: back to the game
    }
  }
}
```

- Only the stage on screen can be paused, and one menu at a time.
- Music, sounds and timers go on while the game is paused.
- `getPausedStage()` on the menu gives the game it paused, e.g. to restart it.
- Switching to another stage with `setStage` (a "Quit to title" button) closes
  the menu and leaves the paused game behind.
- `Window.pause()` is something else: it stops everything, menus included. Use it
  for debugging, `pauseWith` for players.

## Music and volume

Sounds belong to sprites and stages: they play once, each at the volume of its
sprite or stage. Music belongs to the window: one track at a time, on a loop, and it
plays on when the stage changes.

```java
Window window = Window.getInstance();
window.playMusic("assets/village.ogg");       // loops until stopped
window.playMusic("assets/boss.ogg", 2);       // fades from the old track in 2 seconds
window.stopMusic();
```

Asking for the track that is playing already does nothing, so every stage can
simply ask for its music in its constructor or `run()`.

Two volumes belong in every options menu, both from 0 to 100:

- `window.setMusicVolume(…)` for the music,
- `window.setSoundVolume(…)` for every sound the sprites and stages play, on top
  of their own `setVolume`.

Long music does not fill the memory: an Ogg file longer than 20 seconds is
streamed, a few pieces at a time, whether it plays with `playMusic` or as a sprite's
`playSound`. A three-minute song takes about 1 MB instead of 32 MB. Prefer Ogg to
WAV for music; WAV files are as large on disk as in memory.

## Full screen

`Window.useFullScreen()` before `new Window(…)` starts in full screen. While the
game runs, players can switch with **F11** or **Alt+Enter**, and your options menu
can switch with `window.setFullScreen(true)` and ask with `window.isFullScreen()`.
Full screen is a borderless window at the screen's size, so switching to another
program with Alt+Tab works as usual.

In a browser a page may only go full screen right after a click or key press, so
`setFullScreen` does nothing there; use the full-screen button of the page.

## Pixel art that fills the screen

`Window.usePixelArt()` keeps every pixel of a small game sharp. It only scales by
whole numbers, so a game of 480 × 270 in a window of 1600 × 900 is drawn three
times as large with black bars around it, and the camera moves in whole pixels.

`Window.useSmoothPixelArt()` keeps the pixels sharp too, but scales to fill the
window at any size and lets the camera glide. For a game whose camera follows the
player, it is usually the better choice:

```java
Window.useSmoothPixelArt(); // before new Window(…)
```

## Giving your game to others

In Scratch for Java Studio, **File → Export…** turns the project into an app:
**App folder (this computer)**, or under **App for another computer** one for
Windows, macOS or Linux. Java comes with it, so players need nothing else.
**Version and icon…** in the same dialog sets the app's version and icon; its name
is the project's.
The exported game

- shows its own name and icon in the title bar and taskbar,
- writes what it prints to a log file in the player's data folder
  (`<game>/logs/latest.log`, the run before as `previous.log`),
- shows a box saying where that log is when it crashes, instead of closing
  silently.

Send the log file along when you ask for help with a crash.

### On Steam

The exported folders have the shape Steam wants: one folder per operating system,
with a file to start the game. Steam games are expected to have most of what this
page describes: controller support, a pause menu, volume settings, full screen
with Alt+Enter, and keys players can change. Saves made with `SaveData` and keys
saved with `Actions.saveBindings` live in the player's data folder, which Steam
can keep in the cloud without changes to the game.

Publishing is not only a question of code. Check Valve's current Steamworks
documentation before you start. As far as we know, a contract is needed with
someone of age (a parent, the teacher or the school), there is a fee per game, and
Valve reviews the store page and the game before it is released. Every picture,
sound and font in the game must be allowed for commercial use: the built-in ones
are CC0, which allows it.
