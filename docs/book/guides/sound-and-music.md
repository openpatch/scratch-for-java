---
name: Sound and music
index: 50
---

# Sound and music

**Sounds** belong to a sprite or stage and play once: a jump, a coin, a door.
**Music** belongs to the window: one track at a time, on a loop, and it keeps
playing when the stage changes.

## Sounds

Add a sound first, then play it by name. Click the stage, then press space:

:::codebude{height="440px"}

```java Coins.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new Coin());
  window.setStage(stage);
}

class Coin extends Sprite {
  public Coin() {
    this.addCostume("coinGold");
    this.addSound("handleCoins");
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.SPACE) {
      this.playSound("handleCoins");
      this.turnRight(45);
    }
  }
}
```

:::

| Scratch | Java |
| --- | --- |
| :scratchblock[start sound [handleCoins v]] | `playSound("handleCoins")` |
| :scratchblock[stop all sounds] | `stopAllSounds()` |
| :scratchblock[set volume to (50) %] | `setVolume(50)` |
| :scratchblock[change volume by (-10)] | `changeVolume(-10)` |

`playSound` does nothing while the same sound is still playing. For a sound that
may overlap itself, like quick shots, use `playSoundCopy("laser", 100)`, where 100 is the volume.

There are [266 built-in sounds](/sounds). Press play on that page to listen. Your
own files work too, with a name:

```java
this.addSound("jump", "assets/jump.wav");
```

## Music

`playMusic` plays a track on a loop until you stop it. Asking for the track that
is already playing does nothing, so every stage can ask for its music in its
constructor. Press 1, 2 and S:

:::codebude{height="440px"}

```java Jukebox.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Jukebox());
}

class Jukebox extends Stage {
  public Jukebox() {
    this.setColor(30, 20, 50);
    this.display("1: first track   2: second track   S: stop");
  }

  public void whenKeyPressed(KeyCode key) {
    Window window = Window.getInstance();
    if (key == KeyCode.DIGIT_1) {
      window.playMusic("jingles_NES00");
    } else if (key == KeyCode.DIGIT_2) {
      window.playMusic("jingles_NES01", 2); // fades over in 2 seconds
    } else if (key == KeyCode.S) {
      window.stopMusic();
    }
  }
}
```

:::

For a real game, use your own music file: `playMusic("assets/theme.ogg")`.

- Prefer **Ogg** to WAV. A WAV file is as large in memory as on disk.
- An Ogg file longer than 20 seconds is streamed: it is read a little at a time
  while it plays, so a long song does not fill the memory.
- Free music: [OpenGameArt](https://opengameart.org/art-search-advanced?field_art_type_tid%5B%5D=12),
  [Free Music Archive](https://freemusicarchive.org). Edit sounds with
  [Audacity](https://www.audacityteam.org).

## Volume for the player

Players expect two sliders in the options: music and sounds. Both go from 0 to
100:

```java
Window window = Window.getInstance();
window.setMusicVolume(40);  // the music
window.setSoundVolume(80);  // every sound, on top of each sprite's own volume
```

[Menus](/guides/menus#a-settings-menu) shows how to make the sliders.

## Next

- [Built-in sounds](/sounds)
- [Volume example](/examples/volume)
- [Window.playMusic](/reference/Window/playMusic) in the reference
