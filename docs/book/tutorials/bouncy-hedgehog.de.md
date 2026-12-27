---
name: Hüpfender Igel
translationOf: 76a1d4b9ae
---

# Hüpfender Igel

Igel Spike rollt sich gern zu einer stacheligen Kugel zusammen und hüpft auf
seinem Trampolin, aber er ist etwas tollpatschig. Kannst du das Trampolin so
bewegen, dass er nie auf den Boden fällt?

In diesem Kapitel baust du ein ganzes Spiel selbst, mit allem aus den Kapiteln
davor: Figuren aus eigenen Klassen, Positionen, Tasten, `run()`, `if` und
Berühren. Am Ende tauschst du die Bilder gegen deine eigenen.

Einige Schritte sind mit **Du bist dran** markiert. Probier sie selbst, bevor du
die Lösung aufklappst.

## Schritt 1: Die Bühne

Leg eine Klasse `BouncyHedgehogStage` an:

```java
import org.openpatch.scratch.*;

public class BouncyHedgehogStage extends Stage {
  public BouncyHedgehogStage() {
    this.addBackdrop("background");
  }

  public static void main(String[] args) {
    Window myWindow = new Window(480, 360);
    myWindow.setStage(new BouncyHedgehogStage());
  }
}
```

Starte es. Du siehst das Bühnenbild und sonst noch nichts.

## Schritt 2: Das Trampolin

Das Trampolin ist eine Figur, also bekommt es eine eigene Klasse:

```java
import org.openpatch.scratch.*;

public class TrampolineSprite extends Sprite {
  public TrampolineSprite() {
    this.addCostume("spring");
    this.setSize(70);
  }
}
```

Zeile für Zeile:

- `public class TrampolineSprite extends Sprite` sagt, dass ein Trampolin eine
  Art Figur ist. Es kann alles, was eine Figur kann.
- `public TrampolineSprite() { ... }` ist der :t[Konstruktor]{#constructor}. Er
  läuft einmal, wenn ein Trampolin erzeugt wird, und richtet es ein: ein Kostüm
  und eine Größe.

Eine Klasse ist nur ein Bauplan, also hat sich auf der Bühne nichts geändert.
Erzeuge mit `new` ein Trampolin und füge es der Bühne hinzu:

```java
import org.openpatch.scratch.*;

public class BouncyHedgehogStage extends Stage {
  public BouncyHedgehogStage() {
    this.addBackdrop("background");
    this.add(new TrampolineSprite());
  }

  public static void main(String[] args) {
    Window myWindow = new Window(480, 360);
    myWindow.setStage(new BouncyHedgehogStage());
  }
}
```

Starte es noch einmal. Das Trampolin steht in der Mitte der Bühne.

## Schritt 3: Du bist dran: der Igel

Füge Spike genauso hinzu: eine Klasse `HedgehogSprite` mit dem Kostüm
`spikeBall1` und der Größe `40`, und eine Zeile in der Bühne, die ihn hinzufügt.

:::collapsible{title="Lösung"}

```java
import org.openpatch.scratch.*;

public class HedgehogSprite extends Sprite {
  public HedgehogSprite() {
    this.addCostume("spikeBall1");
    this.setSize(40);
  }
}
```

Und in `BouncyHedgehogStage`, unter dem Trampolin:

```java
this.add(new HedgehogSprite());
```

:::

## Schritt 4: Startpositionen

Beide Figuren stehen in der Mitte, übereinander. Das Trampolin gehört nach
unten. Füge seinem Konstruktor eine Zeile hinzu:

```java
this.setPosition(0, -120);
```

x: 0 ist die Mitte von links nach rechts, und y: -120 ist 120 Schritte unter der
Mitte.

**Du bist dran:** Setz Spike nach oben links, auf x: -180, y: 140.

:::collapsible{title="Lösung"}

Im Konstruktor von `HedgehogSprite`:

```java
this.setPosition(-180, 140);
```

:::

## Schritt 5: Das Trampolin bewegen

Die Pfeiltasten sollen das Trampolin bewegen. Die Bibliothek ruft
`whenKeyPressed` bei jedem Tastendruck auf, und `key` sagt, welche Taste es war:

```java
import org.openpatch.scratch.*;

public class TrampolineSprite extends Sprite {
  public TrampolineSprite() {
    this.addCostume("spring");
    this.setSize(70);
    this.setPosition(0, -120);
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.LEFT) {
      this.changeX(-10);
    } else if (key == KeyCode.RIGHT) {
      this.changeX(10);
    }
  }
}
```

Das ist „Wenn Taste [Pfeil nach links] gedrückt wird“ aus Scratch, nur dass eine
Methode jede Taste behandelt und das `if` entscheidet, was passiert. Starte es,
klicke auf die Bühne, damit sie die Tasten bekommt, und bewege das Trampolin.

## Schritt 6: Spike hüpfen lassen

Spike soll sich ständig bewegen, vom Rand abprallen und wieder hochfliegen, wenn
er auf dem Trampolin landet. Kommt er daran vorbei, schlägt er auf dem Boden
auf:

```java
import org.openpatch.scratch.*;

public class HedgehogSprite extends Sprite {
  public HedgehogSprite() {
    this.addCostume("spikeBall1");
    this.setSize(40);
    this.setPosition(-180, 140);
    this.setDirection(160);
  }

  public void run() {
    if (this.getY() > -100) {
      this.move(2);
      this.ifOnEdgeBounce();

      if (this.isTouchingSprite(TrampolineSprite.class)) {
        this.setDirection(Random.randomInt(-45, 45));
      }
    } else {
      this.say("Autsch!");
    }
  }
}
```

Bevor du es startest: Lies den Code und sag voraus, was passieren wird. Starte
es dann und prüfe.

- `setDirection(160)` richtet Spike nach unten und ein wenig nach rechts aus. 0
  ist oben, 90 rechts, 180 unten.
- `run()` wird in jedem Bild aufgerufen. Solange Spike über y: -100 ist, bewegt
  er sich weiter. Darunter ist er tiefer als die Oberkante des Trampolins, hat es
  also verpasst: Er bleibt stehen und sagt „Autsch!“.
- `isTouchingSprite(TrampolineSprite.class)` fragt: Berühre ich irgendein
  Trampolin? Wenn ja, bekommt Spike eine zufällige Richtung zwischen -45 und 45,
  also immer nach oben.

## Das fertige Spiel

Hier läuft es. Klicke auf die Bühne und benutze die Pfeiltasten.

:::codebude{height="560px"}

```java BouncyHedgehogStage.java
import org.openpatch.scratch.*;

void main() {
  Window myWindow = new Window(480, 360);
  myWindow.setStage(new BouncyHedgehogStage());
}

class BouncyHedgehogStage extends Stage {
  public BouncyHedgehogStage() {
    this.addBackdrop("background");
    this.add(new TrampolineSprite());
    this.add(new HedgehogSprite());
  }
}

class TrampolineSprite extends Sprite {
  public TrampolineSprite() {
    this.addCostume("spring");
    this.setSize(70);
    this.setPosition(0, -120);
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.LEFT) {
      this.changeX(-10);
    } else if (key == KeyCode.RIGHT) {
      this.changeX(10);
    }
  }
}

class HedgehogSprite extends Sprite {
  public HedgehogSprite() {
    this.addCostume("spikeBall1");
    this.setSize(40);
    this.setPosition(-180, 140);
    this.setDirection(160);
  }

  public void run() {
    if (this.getY() > -100) {
      this.move(2);
      this.ifOnEdgeBounce();

      if (this.isTouchingSprite(TrampolineSprite.class)) {
        this.setDirection(Random.randomInt(-45, 45));
      }
    } else {
      this.say("Autsch!");
    }
  }
}
```

:::

## Schritt 7: Eigene Bilder

Bisher war jedes Bild eingebaut. Deine eigenen gehen genauso: eine Zeichnung von
dir, ein Foto oder ein Bild aus dem Internet, das du benutzen darfst.

Im Browser drückst du neben den Dateinamen auf **Dateien hochladen**, um ein Bild
hinzuzufügen. Lade für diesen Schritt das Projekt mit einem
Igel, einem Trampolin und einem Spielplatz als Bilddateien herunter. Du kannst es in
Studio, in VS Code oder mit **Projekt öffnen (ZIP)** unter dem Code im Browser
öffnen:

::archive[Projekt: Hüpfender Igel]{name="bouncy-hedgehog"}

Die Bilder liegen im Projektordner, neben den Java-Dateien. Gib jedem einen
Namen deiner Wahl, gefolgt vom Dateinamen:

```java
this.addCostume("hedgehog", "hedgehog.png");
```

```java
this.addCostume("trampoline", "trampoline.png");
```

```java
this.addBackdrop("playground", "playground.jpg");
```

Den Namen benutzt du später mit `switchCostume`. Dateinamen müssen genau
stimmen, auch Großbuchstaben und die Endung. Vielleicht brauchst du ein anderes
`setSize`, weil diese Bilder kleiner sind als die eingebauten.
[Eigene Bilder](/guides/sprites#eigene-bilder) erklärt mehr, und
[Klang und Musik](/guides/sound-and-music) dasselbe für Klänge.

Das fertige Spiel mit diesen Bildern:

::archive[Projekt: Hüpfender Igel 100 %]{name="bouncy-hedgehog-100"}

## Zum Ausprobieren

Wähle eine Änderung. Erkläre, ob der betreffende Code einmal beim
Erzeugen der Figur oder wiederholt in `run()` ausgeführt wird.

### Spike schneller machen

:::collapsible{title="Tipp"}
Wie weit sich Spike in jedem Bild bewegt, ist die Zahl in `move`.
:::

:::collapsible{title="Lösung"}
Ändere in `run()` `this.move(2);` in `this.move(4);`. Das Spiel wird schwerer,
also muss vielleicht auch das Trampolin schneller werden: Ändere die `10` in
`whenKeyPressed`.
:::

### Leertaste stellt das Trampolin in die Mitte

:::collapsible{title="Tipp"}
Füge dem `if` in `whenKeyPressed` einen dritten Fall hinzu. `KeyCode.SPACE` ist
die Leertaste, und `setX` setzt die Position von links nach rechts.
:::

:::collapsible{title="Lösung"}

```java
public void whenKeyPressed(KeyCode key) {
  if (key == KeyCode.LEFT) {
    this.changeX(-10);
  } else if (key == KeyCode.RIGHT) {
    this.changeX(10);
  } else if (key == KeyCode.SPACE) {
    this.setX(0);
  }
}
```

:::

### Sprünge zählen

Zeig, wie oft Spike auf dem Trampolin gelandet ist.

:::collapsible{title="Tipp"}
Du brauchst ein :t[Attribut]{#field} `bounces` in `HedgehogSprite`, und
`showVariable` zeigt es auf der Bühne. Vorsicht: Spike berührt das Trampolin
mehrere Bilder hintereinander. Zähl also nur in dem Bild, in dem die Berührung
**anfängt**. Ein zweites Attribut kann sich merken, ob er es im Bild davor
berührt hat.
:::

:::collapsible{title="Lösung"}

```java
import org.openpatch.scratch.*;

public class HedgehogSprite extends Sprite {
  private int bounces = 0;
  private boolean wasTouching = false;

  public HedgehogSprite() {
    this.addCostume("spikeBall1");
    this.setSize(40);
    this.setPosition(-180, 140);
    this.setDirection(160);
    this.showVariable("Sprünge", () -> this.bounces);
  }

  public void run() {
    if (this.getY() > -100) {
      this.move(2);
      this.ifOnEdgeBounce();

      boolean touching = this.isTouchingSprite(TrampolineSprite.class);
      if (touching && !this.wasTouching) {
        this.bounces = this.bounces + 1;
        this.setDirection(Random.randomInt(-45, 45));
      }
      this.wasTouching = touching;
    } else {
      this.say("Autsch!");
    }
  }
}
```

:::

Wenn du dich sicher fühlst, probier
[changeColorEffect](/reference/Sprite/changeColorEffect), um Spikes Farbe bei
jedem Sprung zu ändern.
