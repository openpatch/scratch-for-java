package docs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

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
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    if (compiler == null) {
      return null; // no compiler on this JVM, nothing to say
    }

    Path dir = Files.createTempDirectory("scratch-docs-");
    var files = new ArrayList<File>();
    var written = new java.util.HashSet<String>();

    for (Map.Entry<String, String> entry : classes.entrySet()) {
      String block = entry.getValue();
      // one file per block: a block may hold several classes, and the first
      // one names the file
      String first = firstClassIn(block);
      if (first == null || !written.add(first)) {
        continue;
      }
      String body = block.contains("import org.openpatch")
          ? block
          : "import org.openpatch.scratch.*;\n" + block;
      body = body.replaceAll("\\bpublic class\\b", "class");
      Path file = dir.resolve(first + ".java");
      Files.writeString(file, body);
      files.add(file.toFile());
    }
    if (files.isEmpty()) {
      return null;
    }
    return compile(dir, files);
  }

  /**
   * Compiles one whole program as the page shows it, each file under its own
   * name, the way a reader who copies the files into a folder compiles them.
   * A file with a {@code void main()} beside its classes is a compact source
   * file.
   *
   * <p>
   * A compact source file nests the classes beside the {@code void main()} in
   * an implicit class, so a program whose class builds itself from a static
   * method - a singleton - does not compile there, while the Online IDE keeps
   * the classes top level and moves the main into its own class. When the
   * compact form fails, the program is compiled that second way too, and only
   * a program that fails both ways is reported.
   */
  private String compileProgram(Map<String, String> files) throws IOException {
    if (ToolProvider.getSystemJavaCompiler() == null) {
      return null; // no compiler on this JVM, nothing to say
    }
    String problem = compileFiles(files);
    if (problem == null) {
      return null;
    }
    var laidOut = new LinkedHashMap<String, String>();
    boolean moved = false;
    for (Map.Entry<String, String> file : files.entrySet()) {
      String name = file.getKey().replaceFirst("\\.java$", "");
      String asClass = asMainClass(name, file.getValue());
      moved |= asClass != null;
      laidOut.put(file.getKey(), asClass == null ? file.getValue() : asClass);
    }
    return !moved ? problem : (compileFiles(laidOut) == null ? null : problem);
  }

  private String compileFiles(Map<String, String> sources) throws IOException {
    Path dir = Files.createTempDirectory("scratch-docs-");
    var files = new ArrayList<File>();
    for (Map.Entry<String, String> source : sources.entrySet()) {
      Path file = dir.resolve(source.getKey());
      Files.writeString(file, source.getValue());
      files.add(file.toFile());
    }
    return compile(dir, files);
  }

  /**
   * The Online IDE's layout, or null when the source has no plain
   * {@code void main()} to move. The main is unwrapped by brace counting that
   * skips strings, characters and comments.
   */
  private String asMainClass(String name, String source) {
    int mainStart = source.indexOf("\nvoid main()");
    if (mainStart < 0) {
      return null;
    }
    int open = source.indexOf('{', mainStart);
    int close = endOfBraces(source, open);
    if (close < 0) {
      return null;
    }
    String before = source.substring(0, mainStart);
    String main = source.substring(open + 1, close);
    String after = source.substring(close + 1);
    return before + "\nclass " + name + "Main {\n"
        + "  public static void main(String[] args) {" + main + "\n  }\n}\n"
        + after;
  }

  /** The index of the brace closing the one at {@code open}, or -1. */
  private int endOfBraces(String text, int open) {
    int depth = 0;
    for (int i = open; i < text.length(); i++) {
      char c = text.charAt(i);
      if (c == '"' || c == '\'') {
        i++;
        while (i < text.length() && text.charAt(i) != c) {
          i += text.charAt(i) == '\\' ? 2 : 1;
        }
      } else if (c == '/' && i + 1 < text.length() && text.charAt(i + 1) == '/') {
        while (i < text.length() && text.charAt(i) != '\n') {
          i++;
        }
      } else if (c == '{') {
        depth++;
      } else if (c == '}') {
        depth--;
        if (depth == 0) {
          return i;
        }
      }
    }
    return -1;
  }

  private String compile(Path dir, List<File> files) throws IOException {
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    var diagnostics = new DiagnosticCollector<JavaFileObject>();
    try (StandardJavaFileManager manager =
        compiler.getStandardFileManager(diagnostics, Locale.ENGLISH, StandardCharsets.UTF_8)) {
      var options = List.of("-d", dir.toString(), "-nowarn",
          "-classpath", System.getProperty("java.class.path"));
      boolean ok = compiler
          .getTask(null, manager, diagnostics, options, null,
              manager.getJavaFileObjectsFromFiles(files))
          .call();
      if (ok) {
        return null;
      }
    }
    return diagnostics.getDiagnostics().stream()
        .filter(d -> d.getKind() == javax.tools.Diagnostic.Kind.ERROR)
        .map(d -> "    " + d.getSource().getName().replaceAll(".*/", "")
            + ":" + d.getLineNumber() + " " + d.getMessage(Locale.ENGLISH))
        .limit(6)
        .collect(Collectors.joining("\n"));
  }

  private String firstClassIn(String block) {
    Matcher m = CLASS_NAME.matcher(block);
    return m.find() ? m.group(1) : null;
  }

  // ---------------------------------------------------------------------------
  // Interactive examples
  // ---------------------------------------------------------------------------

  /** A ```java block carrying a file name, which is what a :::onlineide block holds. */
  private static final Pattern ONLINE_BLOCK =
      Pattern.compile("```java +(\\S+)\\n(.*?)```", Pattern.DOTALL);
  private static final Pattern ONLINE_DIRECTIVE =
      Pattern.compile(":::onlineide\\b.*?\\n(.*?)\\n:::", Pattern.DOTALL);

  /** Compilation alone misses data classes that the desktop save reader cannot construct. */
  @Test
  void desktopSavingLessonRoundTripsHighScore(@TempDir Path temp) throws Exception {
    assumeTrue(Runtime.version().feature() >= 25);
    Path guides = Path.of("..", "docs", "book", "guides");
    assumeTrue(Files.isDirectory(guides));
    for (String page : List.of("saving.md", "saving.de.md")) {
      Path dir = Files.createDirectory(temp.resolve(page));
      String text = Files.readString(guides.resolve(page));
      Matcher imports = JAVA_BLOCK.matcher(text);
      String desktopImports = imports.results().map(block -> block.group(1))
          .filter(block -> block.startsWith("import ")).findFirst().orElseThrow();
      Matcher blocks = ONLINE_BLOCK.matcher(text);
      var files = new ArrayList<File>();
      while (blocks.find()) {
        String name = blocks.group(1);
        if (!name.equals("HighScore.java") && !name.equals("Progress.java")) continue;
        String source = blocks.group(2);
        if (name.equals("HighScore.java")) {
          // Add a second entry point alongside main so the game runs without a window.
          source = desktopImports + source + """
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
      assertNull(compile(dir, files), page);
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
   * Compiles the interactive examples — the ones in {@code :::onlineide} blocks,
   * which readers run in the browser rather than in an editor.
   *
   * <p>
   * They are written for the Online IDE, which has no packages and no imports,
   * so the imports are put back. A directive holds one code block per file of
   * the program, named in the block's opening line, and the files are compiled
   * together, each under its name. Everything else is compiled as it is shown:
   * a {@code void main()} beside the classes is a compact source file, a whole
   * Java program, so a reader can copy the files into a folder of their own and
   * run them. That is the thing worth checking - an interactive example that
   * only works in the browser would teach the wrong Java.
   */
  @Test
  void everyInteractiveExampleCompiles() throws IOException {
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
      Matcher directives = ONLINE_DIRECTIVE.matcher(text);
      int index = 0;
      while (directives.find()) {
        var program = new LinkedHashMap<String, String>();
        Matcher blocks = ONLINE_BLOCK.matcher(directives.group(1));
        while (blocks.find()) {
          // one directive, one program: its blocks are the program's files
          program.put(blocks.group(1), asCompilationUnit(blocks.group(2)));
        }
        if (program.isEmpty()) {
          continue;
        }
        index++;
        checked++;
        String problem = compileProgram(program);
        if (problem != null) {
          failures.add(page + " (interactive example " + index + ")\n" + problem);
        }
      }
    }

    assertTrue(checked > 0, "no interactive examples were found to check");
    assertTrue(failures.isEmpty(),
        "interactive examples do not compile:\n\n" + String.join("\n\n", failures));
  }

  /**
   * Puts back the one thing the Online IDE does not need, and the desktop does:
   * the import. The program itself is left exactly as the page shows it.
   *
   * <p>
   * The imports mirror what the Online IDE adds for a {@code scratch} program
   * without any import of its own: the core package, the extensions the
   * runtime ships, and the standard library. The Online IDE has no
   * {@code java.io.File}, so a bare {@code File} is the fs extension's, which
   * the single-type import keeps unambiguous against {@code java.io.*}.
   */
  private String asCompilationUnit(String block) {
    return "import org.openpatch.scratch.Random;\n"
        + "import org.openpatch.scratch.Timer;\n"
        + "import org.openpatch.scratch.*;\n"
        + "import org.openpatch.scratch.save.File;\n"
        + "import org.openpatch.scratch.drawing.*;\n"
        + "import org.openpatch.scratch.save.*;\n"
        + "import org.openpatch.scratch.tiled.*;\nimport java.io.*;\n"
        + "import org.openpatch.scratch.gamepad.*;\nimport org.openpatch.scratch.actions.*;\n"
        + "import org.openpatch.scratch.ui.*;\n"
        + "import java.text.*;\nimport java.util.*;\n" + block;
  }
}
