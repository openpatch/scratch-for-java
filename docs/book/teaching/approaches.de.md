---
name: Multiple Approach Design
translationOf: def50983fd
---

# Multiple Approach Design

Scratch for Java legt nicht fest, wie du Objekte unterrichtest. Du kannst mit
einer Klasse anfangen und eigene Klassen später dazunehmen, oder ab der ersten
Stunde mit Klassen arbeiten. Diese Seite zeigt dasselbe kleine Projekt auf drei
Arten, damit du siehst, was jeder Zugang von deiner Lerngruppe verlangt.

Das Projekt: ein Hase, den du mit den Pfeiltasten steuerst, und eine Biene, die
hin und her fliegt.

Jede Fassung fängt gleich an. Das Programm öffnet ein Fenster und setzt eine
Bühne hinein:

```java
Window myWindow = new Window(480, 360);
myWindow.setStage(new Garden());
```

## Klassen später: eine Klasse

Das ganze Projekt ist eine Klasse, die Bühne. Die Figuren sind einfache
`Sprite`-Objekte, und das `run()` der Bühne steuert sie alle.

```java
import org.openpatch.scratch.*;

public class Garden extends Stage {
  private Sprite bunny = new Sprite();
  private Sprite bee = new Sprite();

  public Garden() {
    this.addBackdrop("background");
    bunny.addCostume("bunny1_stand");
    bunny.setSize(50);
    bunny.setPosition(-150, -100);
    this.add(bunny);
    bee.addCostume("bee");
    bee.setSize(50);
    bee.setRotationStyle(RotationStyle.LEFT_RIGHT);
    bee.setPosition(0, 100);
    this.add(bee);
  }

  // etwa 60-mal pro Sekunde, wie eine Schleife „wiederhole fortlaufend“
  public void run() {
    if (this.isKeyPressed(KeyCode.LEFT)) {
      bunny.changeX(-4);
    }
    if (this.isKeyPressed(KeyCode.RIGHT)) {
      bunny.changeX(4);
    }
    bee.move(3);
    bee.ifOnEdgeBounce();
  }

  public static void main(String[] args) {
    Window myWindow = new Window(480, 360);
    myWindow.setStage(new Garden());
  }
}
```

**Was die Lerngruppe kennenlernt:** ein `extends Stage`, Attribute, den
Konstruktor, `run()` und Aufrufe an Objekten (`bunny.changeX(-4)`). Eigene
Klassen müssen noch nicht entworfen werden.

**Der Preis:** In Scratch hat jede Figur ihre eigenen Skripte. Hier steht alles
Verhalten an einer Stelle. Mit jeder neuen Figur wächst das Programm zu einem
langen `run()`. Das ist der natürliche Moment für den nächsten Zugang.

## Klassen zuerst: eine Klasse pro Figur

Jede Figur ist eine eigene Klasse, wie eine Figur in Scratch mit ihren eigenen
Skripten. Die Bühne stellt die Figuren nur auf die Bühne.

```java
import org.openpatch.scratch.*;

class Bunny extends Sprite {
  public Bunny() {
    this.addCostume("bunny1_stand");
    this.setSize(50);
    this.setPosition(-150, -100);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.LEFT)) {
      this.changeX(-4);
    }
    if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.changeX(4);
    }
  }
}

class Bee extends Sprite {
  public Bee() {
    this.addCostume("bee");
    this.setSize(50);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setPosition(0, 100);
  }

  public void run() {
    this.move(3);
    this.ifOnEdgeBounce();
  }
}

public class Garden extends Stage {
  public Garden() {
    this.addBackdrop("background");
    this.add(new Bunny());
    this.add(new Bee());
  }

  public static void main(String[] args) {
    Window myWindow = new Window(480, 360);
    myWindow.setStage(new Garden());
  }
}
```

**Was die Lerngruppe kennenlernt:** Vererbung ab der ersten Stunde
(`extends Sprite`), `this` und ein `run()` pro Klasse.

**Warum es trotzdem klappt:** Du kannst Scratch und Java nebeneinanderlegen.

| In Scratch | In Java |
| --- | --- |
| Du klickst auf das Katzensymbol, um eine Figur hinzuzufügen, und wählst ihr Kostüm in einem Tab. | Der Konstruktor richtet die Figur ein: `this.addCostume("bunny1_stand")`. Code ersetzt das Klicken. |
| Eine Figur gibt es, sobald du sie anlegst. | Eine Figur ist auf der Bühne, sobald sie hinzugefügt wird: `this.add(new Bunny())`. |
| Jede Figur hat ihre eigenen Skripte. | Jede Figurenklasse hat ihr eigenes `run()`. |
| Die Blöcke sind von Anfang an da. | `extends Sprite` bringt die Methoden mit (`move`, `say`, `ifOnEdgeBounce`). |
| Der Name einer Figur ist eine Beschriftung. | Über einen Namen erreicht der Code ein Objekt: `Bunny bunny = new Bunny();` |
| Ein eigener Block oder eine Nachricht an eine andere Figur. | Eine Methode, an einem Objekt aufgerufen: `bunny.jump()`. |
| „warte 1 Sekunden“ hält ein Skript an. | `run()` darf nicht warten. Eine Figur zählt die Zeit stattdessen mit einem Timer: `this.getTimer().every(1)`. |

## Weiter: das Fenster und Animationen

Beide Zugänge führen zu denselben nächsten Schritten, sobald ein Bildschirm und
starre Bilder nicht mehr reichen.

**Mehr als ein Bildschirm.** Das Fenster gibt es schon in jedem Programm. Eine
eigene Klasse dafür kann entscheiden, welcher Bildschirm zuerst kommt, und jede
Bühne kann zu einer anderen wechseln:

```java
import org.openpatch.scratch.*;

class TitleStage extends Stage {
  public TitleStage() {
    this.addBackdrop("background");
    this.display("Leertaste zum Starten");
  }

  public void whenKeyPressed(KeyCode keyCode) {
    if (keyCode == KeyCode.SPACE) {
      Window.getInstance().transitionToStage(new Garden(), 0.5);
    }
  }
}

class Garden extends Stage {
  public Garden() {
    this.addBackdrop("background");
  }
}

public class GardenWindow extends Window {
  public GardenWindow() {
    super(480, 360);
    this.setStage(new TitleStage());
  }

  public static void main(String[] args) {
    new GardenWindow();
  }
}
```

**Animationen.** Eine Figur mit einer Animation spielt ihre Kostüme nacheinander
ab, in ihrem eigenen Tempo. Sie übernimmt das Timing, das in Scratch ein
„warte“-Block erledigt hat:

```java
import org.openpatch.scratch.*;

class Bunny extends Sprite {
  public Bunny() {
    this.addAnimation("walk", "bunny1_walk%d", 2);
    this.setSize(50);
    this.setPosition(-150, -100);
  }

  public void run() {
    this.playAnimation("walk");
    if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.changeX(4);
    }
  }
}
```

Das Tutorial [Weich den Felsen aus](/tutorials/dodge-the-rocks) geht diese
Schritte mit einem ganzen Spiel: einem Titelbildschirm, einem Spielbildschirm und
einer Fensterklasse, die sie zusammenhält.
