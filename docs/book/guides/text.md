---
name: Text
index: 60
---

# Text

There are four ways to put words on the stage:

| What | How | For |
| --- | --- | --- |
| a speech bubble | `say("Hi!")`, `think("Hmm")` | a sprite talking |
| a band at the bottom | `display("Level 2")` on the stage | hints, short messages |
| a variable | `showVariable("score", () -> score)` | the score, lives, time |
| a text object | `new Text(...)` | titles, labels, anything else |

## Speech bubbles

`say("Hi!")` shows a bubble until the next `say`. `say("Hi!", 2)` takes it away
after 2 seconds. `say("")` removes it. `think` works the same way, with a
thought bubble.

## Showing a variable

A Java variable has no checkbox, as in Scratch. `showVariable` puts it in the
top left corner and keeps it up to date. Press space:

:::codebude{height="440px"}

```java Counter.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Counter());
}

class Counter extends Stage {
  private int presses = 0;

  public Counter() {
    this.showVariable("presses", () -> presses);
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.SPACE) {
      presses = presses + 1;
    }
  }
}
```

:::

`() -> presses` means "ask for `presses` whenever the display is drawn". That is
why it stays up to date.

## Text objects

A `Text` is placed like a sprite. You choose its size, colour and font:

:::codebude{height="440px"}

```java Title.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Title());
}

class Title extends Stage {
  private Text clock;

  public Title() {
    this.setColor(30, 30, 60);

    Text title = new Text("Space Hunt", 0, 80, 0);
    title.setTextSize(48);
    title.setTextColor(255, 200, 0);
    title.setAlign(TextAlign.CENTER);
    this.add(title);

    Text hint = new Text("Press space to start", 0, -40, 0, TextStyle.BOX);
    hint.setAlign(TextAlign.CENTER);
    this.add(hint);

    this.clock = new Text("", 0, -120, 0);
    this.clock.setAlign(TextAlign.CENTER);
    this.add(this.clock);
  }

  public void run() {
    this.clock.showText("Waiting for " + Math.round(this.getTimer().getSeconds()) + " s");
  }
}
```

:::

- `new Text(text, x, y, width)`: `width` is where lines wrap, `0` for never.
- `showText("...")` changes what it says.
- `setTextSize`, `setTextColor`, `setBackgroundColor`, `setAlign(TextAlign.CENTER)`.
- A fifth argument gives it a style: `TextStyle.BOX`, `SPEAK` or `THINK`.
- `hide()`, `show()` and `remove()` work as for sprites.

## Fonts

Put a font file (TTF or OTF) into your project and use it for every text:

```java
Text.useFont("assets/my-font.ttf"); // in main, before new Window(...)
```

Or only for one text: `title.addFont("title", "assets/my-font.ttf")`, then
`title.switchFont("title")`.

Free fonts: [Google Fonts](https://fonts.google.com). Check that the licence
allows what you want to do with your game.

## Next

- [Menus](/guides/menus): buttons with text
- [Text](/reference/Text) in the reference
