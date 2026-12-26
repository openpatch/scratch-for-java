---
name: Willkommen
translationOf: c787cbe9b6
---

# Scratch for Java

Scratch for Java übernimmt, was du aus [Scratch](https://scratch.mit.edu)
kennst: Figuren, Kostüme, die Bühne, `move`, `say`, `when key pressed`. Du
schreibst es in Java, statt Blöcke zu ziehen.

[Im Browser anfangen](/tutorials/getting-started) · [Studio herunterladen](/install#scratch-for-java-studio)

Drücke **Starten**. Ändere dann eine Zahl oder einen Kostümnamen und drücke noch
einmal **Starten**:

:::codebude{height="420px"}

```java MyStage.java
import org.openpatch.scratch.*;

void main() {
  Window myWindow = new Window(500, 260);
  myWindow.setStage(new MyStage());
}

class MyStage extends Stage {
  public MyStage() {
    this.addBackdrop("background");
    this.add(new Walker());
  }
}

class Walker extends Sprite {
  public Walker() {
    this.addAnimation("walk", "alienGreen_walk%d", 2);
    this.setAnimationInterval(0.15);
    this.setSize(60);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setY(-50);
  }

  public void run() {
    this.playAnimation("walk");
    this.move(3);
    this.ifOnEdgeBounce();
  }
}
```

:::

Das ist ein ganzes Programm. Es braucht keine Bilddateien: **922 Bilder und 266
Klänge sind schon eingebaut**.

## Womit möchtest du anfangen?

| Lernweg | Ausprobieren | Nachschlagen |
| --- | --- | --- |
| **Einstieg** | [Die erste Figur bewegen](/tutorials/getting-started) | [Grundlagen](/reference#beginner) |
| **Fortgeschritten** | [Ein Jump ’n’ Run erkunden](/examples/cat-platformer) | [Anleitungen](/guides#fortgeschritten) |
| **Experten** | [Mit Shadern experimentieren](/examples/shader) | [Gesamte Referenz](/reference) |

## Ich will Java lernen

1. **[Dein erstes Programm](/tutorials/getting-started)**: zehn Minuten, hier
   im Browser.
2. **[Tutorials](/tutorials)**: sieben kleine Spiele, jedes mit einer neuen
   Idee.
3. **[Von Scratch kommend](/coming-from-scratch)**: welche Java-Zeile welchen
   Block ersetzt.
4. **[Es geht nicht!](/guides/troubleshooting)**: die häufigsten Fehler.

## Ich will ein Spiel machen

- Mit **[Scratch for Java Studio](/install#scratch-for-java-studio)** kannst du
  Figuren auf der Bühne anordnen, daneben Java schreiben und offline
  weiterarbeiten. Java und die Bibliothek sind dabei.
- **[Anleitungen](/guides)**: Figuren, Klang, Menüs, Speichern, Karten und
  mehr, ein Thema pro Seite.
- **[Beispiele](/examples)**: fertige Spiele zum Lesen und Ändern.
- **[Dein Spiel weitergeben](/guides/sharing)**: als App, als Webseite oder auf
  Steam.

## Ich unterrichte

- **[Unterrichten](/teaching)**: eine Unterrichtsreihe planen, was jedes
  Tutorial abdeckt, das Kurspaket.
- **[Abiturklassen NRW](/teaching/abitur-nrw)**: die Version für das
  Zentralabitur in NRW.

:::alert{info}
**Weiteres Material auf Deutsch** findest du in
[Hyperbook Informatik](https://informatik.openpatch.org): den Lernpfad
[Grundlagen der Programmierung mit Java](https://informatik.openpatch.org/oberstufe/oop/01-grundlagen)
und die [Spielwerkstatt](https://informatik.openpatch.org/projekte/spielwerkstatt),
in der du über ein ganzes Schuljahr dein eigenes Spiel entwickelst.
:::

## Nachschlagen

- **[Referenz](/reference)**: jede Methode, mit dem Scratch-Block, den sie
  ersetzt, und einem Programm zum Ausprobieren.
- **[Figuren](/sprites)** und **[Klänge](/sounds)**: alle eingebauten Bilder
  und Klänge.
- **[Glossar](/glossary)**: Klasse, Objekt, Methode und die anderen neuen
  Wörter.

---

Scratch for Java {{VERSION}} wird von [OpenPatch](https://openpatch.org)
entwickelt. Es steht in keiner Verbindung zur
[Scratch Foundation](https://www.scratchfoundation.org) oder zum Scratch-Team
und wird von ihnen nicht unterstützt.

Die Bibliothek wird mit JProfiler untersucht:

[![Java Profiler](https://www.ej-technologies.com/images/product_banners/jprofiler_large.png)](https://www.ej-technologies.com/products/jprofiler/overview.html)
