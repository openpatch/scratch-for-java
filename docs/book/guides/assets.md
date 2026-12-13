---
name: Your own pictures, sounds and fonts
index: 15
---

# Your own pictures, sounds and fonts

Make a title screen in Studio or VS Code. Start with a picture. You can
add the sound and font later.

## 1. Add a picture

Draw a small character and export it as a PNG. Save it as `hero.png` in
your project's `assets` folder. Create the folder if needed. If you have the
[VS Code starter project](/install#vs-code), try a copy of `cat.png` first.

```text
MyGame/
  MyStage.java
  assets/
    hero.png
```

Use this code in `MyStage.java`. You should see your character below the
title. The costume is called `"hero"` in the game. The path
`"assets/hero.png"` leads from `MyGame` to the file.

```java
import org.openpatch.scratch.*;

public class MyStage extends Stage {
  public MyStage() {
    this.setColor(30, 40, 60);
    Text title = new Text("Super Hero", 0, 120, 0);
    title.setAlign(TextAlign.CENTER);
    title.setTextColor(255, 255, 255);
    this.add(title);
    Sprite hero = new Sprite();
    hero.addCostume("hero", "assets/hero.png");
    this.add(hero);
  }

  public static void main(String[] args) {
    Window window = new Window(480, 360);
    window.setStage(new MyStage());
  }
}
```

## 2. Play a sound

Record a short round of applause and export it as a WAV file called
`assets/clap.wav`. Add this line at the end of the `public MyStage()`
constructor, just after `this.add(hero);`.

```java
this.addSound("clap", "assets/clap.wav");
```

Insert this method between the constructor and `main`. Restart the
program and press the space bar. Can you hear the applause?

```java
public void whenKeyPressed(KeyCode key) {
  if (key == KeyCode.SPACE) {
    this.playSound("clap");
  }
}
```

## 3. Change the font

Save a TrueType font you have permission to use as `assets/title.ttf`.
Add this line inside `main` **before** `new Window(...)` and compare the
title with your first attempt.

```java
Text.useFont("assets/title.ttf");
```

## Test with a partner

Share the whole project folder including `assets`. Can your partner see
the picture and play the sound? If a file is missing, check capital letters,
file extensions and the folder the game starts from. `Hero.png` and
`hero.png` can be different files. Use `/` in paths even on Windows.

**For teachers**, prepare a shared folder with one PNG, WAV and TTF file
so everyone can start programming straight away.
