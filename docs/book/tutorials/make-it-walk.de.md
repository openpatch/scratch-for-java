---
name: Lauf los
translationOf: ef4a527248
---

# Lauf los

Bisher waren deine Figuren ein einziges starres Bild, das herumrutscht. In
diesem Kapitel bewegen sie die Beine.

![ein Alien, das nach links und rechts läuft und dabei die Beine bewegt](/assets/make-it-walk-2.gif)

Animation klingt kompliziert, ist es aber nicht: Es sind **zwei Bilder, die
immer wieder getauscht werden**. Sobald du das gesehen hast, geht es im Rest
des Kapitels darum, Scratch for Java das Tauschen für dich erledigen zu lassen.

Hier brauchst du keine heruntergeladene Datei.

## Schritt 1: Zwei Kostüme

Eine Figur kann so viele Kostüme haben, wie du willst. Gib ihr zwei, und sie
fängt mit dem ersten an.

```java
import org.openpatch.scratch.*;

public class Walker extends Sprite {
  public Walker() {
    this.addCostume("alienGreen_walk1");
    this.addCostume("alienGreen_walk2");
    this.setSize(60);
  }
}
```

Stell sie wie gewohnt auf eine Bühne, und du siehst das Alien stillstehen: Es
trägt Kostüm eins und wechselt nie.

## Schritt 2: Von Hand tauschen

`nextCostume()` wechselt zum nächsten Kostüm und springt am Ende wieder zum
ersten. Es ist der gleichnamige Scratch-Block:

:::scratchblock
wechsle zum nächsten Kostüm
:::

Wenn du es in `run()` aufrufst, wechselt es sechzigmal pro Sekunde. Das ist viel
zu schnell, um es zu sehen. Es braucht also einen Timer: `every(0.2)` ist
einmal pro Fünftelsekunde wahr und sonst falsch.

```java
  public void run() {
    if (this.getTimer().every(0.2)) {
      this.nextCostume();
    }
  }
```

![ein Alien, das auf der Stelle die Beine bewegt](/assets/make-it-walk-1.gif)

Das Alien läuft auf der Stelle. **Mehr ist Animation nicht.** Ändere `0.2` in
`0.05` und in `0.6` und schau, was passiert.

:::alert{info}

In Scratch hättest du dafür eine Schleife „wiederhole fortlaufend“ mit einem
Block „warte 0.2 Sekunden“ darin geschrieben. Java hat kein Warten pro Figur,
also erledigt ein Timer dieselbe Aufgabe: `run()` wird ständig aufgerufen, und
der Timer entscheidet, wann etwas passiert.

:::

**Zwischenstand prüfen.** Die Beine wechseln das Kostüm, während die Figur am
selben Ort bleibt. Wenn du nur ein Bild siehst, prüfe, ob beide Kostüme im
Konstruktor stehen.

## Schritt 3: Die Bibliothek machen lassen

Zwei Kostüme und ein Timer gehen gut. Sechs Kostüme, dazu ein Sprung und eine
Stehpose, und dein `run()` füllt sich mit Zählerei.

Jede Figur kann das schon. Du gibst der Animation einen Namen und sagst, welche
Kostüme dazugehören:

```java
this.addAnimation("walk", "alienGreen_walk%d", 2);
```

Das `%d` ist ein Platzhalter für eine Zahl. Diese eine Zeile heißt: „Die
Animation namens walk besteht aus `alienGreen_walk1` und `alienGreen_walk2`.“
Die Bibliothek setzt die Zahl für dich ein. Deshalb heißen die eingebauten
Kostüme so, wie sie heißen.

## Schritt 4: Laufen, wenn du läufst

Bring jetzt Bewegung und Animation zusammen. Das Alien soll die Beine nur
bewegen, solange es wirklich irgendwohin geht, und sonst stillstehen.

```java
import org.openpatch.scratch.*;

public class Walker extends Sprite {
  public Walker() {
    this.addCostume("alienGreen_stand");
    this.addAnimation("walk", "alienGreen_walk%d", 2);
    this.setAnimationInterval(0.15);
    this.setSize(60);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setY(-50);
  }

  public void run() {
    boolean walking = false;

    if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.setDirection(90);
      this.move(3);
      walking = true;
    }
    if (this.isKeyPressed(KeyCode.LEFT)) {
      this.setDirection(-90);
      this.move(3);
      walking = true;
    }

    if (walking) {
      this.playAnimation("walk");
    } else {
      this.switchCostume("alienGreen_stand");
    }

    this.ifOnEdgeBounce();
  }
}
```

Und eine Bühne dafür:

```java
import org.openpatch.scratch.*;

public class WalkStage extends Stage {
  public WalkStage() {
    this.addBackdrop("background");
    this.add(new Walker());
  }

  public static void main(String[] args) {
    Window myWindow = new Window(500, 260);
    myWindow.setStage(new WalkStage());
  }
}
```

Hier läuft es. Drücke **Starten** und benutze dann die Pfeiltasten. Der Code lässt
sich ändern: Ändere `3` in `8` und starte noch einmal.

:::codebude{height="520px"}

```java WalkStage.java
import org.openpatch.scratch.*;

void main() {
  Window myWindow = new Window(500, 260);
  myWindow.setStage(new WalkStage());
}

class WalkStage extends Stage {
  public WalkStage() {
    this.addBackdrop("background");
    this.add(new Walker());
  }
}

class Walker extends Sprite {
  public Walker() {
    this.addCostume("alienGreen_stand");
    this.addAnimation("walk", "alienGreen_walk%d", 2);
    this.setAnimationInterval(0.15);
    this.setSize(60);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setY(-50);
  }

  public void run() {
    boolean walking = false;

    if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.setDirection(90);
      this.move(3);
      walking = true;
    }
    if (this.isKeyPressed(KeyCode.LEFT)) {
      this.setDirection(-90);
      this.move(3);
      walking = true;
    }

    if (walking) {
      this.playAnimation("walk");
    } else {
      this.switchCostume("alienGreen_stand");
    }

    this.ifOnEdgeBounce();
  }
}
```

:::

Zwei Dinge sind neu:

- **`boolean walking`** merkt sich, ob in diesem Bild eine der beiden Tasten
  gedrückt war. So wird nach beiden Prüfungen einmal entschieden, welches
  Kostüm die Figur trägt.
- **`setAnimationInterval(0.15)`** ist dieselbe Idee wie die `0.2` in Schritt 2:
  wie viele Sekunden jedes Bild zu sehen ist.

## Das fertige Projekt

Wenn etwas nicht läuft, kannst du mit der fertigen Fassung vergleichen. Sie
braucht keine Dateien, nur die Bibliothek.

::archive[Projekt: Lauf los 100 %]{name="make-it-walk-100"}

## Zum Ausprobieren

Ändere das Tempo und zeig, welche Zeile das Bewegungstempo und welche
das Animationstempo bestimmt.

### Springen mit der Pfeiltaste nach oben

Lass das Alien springen, wenn du die Pfeiltaste nach oben drückst, und
`alienGreen_jump` tragen, solange es in der Luft ist.

:::collapsible{title="Tipp"}
Ein Sprung braucht ein :t[Attribut]{#field} für die Geschwindigkeit nach oben,
`ySpeed`. Die Pfeiltaste nach oben setzt es am Boden auf `10`. In jedem Bild
bewegt sich das Alien um `ySpeed` nach oben, und `ySpeed` wird ein wenig
kleiner. So wird das Alien langsamer und fällt zurück. Wenn es wieder am Boden
ist (y: -50), bleibt es stehen.
:::

:::collapsible{title="Lösung"}

```java
import org.openpatch.scratch.*;

public class Walker extends Sprite {
  private double ySpeed = 0;

  public Walker() {
    this.addCostume("alienGreen_stand");
    this.addCostume("alienGreen_jump");
    this.addAnimation("walk", "alienGreen_walk%d", 2);
    this.setAnimationInterval(0.15);
    this.setSize(60);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setY(-50);
  }

  public void run() {
    boolean walking = false;

    if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.setDirection(90);
      this.move(3);
      walking = true;
    }
    if (this.isKeyPressed(KeyCode.LEFT)) {
      this.setDirection(-90);
      this.move(3);
      walking = true;
    }

    boolean onGround = this.getY() <= -50;
    if (onGround && this.isKeyPressed(KeyCode.UP)) {
      this.ySpeed = 10;
    }
    this.changeY(this.ySpeed);
    this.ySpeed = this.ySpeed - 0.5;
    if (this.getY() <= -50) {
      this.setY(-50);
      this.ySpeed = 0;
    }

    if (this.getY() > -50) {
      this.switchCostume("alienGreen_jump");
    } else if (walking) {
      this.playAnimation("walk");
    } else {
      this.switchCostume("alienGreen_stand");
    }

    this.ifOnEdgeBounce();
  }
}
```

:::

### Eine andere Figur

Tausche das Alien gegen eine andere Figur.

:::collapsible{title="Tipp"}
Die Seite [eingebaute Figuren](/sprites) hat Laufbewegungen für
`bunny1_walk%d`, `alienBlue_walk%d`, `alienPink_walk%d` und andere. Das Muster
ist immer dasselbe.
:::

:::collapsible{title="Lösung"}
Ersetze `alienGreen` an allen drei Stellen durch `alienPink`: zweimal
`alienPink_stand` und `alienPink_walk%d` in `addAnimation`.
:::

### Rennen mit Shift

Lass das Alien schneller laufen *und* schneller animieren, solange du Shift
gedrückt hältst.

:::collapsible{title="Tipp"}
Benutze eine Variable `speed` statt der `3` in `move`. Setze sie auf `6`,
solange `KeyCode.SHIFT` gedrückt ist, und mach das Animationsintervall halb so
lang.
:::

:::collapsible{title="Lösung"}
Der Anfang von `run()`:

```java
public void run() {
  boolean walking = false;
  int speed = 3;
  this.setAnimationInterval(0.15);
  if (this.isKeyPressed(KeyCode.SHIFT)) {
    speed = 6;
    this.setAnimationInterval(0.075);
  }

  if (this.isKeyPressed(KeyCode.RIGHT)) {
    this.setDirection(90);
    this.move(speed);
    walking = true;
  }
  // und move(speed) auch für die Pfeiltaste nach links
}
```

:::
