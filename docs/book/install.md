---
name: Install
index: 10
---

# Install

You can start in a browser and continue on your computer later. Use the
table to choose where to work for your first lesson.

| | You need | Good for |
| --- | --- | --- |
| **Browser** | Nothing | Trying it out, the first lessons, homework |
| **[Studio](#scratch-for-java-studio)** | Java and the library are included. | Your own computer or the school's, also offline |
| **VS Code** or another editor | Java 17 or newer and the library | Courses that already use one |

## What works where?

| Task | [Codebude](https://codebude.openpatch.org/) in the browser | Studio | VS Code with Java | Exported web page |
| --- | --- | --- | --- | --- |
| Edit code | On this page | In the project | In the project | Edit the project and export again |
| [Save a score](/guides/saving) | In the browser profile | In the user data folder | In the user data folder | In the browser for that page |
| [Capture the stage as a PNG](/guides/recording) | Download | File | File | Unavailable |
| [Record a GIF](/guides/recording) | No | Yes | Yes | No |

**For teachers**, try the project on a school computer before the lesson. Students can take a ZIP of their code to the
next lesson. Saved scores stay with the original user profile.

## Scratch for Java Studio

Studio is the desktop editor for learning Scratch for Java. You can work
offline, with Java and the library included.

- **Windows:** [installer (MSI)](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-windows-x64.msi) or [portable ZIP](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-windows-x64-portable.zip)
- **macOS with Apple chip (M1 and newer):** [DMG](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-macos-arm64.dmg)
- **macOS with Intel chip:** [DMG](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-macos-x64.dmg)
- **Linux:** [AppImage](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-linux-x64.AppImage) or [DEB package](https://github.com/openpatch/scratch-for-java-ide/releases/latest/download/scratch4j-studio-linux-x64.deb)

### Start a lesson in Studio

Choose **Start a guided lesson** on the start screen, then open the first
lesson. Press **▶** to run the project and **Ctrl+S** (**Cmd+S** on Mac) to save.
You can also [bring over a project from the browser](#from-the-browser-to-studio).

![Studio start screen with the Start a guided lesson link below the project choices](/assets/studio-welcome-en.png)

In the editor, look up familiar Scratch blocks to see the Java that goes with
them. You can arrange sprites in the stage designer while your Java code is
open beside it. Studio points out errors as you type.

![Studio showing Scratch blocks, Java code and the stage designer side by side](/assets/studio-screenshot.png)

Studio is in alpha. See the [Studio project on GitHub](https://github.com/openpatch/scratch-for-java-ide)
for features and feedback.

## In the browser

The code boxes on this site are real editors. They are made with
[Codebude](https://codebude.openpatch.org/), our programming environment for the
browser. Start with [Your first program](/tutorials/getting-started). You can also
[make a project of your own](https://codebude.openpatch.org/) there, with
folders, a class diagram and more room than on a page.

### From the browser to Studio

1. Press **Run** to start your program. Click the stage if the game uses the
   keyboard. Error messages appear in the output.
2. Press **Export as ZIP** below the code. You get a ZIP file with
   everything that belongs to the project.
3. In Studio, choose **Project → Import project (ZIP / workspace JSON)...** and
   open the file. Press **▶** to run the project and use **Ctrl+S** or
   **Cmd+S** to save changes.

To continue in the browser on another computer, use **Open a project (ZIP)**
below the code there and choose the same file. The browser saves your edits
locally. You can take the exported file with you or hand it in.

![The bar below the code with the buttons for opening and exporting a ZIP file](/assets/codebude-export-en.png)

## VS Code

1. Run `javac -version` in a terminal to check for a Java Development Kit
   (JDK). The starter needs JDK 17 or newer. Choose JDK 25 if you plan to
   copy the short browser examples.
2. In VS Code, open **Extensions** and install the **Extension Pack for Java**
   (`vscjava.vscode-java-pack`).
3. Unzip the [starter project](#downloads). Put the [library](#downloads)
   into `+libs` as a single file named `scratch-{{VERSION}}-all.jar`.
4. Choose **File → Open Folder**. Open the folder containing `MyStage.java`,
   `Cat.java`, `assets` and `+libs` together.
5. Open `MyStage.java` and click **Run** above `main`. A cat should walk
   across the stage. Close the game window.
6. In `Cat.java`, change `move(1)` to `move(4)`. Save and run `MyStage.java`
   again. What changed?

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

| Where you work | What you need |
| --- | --- |
| Browser | The editor on the page. The library is included. |
| Studio | Java is included. Studio imports the ZIP file from the browser. |
| Another editor with Java 25 or newer | The library and the relevant `import` lines. You can use short `void main()` in a compact source file. |
| Another editor with Java 17 to 24 | The library and the relevant `import` lines. Use the full form below. |

Desktop games also require OpenGL 3.3 or newer (4.1 on macOS). If you run
outside Studio on a Mac, follow the [macOS launch instructions](/migrate-to-7#what-a-computer-needs).

Here is the full form. Save it as `MyStage.java`.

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

Every Java file that uses `Stage`, `Window` or `Sprite` needs
`import org.openpatch.scratch.*;` at the top. The star covers just that package.
Add a line for each extension you use before the first class or `void main()`.
In the browser and in Studio, the editor offers to add a missing import for you.

| Task | Import |
| --- | --- |
| Controls | `import org.openpatch.scratch.actions.*;` |
| Menus | `import org.openpatch.scratch.ui.*;` |
| Controllers | `import org.openpatch.scratch.gamepad.*;` |
| Saves | `import org.openpatch.scratch.save.*;` |
| Maps | `import org.openpatch.scratch.tiled.*;` |
| Drawing | `import org.openpatch.scratch.drawing.*;` |
| GIF | `import org.openpatch.scratch.recorder.*;` |

## Downloads

The desktop library, version {{VERSION}}.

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

For a desktop game, add both dependencies under `<dependencies>`.
`scratch` provides the Java API, and `scratch-desktop` provides the window and sound.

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
| `scratch-recorder` | [recording the stage as a GIF](/guides/recording) |
