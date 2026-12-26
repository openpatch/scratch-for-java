---
name: Welcome
hide: true
---

# Scratch for Java

Scratch for Java keeps what you know from [Scratch](https://scratch.mit.edu):
sprites, costumes, the stage, `move`, `say`, `when key pressed`. You write it in
Java instead of dragging blocks.

[Start in the browser](/tutorials/getting-started) · [Download Studio](/install#scratch-for-java-studio)

Press **Run**. Then change a number or a costume name, and press **Run** again:

:::codebude{height="420px"}

```java MyStage.java
import org.openpatch.scratch.*;

void main() {
  Window myWindow = new Window(500, 260);
  myWindow.setStage(new MyStage());
}

class MyStage extends Stage {
  public MyStage() {
    this.addBackdrop("background");
    this.add(new Walker());
  }
}

class Walker extends Sprite {
  public Walker() {
    this.addAnimation("walk", "alienGreen_walk%d", 2);
    this.setAnimationInterval(0.15);
    this.setSize(60);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setY(-50);
  }

  public void run() {
    this.playAnimation("walk");
    this.move(3);
    this.ifOnEdgeBounce();
  }
}
```

:::

That is a whole program. It needs no picture files: **922 pictures and 266
sounds are built in**.

## Where would you like to start?

| Learning path | Try it | Look it up |
| --- | --- | --- |
| **Beginner** | [Move your first sprite](/tutorials/getting-started) | [Basic classes](/reference#beginner) |
| **Advanced** | [Explore a platform game](/examples/cat-platformer) | [Advanced guides](/guides#advanced) |
| **Expert** | [Experiment with shaders](/examples/shader) | [Full reference](/reference) |

## I want to learn Java

1. **[Your first program](/tutorials/getting-started)**: ten minutes, here in
   the browser.
2. **[Tutorials](/tutorials)**: seven small games, one new idea at a time.
3. **[Coming from Scratch](/coming-from-scratch)**: which Java line replaces
   which block.
4. **[It doesn't work!](/guides/troubleshooting)**: the most common mistakes.

## I want to make a game

- **[Scratch for Java Studio](/install#scratch-for-java-studio)** lets you
  arrange sprites on a stage, write the Java beside it, and keep working
  offline. Java and the library come with it.
- **[Guides](/guides)**: sprites, sound, menus, saving, maps and more, one topic
  per page.
- **[Examples](/examples)**: finished games to read and change.
- **[Sharing your game](/guides/sharing)**: an app, a web page, or Steam.

## I teach

- **[Teaching](/teaching)**: planning a unit, what each tutorial covers, the
  course pack.
- **[Abiturklassen NRW](/teaching/abitur-nrw)**: the version for the NRW
  Zentralabitur.

## Look something up

- **[Reference](/reference)**: every method, with the Scratch block it replaces
  and a program you can run.
- **[Sprites](/sprites)** and **[Sounds](/sounds)**: all built-in pictures and
  sounds.
- **[Glossary](/glossary)**: class, object, method and the other new words.

---

Scratch for Java {{VERSION}} is made by [OpenPatch](https://openpatch.org). It is
not affiliated with or endorsed by the [Scratch Foundation](https://www.scratchfoundation.org)
or the Scratch Team.

The library is profiled with JProfiler:

[![Java Profiler](https://www.ej-technologies.com/images/product_banners/jprofiler_large.png)](https://www.ej-technologies.com/products/jprofiler/overview.html)
