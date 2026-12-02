---
name: Installieren
translationOf: e7d387d0ff
---

# Installieren

Du kannst Scratch for Java an drei Orten schreiben. Der Code ist überall
gleich. Du kannst also an einem Ort anfangen und später wechseln.

| | Du brauchst | Gut für |
| --- | --- | --- |
| **Browser** | nichts | Ausprobieren, die ersten Stunden, Hausaufgaben |
| **Studio** | den Download unten, Java ist dabei | deinen eigenen Computer oder den der Schule, auch offline |
| **VS Code** oder ein anderer Editor | Java 17 oder neuer und die Bibliothek | Kurse, die schon einen benutzen |

## Im Browser

Jeder Codekasten mit einem **▶** auf dieser Seite ist ein echter Editor. Fang
mit [Dein erstes Programm](/tutorials/getting-started) an.

Dein Code bleibt **nur in diesem Browser auf diesem Computer**. Lade dein
Projekt herunter, bevor du den Computer wechselst, und lade es auf dem anderen
wieder hoch. Studio öffnet diese Downloads auch.

## Scratch for Java Studio

![Scratch for Java Studio mit dem Code-Editor und dem Bühnen-Designer nebeneinander](/assets/studio-screenshot.png)

Studio ist ein Editor, der für Scratch for Java gemacht ist. Es hat einen
Bühnen-Designer, Werkzeuge für Kostüme und Klänge, alle eingebauten Bilder und
Klänge und einen Debugger.

- **Windows:** [Installationsprogramm (MSI)](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-windows-x64.msi) oder [portables ZIP](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-windows-x64-portable.zip)
- **macOS mit Apple-Chip (M1 und neuer):** [DMG](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-macos-arm64.dmg)
- **macOS mit Intel-Chip:** [DMG](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-macos-x64.dmg)
- **Linux:** [AppImage](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-linux-x64.AppImage) oder [DEB-Paket](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-linux-x64.deb)

Leg auf dem Startbildschirm ein Projekt an und drücke ▶. Speichere mit Strg+S
(Cmd+S auf dem Mac). Ein Projekt ist ein normaler Ordner. Kopiere ihn immer
ganz.

Studio ist noch eine Alpha-Version: Speichere oft und sag uns, wenn etwas nicht
klappt.

## VS Code

1. Installiere das **Extension Pack for Java** (suche in der Ansicht
   „Erweiterungen“ nach `vscjava.vscode-java-pack`).
2. Lade das [VS-Code-Startprojekt](#downloads) herunter und entpacke es.
3. Lade die [Bibliothek](#downloads) herunter und lege sie in den Ordner
   `+libs` des Projekts.

Im Startprojekt steht diese Zeile schon in `.vscode/settings.json`. Sie sagt VS
Code, wo die Bibliothek liegt:

```json
"java.project.referencedLibraries": ["+libs/*.jar"]
```

Studio legt die Bibliothek auch in `+libs` ab. So öffnet sich ein Projekt in
beiden.

## Vom Browser auf deinen Computer

Die Beispiele im Browser fangen mit einem kurzen `void main()` an:

```java
void main() {
  Window myWindow = new Window(480, 360);
  myWindow.setStage(new MyStage());
}
```

Studio und Java 25 führen das so aus. In anderen Editoren oder mit älterem
Java ändern sich zwei Dinge:

- Jede Datei beginnt mit `import org.openpatch.scratch.*;`. Der Browser fügt
  die Zeile für dich hinzu.
- `main` wandert in deine Bühne und wird in der langen Form geschrieben:

```java
import org.openpatch.scratch.*;

public class MyStage extends Stage {
  public MyStage() {
    Sprite bunny = new Sprite();
    bunny.addCostume("bunny1_stand");
    this.add(bunny);
  }

  public static void main(String[] args) {
    Window myWindow = new Window(480, 360);
    myWindow.setStage(new MyStage());
  }
}
```

## Downloads

Die Bibliothek in Version {{VERSION}}. Sie läuft auf jedem System mit Java 17
oder neuer.

::download[Bibliothek]{src="https://github.com/openpatch/scratch-for-java/releases/latest/download/scratch-{{VERSION}}-all.jar"}

Nimm auch die Quelltexte und die Javadoc dazu. Dann kann dein Editor anzeigen,
was jede Methode macht:

::download[Quelltexte]{src="https://github.com/openpatch/scratch-for-java/releases/latest/download/scratch-{{VERSION}}-sources.jar"}

::download[Javadoc]{src="https://github.com/openpatch/scratch-for-java/releases/latest/download/scratch-{{VERSION}}-javadoc.jar"}

::archive[VS-Code-Startprojekt]{name="vs-code-starter"}

Benutzt dein Kurs die Klassen des Zentralabiturs NRW (`List`, `Queue`, …)?
Dann nimm stattdessen die [NRW-Version](/teaching/abitur-nrw).

Lehrkräfte bekommen jedes Tutorial als fertiges Projekt im
[Kurspaket](/teaching#offline-arbeiten-das-kurspaket).

## Maven

```xml
<dependency>
  <groupId>org.openpatch</groupId>
  <artifactId>scratch</artifactId>
  <version>{{VERSION}}</version>
</dependency>
```

Die Erweiterungen sind eigene Artefakte, mit derselben Gruppe und Version. Der
Download oben und Studio enthalten alle.

| Artefakt | Für |
| --- | --- |
| `scratch-actions` | [Steuerung, die Spieler ändern können](/guides/input#aktionen) |
| `scratch-ui` | [Knöpfe, Schieberegler und Menüs](/guides/menus) |
| `scratch-gamepad` | [Controller](/guides/input#controller) |
| `scratch-save` | [Spielstände speichern](/guides/saving) |
| `scratch-tiled` | [Karten aus dem Tiled-Editor](/guides/tiled) |
| `scratch-drawing` | [Figuren, die sich selbst zeichnen](/guides/drawing#figuren-die-sich-selbst-zeichnen) |
| `scratch-recorder` | die Bühne als GIF aufnehmen |

Es gibt auch ein [Maven-Startprojekt](https://github.com/openpatch/scratch-for-java-maven-starter).
