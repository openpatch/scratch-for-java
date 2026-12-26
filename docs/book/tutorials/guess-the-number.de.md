---
name: Zahlenraten
translationOf: 90cb9b8cef
---

# Zahlenraten

Der Computer denkt sich eine Zahl aus, und du versuchst, sie zu finden. Das ist
das erste Projekt, in dem das Programm **dich etwas fragt** und je nach Antwort
etwas anderes tut.

![ein Ratespiel, das nach Zahlen fragt und Hinweise gibt](/assets/guess-the-number.gif)

Das Ganze ist eine einzige Klasse, und es braucht gar keine Dateien.

## Schritt 1: Eine Frage stellen

`ask()` zeigt unten auf der Bühne ein Feld, genau dort, wo Scratch es zeigt, und
sammelt, was du tippst, bis du Enter drückst. `getAnswer()` gibt dir zurück, was
getippt wurde.

:::scratchblock
frage [Rate eine Zahl zwischen 1 und 10] und warte
:::

Fang damit an:

```java
import org.openpatch.scratch.*;

public class GuessStage extends Stage {
  private int secret = Random.randomInt(1, 10);

  public GuessStage() {
    this.addBackdrop("background");
    this.ask("Rate eine Zahl zwischen 1 und 10");
  }

  public static void main(String[] args) {
    Window myWindow = new Window(500, 300);
    myWindow.setStage(new GuessStage());
  }
}
```

**Zwischenstand prüfen.** Beim Start erscheint unten auf der Bühne ein
Eingabefeld. Tippe etwas ein und drücke Enter. Das Feld schließt sich.
Die Auswertung kommt in Schritt 3.

## Schritt 2: Ein wichtiger Unterschied zu Scratch

In Scratch **hält** „frage und warte“ das Skript an, bis du antwortest. In Java
nicht: `run()` wird weiter etwa 60-mal pro Sekunde aufgerufen, während die Frage
auf dem Bildschirm steht.

Statt zu warten, prüfst du also, ob noch eine Frage offen ist:

```java
public void run() {
  if (this.isAsking()) {
    return;      // die Frage steht noch da, komm beim nächsten Mal wieder
  }
  // es wartet eine Antwort
}
```

Dieses `return` erledigt, was in Scratch das „warte“ für dich tut.

## Schritt 3: Auf die Antwort reagieren

`getAnswer()` gibt dir immer **Text**, auch wenn jemand eine Zahl tippt. Er muss
also erst in eine Zahl umgewandelt werden. Hat jemand etwas getippt, das gar
keine Zahl ist, scheitert `Integer.parseInt`, und der `catch`-Block kümmert sich
darum.

Hier ist die fertige Klasse:

```java
import org.openpatch.scratch.*;

public class GuessStage extends Stage {
  private int secret = Random.randomInt(1, 10);
  private int tries = 0;
  private boolean solved = false;
  private Text hint = new Text();

  public GuessStage() {
    this.addBackdrop("background");

    this.hint.setPosition(0, 60);
    this.hint.setTextSize(20);
    this.add(this.hint);

    Sprite wizard = new Sprite();
    wizard.addCostume("alienBlue_front");
    wizard.setSize(40);
    wizard.setY(-40);
    this.add(wizard);

    this.ask("Rate eine Zahl zwischen 1 und 10");
  }

  public void run() {
    if (this.solved || this.isAsking()) {
      return;
    }

    int guess = 0;
    try {
      guess = Integer.parseInt(this.getAnswer().trim());
    } catch (Exception e) {
      this.hint.showText("Das ist keine Zahl. Versuch es noch mal!");
      this.ask("Rate eine Zahl zwischen 1 und 10");
      return;
    }

    this.tries = this.tries + 1;

    if (guess < this.secret) {
      this.hint.showText(guess + " ist zu klein.");
      this.ask("Rate noch einmal");
    } else if (guess > this.secret) {
      this.hint.showText(guess + " ist zu groß.");
      this.ask("Rate noch einmal");
    } else {
      this.hint.showText("Ja! Es war die " + this.secret + ", nach " + this.tries + " Versuchen.");
      this.solved = true;
    }
  }

  public static void main(String[] args) {
    Window myWindow = new Window(500, 300);
    myWindow.setStage(new GuessStage());
  }
}
```

Spiel es hier: Tippe eine Zahl in das Feld unten auf der Bühne und drücke Enter:

:::codebude{height="540px"}

```java GuessStage.java
import org.openpatch.scratch.*;

void main() {
  Window myWindow = new Window(500, 300);
  myWindow.setStage(new GuessStage());
}

class GuessStage extends Stage {
  private int secret = Random.randomInt(1, 10);
  private int tries = 0;
  private boolean solved = false;
  private Text hint = new Text();

  public GuessStage() {
    this.addBackdrop("background");

    this.hint.setPosition(0, 60);
    this.hint.setTextSize(20);
    this.add(this.hint);

    Sprite wizard = new Sprite();
    wizard.addCostume("alienBlue_front");
    wizard.setSize(40);
    wizard.setY(-40);
    this.add(wizard);

    this.ask("Rate eine Zahl zwischen 1 und 10");
  }

  public void run() {
    if (this.solved || this.isAsking()) {
      return;
    }

    int guess = 0;
    try {
      guess = Integer.parseInt(this.getAnswer().trim());
    } catch (Exception e) {
      this.hint.showText("Das ist keine Zahl. Versuch es noch mal!");
      this.ask("Rate eine Zahl zwischen 1 und 10");
      return;
    }

    this.tries = this.tries + 1;

    if (guess < this.secret) {
      this.hint.showText(guess + " ist zu klein.");
      this.ask("Rate noch einmal");
    } else if (guess > this.secret) {
      this.hint.showText(guess + " ist zu groß.");
      this.ask("Rate noch einmal");
    } else {
      this.hint.showText("Ja! Es war die " + this.secret + ", nach " + this.tries + " Versuchen.");
      this.solved = true;
    }
  }
}
```

:::

:::alert{warn}

Die Variable `solved` vergisst man leicht, und ohne sie gibt es einen seltsamen
Fehler. Sobald die Zahl erraten ist, wird keine neue Frage gestellt.
`isAsking()` bleibt also falsch, und `run()` zählt dieselbe Antwort in jedem
einzelnen Bild noch einmal. Die Zahl der Versuche schießt nach oben. `solved`
verhindert das.

:::

## Das fertige Projekt

Wenn etwas nicht läuft, kannst du mit der fertigen Fassung vergleichen. Sie
braucht keine Dateien, nur die Bibliothek.

::archive[Projekt: Zahlenraten 100 %]{name="guess-the-number-100"}

## Zum Ausprobieren

Wähle eine Änderung und teste eine Zahl und eine Antwort mit Buchstaben.
Zeig die Stelle, an der Text in eine Zahl umgewandelt wird.

### Nur fünf Versuche

Gib dem Spieler nur fünf Versuche.

:::collapsible{title="Tipp"}
`tries` zählt schon. Prüfe nach einem falschen Tipp, ob es `5` erreicht hat. Wenn
ja, verrate die Zahl und setze `solved` auf `true`, damit das Spiel nicht mehr
fragt.
:::

:::collapsible{title="Lösung"}
Das Ende von `run()`:

```java
this.tries = this.tries + 1;

if (guess == this.secret) {
  this.hint.showText("Ja! Es war die " + this.secret + ", nach " + this.tries + " Versuchen.");
  this.solved = true;
} else if (this.tries >= 5) {
  this.hint.showText("Keine Versuche mehr. Es war die " + this.secret + ".");
  this.solved = true;
} else if (guess < this.secret) {
  this.hint.showText(guess + " ist zu klein.");
  this.ask("Rate noch einmal");
} else {
  this.hint.showText(guess + " ist zu groß.");
  this.ask("Rate noch einmal");
}
```

Die Prüfung auf die richtige Antwort kommt jetzt zuerst. So gewinnt ein
richtiger fünfter Tipp trotzdem.
:::

### Der Zauberer spricht

Lass den Zauberer die Hinweise mit `say()` sagen, statt sie oben hinzuschreiben.

:::collapsible{title="Tipp"}
`wizard` ist eine lokale Variable im Konstruktor, also kommt `run()` nicht an
sie heran. Mach sie zu einem :t[Attribut]{#field} der Bühne, wie `hint`.
:::

:::collapsible{title="Lösung"}
Oben in `GuessStage`, neben `hint`:

```java
private Sprite wizard = new Sprite();
```

Benutze im Konstruktor `this.wizard`, statt eine neue Figur zu erzeugen:

```java
this.wizard.addCostume("alienBlue_front");
this.wizard.setSize(40);
this.wizard.setY(-40);
this.add(this.wizard);
```

Ersetze in `run()` jedes `this.hint.showText(...)` durch `this.wizard.say(...)`,
zum Beispiel:

```java
this.wizard.say(guess + " ist zu klein.");
```

:::

### Wie heißt du?

Frag zuerst nach dem Namen des Spielers und benutze ihn in den Hinweisen.

:::collapsible{title="Tipp"}
Frag im Konstruktor nach dem Namen statt nach der Zahl. Speichere den Namen in
einem Attribut, das mit `null` anfängt, was „noch nicht bekannt“ heißt. Die erste
Antwort, die in `run()` ankommt, ist der Name.
:::

:::collapsible{title="Lösung"}
Ein neues Attribut:

```java
private String name = null;
```

Im Konstruktor wird die erste Frage zu:

```java
this.ask("Wie heißt du?");
```

Am Anfang von `run()`, direkt nach der Prüfung auf `isAsking()`:

```java
if (this.name == null) {
  this.name = this.getAnswer();
  this.ask("Rate eine Zahl zwischen 1 und 10, " + this.name);
  return;
}
```

Jetzt kann `this.name` in jeden Hinweis, zum Beispiel
`this.name + ", " + guess + " ist zu klein."`.
:::
