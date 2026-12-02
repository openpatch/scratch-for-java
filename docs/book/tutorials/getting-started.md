---
name: Getting Started
index: 1
---

# Your first program

If you have used [Scratch](https://scratch.mit.edu) before, you already know
most of what is on this page. A sprite, a stage, costumes, `move`, `say`,
`when key pressed` — Scratch for Java keeps all of those names. What changes is
that you write them instead of dragging them.

This page gets a character moving on screen. It takes about ten minutes, and you
do not have to download a single picture.

:::alert{info}
You can do this whole page in the browser: every code box with a **▶** is a
real editor. Working in Studio or VS Code instead? Get it ready with
[Install](/install) first, then come back.
:::

## Step 1: A sprite on the stage

Create a class called `MyStage` and use these lines:

```java
import org.openpatch.scratch.*;

public class MyStage extends Stage {
  public MyStage() {
    Sprite bunny = new Sprite();
    bunny.addCostume("bunny1_stand");
    this.add(bunny);
  }

  public static void main(String[] args) {
    Window myWindow = new Window(480, 360);
    myWindow.setStage(new MyStage());
  }
}
```

`main` is where the program starts. Its first line opens a window, 480 pixels
wide and 360 high; the second puts your stage into it. Compile, then right-click
the `MyStage` box and choose `void main(String[] args)`. A window opens with a
rabbit in it.

Here is that same program running in this page. Press **▶** to start it — and
edit it, it is a real editor. Two small differences to the code above: there is
no `import`, because in the browser every class is there already, and `main` is
written the short way, as `void main()`, which Java allows since version 25.

:::onlineide{height="440px" libraries="scratch"}

```java MyStage.java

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

That is a whole program. Seven lines, and no image files anywhere.

The rest of this site works like that box. Every tutorial ends with its project
running in the page, and the [documentation](/reference) has a small program for
each method — `move`, `say`, `whenKeyPressed` — to start and change right there,
which is the quickest way to find out what a method does. Put the `import` back
on top of a copy and it runs in your own project too: the `void main()` is where
Java starts it.

:::alert{info}

`"bunny1_stand"` is one of 838 pictures that come with Scratch for Java. You
never have to find one on the internet or put it in a folder. Browse them all on
the [Sprites](/sprites) page — click any one to copy the line that uses it.

:::

Line by line:

- **Line 1** brings in Scratch for Java. One import is enough for everything on
  this page.
- **Line 3** says `MyStage` *is a* `Stage`. In Scratch every project has one
  stage; here you make your own, and it can already do everything a stage does.
- **Line 5** creates a sprite, the same idea as clicking "add sprite".
- **Line 6** gives it a costume, by name.
- **Line 7** puts it on the stage. In Scratch a new sprite appears by itself; in
  Java you say so.

## Step 2: Make it move

In Scratch each sprite has its own scripts. In Java each sprite gets its own
class.

Create a second class called `Bunny`:

```java
import org.openpatch.scratch.*;

public class Bunny extends Sprite {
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

The important part is `run()`. It is called about 60 times a second for as long
as the sprite is on a stage, so it is the Java version of this:

:::scratchblock
when green flag clicked
forever
if <key (right arrow v) pressed?> then
point in direction (90)
move (4) steps
:::

There is no `forever` in Java, because `run()` is already the inside of the
forever loop.

Now change `MyStage` to use the new sprite, and give the stage a backdrop:

```java
import org.openpatch.scratch.*;

public class MyStage extends Stage {
  public MyStage() {
    this.addBackdrop("background");
    this.add(new Bunny());
  }

  public static void main(String[] args) {
    Window myWindow = new Window(480, 360);
    myWindow.setStage(new MyStage());
  }
}
```

Run it again and hold the left and right arrow keys:

:::onlineide{height="520px" libraries="scratch"}

```java MyStage.java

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

Click the stage once so it takes the keyboard, then hold the arrow keys. Try
changing `4` to `12`, or `bunny1_stand` to `alienGreen_stand`, and start it
again.

## What just happened

| In Scratch you… | In Java you… |
|---|---|
| clicked "add sprite" | write `new Bunny()` |
| dragged a costume in | write `addCostume("bunny1_stand")` |
| dropped blocks under `when green flag clicked` | write them inside `run()` |
| used a `forever` loop | let `run()` repeat for you |
| gave a sprite a name you rarely used | need the name to talk to it at all |

Four new words came up on this page. `MyStage` and `Bunny` are
:t[classes]{#class}, building plans. `new Bunny()` makes an :t[object]{#object}
from the plan. `public Bunny() { ... }` is the :t[constructor]{#constructor},
which sets the object up once. `run()` is a :t[method]{#method} that the library
calls for you in every :t[frame]{#frame}. Click a word to read what it means, or see
the [glossary](/glossary).

## The finished project

If something will not run, you can compare against the finished version.
It needs no assets, only the library itself.

::archive[Project: Your first program 100%]{name="getting-started-100"}

## Where to go next

- **[Make it Walk](/tutorials/make-it-walk)** — the next chapter: several
  costumes, timers, animation. All [seven tutorials](/tutorials) build on this
  page, and each one ends with its project running in the browser.
- **[Bouncing Hedgehog](/tutorials/bouncy-hedgehog)** — your first real game,
  step by step.
- **[Documentation](/reference)** — every method, the Scratch block it replaces,
  and an example you can run and edit right there.
- **[Sprites](/sprites)** and **[Sounds](/sounds)** — everything built in, with
  a search box.
- **[Differences to Scratch](/coming-from-scratch/differences)** — the few places where Java
  makes you think differently.

:::alert{warn}

Stuck? The two most common first mistakes are a typo in a costume name — Scratch
for Java will tell you and suggest the closest match — and forgetting
`this.add(...)`, which leaves the sprite created but not on the stage, so
nothing appears.

:::
