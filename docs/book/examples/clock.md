---
name: Clock
---

# Clock

This example demonstrates the usage of the sensing time methods.

![clock](/assets/clock.gif)

## Run it here

The hands show the time of your computer. Hold space and the second hand sweeps
smoothly instead of ticking.

<!-- demo: clock -->
:::codebude{height="560px"}

::file{path="sprites/clock.png" src="/examples/clock/sprites/clock.png"}
::file{path="sprites/hour.png" src="/examples/clock/sprites/hour.png"}
::file{path="sprites/minute.png" src="/examples/clock/sprites/minute.png"}
::file{path="sprites/second.png" src="/examples/clock/sprites/second.png"}

```java ClockStage.java
import org.openpatch.scratch.*;

public class ClockStage extends Stage {

  // begin stage designer
  private ClockSprite clockSprite;
  private SecondHandSprite secondHandSprite;
  private MinuteHandSprite minuteHandSprite;
  private HourHandSprite hourHandSprite;
  // end stage designer

  public ClockStage() {
    // begin stage designer
    clockSprite = new ClockSprite();
    this.add(clockSprite);
    secondHandSprite = new SecondHandSprite();
    this.add(secondHandSprite);
    minuteHandSprite = new MinuteHandSprite();
    this.add(minuteHandSprite);
    hourHandSprite = new HourHandSprite();
    this.add(hourHandSprite);
    // end stage designer
  }

  public static void main(String[] args) {
    Window myWindow = new Window(800, 800);
    myWindow.setStage(new ClockStage());
  }
}
```

```java ClockSprite.java
import org.openpatch.scratch.*;

public class ClockSprite extends Sprite {
  public ClockSprite() {
    // begin sprite editor
    this.addCostume("clock", "sprites/clock.png");
    // end sprite editor
  }
}
```

```java SecondHandSprite.java
import org.openpatch.scratch.Clock;
import org.openpatch.scratch.KeyCode;
import org.openpatch.scratch.Sprite;

public class SecondHandSprite extends Sprite {

  public SecondHandSprite() {
    // begin sprite editor
    this.addCostume("hand", "sprites/second.png");
    // end sprite editor
  }

  public void run() {
    int second = Clock.getSecond();
    if (this.isKeyPressed(KeyCode.SPACE)) {
      int millisecond = Clock.getMillisecond();
      this.setDirection(90 + (second + millisecond / 1000.0) / 60.0 * 360);
    } else {
      this.setDirection(90 + second / 60.0 * 360);
    }
  }
}
```

```java MinuteHandSprite.java
import org.openpatch.scratch.Clock;
import org.openpatch.scratch.Sprite;

public class MinuteHandSprite extends Sprite {
  public MinuteHandSprite() {
    // begin sprite editor
    this.addCostume("hand", "sprites/minute.png");
    // end sprite editor
  }

  public void run() {
    int minute = Clock.getMinute();
    this.setDirection(90 + minute / 60.0 * 360);
  }
}
```

```java HourHandSprite.java
import org.openpatch.scratch.Clock;
import org.openpatch.scratch.Sprite;

public class HourHandSprite extends Sprite {
  public HourHandSprite() {
    // begin sprite editor
    this.addCostume("hand", "sprites/hour.png");
    // end sprite editor
  }

  public void run() {
    int hour = Clock.getHour();
    this.setDirection(90 + hour / 12.0 * 360);
  }
}
```

:::

To run it on your own computer, copy the folder `sprites` of the
[source code](https://github.com/openpatch/scratch-for-java/tree/main/examples/src/main/java/demos/clock) next to the program.

## Source Code

- Java: https://github.com/openpatch/scratch-for-java/tree/main/examples/src/main/java/demos/clock
