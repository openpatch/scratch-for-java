---
name: Dein erstes Programm
translationOf: 5209854a0c
---

# Dein erstes Programm

In etwa zehn Minuten steuerst du einen Hasen mit den Pfeiltasten.
Du brauchst nur diese Seite. Wenn du noch nie mit Scratch oder Java
gearbeitet hast, kannst du direkt mit dem ersten Schritt anfangen.

## 1. Lass den Hasen erscheinen

Drücke **Starten** im Editor. Ein Hase erscheint in der Mitte der Bühne. Die Bühne ist
die Fläche, auf der das Spiel läuft. Der Hase ist eine **Figur** und sein Bild
heißt **Kostüm**.

:::codebude{height="440px"}

```java MyStage.java
import org.openpatch.scratch.*;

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

Java fängt bei `main()` an. Dort öffnet `new Window(480, 360)` ein Fenster und
`setStage(new MyStage())` setzt die Bühne hinein. Beim Erzeugen der Bühne läuft
der Code in `public MyStage() { … }` einmal. Er erstellt die Figur, gibt ihr ein
Kostüm und fügt sie mit `this.add(bunny)` zur Bühne hinzu. `this` bezeichnet
hier die Bühne, die gerade eingerichtet wird.

**Probier es aus.** Stoppe das Programm mit **Stopp**. Ersetze `bunny1_stand` durch `alienGreen_stand` und drücke
erneut **Starten**. Jetzt sollte ein grünes Alien erscheinen. Beide Bilder sind
eingebaut. In der [Figurensammlung](/sprites) kannst du weitere Kostüme finden.

## 2. Bewege den Hasen

Starte das nächste Beispiel. Klicke einmal auf die Bühne und halte die rechte
Pfeiltaste gedrückt. Der Hase läuft nach rechts. Lass die Taste los. Der Hase
bleibt stehen.

:::codebude{height="520px"}

```java MyStage.java
import org.openpatch.scratch.*;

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

`Bunny` ist eine :t[Klasse]{#class}. Sie beschreibt, wie diese Art von Figur
aussieht und sich verhält. `new Bunny()` erzeugt ein :t[Objekt]{#object} dieser
Klasse. Der :t[Konstruktor]{#constructor} `Bunny()` legt Kostüm und Größe
einmal für jeden neuen Hasen fest. Die :t[Methode]{#method} `run()` wird von
Scratch for Java 60-mal pro Sekunde aufgerufen. Bei jedem Aufruf prüft `if`, ob
eine Taste gerade gedrückt ist.

Wenn du Scratch kennst, sieht der Code für die rechte Pfeiltaste so aus:

:::scratchblock
Wenn @greenFlag angeklickt wird
wiederhole fortlaufend
falls <Taste (Pfeil nach rechts v) gedrückt?>, dann
setze Richtung auf (90) Grad
gehe (4) er Schritt
:::

**Erst vorhersagen, dann testen.** Stoppe das Programm und ändere nur das
erste `move(4)` zu `move(12)`. In welche Richtung wird der Hase schneller laufen? Starte das
Programm, klicke auf die Bühne und teste beide Pfeiltasten.

:::collapsible{title="Ergebnis prüfen"}

Der Hase läuft schneller nach rechts. Nur der Code im `if`-Block für
`KeyCode.RIGHT` hat sich geändert. Links bewegt er sich weiterhin vier
Schritte pro Aufruf von `run()`.

:::

## 3. Finde einen Fehler

Stoppe das zweite Beispiel und entferne das Semikolon am Ende von
`this.add(new Bunny());`. Drücke **Starten** und sieh dir die erste Fehlermeldung
in der Ausgabe an. Springe zur markierten Zeile und setze das Semikolon
wieder ein. Der Hase sollte sich wieder bewegen. Weitere Hilfe findest du
unter [Es geht nicht!](/guides/troubleshooting).

## 4. Speichere deine Änderung

Deine Änderungen bleiben zunächst in diesem Browser. Drücke unter dem zweiten
Beispiel auf **Als ZIP exportieren**, um sie in einer Datei zu speichern. Du kannst
sie auf einem anderen Computer im Browser oder in Scratch for Java Studio öffnen.
Unter [Vom Browser zu Studio](/install#vom-browser-zu-studio) steht, wie das geht.

## In Studio oder VS Code arbeiten

Der Download enthält das fertige Projekt mit den Dateien `MyStage.java` und
`Bunny.java`. Unter [Installieren](/install) steht, wie du die Bibliothek
einrichtest und wie sich der Programmeinstieg in den Editoren unterscheidet.

::archive[Projekt: Dein erstes Programm 100%]{name="getting-started-100"}

Weiter geht es mit [Lauf los](/tutorials/make-it-walk). Dort bekommt deine Figur
eine Laufanimation.
