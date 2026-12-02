---
name: Speichern
translationOf: 3b2a4e4b2e
---

# Speichern

Wenn ein Spiel endet, sind seine Variablen weg. Um einen Highscore, ein Level
oder die Einstellungen des Spielers für das nächste Mal zu behalten, speicherst
du sie.

## Was du speicherst: eine Datenklasse

Pack alles, was du behalten willst, in eine eigene Klasse mit
`public`-Attributen:

```java
public class Progress {
  public int level = 1;
  public int highScore = 0;
}
```

Die Werte nach `=` sind das, womit ein neuer Spieler anfängt.

## Speichern und laden

`SaveData` speichert ein solches Objekt für dein Spiel. Sammle Münzen mit den
Pfeiltasten und drücke dann noch einmal ▶: Der Highscore ist noch da.

:::onlineide{height="440px" libraries="scratch"}

```java HighScore.java

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Game());
}

class Progress {
  public int highScore = 0;
}

class Game extends Stage {
  private SaveData<Progress> saves = new SaveData<>("org.example.coins", "main", Progress.class);
  private Progress progress;
  private int score = 0;

  public Game() {
    this.setColor(30, 50, 30);
    try {
      this.progress = this.saves.loadOrDefault(() -> new Progress());
    } catch (IOException e) {
      this.progress = new Progress(); // konnte nicht gelesen werden: neu anfangen
    }
    this.showVariable("Punkte", () -> score);
    this.showVariable("Rekord", () -> progress.highScore);
    this.add(new Coin());
    this.add(new Collector());
  }

  public void addPoint() {
    score = score + 1;
    if (score > progress.highScore) {
      progress.highScore = score;
      try {
        this.saves.save(progress);
      } catch (IOException e) {
        System.out.println("Konnte nicht speichern: " + e.getMessage());
      }
    }
  }
}

class Coin extends Sprite {
  public Coin() {
    this.addCostume("coinGold");
    this.setSize(50);
    this.goToRandomPosition();
  }
}

class Collector extends Sprite {
  public Collector() {
    this.addCostume("alienBlue_front");
    this.setSize(50);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.LEFT)) this.changeX(-4);
    if (this.isKeyPressed(KeyCode.RIGHT)) this.changeX(4);
    if (this.isKeyPressed(KeyCode.UP)) this.changeY(4);
    if (this.isKeyPressed(KeyCode.DOWN)) this.changeY(-4);
    Coin coin = this.getTouchingSprite(Coin.class);
    if (coin != null) {
      coin.goToRandomPosition();
      ((Game) this.getStage()).addPoint();
    }
  }
}
```

:::

- `new SaveData<>("org.example.coins", "main", Progress.class)`:
  - `"org.example.coins"` ist eine ID für dein Spiel. Wähle sie einmal und
    ändere sie nie, sonst gehen die alten Spielstände verloren. Nimm deinen
    Namen oder deine Schule mit hinein.
  - `"main"` ist der Speicherplatz. Nimm `"slot1"`, `"slot2"`, … für mehrere
    Spielstände.
  - `Progress.class` ist die Klasse dessen, was gespeichert wird.
- `loadOrDefault(() -> new Progress())` lädt den Spielstand oder erzeugt einen
  neuen `Progress`, wenn es noch keinen gibt.
- `save(progress)` schreibt ihn. Speichere in wichtigen Momenten, etwa bei einem
  neuen Highscore oder am Ende eines Levels, nicht in jedem Bild.

### Wenn Speichern schiefgeht

Eine Festplatte kann voll sein oder eine Datei kaputt. Deshalb verlangt Java
`try` und `catch` um `loadOrDefault` und `save`: Der Code in `catch` läuft nur,
wenn etwas schiefging. Schreib auf deinem eigenen Computer
`import java.io.IOException;` an den Anfang der Datei.

## Wo die Spielstände liegen

- **Im Browser:** im Speicher des Browsers, nur auf diesem Computer. Wenn die
  Browserdaten gelöscht werden, sind sie weg.
- **Auf einem Computer:** im Datenordner des Benutzers, nicht im Projekt. Der
  Spielstand bleibt, wenn das Spiel aktualisiert oder verschoben wird.

Einstellungen wie Lautstärke oder Vollbild speicherst du genauso, in einer
eigenen Klasse und einem Speicherplatz wie `"settings"`. Für gewählte Tasten
gibt es eine eigene Methode, siehe
[Spieler wählen ihre Tasten](/guides/input#spieler-whlen-ihre-tasten).

## Eigene Datendateien lesen

`File.load` liest eine JSON-Datei deines Projekts in ein Objekt, zum Beispiel
eine Liste von Leveln oder Quizfragen:

```java
Quiz quiz = File.load("assets/quiz.json", Quiz.class);
```

`File.save("results.json", quiz)` schreibt eine. Nimm das für Dateien, die du
selbst anlegst. Für den Spielstand eines Spielers nimm `SaveData`.

## Weiter

- [Beispiel „Save slots“](/examples/save-slots): drei Spielstände und ein Menü
  zum Auswählen
- [SaveData](/reference/save/SaveData) und [File](/reference/save/File) in der
  Referenz
