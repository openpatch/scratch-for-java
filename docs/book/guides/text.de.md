---
name: Text
translationOf: 0f47f959ed
---

# Text

Es gibt vier Arten, Wörter auf die Bühne zu bringen:

| Was | Wie | Für |
| --- | --- | --- |
| eine Sprechblase | `say("Hallo!")`, `think("Hmm")` | eine Figur, die redet |
| ein Streifen unten | `display("Level 2")` auf der Bühne | Hinweise, kurze Meldungen |
| eine Variable | `showVariable("Punkte", () -> score)` | Punktestand, Leben, Zeit |
| ein Textobjekt | `new Text(...)` | Titel, Beschriftungen, alles andere |

## Sprechblasen

`say("Hallo!")` zeigt eine Blase bis zum nächsten `say`. `say("Hallo!", 2)`
nimmt sie nach 2 Sekunden wieder weg. `say("")` entfernt sie. `think`
funktioniert genauso, mit einer Denkblase.

## Eine Variable anzeigen

Eine Java-Variable hat kein Häkchen wie in Scratch. `showVariable` zeigt sie
oben links an und hält sie aktuell. Drücke die Leertaste:

:::codebude{height="440px"}

```java Counter.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Counter());
}

class Counter extends Stage {
  private int presses = 0;

  public Counter() {
    this.showVariable("Tastendrücke", () -> presses);
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.SPACE) {
      presses = presses + 1;
    }
  }
}
```

:::

`() -> presses` heißt: „Frag jedes Mal nach `presses`, wenn die Anzeige
gezeichnet wird.“ Deshalb bleibt sie aktuell.

## Textobjekte

Ein `Text` wird wie eine Figur platziert. Du bestimmst Größe, Farbe und
Schriftart:

:::codebude{height="440px"}

```java Title.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Title());
}

class Title extends Stage {
  private Text clock;

  public Title() {
    this.setColor(30, 30, 60);

    Text title = new Text("Weltraumjagd", 0, 80, 0);
    title.setTextSize(48);
    title.setTextColor(255, 200, 0);
    title.setAlign(TextAlign.CENTER);
    this.add(title);

    Text hint = new Text("Leertaste zum Starten", 0, -40, 0, TextStyle.BOX);
    hint.setAlign(TextAlign.CENTER);
    this.add(hint);

    this.clock = new Text("", 0, -120, 0);
    this.clock.setAlign(TextAlign.CENTER);
    this.add(this.clock);
  }

  public void run() {
    this.clock.showText("Wartet seit " + Math.round(this.getTimer().getSeconds()) + " s");
  }
}
```

:::

- `new Text(text, x, y, width)`: `width` ist, wo Zeilen umbrechen, `0` für
  nie.
- `showText("...")` ändert, was dasteht.
- `setTextSize`, `setTextColor`, `setBackgroundColor`,
  `setAlign(TextAlign.CENTER)`.
- Ein fünftes Argument gibt einen Stil: `TextStyle.BOX`, `SPEAK` oder `THINK`.
- `hide()`, `show()` und `remove()` funktionieren wie bei Figuren.

## Schriftarten

Lege eine Schriftdatei (TTF oder OTF) in dein Projekt und benutze sie für jeden
Text:

```java
Text.useFont("assets/my-font.ttf"); // in main, vor new Window(...)
```

Oder nur für einen Text: `title.addFont("title", "assets/my-font.ttf")`, dann
`title.switchFont("title")`.

Kostenlose Schriftarten: [Google Fonts](https://fonts.google.com). Prüfe, ob die
Lizenz erlaubt, was du mit deinem Spiel vorhast.

## Weiter

- [Menüs](/guides/menus): Knöpfe mit Text
- [Text](/reference/Text) in der Referenz
