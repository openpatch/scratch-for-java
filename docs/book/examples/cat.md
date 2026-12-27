---
name: Cat
---

# Cat

An example with a simple one file setup.

![cat example](/assets/cat.gif)

## Run it here

The cat walks and bounces off the edges. Press space and it leaves a stamp of
itself behind.

<!-- demo: cat -->
:::codebude{height="560px"}

::file{path="sprites/cat.png" src="/examples/cat/sprites/cat.png"}

```java CatSketch.java
import org.openpatch.scratch.KeyCode;
import org.openpatch.scratch.Sprite;
import org.openpatch.scratch.Stage;
import org.openpatch.scratch.Window;

public class CatSketch extends Stage {

  // begin stage designer
  private CatSprite myCat;
  // end stage designer

  public CatSketch() {
    // begin stage designer
    myCat = new CatSprite();
    this.add(myCat);
    // end stage designer
  }

  public static void main(String[] args) {
    Window myWindow = new Window(800, 600);
    myWindow.setStage(new CatSketch());
  }
}

class CatSprite extends Sprite {

  CatSprite() {
    this.addCostume("cat", "sprites/cat.png");
    this.setDirection(0);
  }

  public void whenKeyPressed(KeyCode keyCode) {
    if (keyCode == KeyCode.SPACE) {
      this.stamp();
    }
  }

  public void run() {
    this.move(2);
    this.ifOnEdgeBounce();
  }
}
```

:::

To run it on your own computer, put [cat.png](/examples/cat/sprites/cat.png) in
a folder `sprites` next to the program.

## Source Code

- Java: https://github.com/openpatch/scratch-for-java/tree/main/examples/src/main/java/demos/cat
- Scratch: https://scratch.mit.edu/projects/339257357/
