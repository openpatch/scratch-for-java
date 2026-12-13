---
name: Eigene Bilder, Klänge und Schriften
translationOf: 082ee1cf36
---

# Eigene Bilder, Klänge und Schriften

Gestalte in Studio oder VS Code eine eigene Titelseite. Beginne mit einem
Bild. Klang und Schrift kannst du später ergänzen.

## 1. Ein Bild einfügen

Zeichne eine kleine Figur und exportiere sie als PNG. Speichere sie als
`hero.png` im Ordner `assets` deines Projekts. Lege den Ordner bei Bedarf an.
Im [VS-Code-Startprojekt](/install#vs-code) kannst du zum Ausprobieren auch
eine Kopie von `cat.png` verwenden.

```text
MyGame/
  MyStage.java
  assets/
    hero.png
```

Verwende diesen Code in `MyStage.java`. Beim Start erscheint deine Figur
unter dem Titel. `"hero"` ist der Kostümname im Spiel. Der Pfad
`"assets/hero.png"` führt von `MyGame` zur Datei.

```java
import org.openpatch.scratch.*;

public class MyStage extends Stage {
  public MyStage() {
    this.setColor(30, 40, 60);
    Text title = new Text("Super Hero", 0, 120, 0);
    title.setAlign(TextAlign.CENTER);
    title.setTextColor(255, 255, 255);
    this.add(title);
    Sprite hero = new Sprite();
    hero.addCostume("hero", "assets/hero.png");
    this.add(hero);
  }

  public static void main(String[] args) {
    Window window = new Window(480, 360);
    window.setStage(new MyStage());
  }
}
```

## 2. Einen Klang abspielen

Nimm einen kurzen Applaus auf und exportiere ihn als WAV-Datei
`assets/clap.wav`. Füge am Ende des Konstruktors `public MyStage()` direkt
nach `this.add(hero);` diese Zeile ein.

```java
this.addSound("clap", "assets/clap.wav");
```

Füge diese Methode zwischen dem Konstruktor und `main` ein. Starte das
Programm neu und drücke die Leertaste. Hörst du den Applaus?

```java
public void whenKeyPressed(KeyCode key) {
  if (key == KeyCode.SPACE) {
    this.playSound("clap");
  }
}
```

## 3. Die Schrift ändern

Speichere eine TrueType-Schrift, die du verwenden darfst, als
`assets/title.ttf`. Füge in `main` **vor** `new Window(...)` diese Zeile
ein und vergleiche den Titel mit dem ersten Versuch.

```java
Text.useFont("assets/title.ttf");
```

## Test zu zweit

Gebt den ganzen Projektordner mit `assets` weiter. Kann die andere Person
das Bild sehen und den Klang abspielen? Prüft bei Fehlern Großbuchstaben,
Dateiendungen und den Startordner. `Hero.png` und `hero.png` können zwei
verschiedene Dateien sein. Schreibt Pfade mit `/`, auch unter Windows.

**Für Lehrkräfte** genügt zum Einstieg ein gemeinsamer Ordner mit je einer
PNG-, WAV- und TTF-Datei. So können alle sofort mit dem Code arbeiten.
