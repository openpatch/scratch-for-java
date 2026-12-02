---
name: Unterschiede zu Scratch
translationOf: 0dc6b43ca5
---

# Unterschiede zu Scratch

Das meiste aus Scratch gibt es in Scratch for Java genauso: die Bühne, Figuren,
Kostüme, Ereignisse und Nachrichten. Diese Seite handelt von den wenigen
Stellen, an denen Java anderes Denken verlangt. Wenn du dir nur eine Sache
merkst, dann diese:

:::alert{info}
**`run()` wird immer wieder aufgerufen, etwa 60-mal pro Sekunde.** Jeder Aufruf
soll die Arbeit für ein Bild erledigen und dann enden. Es gibt kein
`wiederhole fortlaufend`, und eine Figur wartet nie.
:::

## Kein `wiederhole fortlaufend`: nimm `run()`

:::scratchblock
Wenn @greenFlag angeklickt wird
wiederhole fortlaufend
gehe (10) er Schritt
:::

Alles, was du in eine `wiederhole fortlaufend`-Schleife stecken würdest, kommt in
`run()`. Die Bibliothek ruft es für dich auf, einmal pro Bild, solange das
Programm läuft:

```java
public class Cat extends Sprite {
  public Cat() {
    this.addCostume("cat", "cat_idle_1");
  }

  public void run() {
    this.move(10);
  }
}
```

Schreib keine `while (true)`-Schleife in `run()`. Sie endet nie, also wird das
nächste Bild nie gezeichnet, und das Programm hängt.

## Kein `warte` in einer Figur: nimm einen Timer

:::scratchblock
Wenn @greenFlag angeklickt wird
wiederhole fortlaufend
wechsle zum nächsten Kostüm
warte (1) Sekunden
:::

Eine Figur kann nicht anhalten und warten, weil `run()` in jedem Bild enden muss.
Stattdessen fragst du einen Timer, ob genug Zeit vergangen ist:

```java
public class Blinker extends Sprite {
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

`every(1)` ist einmal pro Sekunde wahr und in allen Bildern dazwischen falsch.
Zeiten sind in Scratch for Java in **Sekunden** angegeben, wie in Scratch: 0.5
ist eine halbe Sekunde. [Lauf los](/tutorials/make-it-walk) baut darauf auf.

## Dinge, die das Skript nicht aufhalten

In Scratch halten manche Blöcke das Skript an, bis sie fertig sind. In Java
starten sie etwas und kehren sofort zurück, und `run()` macht weiter:

| Block | In Java | So merkst du, dass es fertig ist |
| --- | --- | --- |
| :scratchblock[frage [] und warte] | `ask("...")` | `isAsking()` wird falsch, siehe [Zahlenraten](/tutorials/guess-the-number) |
| :scratchblock[gleite in (1) Sek. zu x:(100)  y:(0)] | `glide(1, 100, 0)` | `isGliding()` wird falsch |
| :scratchblock[sage [Hallo!] für (2) Sekunden] | `say("Hallo!", 2)` | Die Sprechblase verschwindet von selbst |

Wenn Dinge nacheinander passieren sollen, merk dir in einer Variablen, bei
welchem Schritt du bist, und geh zum nächsten Schritt, wenn der aktuelle fertig
ist.

## Variablen gehören zu einem Objekt

In Scratch wählst du zwischen *nur für diese Figur* und *für alle Figuren*. In
Java steht eine Variable oben in einer Klasse, und jedes Objekt dieser Klasse
bekommt seine eigene.

- **Nur für diese Figur** ist eine Variable in der Klasse der Figur. Jede Münze
  der Klasse `Coin` hat ihr eigenes `speed`.
- **Für alle Figuren** ist eine Variable in der Klasse der Bühne. Die Figuren
  kommen über ihre Bühne an sie heran, wie an den Punktestand in
  [Münzen fangen](/tutorials/catch-the-coins).

```java
public class Coin extends Sprite {
  private int speed = 3;

  public Coin() {
    this.addCostume("coin", "coinGold");
  }

  public void run() {
    this.changeY(-this.speed);
    if (this.isTouchingEdge()) {
      ((CoinStage) this.getStage()).addPoint();
      this.setY(180);
    }
  }
}

public class CoinStage extends Stage {
  private int points = 0;

  public CoinStage() {
    this.add(new Coin());
  }

  public void addPoint() {
    this.points = this.points + 1;
  }
}
```

Variablen werden nicht von selbst auf der Bühne gezeigt, weil eine
Java-Variable kein Häkchen hat. `showVariable` zeigt eine oben links an, wie in
Scratch:

```java
public class Player extends Sprite {
  private int lives = 3;

  public Player() {
    this.addCostume("player", "bunny1_stand");
    this.showVariable("Leben", () -> this.lives);
  }
}
```

## Klone

Klone funktionieren wie in Scratch. `createClone()` ist *erzeuge Klon von mir
selbst*, `whenStartsAsClone()` ist *Wenn ich als Klon entstehe*, und
`deleteThisClone()` entfernt ihn wieder. Ein Klon startet mit einer Kopie der
Variablen des Originals. Sein Konstruktor läuft nicht noch einmal.

:::scratchblock
Wenn @greenFlag angeklickt wird
wiederhole fortlaufend
erzeuge Klon von [mir selbst v]
warte (1) Sekunden
end

Wenn ich als Klon entstehe
gehe zu [Zufallsposition v]
:::

```java
public class Star extends Sprite {
  public Star() {
    this.addCostume("star", "star1");
  }

  public void whenStartsAsClone() {
    this.goToRandomPosition();
  }

  public void run() {
    if (!this.isClone() && this.getTimer().every(1)) {
      this.createClone();
    }
  }
}
```

Oft brauchst du gar keine Klone: In Java kannst du einfach mehrere Objekte
derselben Klasse mit `new` erzeugen, wie die Münzen in
[Münzen fangen](/tutorials/catch-the-coins).

## Bilder und Klänge

**922 Bilder und 266 Klänge sind eingebaut.** Stöbere auf den Seiten
[Figuren](/sprites) und [Klänge](/sounds) und benutze sie über ihren Namen, zum
Beispiel `addCostume("bunny1_stand")`. Du kannst auch eigene Dateien benutzen,
siehe [Figuren und Kostüme](/guides/sprites#eigene-bilder).

## Ein Scratch-Projekt mitbringen

Studio kann eine `.sb3`-Datei aus Scratch importieren. Es macht aus Kostümen,
Klängen und vielen Skripten Java und schreibt eine Liste der Stellen, um die du
dich kümmern musst, etwa Wartezeiten und Skripte, die gleichzeitig laufen.
[Ein Scratch-Projekt fortsetzen](/coming-from-scratch/continue-a-project)
erklärt, wie du die Liste abarbeitest.
