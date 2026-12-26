---
name: Your first program
index: 1
---

# Your first program

In about ten minutes, you’ll make a bunny move with the arrow keys. You only
need this page. If you’re new to both Scratch and Java, start with the first
step.

## 1. Put a bunny on the stage

Press **Run** in the editor. A bunny appears in the middle of the stage, the
area where the game runs. The bunny is a **sprite**, and its picture is called
a **costume**.

:::codebude{height="440px"}

```java MyStage.java
import org.openpatch.scratch.*;

void main() {
  Window myWindow = new Window(480, 360);
  myWindow.setStage(new MyStage());
}

class MyStage extends Stage {
  public MyStage() {
    Sprite bunny = new Sprite();
    bunny.addCostume("bunny1_stand");
    this.add(bunny);
  }
}
```

:::

Java starts at `main()`. The line with `new Window(480, 360)` opens a window,
and `setStage(new MyStage())` puts your stage into it. When Java creates the
stage, the code in `public MyStage() { … }` runs once. It creates the sprite,
gives it a costume, and puts it on the stage with `this.add(bunny)`. Here,
`this` refers to the stage being set up.

**Try it.** Press **Stop** to stop the program. Change `bunny1_stand` to `alienGreen_stand` and press **Run** again.
You should see a green alien. Both pictures are built in. You can find more
costumes in the [sprite library](/sprites).

## 2. Move the bunny

Run the next example. Click the stage once and hold the right arrow key. The
bunny moves right. Release the key and the bunny stops.

:::codebude{height="520px"}

```java MyStage.java
import org.openpatch.scratch.*;

void main() {
  Window myWindow = new Window(480, 360);
  myWindow.setStage(new MyStage());
}

class MyStage extends Stage {
  public MyStage() {
    this.addBackdrop("background");
    this.add(new Bunny());
  }
}

class Bunny extends Sprite {
  public Bunny() {
    this.addCostume("bunny1_stand");
    this.setSize(50);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.setDirection(90);
      this.move(4);
    }
    if (this.isKeyPressed(KeyCode.LEFT)) {
      this.setDirection(-90);
      this.move(4);
    }
    this.ifOnEdgeBounce();
  }
}
```

:::

`Bunny` is a :t[class]{#class}. It describes how this kind of sprite looks and
behaves. `new Bunny()` creates an :t[object]{#object} of that class. The
:t[constructor]{#constructor} `Bunny()` sets the costume and size once for
each new bunny. Scratch for Java calls the `run()` :t[method]{#method} 60
times a second. On each call, `if` checks whether a key is being held down.

If you know Scratch, here’s what the right-arrow code looks like in blocks:

:::scratchblock
when green flag clicked
forever
if <key (right arrow v) pressed?> then
point in direction (90)
move (4) steps
:::

**Predict, then test.** Stop the program and change only the first `move(4)`
to `move(12)`. Which direction will be faster? Run the program, click the stage, and try both keys.

:::collapsible{title="Check your prediction"}

The bunny moves faster to the right. You changed the code inside the `if`
for `KeyCode.RIGHT`. Moving left still takes four steps per call to `run()`.

:::

## 3. Find and fix an error

Stop the second example and remove the semicolon at the end of
`this.add(new Bunny());`. Press **Run** and read the first error in the
output. Go to the highlighted line and put the semicolon back. Run the program
again and check that the bunny moves. [It doesn’t work!](/guides/troubleshooting)
shows how to read more error messages.

## 4. Save your change

Your edits stay in this browser. Press **Export as ZIP** below the second example
to save them in a file. You can open it in the browser on another computer or in
Scratch for Java Studio.
[From the browser to Studio](/install#from-the-browser-to-studio) shows how
to reopen your saved work.

## Work in Studio or VS Code

The download contains the finished project with `MyStage.java` and
`Bunny.java`. [Install](/install) shows how to set up the library and how the
program starts in different editors.

::archive[Project: Your first program 100%]{name="getting-started-100"}

Next, [Make it Walk](/tutorials/make-it-walk) adds a walk animation to your sprite.
