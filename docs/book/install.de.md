---
name: Installieren
translationOf: a7e0ed41e5
---

# Installieren

Du kannst im Browser anfangen und später auf deinem Computer weiterarbeiten.
Die Tabelle hilft dir bei der Wahl für die erste Stunde.

| | Du brauchst | Gut für |
| --- | --- | --- |
| **Browser** | nichts | Ausprobieren, die ersten Stunden, Hausaufgaben |
| **[Studio](#scratch-for-java-studio)** | Java und die Bibliothek sind dabei | deinen eigenen Computer oder den der Schule, auch offline |
| **VS Code** oder ein anderer Editor | Java 17 oder neuer und die Bibliothek | Kurse, die schon einen benutzen |

## Was funktioniert wo?

| Aufgabe | [Codebude](https://codebude.openpatch.org/) im Browser | Studio | VS Code mit Java | Exportierte Webseite |
| --- | --- | --- | --- | --- |
| Code ändern | Direkt auf der Seite | Im Projekt | Im Projekt | Projekt ändern und neu exportieren |
| [Rekord speichern](/guides/saving) | Im Browserprofil | Im Datenordner | Im Datenordner | Im Browser für diese Seite |
| [Bühne als PNG speichern](/guides/recording) | Download | Datei | Datei | Nicht verfügbar |
| [GIF aufnehmen](/guides/recording) | Nein | Ja | Ja | Nein |

**Für den Unterricht** lohnt sich ein Probelauf am Schulrechner. Wer am
nächsten Tag den Rechner wechselt, nimmt das Projekt als ZIP mit. Ein
gespeicherter Rekord bleibt beim bisherigen Benutzerprofil.

## Scratch for Java Studio

Studio ist der Desktop-Editor zum Lernen mit Scratch for Java. Du kannst
offline arbeiten. Java und die Bibliothek sind dabei.

- **Windows:** [Installationsprogramm (MSI)](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-windows-x64.msi) oder [portables ZIP](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-windows-x64-portable.zip)
- **macOS mit Apple-Chip (M1 und neuer):** [DMG](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-macos-arm64.dmg)
- **macOS mit Intel-Chip:** [DMG](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-macos-x64.dmg)
- **Linux:** [AppImage](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-linux-x64.AppImage) oder [DEB-Paket](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-linux-x64.deb)

### Eine Lektion in Studio starten

Wähle auf dem Startbildschirm **Eine geführte Lektion starten** und öffne die
erste Lektion. Mit **▶** startest du das Projekt und mit **Strg+S**
(**Cmd+S** auf dem Mac) speicherst du. Du kannst auch ein
[Projekt aus dem Browser übernehmen](#vom-browser-zu-studio).

![Startbildschirm von Studio mit dem Link Eine geführte Lektion starten unter der Projektauswahl](/assets/studio-welcome-de.png)

Im Editor kannst du bekannte Scratch-Blöcke nachschlagen und den passenden
Java-Code sehen. Ordne im Bühnen-Designer Figuren an, während dein Java-Code
daneben geöffnet ist. Studio zeigt dir Fehler schon beim Tippen an.

![Studio mit Scratch-Blöcken, Java-Code und Bühnen-Designer nebeneinander](/assets/studio-screenshot.png)

Studio ist in der Alpha-Phase. Funktionen und Feedback findest du im
[Studio-Projekt auf GitHub](https://github.com/openpatch/scratch-for-java-ide).

## Im Browser

Die Codekästen auf dieser Seite sind echte Editoren. Sie sind mit
[Codebude](https://codebude.openpatch.org/) gemacht, unserer Programmierumgebung
für den Browser. Fang mit [Dein erstes Programm](/tutorials/getting-started) an.
Dort kannst du auch [ein eigenes Projekt anlegen](https://codebude.openpatch.org/),
mit Ordnern, Klassendiagramm und mehr Platz als auf einer Seite.

### Vom Browser zu Studio

1. Starte dein Programm mit **Starten**. Klicke auf die Bühne, wenn du es mit
   der Tastatur steuern willst. Fehlermeldungen stehen in der Ausgabe.
2. Drücke unter dem Code auf **Als ZIP exportieren**. Du bekommst eine
   ZIP-Datei mit allem, was zum Projekt gehört.
3. Wähle in Studio **Projekt → Projekt importieren (ZIP / Workspace-JSON)...** und
   öffne die Datei. Starte das Projekt mit **▶** und speichere Änderungen mit
   **Strg+S** oder **Cmd+S**.

Wenn du auf einem anderen Computer im Browser weitermachen willst, drücke dort
unter dem Code auf **Projekt öffnen (ZIP)** und wähle dieselbe Datei. Der Browser
speichert deine Änderungen lokal. Die exportierte Datei kannst du mitnehmen oder
abgeben.

![Die Leiste unter dem Code mit den Schaltflächen zum Öffnen und Exportieren einer ZIP-Datei](/assets/codebude-export-de.png)

## VS Code

1. Prüfe im Terminal mit `javac -version`, ob ein Java Development Kit (JDK)
   installiert ist. Für das Startprojekt reicht Version 17, für die kurzen
   Browserbeispiele empfehlen wir JDK 25.
2. Installiere in VS Code unter **Erweiterungen** das **Extension Pack for Java**
   (`vscjava.vscode-java-pack`).
3. Entpacke das [Startprojekt](#downloads). Lege die [Bibliothek](#downloads)
   als `scratch-{{VERSION}}-all.jar` unverändert in den Ordner `+libs`.
4. Wähle **Datei → Ordner öffnen** und öffne den Ordner, in dem `MyStage.java`,
   `Cat.java`, `assets` und `+libs` nebeneinander liegen.
5. Öffne `MyStage.java` und klicke über `main` auf **Run**. Eine Katze läuft
   über die Bühne. Schließe das Spielfenster.
6. Ersetze in `Cat.java` den Aufruf `move(1)` durch `move(4)`. Speichere und
   starte wieder über `MyStage.java`. Was hat sich geändert?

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

| Umgebung | Was du brauchst |
| --- | --- |
| Browser | Den Editor auf der Seite. Die Bibliothek ist dabei. |
| Studio | Java ist dabei. Studio importiert die ZIP-Datei aus dem Browser. |
| Anderer Editor mit Java 25 oder neuer | Die Bibliothek und die passenden `import`-Zeilen. Du kannst die kurze Form `void main()` in einer einfachen Quelldatei verwenden. |
| Anderer Editor mit Java 17 bis 24 | Die Bibliothek und die passenden `import`-Zeilen. Verwende die lange Form unten. |

Desktop-Spiele brauchen außerdem OpenGL 3.3 oder neuer (auf macOS 4.1).
Wenn du unter macOS außerhalb von Studio startest, beachte die
[Startanleitung für macOS](/migrate-to-7#what-a-computer-needs).

Hier ist die lange Form. Speichere sie als `MyStage.java`.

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

## Imports

In jede Java-Datei, die `Stage`, `Window` oder `Sprite` benutzt, gehört oben
`import org.openpatch.scratch.*;`. Das Sternchen gilt nur für dieses Paket.
Ergänze für jede verwendete Erweiterung die passende Zeile vor der ersten Klasse
oder vor `void main()`. Im Browser und in Studio bietet dir der Editor an, einen
fehlenden Import zu ergänzen.

| Aufgabe | Import |
| --- | --- |
| Steuerung | `import org.openpatch.scratch.actions.*;` |
| Menüs | `import org.openpatch.scratch.ui.*;` |
| Controller | `import org.openpatch.scratch.gamepad.*;` |
| Spielstände | `import org.openpatch.scratch.save.*;` |
| Karten | `import org.openpatch.scratch.tiled.*;` |
| Zeichnen | `import org.openpatch.scratch.drawing.*;` |
| GIF | `import org.openpatch.scratch.recorder.*;` |

## Downloads

Die Desktop-Bibliothek in Version {{VERSION}}.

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

Für ein Desktop-Spiel füge unter `<dependencies>` beide Abhängigkeiten hinzu.
`scratch` enthält die Java-API und `scratch-desktop` öffnet das Fenster und
spielt Klänge ab.

```xml
<dependency>
  <groupId>org.openpatch</groupId>
  <artifactId>scratch</artifactId>
  <version>{{VERSION}}</version>
</dependency>
<dependency>
  <groupId>org.openpatch</groupId>
  <artifactId>scratch-desktop</artifactId>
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
| `scratch-recorder` | [die Bühne als GIF aufnehmen](/guides/recording) |
