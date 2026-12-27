package docs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Compiles every Java example in the hand-written documentation.
 *
 * <p>
 * The tutorials are the first thing a beginner types, so an example that no
 * longer compiles is worse than no example at all. Two of them had in fact been
 * broken since {@code KeyCode} became an enum, and nothing noticed until they
 * were compiled by hand. This test does that on every build instead.
 *
 * <p>
 * Only whole classes are checked; fragments meant to be read rather than run are
 * skipped. Pages are compiled a page at a time, so classes on the same page can
 * refer to each other, and where a page builds a class up in steps only the last
 * version of it is used.
 */
class DocumentationSnippetsTest {

  private static final Pattern JAVA_BLOCK = Pattern.compile("```java\\n(.*?)```", Pattern.DOTALL);
  private static final Pattern CLASS_NAME = Pattern.compile("(?:public\\s+)?class\\s+(\\w+)");

  @Test
  void everyDocumentationExampleCompiles() throws IOException {
    Path docs = Path.of("..", "docs", "book");
    if (!Files.isDirectory(docs)) {
      return; // documentation is not part of every checkout
    }

    List<Path> pages;
    try (Stream<Path> walk = Files.walk(docs)) {
      pages = walk
          .filter(p -> p.toString().endsWith(".md"))
          .filter(p -> !p.toString().contains("reference"))
          .filter(p -> !p.getFileName().toString().equals("changelog.md"))
          .sorted()
          .collect(Collectors.toList());
    }

    var failures = new ArrayList<String>();
    var checked = 0;

    for (Path page : pages) {
      Map<String, String> classes = classesOn(page);
      if (classes.isEmpty()) {
        continue;
      }
      checked += classes.size();
      String problem = compile(classes);
      if (problem != null) {
        failures.add(page + "\n" + problem);
      }
    }

    assertTrue(checked > 0, "no documentation examples were found to check");
    assertTrue(failures.isEmpty(),
        "documentation examples do not compile:\n\n" + String.join("\n\n", failures));
  }

  /** The last version of each class defined on a page, keyed by class name. */
  private Map<String, String> classesOn(Path page) throws IOException {
    var found = new LinkedHashMap<String, String>();
    String text = Files.readString(page);
    Matcher blocks = JAVA_BLOCK.matcher(text);
    while (blocks.find()) {
      String block = blocks.group(1);
      Matcher names = CLASS_NAME.matcher(block);
      while (names.find()) {
        // a later block showing the finished class replaces the earlier sketch
        found.put(names.group(1), block);
      }
    }
    return found;
  }

  private String compile(Map<String, String> classes) throws IOException {
    var files = new LinkedHashMap<String, String>();

    for (Map.Entry<String, String> entry : classes.entrySet()) {
      String block = entry.getValue();
      // one file per block: a block may hold several classes, and the first
      // one names the file
      String first = firstClassIn(block);
      if (first == null || files.containsKey(first + ".java")) {
        continue;
      }
      String body = block.contains("import org.openpatch")
          ? block
          : "import org.openpatch.scratch.*;\n" + block;
      body = body.replaceAll("\\bpublic class\\b", "class");
      files.put(first + ".java", body);
    }
    return files.isEmpty() ? null : HeadlessProgram.compile(files);
  }

  /**
   * Compiles one whole program as the page shows it, each file under its own
   * name, the way a reader who copies the files into a folder compiles them. A
   * file with a {@code void main()} beside its classes is a compact source file.
   * Then starts it with the files its page hands it. They are copied into
   * docs/public when the docs are built; without them it is only compiled.
   */
  private String run(Map<String, String> program, String directive) throws IOException {
    var files = new LinkedHashMap<String, Path>();
    Matcher file = PROJECT_FILE.matcher(directive);
    while (file.find()) {
      Path source = Path.of("..", "docs", "public").resolve(file.group(2).substring(1));
      if (!Files.isRegularFile(source)) {
        return HeadlessProgram.compile(program);
      }
      files.put(file.group(1), source);
    }
    return HeadlessProgram.run(program, files);
  }

  private String firstClassIn(String block) {
    Matcher m = CLASS_NAME.matcher(block);
    return m.find() ? m.group(1) : null;
  }

  // ---------------------------------------------------------------------------
  // Interactive examples
  // ---------------------------------------------------------------------------

  /** A ```java block carrying a file name, which is what a :::codebude block holds. */
  private static final Pattern JAVA_FILE_BLOCK =
      Pattern.compile("```java +(\\S+)\\n(.*?)```", Pattern.DOTALL);
  /** A file the page hands the program: where the program finds it, and where it is. */
  private static final Pattern PROJECT_FILE =
      Pattern.compile("::file\\{path=\"([^\"]+)\" src=\"([^\"]+)\"");
  private static final Pattern CODEBUDE_DIRECTIVE =
      Pattern.compile(":::codebude\\b.*?\\n(.*?)\\n:::", Pattern.DOTALL);

  /** Compilation alone misses data classes that the desktop save reader cannot construct. */
  @Test
  void desktopSavingLessonRoundTripsHighScore(@TempDir Path temp) throws Exception {
    assumeTrue(Runtime.version().feature() >= 25);
    Path guides = Path.of("..", "docs", "book", "guides");
    assumeTrue(Files.isDirectory(guides));
    for (String page : List.of("saving.md", "saving.de.md")) {
      Path dir = Files.createDirectory(temp.resolve(page));
      String text = Files.readString(guides.resolve(page));
      Matcher blocks = JAVA_FILE_BLOCK.matcher(text);
      var files = new ArrayList<File>();
      while (blocks.find()) {
        String name = blocks.group(1);
        if (!name.equals("HighScore.java") && !name.equals("Progress.java")) continue;
        String source = blocks.group(2);
        if (name.equals("HighScore.java")) {
          // Add a second entry point alongside main so the game runs without a window.
          source = source + """
              int replay() {
                var engine = org.openpatch.scratch.internal.Game.headless(480, 360);
                Game round = new Game();
                engine.setStage(round);
                round.addPoint();
                round.addPoint();
                round.addPoint();
                return new Game().progress.highScore;
              }
              """;
        }
        files.add(Files.writeString(dir.resolve(name), source).toFile());
      }
      assertEquals(2, files.size(), page);
      assertNull(HeadlessProgram.compile(dir, files), page);
      String key = "scratch4j.saveDataRoot";
      String previous = System.setProperty(key, dir.toString());
      try (var loader = new URLClassLoader(new URL[] { dir.toUri().toURL() }, getClass().getClassLoader())) {
        Class<?> lesson = loader.loadClass("HighScore");
        var constructor = lesson.getDeclaredConstructor();
        var replay = lesson.getDeclaredMethod("replay");
        constructor.setAccessible(true);
        replay.setAccessible(true);
        assertEquals(3, replay.invoke(constructor.newInstance()), page);
      } finally {
        if (previous == null) System.clearProperty(key);
        else System.setProperty(key, previous);
      }
    }
  }

  /**
   * Compiles the interactive examples — the ones in {@code :::codebude} blocks,
   * which readers run in the browser rather than in an editor — and starts them
   * without a window, see {@link HeadlessProgram}.
   *
   * <p>
   * A directive holds one code block per file of
   * the program, named in the block's opening line, and the files are compiled
   * together, each under its name. Everything is compiled as it is shown:
   * a {@code void main()} beside the classes is a compact source file, a whole
   * Java program, so a reader can copy the files into a folder of their own and
   * run them. That is the thing worth checking - an interactive example that
   * only works in the browser would teach the wrong Java.
   */
  @Test
  void everyInteractiveExampleRuns() throws IOException {
    Path docs = Path.of("..", "docs", "book");
    if (!Files.isDirectory(docs)) {
      return; // documentation is not part of every checkout
    }
    // Compact source files are Java 25; an older compiler cannot judge them.
    assumeTrue(Runtime.version().feature() >= 25,
        "the interactive examples are Java 25 programs; this JDK is "
            + Runtime.version().feature());

    List<Path> pages;
    try (Stream<Path> walk = Files.walk(docs)) {
      pages = walk
          .filter(p -> p.toString().endsWith(".md"))
          .filter(p -> !p.getFileName().toString().equals("changelog.md"))
          .sorted()
          .collect(Collectors.toList());
    }

    var failures = new ArrayList<String>();
    var checked = 0;

    for (Path page : pages) {
      String text = Files.readString(page);
      Matcher directives = CODEBUDE_DIRECTIVE.matcher(text);
      int index = 0;
      while (directives.find()) {
        var program = new LinkedHashMap<String, String>();
        Matcher blocks = JAVA_FILE_BLOCK.matcher(directives.group(1));
        while (blocks.find()) {
          // one directive, one program: its blocks are the program's files
          program.put(blocks.group(1), blocks.group(2));
        }
        if (program.isEmpty()) {
          continue;
        }
        index++;
        checked++;
        String problem = run(program, directives.group(1));
        if (problem != null) {
          failures.add(page + " (interactive example " + index + ")\n" + problem);
        }
      }
    }

    assertTrue(checked > 0, "no interactive examples were found to check");
    assertTrue(failures.isEmpty(),
        "interactive examples do not work:\n\n" + String.join("\n\n", failures));
  }
}
