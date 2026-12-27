---
name: Bildschirmfotos und GIFs
translationOf: d1b83b3659
---

# Bildschirmfotos und GIFs

Für eine Abgabe kannst du den Spielstand in einem Bild zeigen oder eine
Bewegung als kurze Animation aufnehmen. Beide Aufnahmen zeigen nur die Bühne.

## Ein Bild mit S speichern

Drücke **Starten**, klicke auf die Bühne und warte, bis der Hase am Rand ist.
Drücke **S**. Wo ist der Hase auf dem Bild?

:::codebude{height="460px"}

```java Photo.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new PhotoStage());
}

class PhotoStage extends Stage {
  private Sprite bunny = new Sprite();

  public PhotoStage() {
    this.addBackdrop("background");
    bunny.addCostume("bunny1_stand");
    bunny.setSize(50);
    this.add(bunny);
  }

  public void run() {
    bunny.move(3);
    bunny.ifOnEdgeBounce();
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.S) {
      this.saveScreenshot("pictures/bunny.png");
    }
  }
}
```

:::

[`saveScreenshot`](/reference/Stage/saveScreenshot) speichert das nächste
Bild in der Größe der Bühne, hier 480 × 360 Pixel. Auch Texte und Menüs
sind zu sehen.

- **Im Browser** findest du `bunny.png` in den Downloads des Browsers.
  Auf einer aus Studio exportierten Webseite gibt es diese Funktion nicht.
- **In Studio oder VS Code** entsteht im Startordner des Spiels der Ordner
  `pictures`. Ein weiteres Foto ersetzt dort `bunny.png`. Benenne die Datei
  vor dem zweiten Versuch um, damit du beide Bilder vergleichen kannst.

## Eine Bewegung als GIF aufnehmen

Für diesen Versuch brauchst du Studio oder VS Code. Speichere den folgenden
Code in einem eigenen Projekt als `Film.java`. Starte das Programm, drücke
**R**, bewege den Hasen mit **→** und drücke nach einigen Sekunden **S**.

```java
import org.openpatch.scratch.*;
import org.openpatch.scratch.recorder.GifRecorder;

public class Film extends Stage {
  private GifRecorder recorder = new GifRecorder("bunny.gif");
  private Sprite bunny = new Sprite();

  public Film() {
    this.addBackdrop("background");
    bunny.addCostume("bunny1_stand");
    bunny.setSize(50);
    this.add(bunny);
  }

  public void run() {
    if (this.isKeyPressed(KeyCode.RIGHT)) {
      bunny.changeX(1);
    }
  }

  public void whenKeyPressed(KeyCode key) {
    if (key == KeyCode.R) recorder.start();
    if (key == KeyCode.S) recorder.stop();
  }

  public static void main(String[] args) {
    System.out.println(new java.io.File("bunny.gif").getAbsolutePath());
    Window window = new Window(480, 360);
    window.setStage(new Film());
  }
}
```

`start()` beginnt die Aufnahme. Mit `stop()` schließt du die Datei ab.
Drücke deshalb **S**, bevor du das Fenster schließt. Öffne `bunny.gif` im
Browser. Den genauen Pfad siehst du in der Ausgabe des Programms.

**Arbeitet zu zweit.** Ändert `changeX(1)` in `changeX(2)`. Nehmt beide
Varianten unter verschiedenen Dateinamen auf. Wie weit kommt der Hase
jeweils in zwei Sekunden?
