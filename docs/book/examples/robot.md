---
name: Robot
---

# Robot

An example with a stage and a sprite class of its own. In the source code each
class has a file of its own; here they share one.

![robot example](/assets/robot.gif)

## Run it here

The robot bounces around the stage. Debug mode is on, so you see its hitbox and
its position while it moves.

<!-- demo: robot -->
:::codebude{height="560px"}

::file{path="sprites/robot.png" src="/examples/robot/sprites/robot.png"}

```java RobotStage.java
import org.openpatch.scratch.*;

public class RobotStage extends Stage {

  // begin stage designer
  private RobotSprite robotSprite;
  // end stage designer

  public RobotStage() {
    Window.getInstance().setDebug(true);
    // begin stage designer
    robotSprite = new RobotSprite();
    this.add(robotSprite);
    // end stage designer
  }

  public static void main(String[] args) {
    Window myWindow = new Window(800, 600);
    myWindow.setStage(new RobotStage());
  }
}
```

```java RobotSprite.java
import org.openpatch.scratch.Sprite;

public class RobotSprite extends Sprite {

  public RobotSprite() {
    // begin sprite editor
    this.addCostume("robot", "sprites/robot.png");
    // end sprite editor
    this.setSize(20);
    this.changeY(20);
    this.setDirection(45);
  }

  public void run() {
    this.move(2);
    this.ifOnEdgeBounce();
  }
}
```

:::

To run it on your own computer, copy the folder `sprites` of the
[source code](https://github.com/openpatch/scratch-for-java/tree/main/examples/src/main/java/demos/robot) next to the program.

## Source Code:

- Java: https://github.com/openpatch/scratch-for-java/tree/main/examples/src/main/java/demos/robot
