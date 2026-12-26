---
name: Münzen fangen
translationOf: 2209624145
---

# Münzen fangen

Münzen fallen vom Himmel, und du fängst sie. Das ist das erste Projekt mit einem
**Punktestand**, also das erste Projekt, das sich etwas merken muss.

![ein Alien fängt fallende Münzen, während der Punktestand hochzählt](/assets/catch-the-coins.gif)

Du brauchst nur die drei Klassen unten. Jedes Bild und jeder Klang ist bei
Scratch for Java dabei.

## Schritt 1: Der Fänger

Leg eine Klasse namens `Basket` an. Sie hat dieselbe Steuerung mit den
Pfeiltasten wie [dein erstes Programm](/tutorials/getting-started), nur weiter
unten auf der Bühne.

```java
import org.openpatch.scratch.*;

public class Basket extends Sprite {
  public Basket() {
    this.addCostume("alienGreen_stand");
    this.setSize(35);
    this.setY(-150);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.setDirection(90);
      this.move(5);
    }
    if (this.isKeyPressed(KeyCode.LEFT)) {
      this.setDirection(-90);
      this.move(5);
    }
    this.ifOnEdgeBounce();
  }
}
```

**Zwischenstand prüfen.** Starte den Fänger und teste beide Pfeiltasten.
Er sollte sich am unteren Bühnenrand nach links und rechts bewegen. Münzen
kommen im nächsten Schritt. Wenn er stehen bleibt, klicke zuerst auf die Bühne.

:::codebude{height="480px"}

```java CatcherCheck.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(600, 400);
  window.setStage(new CatcherStage());
}

class CatcherStage extends Stage {
  public CatcherStage() {
    this.addBackdrop("background");
    this.add(new Basket());
  }
}

class Basket extends Sprite {
  public Basket() {
    this.addCostume("alienGreen_stand");
    this.setSize(35);
    this.setY(-150);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.setDirection(90);
      this.move(5);
    }
    if (this.isKeyPressed(KeyCode.LEFT)) {
      this.setDirection(-90);
      this.move(5);
    }
    this.ifOnEdgeBounce();
  }
}
```

:::

## Schritt 2: Eine fallende Münze

Leg eine Klasse namens `Coin` an. Hier kommen zwei neue Ideen vor.

Die erste ist **eine eigene Methode**. `dropFromTop()` ist keine Methode von
Scratch for Java. Du erfindest sie, weil du dieselben drei Zeilen an zwei Stellen
brauchst. In Scratch ist das ein eigener Block.

Die zweite ist `Random.randomInt(a, b)`, das eine ganze Zahl zwischen `a` und `b`
liefert. Das ist der Block „Zufallszahl von … bis …“.

```java
import org.openpatch.scratch.*;

public class Coin extends Sprite {
  public Coin() {
    this.addCostume("coinGold");
    this.setSize(40);
    this.dropFromTop();
  }

  private void dropFromTop() {
    this.setX(Random.randomInt(-270, 270));
    this.setY(Random.randomInt(200, 400));
  }

  public void run() {
    this.changeY(-3);

    if (this.isTouchingSprite(Basket.class)) {
      ((CatchStage) this.getStage()).addPoint();
      this.dropFromTop();
    }

    if (this.getY() < -200) {
      this.dropFromTop();
    }
  }
}
```

:::alert{info}

`isTouchingSprite(Basket.class)` fragt: „Berühre ich *irgendeinen* Korb?“, statt
eine bestimmte Figur zu nennen. Deshalb muss die Münze nicht wissen, welcher
Korb es gibt.

:::

Die Münzen starten in zufälliger Höhe *über* der Bühne. So fallen sie nicht alle
in einer ordentlichen Reihe.

## Schritt 3: Die Bühne, die zählt

Der Punktestand gehört auf die Bühne, weil er zum ganzen Spiel gehört und nicht
zu einer Münze.

```java
import org.openpatch.scratch.*;

public class CatchStage extends Stage {
  private Text scoreText = new Text();
  private int score = 0;

  public CatchStage() {
    this.addBackdrop("background");
    this.addSound("handleCoins");

    this.scoreText.setPosition(0, 170);
    this.scoreText.setTextSize(22);
    this.add(this.scoreText);
    this.showScore();

    this.add(new Basket());
    for (int i = 0; i < 4; i++) {
      this.add(new Coin());
    }
  }

  public void addPoint() {
    this.score = this.score + 1;
    this.playSound("handleCoins");
    this.showScore();
  }

  private void showScore() {
    this.scoreText.showText("Münzen: " + this.score);
  }

  public static void main(String[] args) {
    Window myWindow = new Window(600, 400);
    myWindow.setStage(new CatchStage());
  }
}
```

Starte es mit einem Rechtsklick auf `CatchStage` und `void main(String[] args)`.

Alle drei Klassen zusammen laufen hier. Klicke auf die Bühne und benutze die
Pfeiltasten:

:::codebude{height="560px"}

```java CatchStage.java
import org.openpatch.scratch.*;

void main() {
  Window myWindow = new Window(600, 400);
  myWindow.setStage(new CatchStage());
}

class CatchStage extends Stage {
  private Text scoreText = new Text();
  private int score = 0;

  public CatchStage() {
    this.addBackdrop("background");
    this.addSound("handleCoins");

    this.scoreText.setPosition(0, 170);
    this.scoreText.setTextSize(22);
    this.add(this.scoreText);
    this.showScore();

    this.add(new Basket());
    for (int i = 0; i < 4; i++) {
      this.add(new Coin());
    }
  }

  public void addPoint() {
    this.score = this.score + 1;
    this.playSound("handleCoins");
    this.showScore();
  }

  private void showScore() {
    this.scoreText.showText("Münzen: " + this.score);
  }
}

class Basket extends Sprite {
  public Basket() {
    this.addCostume("alienGreen_stand");
    this.setSize(35);
    this.setY(-150);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.setDirection(90);
      this.move(5);
    }
    if (this.isKeyPressed(KeyCode.LEFT)) {
      this.setDirection(-90);
      this.move(5);
    }
    this.ifOnEdgeBounce();
  }
}

class Coin extends Sprite {
  public Coin() {
    this.addCostume("coinGold");
    this.setSize(40);
    this.dropFromTop();
  }

  private void dropFromTop() {
    this.setX(Random.randomInt(-270, 270));
    this.setY(Random.randomInt(200, 400));
  }

  public void run() {
    this.changeY(-3);

    if (this.isTouchingSprite(Basket.class)) {
      ((CatchStage) this.getStage()).addPoint();
      this.dropFromTop();
    }

    if (this.getY() < -200) {
      this.dropFromTop();
    }
  }
}
```

:::

Drei Dinge lohnen einen Blick:

- **`private int score`** ist eine Variable, die zur Bühne gehört. In Scratch
  hättest du eine Variable „für alle Figuren“ angelegt. Das ist dieselbe Idee:
  eine Zahl, die das ganze Spiel teilt.
- **Die `for`-Schleife** erzeugt vier Münzen. In Scratch hättest du die Figur
  viermal von Hand kopiert.
- **`addPoint()`** wird von der Münze aufgerufen. Eine Münze kann den
  Punktestand der Bühne nicht direkt ändern, also bietet die Bühne eine Methode
  dafür an. Das bedeutet `((CatchStage) this.getStage()).addPoint()`: „Bitte
  meine Bühne, einen Punkt dazuzuzählen.“

## Das fertige Projekt

Wenn etwas nicht läuft, kannst du mit der fertigen Fassung vergleichen. Sie
braucht keine Dateien, nur die Bibliothek.

::archive[Projekt: Münzen fangen 100 %]{name="catch-the-coins-100"}

## Zum Ausprobieren

Ändere zum Beispiel die Zahl der Münzen. Erkläre danach, welche Zeile
eine neue Münze erzeugt und warum es trotzdem nur einen Punktestand gibt.

### Immer schneller

Lass die Münzen schneller fallen, je mehr du gefangen hast.

:::collapsible{title="Tipp"}
Gib `Coin` ein :t[Attribut]{#field} `speed` und benutze es in `changeY`. Jedes
Mal, wenn die Münze gefangen wird, machst du `speed` ein wenig größer.
:::

:::collapsible{title="Lösung"}
Jede Münze wird bei jedem Fang schneller. Je mehr du fängst, desto schneller
fallen sie.

```java
import org.openpatch.scratch.*;

public class Coin extends Sprite {
  private double speed = 3;

  public Coin() {
    this.addCostume("coinGold");
    this.setSize(40);
    this.dropFromTop();
  }

  private void dropFromTop() {
    this.setX(Random.randomInt(-270, 270));
    this.setY(Random.randomInt(200, 400));
  }

  public void run() {
    this.changeY(-this.speed);

    if (this.isTouchingSprite(Basket.class)) {
      ((CatchStage) this.getStage()).addPoint();
      this.speed = this.speed + 0.5;
      this.dropFromTop();
    }

    if (this.getY() < -200) {
      this.dropFromTop();
    }
  }
}
```

:::

### Vorsicht, Bomben

Füge eine Bombe hinzu, die dich einen Punkt kostet. `bomb` ist eine der
[eingebauten Figuren](/sprites).

:::collapsible{title="Tipp"}
Eine Bombe verhält sich fast wie eine Münze. Fang also mit einer Kopie der
Klasse `Coin` an und nenn sie `Bomb`. Die Bühne braucht neben `addPoint()` eine
zweite Methode, `removePoint()`.
:::

:::collapsible{title="Lösung"}

```java
import org.openpatch.scratch.*;

public class Bomb extends Sprite {
  public Bomb() {
    this.addCostume("bomb");
    this.setSize(40);
    this.dropFromTop();
  }

  private void dropFromTop() {
    this.setX(Random.randomInt(-270, 270));
    this.setY(Random.randomInt(300, 600));
  }

  public void run() {
    this.changeY(-4);

    if (this.isTouchingSprite(Basket.class)) {
      ((CatchStage) this.getStage()).removePoint();
      this.dropFromTop();
    }

    if (this.getY() < -200) {
      this.dropFromTop();
    }
  }
}
```

Die Bühne fügt eine Bombe hinzu und bekommt die neue Methode:

```java
import org.openpatch.scratch.*;

public class CatchStage extends Stage {
  private Text scoreText = new Text();
  private int score = 0;

  public CatchStage() {
    this.addBackdrop("background");
    this.addSound("handleCoins");

    this.scoreText.setPosition(0, 170);
    this.scoreText.setTextSize(22);
    this.add(this.scoreText);
    this.showScore();

    this.add(new Basket());
    for (int i = 0; i < 4; i++) {
      this.add(new Coin());
    }
    this.add(new Bomb());
  }

  public void addPoint() {
    this.score = this.score + 1;
    this.playSound("handleCoins");
    this.showScore();
  }

  public void removePoint() {
    this.score = this.score - 1;
    this.showScore();
  }

  private void showScore() {
    this.scoreText.showText("Münzen: " + this.score);
  }

  public static void main(String[] args) {
    Window myWindow = new Window(600, 400);
    myWindow.setStage(new CatchStage());
  }
}
```

:::

### Dreißig Sekunden

Halte das Spiel nach 30 Sekunden an.

:::collapsible{title="Tipp"}
Die Bühne hat auch ein `run()` und einen Timer: `this.getTimer().after(30)` ist
wahr, sobald 30 Sekunden vergangen sind. `Window.getInstance().pause()` hält das
Spiel an und lässt das letzte Bild stehen.
:::

:::collapsible{title="Lösung"}
Füge diese Methode zu `CatchStage` hinzu:

```java
public void run() {
  if (this.getTimer().after(30)) {
    this.scoreText.showText("Die Zeit ist um! Münzen: " + this.score);
    Window.getInstance().pause();
  }
}
```

:::
