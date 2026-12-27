---
name: Zeit und Ereignisse
translationOf: 7fd63388bb
---

# Zeit und Ereignisse

Dein Code läuft zu zwei Arten von Zeitpunkten: **in jedem Bild**, in `run()`,
und **wenn etwas passiert**, in den `when…`-Methoden.

## In jedem Bild: `run()`

`run()` wird etwa 60-mal pro Sekunde aufgerufen, für die Bühne und für jede
Figur. Es ist die `wiederhole fortlaufend`-Schleife aus Scratch:

```java
public void run() {
  this.move(2);   // 2 Schritte pro Bild, etwa 120 Schritte pro Sekunde
}
```

Jeder Aufruf erledigt die Arbeit für ein Bild und endet dann. Schreib nie
`while (true)` in `run()`: Dann wird das nächste Bild nie gezeichnet, und das
Spiel hängt.

## Timer statt `warte`

Eine Figur kann nicht warten, weil `run()` in jedem Bild enden muss. Frag
stattdessen einen Timer, ob genug Zeit vergangen ist. Jede Figur und jede Bühne
hat einen:

:::codebude{height="440px"}

```java Blink.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new Blinker());
  window.setStage(stage);
}

class Blinker extends Sprite {
  public Blinker() {
    this.addCostume("closed", "alienGreen_stand");
    this.addCostume("open", "alienGreen_front");
  }

  public void run() {
    if (this.getTimer().every(1)) {
      this.nextCostume();
    }
  }
}
```

:::

| Timer-Methode | ist wahr |
| --- | --- |
| `every(1)` | einmal pro Sekunde, in den Bildern dazwischen falsch |
| `after(3)` | ab 3 Sekunden |
| `during(3)` | in den ersten 3 Sekunden, danach nie wieder |
| `interval(0.5)` | eine halbe Sekunde wahr, eine halbe Sekunde falsch, und so weiter |
| `getSeconds()` | (gibt die Sekunden seit dem Start oder dem letzten `reset()`) |

`reset()` startet den Timer wieder bei 0. Für mehrere Timer in einer Figur
erzeugst du eigene mit `new Timer()`.

Zeiten sind in **Sekunden** angegeben, wie in Scratch. Timer zählen Spielzeit.
Sie stehen also still, solange das Spiel pausiert ist.

## Dinge, die dauern

`say("Hallo!", 2)`, `glide(1, 100, 0)` und `ask("Name?")` starten etwas und
kehren sofort zurück. Die nächste Zeile wartet nicht. Wenn Dinge nacheinander
passieren sollen, merk dir in einer Variablen, bei welchem Schritt du bist:

:::codebude{height="440px"}

```java Steps.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new Guide());
  window.setStage(stage);
}

class Guide extends Sprite {
  private int step = 0;

  public Guide() {
    this.addCostume("alienPink_stand");
    this.setPosition(-150, 0);
  }

  public void run() {
    if (this.step == 0) {
      this.say("Pass auf!", 1.5);
      this.step = 1;
    } else if (this.step == 1 && this.getTimer().after(1.5)) {
      this.glide(1, 150, 0);
      this.step = 2;
    } else if (this.step == 2 && !this.isGliding()) {
      this.say("Tadaa!");
      this.step = 3;
    }
  }
}
```

:::

## Wenn etwas passiert

Schreib eine dieser Methoden in eine Figur oder Bühne, und die Bibliothek ruft
sie im richtigen Moment auf:

| Scratch | Java |
| --- | --- |
| :scratchblock[Wenn Taste [Leertaste v] gedrückt wird] | `whenKeyPressed(KeyCode key)` |
| :scratchblock[Wenn diese Figur angeklickt wird] | `whenClicked()` |
| :scratchblock[Wenn ich [Nachricht v] empfange] | `whenIReceive(String message)` |
| :scratchblock[Wenn das Bühnenbild zu [Nacht v] wechselt] | `whenBackdropSwitches(String name)` |
| :scratchblock[Wenn ich als Klon entstehe] | `whenStartsAsClone()` |

Der Name und der Parameter müssen genau stimmen. Sonst hält Java die Methode für
eine neue Methode von dir, und niemand ruft sie auf. Schreib `@Override` in die
Zeile darüber: Dann sagt Java dir, wenn der Name falsch ist.

## Nachrichten

`broadcast("start")` schickt eine Nachricht an die Bühne und an jede Figur
darauf. Ihr `whenIReceive` läuft sofort:

:::codebude{height="440px"}

```java Party.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Party());
}

class Party extends Stage {
  public Party() {
    for (int i = 0; i < 3; i++) {
      Dancer dancer = new Dancer();
      dancer.setPosition(-150 + i * 150, -50);
      this.add(dancer);
    }
    this.display("Klicke auf die Bühne und drücke die Leertaste");
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.SPACE) {
      this.broadcast("tanzen");
    }
  }
}

class Dancer extends Sprite {
  public Dancer() {
    this.addCostume("bee");
  }

  public void whenIReceive(String message) {
    if (message.equals("tanzen")) {
      this.turnRight(30);
      this.say("Juhu!", 1);
    }
  }
}
```

:::

Vergleiche Texte mit `equals`, nicht mit `==`.

Oft brauchst du gar keine Nachricht. Eine Figur kann eine Methode eines anderen
Objekts direkt aufrufen, zum Beispiel von `this.getStage()` oder von einer
Figur, die sie in einer Variablen hat.

## Eine Frage stellen

`ask` zeigt ein Feld zum Eintippen. `isAsking()` ist wahr, bis der Spieler Enter
drückt. Dann steht der Text in `getAnswer()`:

:::codebude{height="440px"}

```java Hello.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new Asker());
  window.setStage(stage);
}

class Asker extends Sprite {
  private boolean asked = false;

  public Asker() {
    this.addCostume("alienBlue_stand");
  }

  public void run() {
    if (!this.asked) {
      this.ask("Wie heißt du?");
      this.asked = true;
    } else if (!this.isAsking() && this.getAnswer() != null) {
      this.say("Hallo, " + this.getAnswer() + "!");
    }
  }
}
```

:::

`Integer.parseInt(this.getAnswer())` macht aus der Antwort eine Zahl.
[Zahlenraten](/tutorials/guess-the-number) baut ein Spiel darauf auf.

## Weiter

- [Tastatur, Maus und Controller](/guides/input)
- [Timer](/reference/Timer) in der Referenz
