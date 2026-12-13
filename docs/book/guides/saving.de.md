---
name: Speichern
translationOf: fc3a5dbe5f
---

# Speichern

Wenn ein Spiel endet, sind seine Variablen weg. Um einen Highscore, ein Level
oder die Einstellungen des Spielers für das nächste Mal zu behalten, speicherst
du sie.

## Einen Rekord speichern

Sammle mit den Pfeiltasten drei Münzen. Stoppe das Spiel und drücke wieder
**▶**. Die Punkte starten bei 0. Der Rekord bleibt bei mindestens 3.

Öffne im Beispiel die Datei **Progress.java**. Dort steht nur das, was das
Spiel behalten soll. Java setzt `highScore` anfangs auf 0. Damit `SaveData`
die Daten lesen und schreiben kann, sind die Klasse und das Attribut `public`.
Lass die Klasse in ihrer eigenen Datei. Ohne eigenen Konstruktor kann Java
automatisch ein leeres `Progress`-Objekt anlegen.

:::onlineide{height="440px" libraries="scratch"}

```java HighScore.java

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Game());
}

class Game extends Stage {
  private SaveData<Progress> saves = new SaveData<>("org.example.coins", "main", Progress.class);
  private Progress progress;
  private int score = 0;
  private boolean canSave = true;

  public Game() {
    this.setColor(30, 50, 30);
    try {
      this.progress = this.saves.loadOrDefault(() -> new Progress());
    } catch (IOException e) {
      System.out.println("Laden fehlgeschlagen: " + e.getMessage());
      this.progress = new Progress();
      this.canSave = false;
    }
    this.showVariable("Punkte", () -> score);
    this.showVariable("Rekord", () -> progress.highScore);
    Coin coin = new Coin();
    this.add(coin);
    coin.goToRandomPosition();
    this.add(new Collector());
  }

  public void addPoint() {
    score = score + 1;
    if (score > progress.highScore) {
      progress.highScore = score;
      if (!canSave) return;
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

```java Progress.java
public class Progress {
  public int highScore = 0;
}
```

:::

- `new SaveData<>("org.example.coins", "main", Progress.class)`:
  - `"org.example.coins"` ist eine ID für dein Spiel. Behalte sie bei, damit das
    Spiel die Rekorde wiederfindet. Jede ID hat eigene Spielstände.
  - `"main"` ist der Speicherplatz. Nimm `"slot1"`, `"slot2"`, … für mehrere
    Spielstände.
  - `Progress.class` ist die Klasse dessen, was gespeichert wird.
- `loadOrDefault(() -> new Progress())` lädt den Spielstand oder erzeugt einen
  neuen `Progress`, wenn es noch keinen gibt.
- `save(progress)` schreibt ihn. Speichere in wichtigen Momenten, etwa bei einem
  neuen Highscore oder am Ende eines Levels, nicht in jedem Bild.

### Wenn das Laden fehlschlägt

Fehlt der Spielstand, beginnt das Spiel bei 0. Ist die Datei beschädigt,
meldet `catch` den Fehler. Du kannst weiterspielen. `canSave = false` schützt
den alten Spielstand davor, beim nächsten Punkt überschrieben zu werden.

### In VS Code

Kopiere mit Java 25 beide Dateien in denselben Ordner. Ergänze ganz oben in
`HighScore.java` diese drei Zeilen. Der [Online-Editor](/install) kennt die
Klassen schon.

```java
import org.openpatch.scratch.*;
import org.openpatch.scratch.save.SaveData;
import java.io.IOException;
```

## Wo die Spielstände liegen

Füge im Konstruktor `public Game()` diese Zeile ein und lies die Ausgabe.

```java
System.out.println(this.saves.getLocation());
```

- **Studio und VS Code** zeigen den Pfad zu `main.json` im Datenordner an.
  Sammle eine Münze, beende das Spiel und öffne die Datei im Texteditor.
  Findest du den Rekord? Benenne zum Zurücksetzen deine Datei in
  `main-backup.json` um. Beim nächsten Start ist der Speicherplatz leer.
- **Im Online-Editor** siehst du die Kennung im Browserspeicher. Nimm für
  eine neue Runde mit eigenem Rekord einen anderen Speicherplatz, etwa
  `"gruppe2"` statt `"main"`. Wechsle zurück, um den alten Rekord zu sehen.

**Im Unterricht** können Gruppen am selben Rechner und im selben Benutzerprofil
unterschiedliche Speicherplätze verwenden. Beim Abgeben des Projektordners
bleiben die Spielstände auf dem Rechner.

Einstellungen wie Lautstärke oder Vollbild speicherst du genauso, in einer
eigenen Klasse und einem Speicherplatz wie `"settings"`. Für gewählte Tasten
gibt es eine eigene Methode, siehe
[Spieler wählen ihre Tasten](/guides/input#spieler-whlen-ihre-tasten).

## Eigene Datendateien lesen

In Studio und VS Code brauchst du `import org.openpatch.scratch.save.File;`.
Im Online-Editor funktioniert dieses Beispiel nicht.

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
