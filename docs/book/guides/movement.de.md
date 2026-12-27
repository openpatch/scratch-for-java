---
name: Bewegung
translationOf: 6be6c04854
---

# Bewegung

`changeX(4)` bewegt eine Figur immer gleich schnell. Spiele wirken lebendiger,
wenn Figuren schneller und langsamer werden, fallen und abprallen. Der Trick ist
immer derselbe: Speichere die Geschwindigkeit in einem :t[Attribut]{#field} und
ändere die Position in jedem Bild um diese Geschwindigkeit.

## Geschwindigkeit in einer Variablen

Die Pfeiltasten ändern die **Geschwindigkeit** des Raumschiffs, nicht seine
Position. Lässt du los, wird es langsam und bleibt stehen:

:::codebude{height="440px"}

```java Slide.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.setColor(20, 20, 50);
  stage.add(new Ship());
  window.setStage(stage);
}

class Ship extends Sprite {
  private double xSpeed = 0;

  public Ship() {
    this.addCostume("playerShip1_blue");
    this.setSize(60);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.LEFT)) xSpeed = xSpeed - 0.5;
    if (this.isKeyPressed(KeyCode.RIGHT)) xSpeed = xSpeed + 0.5;

    xSpeed = xSpeed * 0.95;
    this.changeX(xSpeed);
    this.setX(Operators.constrain(this.getX(), -210, 210));
  }
}
```

:::

- `xSpeed * 0.95` nimmt in jedem Bild etwas Geschwindigkeit weg, wie Reibung.
- `Operators.constrain(wert, unten, oben)` hält einen Wert zwischen zwei
  Grenzen. Hier bleibt das Raumschiff so auf der Bühne.

**Probier es aus:** Ändere `0.95` in `0.99`. Jetzt rutscht das Raumschiff wie
auf Eis. Mit `0.8` fährt es durch Schlamm.

## Fallen und springen

Schwerkraft ist eine Geschwindigkeit nach unten, die in jedem Bild ein wenig
wächst. Ein Sprung setzt einmal eine Geschwindigkeit nach oben. Nimm die
Pfeiltasten:

:::codebude{height="440px"}

```java Jump.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.setColor(150, 200, 255);
  stage.add(new Ground());
  stage.add(new Jumper());
  window.setStage(stage);
}

class Ground extends Sprite {
  public Ground() {
    this.addCostume("ground_grass");
    this.setY(-150);
  }
}

class Jumper extends Sprite {
  private double ySpeed = 0;

  public Jumper() {
    this.addCostume("alienGreen_stand");
    this.addCostume("alienGreen_jump");
    this.setSize(60);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setY(100);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.LEFT)) {
      this.setDirection(-90);
      this.changeX(-4);
    }
    if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.setDirection(90);
      this.changeX(4);
    }

    ySpeed = ySpeed - 0.6;
    this.changeY(ySpeed);

    if (this.isTouchingSprite(Ground.class)) {
      this.changeY(-ySpeed);
      ySpeed = 0;
      this.switchCostume("alienGreen_stand");
      if (this.isKeyPressed(KeyCode.UP)) {
        ySpeed = 12;
      }
    } else {
      this.switchCostume("alienGreen_jump");
    }

    if (this.getY() < -250) {
      this.setPosition(0, 100);
      ySpeed = 0;
    }
  }
}
```

:::

In jedem Bild passiert:

1. `ySpeed - 0.6` zieht den Alien etwas stärker nach unten. Das ist die
   Schwerkraft.
2. `changeY(ySpeed)` bewegt ihn.
3. Berührt er jetzt den Boden, nimmt `changeY(-ySpeed)` den Schritt zurück, und
   die Geschwindigkeit wird `0`. Er steht auf dem Boden.
4. Nur auf dem Boden setzt die Pfeiltaste nach oben `ySpeed = 12`. In der Luft
   kann er also nicht springen.

Läuft er über die Kante, fällt er von der Bühne und beginnt oben von vorn.

**Probier es aus:** Ändere `0.6` und `12`. Was fühlt sich an wie auf dem Mond?

## Abprallen

Mit einer Geschwindigkeit für x und einer für y fliegt eine Figur in jede
Richtung. Zum Abprallen drehst du eine Geschwindigkeit um: `ySpeed = -ySpeed`.

:::codebude{height="440px"}

```java Bounce.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.setColor(240, 240, 255);
  stage.add(new Bubble());
  window.setStage(stage);
}

class Bubble extends Sprite {
  private double xSpeed = 3;
  private double ySpeed = 0;

  public Bubble() {
    this.addCostume("bubble");
    this.setPosition(-150, 150);
  }

  public void run() {
    ySpeed = ySpeed - 0.5;
    this.changeX(xSpeed);
    this.changeY(ySpeed);

    if (this.getY() < -150) {
      this.setY(-150);
      ySpeed = -ySpeed * 0.8;
    }
    if (this.getX() > 210 || this.getX() < -210) {
      xSpeed = -xSpeed;
    }
  }
}
```

:::

`* 0.8` macht jeden Sprung niedriger, weil die Blase am Boden etwas
Geschwindigkeit verliert.

Bewegt sich eine Figur mit `move()` in ihre Richtung, übernimmt
`ifOnEdgeBounce()` das Abprallen, wie in Scratch.

## Sanft folgen

`Operators.lerp(von, bis, 0.05)` gibt einen Wert, der 5 % des Weges von einer
Zahl zur anderen liegt. Machst du das in jedem Bild, gleitet eine Figur zu ihrem
Ziel: schnell, wenn es weit weg ist, langsam, wenn es nah ist. Bewege die Maus
über die Bühne:

:::codebude{height="440px"}

```java Follow.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.setColor(40, 90, 160);
  stage.add(new SmoothFish());
  stage.add(new SteadyFish());
  window.setStage(stage);
}

class SmoothFish extends Sprite {
  public SmoothFish() {
    this.addCostume("fishGreen");
  }

  public void run() {
    this.setX(Operators.lerp(this.getX(), this.getMouseX(), 0.05));
    this.setY(Operators.lerp(this.getY(), this.getMouseY(), 0.05));
  }
}

class SteadyFish extends Sprite {
  public SteadyFish() {
    this.addCostume("fishPink");
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
  }

  public void run() {
    if (this.distanceToMousePointer() > 5) {
      this.pointTowardsMousePointer();
      this.move(3);
    }
  }
}
```

:::

- Der **grüne** Fisch nimmt `lerp`. Er wird langsamer, wenn er näher kommt.
- Der **rosa** Fisch dreht sich zur Maus und schwimmt gleichmäßig schnell. Ohne
  `distanceToMousePointer() > 5` würde er an der Maus auf der Stelle zappeln.

Mit demselben `lerp` folgt eine [Kamera](/guides/stages#die-kamera) dem Spieler
sanft:

```java
Camera camera = this.getCamera();
camera.setX(Operators.lerp(camera.getX(), player.getX(), 0.1));
camera.setY(Operators.lerp(camera.getY(), player.getY(), 0.1));
```

## Weiter

- [Berühren](/guides/touching): Wände, Münzen und Gegner
- [Karten mit Tiled](/guides/tiled): ganze Level zum Laufen und Springen
- [Beispiel Cat Platformer](/examples/cat-platformer): ein vollständiges
  Jump-'n'-Run
- [Operators in der Referenz](/reference/Operators): `map`, `constrain`, `lerp`
  und mehr
