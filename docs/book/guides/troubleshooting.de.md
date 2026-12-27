---
name: Es geht nicht!
translationOf: 7b5b43b572
---

# Es geht nicht!

Bei allen gehen Programme schief, ständig. Das ist normal. Hier sind die Fehler,
die am häufigsten passieren, und wie du sie behebst. Such den, der nach deinem
Problem klingt.

## Meine Figur erscheint nicht

**Du hast `this.add(...)` vergessen.** Eine Figur mit `new` zu erzeugen, reicht
nicht. Sie muss auch auf die Bühne:

```java
Bunny bunny = new Bunny();
this.add(bunny);   // ohne diese Zeile gibt es den Hasen, aber nicht auf der Bühne
```

**Die Bühne wird nie gezeigt.** Irgendetwas muss das Fenster öffnen und die
Bühne hineinsetzen:

```java
Window myWindow = new Window(480, 360);
myWindow.setStage(new MyStage());
```

Im Browser und in Studio stehen diese Zeilen im `void main()` ganz oben. In
anderen Editoren stehen sie in der `main`-Methode deiner Bühne (siehe
[Installieren](/install#vom-browser-auf-deinen-computer)). Ohne `setStage`
bleibt das Fenster leer, und die Bibliothek schreibt das in die Konsole.

**Sie ist außerhalb der Bühne oder sehr klein.** Die Mitte der Bühne ist x: 0,
y: 0. Eine Bühne ist meist 480 breit und 360 hoch. x geht also von -240 bis 240
und y von -180 bis 180. Prüfe `setPosition` und `setSize`.

## „Costume not found“ oder ein Bild fehlt

Schau in die Ausgabe neben dem Editor oder in die Konsole deines Editors.
Scratch for Java sagt dir, welchen Namen es nicht gefunden hat, und schlägt die
ähnlichsten Namen vor, die es kennt.

- Groß- und Kleinschreibung zählt: `bunny1_stand` geht, `Bunny1_Stand` nicht.
- Schlag den Namen auf der Seite [Figuren](/sprites) nach. Ein Klick auf ein
  Bild kopiert die Zeile, die es benutzt.
- Dein eigenes Bild muss im Projektordner liegen, und der Pfad muss genau
  stimmen, auch `.png` oder `.jpg`.

## Tastendrücke tun nichts

**Klicke zuerst auf die Bühne.** Die Bühne bekommt die Tasten nur, wenn sie den
Fokus hat, so wie ein Textfeld erst einen Klick braucht, bevor du tippen kannst.

**Die Methode wird nie aufgerufen.** `whenKeyPressed` muss genau so geschrieben
sein, sonst hält Java sie für eine neue Methode von dir, die niemand aufruft:

```java
public void whenKeyPressed(KeyCode key) {
  if (key == KeyCode.SPACE) {
    this.say("Sprung!");
  }
}
```

Schreib `@Override` in die Zeile darüber. Dann meldet Java einen Fehler, wenn
der Name oder der Parameter nicht ganz stimmt. Dasselbe gilt für `run`,
`whenClicked` und `whenIReceive`.

## Das Programm hängt

In `run()` steht eine Schleife, die nie endet, oder eine, die wartet:

```java
public void run() {
  while (true) {        // endet nie, also wird das nächste Bild nie gezeichnet
    this.move(1);
  }
}
```

`run()` wird schon immer wieder aufgerufen, etwa 60-mal pro Sekunde. Nimm die
Schleife heraus und lass `run()` das Wiederholen übernehmen. Zum Warten benutzt
du einen Timer: [Unterschiede zu Scratch](/coming-from-scratch/differences)
zeigt, wie.

## Etwas passiert viel zu oft

Die Münze und der Fänger starten in der Mitte der Bühne. Eine Münze soll
einen Punkt geben. Wie viele Punkte erwartest du in der Ausgabe?

:::codebude{height="480px"}

```java DebugScore.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(320, 220);
  window.setStage(new DebugStage());
}

class DebugStage extends Stage {
  public DebugStage() {
    this.addBackdrop("background");
    this.add(new Basket());
    this.add(new Coin());
  }
}

class Basket extends Sprite {
  public Basket() {
    this.addCostume("alienGreen_stand");
  }
}

class Coin extends Sprite {
  private int score = 0;

  public Coin() {
    this.addCostume("coinGold");
    this.setSize(40);
  }

  public void run() {
    if (this.isTouchingSprite(Basket.class)) {
      this.score = this.score + 1;
      if (this.score <= 3) {
        System.out.println(this.score);
      }
    }
  }
}
```

:::

1. **Beobachte.** Starte das Programm und schau unter der Bühne in die
   **Ausgabe**. Dort sollte `1`, `2`, `3` stehen. Die innere Bedingung
   begrenzt nur, wie viele Zahlen ausgegeben werden.
2. **Verfolge den Code.** Beim ersten Aufruf von `run()` berühren sich die
   Figuren. Der Punktestand steigt auf 1. Beim zweiten Aufruf liegt die Münze
   immer noch auf dem Fänger. Der Punktestand steigt auf 2.
3. **Ändere eine Sache.** Stoppe das Programm. Füge im äußeren `if`-Block
   direkt nach dem Erhöhen des Punktestands `this.setX(120);` ein. Starte
   erneut. Jetzt sollte die Münze neben dem Fänger liegen und in der Ausgabe
   sollte nur `1` stehen.

In [Münzen fangen](/tutorials/catch-the-coins) erfüllt `dropFromTop()` den
gleichen Zweck. Es setzt die gefangene Münze zurück nach oben.

## Ein Textvergleich ist nie wahr

Texte vergleichst du mit `equals`, nicht mit `==`:

```java
if (message.equals("go")) {   // richtig
}
if (message == "go") {        // lässt sich übersetzen, ist aber meist falsch
}
```

## Eine Division ergibt die falsche Zahl

`7 / 2` ist in Java `3`, weil zwei ganze Zahlen eine ganze Zahl ergeben.
Schreib `7.0 / 2` oder benutze `double`-Variablen, wenn du `3.5` willst.

## Was die Fehlermeldungen bedeuten

Java prüft dein Programm, bevor es läuft. Die Fehlermeldung nennt die Zeile, und
der Fehler steht meistens dort oder in der Zeile davor.

| Meldung | Was sie meistens bedeutet |
| --- | --- |
| `cannot find symbol` | Ein Name ist falsch geschrieben oder hat falsche Großbuchstaben (`setx` statt `setX`). Oder die `import`-Zeile oben fehlt. |
| `';' expected` | Am Ende der Zeile davor fehlt ein Semikolon. |
| `reached end of file while parsing` | Eine `}` fehlt. Jede `{` braucht eine. |
| `class, interface, enum, or record expected` | Es gibt eine `}` zu viel oder Code außerhalb einer Klasse. |
| `incompatible types: String cannot be converted to int` | Du hast Text benutzt, wo eine Zahl gebraucht wird. `Integer.parseInt(text)` macht aus Text eine Zahl. |
| `missing return statement` | Eine Methode, die einen Wert verspricht (`int`, `boolean`, …), kann ohne `return` enden. |
| `method does not override or implement a method from a supertype` | Dein `@Override` hat einen Tippfehler im Namen oder Parameter der Methode gefunden, siehe [Tasten](#tastendrcke-tun-nichts). |
| `class Coin is public, should be declared in a file named Coin.java` | Der Dateiname muss genau so heißen wie die Klasse. |
| `non-static method … cannot be referenced from a static context` | Du hast eine Methode an der Klasse statt an einem Objekt aufgerufen: `Coin.move(5)` statt `coin.move(5)`. |

## Im Browser läuft es, in VS Code nicht

Lies zuerst die **erste** Fehlermeldung. Ein fehlender Import kann viele
weitere Meldungen auslösen.

- **`cannot find symbol` bei `SaveData`**, aber `Stage` funktioniert?
  Ergänze `import org.openpatch.scratch.save.SaveData;` in dieser Datei.
  Weitere Beispiele stehen unter [Imports](/install#imports).
- **`package org.openpatch.scratch does not exist`**? Öffne den ganzen
  [Projektordner](/install#vs-code) und prüfe, ob die Datei mit der Endung
  `-all.jar` in `+libs` liegt.
- **Fehler bei `void main()`**? Prüfe mit `javac -version` die Version im
  Terminal und mit **Java: Configure Java Runtime** die des Projekts in
  VS Code. Für die kurze Form nimm JDK 25. Mit Java 17 bis 24 hilft die
  [lange Form](/install#vom-browser-auf-deinen-computer).

## Immer noch nicht?

- Vergleiche mit dem fertigen Projekt am Ende des Tutorials. Der Download-Link
  steht dort.
- Lies deinen Code laut vor, Zeile für Zeile, und sag, was jede Zeile tut.
- Wenn du jemanden um Hilfe bittest, zeig drei Dinge: deinen Code, die genaue
  Fehlermeldung und was du erwartet hast.
