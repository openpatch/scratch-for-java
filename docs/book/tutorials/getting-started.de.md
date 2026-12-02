---
name: Dein erstes Programm
translationOf: 7579dac504
---

# Dein erstes Programm

Wenn du schon mit [Scratch](https://scratch.mit.edu) gearbeitet hast, kennst du
das meiste auf dieser Seite schon. Eine Figur, eine Bühne, Kostüme, `move`,
`say`, `when key pressed`: Scratch for Java behält all diese Namen. Neu ist,
dass du sie schreibst, statt sie zu ziehen.

Auf dieser Seite bringst du eine Figur auf dem Bildschirm zum Laufen. Das dauert
etwa zehn Minuten, und du musst kein einziges Bild herunterladen.

:::alert{info}
Du kannst diese ganze Seite im Browser machen: Jeder Codekasten mit einem
**▶** ist ein echter Editor. Arbeitest du lieber in Studio oder VS Code? Dann
richte es zuerst mit [Installieren](/install) ein und komm dann zurück.
:::

## Schritt 1: Eine Figur auf der Bühne

Leg eine Klasse namens `MyStage` an und schreib diese Zeilen hinein:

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

Bei `main` startet das Programm. Die erste Zeile darin öffnet ein Fenster, 480
Pixel breit und 360 hoch. Die zweite setzt deine Bühne hinein. Übersetze das
Programm, klicke dann mit der rechten Maustaste auf den Kasten `MyStage` und
wähle `void main(String[] args)`. Ein Fenster mit einem Hasen öffnet sich.

Hier läuft dasselbe Programm direkt auf dieser Seite. Drücke **▶**, um es zu
starten, und ändere es ruhig, es ist ein echter Editor. Zwei kleine
Unterschiede zum Code oben: Es gibt kein `import`, weil im Browser alle Klassen
schon da sind, und `main` ist kurz geschrieben, als `void main()`. Das erlaubt
Java seit Version 25.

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

Das ist ein ganzes Programm. Sieben Zeilen und nirgends eine Bilddatei.

Der Rest dieser Webseite funktioniert wie dieser Kasten. Jedes Tutorial endet
mit seinem Projekt, das auf der Seite läuft, und die [Referenz](/reference) hat
für jede Methode ein kleines Programm, etwa für `move`, `say` oder
`whenKeyPressed`, das du dort starten und ändern kannst. So findest du am
schnellsten heraus, was eine Methode tut. Schreib das `import` wieder an den
Anfang einer Kopie, dann läuft sie auch in deinem eigenen Projekt: Beim
`void main()` startet Java es.

:::alert{info}

`"bunny1_stand"` ist eines von 838 Bildern, die bei Scratch for Java dabei
sind. Du musst nie eines im Internet suchen oder in einen Ordner legen. Auf der
Seite [Figuren](/sprites) siehst du alle. Ein Klick auf eines kopiert die Zeile,
die es benutzt.

:::

Zeile für Zeile:

- **Zeile 1** holt Scratch for Java herein. Ein `import` reicht für alles auf
  dieser Seite.
- **Zeile 3** sagt: `MyStage` *ist eine* `Stage`. In Scratch hat jedes Projekt
  eine Bühne. Hier machst du deine eigene, und sie kann schon alles, was eine
  Bühne kann.
- **Zeile 5** erzeugt eine Figur, wie ein Klick auf „Figur hinzufügen“.
- **Zeile 6** gibt ihr ein Kostüm, über seinen Namen.
- **Zeile 7** stellt sie auf die Bühne. In Scratch erscheint eine neue Figur von
  selbst. In Java musst du es sagen.

## Schritt 2: Bring sie zum Laufen

In Scratch hat jede Figur ihre eigenen Skripte. In Java bekommt jede Figur ihre
eigene Klasse.

Leg eine zweite Klasse namens `Bunny` an:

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

Das Wichtigste ist `run()`. Es wird etwa 60-mal pro Sekunde aufgerufen, solange
die Figur auf einer Bühne ist. Es ist also die Java-Fassung hiervon:

:::scratchblock
Wenn @greenFlag angeklickt wird
wiederhole fortlaufend
falls <Taste (Pfeil nach rechts v) gedrückt?>, dann
setze Richtung auf (90) Grad
gehe (4) er Schritt
:::

In Java gibt es kein `wiederhole fortlaufend`, weil `run()` schon das Innere der
Schleife ist.

Ändere jetzt `MyStage` so, dass sie die neue Figur benutzt, und gib der Bühne
ein Bühnenbild:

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

Starte es noch einmal und halte die Pfeiltasten nach links und rechts gedrückt:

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

Klicke einmal auf die Bühne, damit sie die Tastatur bekommt, und halte dann die
Pfeiltasten. Ändere `4` in `12` oder `bunny1_stand` in `alienGreen_stand` und
starte noch einmal.

## Was gerade passiert ist

| In Scratch hast du… | In Java… |
|---|---|
| auf „Figur hinzufügen“ geklickt | schreibst du `new Bunny()` |
| ein Kostüm hineingezogen | schreibst du `addCostume("bunny1_stand")` |
| Blöcke unter „Wenn die grüne Flagge angeklickt wird“ gelegt | schreibst du sie in `run()` |
| eine Schleife „wiederhole fortlaufend“ benutzt | lässt du `run()` für dich wiederholen |
| einer Figur einen Namen gegeben, den du selten brauchtest | brauchst du den Namen, um überhaupt mit ihr zu reden |

Auf dieser Seite kamen vier neue Wörter vor. `MyStage` und `Bunny` sind
:t[Klassen]{#class}, also Baupläne. `new Bunny()` macht aus dem Bauplan ein
:t[Objekt]{#object}. `public Bunny() { ... }` ist der
:t[Konstruktor]{#constructor}, der das Objekt einmal einrichtet. `run()` ist eine
:t[Methode]{#method}, die die Bibliothek in jedem :t[Bild]{#frame} für dich
aufruft. Klicke auf ein Wort, um zu lesen, was es bedeutet, oder sieh im
[Glossar](/glossary) nach.

## Das fertige Projekt

Wenn etwas nicht läuft, kannst du mit der fertigen Fassung vergleichen. Sie
braucht keine Dateien, nur die Bibliothek.

::archive[Projekt: Dein erstes Programm 100 %]{name="getting-started-100"}

## Wie es weitergeht

- **[Lauf los](/tutorials/make-it-walk)**: das nächste Kapitel, mit mehreren
  Kostümen, Timern und Animation. Alle [sieben Tutorials](/tutorials) bauen auf
  dieser Seite auf, und jedes endet mit seinem Projekt, das im Browser läuft.
- **[Hüpfender Igel](/tutorials/bouncy-hedgehog)**: dein erstes richtiges Spiel,
  Schritt für Schritt.
- **[Referenz](/reference)**: jede Methode, der Scratch-Block, den sie ersetzt,
  und ein Beispiel, das du direkt dort starten und ändern kannst.
- **[Figuren](/sprites)** und **[Klänge](/sounds)**: alles, was eingebaut ist,
  mit einem Suchfeld.
- **[Unterschiede zu Scratch](/coming-from-scratch/differences)**: die wenigen
  Stellen, an denen Java anderes Denken verlangt.

:::alert{warn}

Du kommst nicht weiter? Die zwei häufigsten ersten Fehler sind ein Tippfehler im
Kostümnamen (Scratch for Java sagt es dir und schlägt den ähnlichsten Namen vor)
und ein vergessenes `this.add(...)`. Dann gibt es die Figur zwar, aber nicht auf
der Bühne, und es erscheint nichts.

:::
