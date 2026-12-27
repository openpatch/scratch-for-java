---
name: Ochs am Berg
translationOf: b764b6eed7
---

# Ochs am Berg

Eine Biene, ein Marienkäfer und eine Schnecke rennen über die Bühne, aber nur,
solange der Schiedsrichter es erlaubt. Das ist das Spiel vom Schulhof, und es
ist das erste Projekt, in dem sich Figuren **Nachrichten schicken**.

![eine Biene, ein Marienkäfer und eine Schnecke rennen, während ein Schild Stop und Go zeigt](/assets/red-light-green-light.gif)

Hier brauchst du keine heruntergeladene Datei.

## Welches Problem Nachrichten lösen

Der Schiedsrichter muss drei Läufer starten und anhalten. Du könntest ihm eine
Liste aller Läufer geben und bei jedem eine Methode aufrufen. Das klappt, bis du
einen vierten Läufer hinzufügst. Dann musst du daran denken, ihn auch in die
Liste zu schreiben.

Nachrichten drehen das um. Der Schiedsrichter **ruft** und kümmert sich nicht
darum, wer zuhört:

:::scratchblock
sende [los v] an alle
:::

Jede Figur, die will, kann zuhören:

:::scratchblock
Wenn ich [los v] empfange
:::

Füg einen vierten Läufer hinzu, und er hört von selbst zu. Der Schiedsrichter
ändert sich nie.

## Schritt 1: Der Schiedsrichter

Der Schiedsrichter wechselt alle paar Sekunden zwischen Stopp und Los und sagt
es an. `broadcast` schickt die Nachricht an jede Figur auf der Bühne.

```java
import org.openpatch.scratch.*;

public class Referee extends Sprite {
  private boolean green = false;

  public Referee() {
    this.addCostume("sign");
    this.setSize(45);
    this.setPosition(-250, 110);
  }

  public void run() {
    if (this.getTimer().every(2.2)) {
      this.green = !this.green;
      if (this.green) {
        this.say("Los!");
        this.broadcast("los");
      } else {
        this.say("Stopp!");
        this.broadcast("stopp");
      }
    }
  }
}
```

`this.green = !this.green` macht aus wahr falsch und wieder zurück. So sagst du
kurz: „Wechsel zum anderen.“

## Schritt 2: Ein Läufer, der zuhört

`whenIReceive` wird auf jeder Figur aufgerufen, wann immer jemand eine Nachricht
sendet. Die Nachricht kommt als Text an, also prüft der Läufer, welche es war.

```java
import org.openpatch.scratch.*;

public class Racer extends Sprite {
  private String creature;
  private double speed;
  private boolean running = false;

  public Racer(String creature, double y, double speed) {
    this.creature = creature;
    this.speed = speed;
    this.addCostume(creature);
    this.addCostume(creature + "_move");
    this.setSize(45);
    this.setPosition(-260, y);
  }

  public void whenIReceive(String message) {
    if (message.equals("los")) {
      this.running = true;
    }
    if (message.equals("stopp")) {
      this.running = false;
      this.switchCostume(this.creature);
    }
  }

  public void run() {
    if (!this.running) {
      return;
    }
    this.changeX(this.speed);
    if (this.getTimer().every(0.15)) {
      this.nextCostume();
    }
    if (this.getX() > 170) {
      this.say("Gewonnen!");
      this.running = false;
    }
  }
}
```

:::alert{info}

Texte vergleichst du mit `equals`, nicht mit `==`. `message == "los"` fragt, ob
es *dasselbe Stück Text im Speicher* ist. Das meinst du nicht.
`message.equals("los")` fragt, ob beide *dasselbe sagen*. Das meinst du.

:::

Der Läufer erwähnt den Schiedsrichter nie, und der Schiedsrichter erwähnt den
Läufer nie. Keiner weiß, dass es den anderen gibt.

**Sag vorher, was passiert.** Welche Nachricht setzt `running` auf `true`?
Beobachte gleich das Schild und einen Läufer. Er sollte bei „Los!“ loslaufen
und bei „Stopp!“ stehen bleiben.

## Schritt 3: Eine Klasse, drei Läufer

Schau dir den Konstruktor an: `Racer(String creature, double y, double speed)`.
Bisher hast du Figuren nur mit `new Something()` erzeugt. Gibst du dem
Konstruktor **Parameter**, kann eine Klasse drei verschiedene Läufer erzeugen.

```java
import org.openpatch.scratch.*;

public class RaceStage extends Stage {
  public RaceStage() {
    this.addBackdrop("background");

    this.add(new Referee());
    this.add(new Racer("bee", 60, 2.2));
    this.add(new Racer("ladybug", 0, 1.6));
    this.add(new Racer("snail", -60, 1.0));
  }

  public static void main(String[] args) {
    Window myWindow = new Window(600, 340);
    myWindow.setStage(new RaceStage());
  }
}
```

Auch der Kostümname ist ein Parameter. Weil jedes Tier in der eingebauten
Sammlung ein passendes `_move`-Kostüm hat, gibt `creature + "_move"` dem Läufer
sein zweites Bild, ohne dass du es zweimal nennen musst.

Hier ist das ganze Rennen. Diesmal musst du keine Taste drücken: Achte auf das
Schild und füge einen vierten Läufer hinzu, um zu sehen, dass es dem
Schiedsrichter wirklich egal ist:

:::codebude{height="560px"}

```java RaceStage.java
import org.openpatch.scratch.*;

void main() {
  Window myWindow = new Window(600, 340);
  myWindow.setStage(new RaceStage());
}

class RaceStage extends Stage {
  public RaceStage() {
    this.addBackdrop("background");

    this.add(new Referee());
    this.add(new Racer("bee", 60, 2.2));
    this.add(new Racer("ladybug", 0, 1.6));
    this.add(new Racer("snail", -60, 1.0));
  }
}

class Referee extends Sprite {
  private boolean green = false;

  public Referee() {
    this.addCostume("sign");
    this.setSize(45);
    this.setPosition(-250, 110);
  }

  public void run() {
    if (this.getTimer().every(2.2)) {
      this.green = !this.green;
      if (this.green) {
        this.say("Los!");
        this.broadcast("los");
      } else {
        this.say("Stopp!");
        this.broadcast("stopp");
      }
    }
  }
}

class Racer extends Sprite {
  private String creature;
  private double speed;
  private boolean running = false;

  public Racer(String creature, double y, double speed) {
    this.creature = creature;
    this.speed = speed;
    this.addCostume(creature);
    this.addCostume(creature + "_move");
    this.setSize(45);
    this.setPosition(-260, y);
  }

  public void whenIReceive(String message) {
    if (message.equals("los")) {
      this.running = true;
    }
    if (message.equals("stopp")) {
      this.running = false;
      this.switchCostume(this.creature);
    }
  }

  public void run() {
    if (!this.running) {
      return;
    }
    this.changeX(this.speed);
    if (this.getTimer().every(0.15)) {
      this.nextCostume();
    }
    if (this.getX() > 170) {
      this.say("Gewonnen!");
      this.running = false;
    }
  }
}
```

:::

In Scratch wären das drei getrennte Figuren gewesen, jede mit ihrer eigenen
Kopie derselben Skripte, und eine Änderung hätte drei Änderungen bedeutet.

## Das fertige Projekt

Wenn etwas nicht läuft, kannst du mit der fertigen Fassung vergleichen. Sie
braucht keine Dateien, nur die Bibliothek.

::archive[Projekt: Ochs am Berg 100 %]{name="red-light-green-light-100"}

## Zum Ausprobieren

Erkläre bei deiner Änderung, welche Nachricht gesendet wird und welche
Figuren darauf reagieren.

### Ein vierter Läufer

Füge einen vierten Läufer hinzu. `frog` und `fishGreen` haben beide ein
`_move`-Kostüm.

:::collapsible{title="Tipp"}
`Racer` funktioniert schon für jedes Tier. Du brauchst nur eine Zeile mehr in
der Bühne.
:::

:::collapsible{title="Lösung"}
Im Konstruktor von `RaceStage`:

```java
this.add(new Racer("frog", -120, 1.3));
```

Der Schiedsrichter braucht keine Änderung. Er sendet an alle, die zuhören, egal
wie viele es sind.
:::

### Zurück an den Start

Drücke R, um alle zurück an den Start zu schicken.

:::collapsible{title="Tipp"}
Der Schiedsrichter kann in `whenKeyPressed` eine dritte Nachricht senden,
`"zurück"`. Die Läufer hören in `whenIReceive` schon zu. Sie brauchen ein `if`
mehr.
:::

:::collapsible{title="Lösung"}
In `Referee`:

```java
public void whenKeyPressed(KeyCode key) {
  if (key == KeyCode.R) {
    this.broadcast("zurück");
  }
}
```

In `Racer`:

```java
public void whenIReceive(String message) {
  if (message.equals("los")) {
    this.running = true;
  }
  if (message.equals("stopp")) {
    this.running = false;
    this.switchCostume(this.creature);
  }
  if (message.equals("zurück")) {
    this.running = false;
    this.switchCostume(this.creature);
    this.setX(-260);
  }
}
```

:::

### Unberechenbar

Lass den Schiedsrichter eine zufällige Zeit warten statt immer 2,2 Sekunden.
Dann lässt sich das Stopp nicht vorhersagen.

:::collapsible{title="Tipp"}
Speichere die Wartezeit in einem :t[Attribut]{#field}, statt `2.2` zu schreiben.
Wähle bei jedem Wechsel mit `Random.random` eine neue zufällige Zeit.
:::

:::collapsible{title="Lösung"}

```java
import org.openpatch.scratch.*;

public class Referee extends Sprite {
  private boolean green = false;
  private double delay = 2.2;

  public Referee() {
    this.addCostume("sign");
    this.setSize(45);
    this.setPosition(-250, 110);
  }

  public void run() {
    if (this.getTimer().every(this.delay)) {
      this.green = !this.green;
      this.delay = Random.random(0.8, 3);
      if (this.green) {
        this.say("Los!");
        this.broadcast("los");
      } else {
        this.say("Stopp!");
        this.broadcast("stopp");
      }
    }
  }
}
```

:::
