---
name: Install
index: 10
---

# Install

You can write Scratch for Java in three places. The code is the same in all of
them, so you can start in one and move to another later.

| | You need | Good for |
| --- | --- | --- |
| **Browser** | Nothing | Trying it out, the first lessons, homework |
| **Studio** | The download below. Java is included. | Your own computer or the school's, also offline |
| **VS Code** or another editor | Java 17 or newer and the library | Courses that already use one |

## In the browser

Every code box with a **▶** on this site is a real editor. Start with
[Your first program](/tutorials/getting-started).

Your code is kept **only in this browser on this computer**. Download your
project before you switch computers, and load it again on the other one. Studio
opens these downloads too.

## Scratch for Java Studio

![Scratch for Java Studio with the code editor and the stage designer side by side](/assets/studio-screenshot.png)

Studio is an editor made for Scratch for Java. It has a stage designer, tools for
costumes and sounds, all built-in pictures and sounds, and a debugger.

- **Windows:** [installer (MSI)](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-windows-x64.msi) or [portable ZIP](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-windows-x64-portable.zip)
- **macOS with Apple chip (M1 and newer):** [DMG](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-macos-arm64.dmg)
- **macOS with Intel chip:** [DMG](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-macos-x64.dmg)
- **Linux:** [AppImage](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-linux-x64.AppImage) or [DEB package](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-linux-x64.deb)

Create a project on the start screen and press ▶. Save with Ctrl+S (Cmd+S on a
Mac). A project is a normal folder. Keep it together when you copy it.

Studio is still an alpha version: save often, and tell us when something breaks.

## VS Code

1. Install the **Extension Pack for Java** (search for `vscjava.vscode-java-pack`
   in the Extensions view).
2. Download the [VS Code starter project](#downloads) and unpack it.
3. Download the [library](#downloads) and put it into the project's `+libs`
   folder.

The starter project already has this line in `.vscode/settings.json`. It tells
VS Code where the library is:

```json
"java.project.referencedLibraries": ["+libs/*.jar"]
```

Studio keeps the library in `+libs` too, so a project opens in both.

## From the browser to your own computer

The examples in the browser start with a short `void main()`:

```java
void main() {
  Window myWindow = new Window(480, 360);
  myWindow.setStage(new MyStage());
}
```

Studio and Java 25 run this as it is. In other editors, or with an older Java,
two things change:

- Every file starts with `import org.openpatch.scratch.*;`. The browser adds it
  for you.
- `main` moves into your stage and is written the long way:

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

The library, version {{VERSION}}. It runs on every system with Java 17 or newer.

::download[Library]{src="https://github.com/openpatch/scratch-for-java/releases/latest/download/scratch-{{VERSION}}-all.jar"}

Add the sources and the Javadoc too. Then your editor can show what each method
does:

::download[Sources]{src="https://github.com/openpatch/scratch-for-java/releases/latest/download/scratch-{{VERSION}}-sources.jar"}

::download[Javadoc]{src="https://github.com/openpatch/scratch-for-java/releases/latest/download/scratch-{{VERSION}}-javadoc.jar"}

::archive[VS Code starter project]{name="vs-code-starter"}

Does your course use the classes of the NRW Zentralabitur (`List`, `Queue`, …)?
Then use the [NRW version](/teaching/abitur-nrw) instead.

Teachers can get every tutorial as a ready project in the
[course pack](/teaching#working-offline-the-course-pack).

## Maven

```xml
<dependency>
  <groupId>org.openpatch</groupId>
  <artifactId>scratch</artifactId>
  <version>{{VERSION}}</version>
</dependency>
```

The extensions are artifacts of their own, with the same group and version. The
library download above and Studio contain all of them.

| Artifact | For |
| --- | --- |
| `scratch-actions` | [controls players can change](/guides/input#actions) |
| `scratch-ui` | [buttons, sliders and menus](/guides/menus) |
| `scratch-gamepad` | [game controllers](/guides/input#game-controllers) |
| `scratch-save` | [saving progress](/guides/saving) |
| `scratch-tiled` | [maps from the Tiled editor](/guides/tiled) |
| `scratch-drawing` | [sprites that draw themselves](/guides/drawing#sprites-that-draw-themselves) |
| `scratch-recorder` | recording the stage as a GIF |

There is also a [Maven starter project](https://github.com/openpatch/scratch-for-java-maven-starter).
