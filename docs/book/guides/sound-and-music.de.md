---
name: Klang und Musik
translationOf: 144b79f3cd
---

# Klang und Musik

**Klänge** gehören zu einer Figur oder Bühne und werden einmal abgespielt: ein
Sprung, eine Münze, eine Tür. **Musik** gehört zum Fenster: ein Stück zur Zeit,
in einer Schleife, und sie spielt weiter, wenn die Bühne wechselt.

## Klänge

Füge einen Klang zuerst hinzu und spiele ihn dann über seinen Namen ab. Klicke
auf die Bühne und drücke die Leertaste:

:::codebude{height="440px"}

```java Coins.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.add(new Coin());
  window.setStage(stage);
}

class Coin extends Sprite {
  public Coin() {
    this.addCostume("coinGold");
    this.addSound("handleCoins");
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.SPACE) {
      this.playSound("handleCoins");
      this.turnRight(45);
    }
  }
}
```

:::

| Scratch | Java |
| --- | --- |
| :scratchblock[spiele Klang [handleCoins v]] | `playSound("handleCoins")` |
| :scratchblock[stoppe alle Klänge] | `stopAllSounds()` |
| :scratchblock[setze Lautstärke auf (50)%] | `setVolume(50)` |
| :scratchblock[ändere Lautstärke um (-10)] | `changeVolume(-10)` |

`playSound` tut nichts, solange derselbe Klang noch spielt. Für einen Klang, der
sich selbst überlagern darf, etwa schnelle Schüsse, benutze
`playSoundCopy("laser", 100)`. Die 100 ist die Lautstärke.

Es gibt [266 eingebaute Klänge](/sounds). Auf der Seite kannst du sie anhören.
Eigene Dateien gehen auch, mit einem Namen:

```java
this.addSound("jump", "assets/jump.wav");
```

## Musik

`playMusic` spielt ein Stück in einer Schleife, bis du es stoppst. Wenn das
Stück schon läuft, passiert nichts. So kann jede Bühne ihre Musik einfach in
ihrem Konstruktor anfordern. Drücke 1, 2 und S:

:::codebude{height="440px"}

```java Jukebox.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Jukebox());
}

class Jukebox extends Stage {
  public Jukebox() {
    this.setColor(30, 20, 50);
    this.display("1: erstes Stück   2: zweites Stück   S: Stopp");
  }

  public void whenKeyPressed(KeyCode key) {
    Window window = Window.getInstance();
    if (key == KeyCode.DIGIT_1) {
      window.playMusic("jingles_NES00");
    } else if (key == KeyCode.DIGIT_2) {
      window.playMusic("jingles_NES01", 2); // blendet in 2 Sekunden über
    } else if (key == KeyCode.S) {
      window.stopMusic();
    }
  }
}
```

:::

Für ein richtiges Spiel nimmst du deine eigene Musikdatei:
`playMusic("assets/theme.ogg")`.

- Nimm lieber **Ogg** als WAV. Eine WAV-Datei ist im Speicher so groß wie auf
  der Festplatte.
- Eine Ogg-Datei, die länger als 20 Sekunden ist, wird gestreamt: Sie wird beim
  Abspielen stückweise gelesen. So füllt ein langes Lied den Speicher nicht.
- Kostenlose Musik: [OpenGameArt](https://opengameart.org/art-search-advanced?field_art_type_tid%5B%5D=12),
  [Free Music Archive](https://freemusicarchive.org). Klänge bearbeiten:
  [Audacity](https://www.audacityteam.org).

## Lautstärke für Spieler

Spieler erwarten zwei Schieberegler in den Einstellungen: Musik und Klänge.
Beide gehen von 0 bis 100:

```java
Window window = Window.getInstance();
window.setMusicVolume(40);  // die Musik
window.setSoundVolume(80);  // alle Klänge, zusätzlich zur Lautstärke jeder Figur
```

[Menüs](/guides/menus#ein-einstellungsmen) zeigt, wie du die Schieberegler
baust.

## Weiter

- [Eingebaute Klänge](/sounds)
- [Lautstärke-Beispiel](/examples/volume)
- [Window.playMusic](/reference/Window/playMusic) in der Referenz
