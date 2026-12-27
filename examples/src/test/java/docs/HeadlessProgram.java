package docs;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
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
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;

import org.openpatch.scratch.HeadlessGame;
import org.openpatch.scratch.Window;
import org.openpatch.scratch.internal.Game;

/**
 * Starts an example of the documentation without a window.
 *
 * <p>
 * An example can compile and still end with an exception as soon as a reader
 * presses the run button: a sprite sent to a random position before it is on a
 * stage, a stage built before the window, a font that does not exist. Some of
 * that only shows after a wait or when a frame is drawn. So the program runs
 * with a headless game behind its window, its endless loops go round three times
 * and its waits are over at once, and then the game runs for half a second and
 * is drawn.
 *
 * <p>
 * The library is loaded afresh for every program: its window, its game and its
 * default font are static, and one program must not see those of the one before.
 */
public final class HeadlessProgram {

  /** A file by its path: one the program brings along, or one it writes. */
  private static final Pattern SAVED_FILE = Pattern.compile("\"([\\w/-]+\\.(?:png|json|gif))\"");
  private static final int TICKS = 30;
  private static final long MAIN_MILLIS = 5000;

  /** Everything the programs write, also what they save for the player. */
  private static final Path WORK = Path.of("target", "headless-programs").toAbsolutePath();

  static {
    if (System.getProperty("scratch4j.saveDataRoot") == null) {
      System.setProperty("scratch4j.saveDataRoot", WORK.resolve("saves").toString());
    }
  }

  private HeadlessProgram() {
  }

  /**
   * Compiles a program as it stands.
   *
   * @param sources its files by name
   * @return the first errors, or null
   */
  public static String compile(Map<String, String> sources) throws IOException {
    Path dir = folder();
    try {
      return compile(dir, write(dir, sources));
    } finally {
      delete(dir);
    }
  }

  /**
   * Compiles a program as it stands and starts it. A program that opens a window of its own class
   * or that already is headless is only compiled.
   *
   * @param sources   its files by name; the one with {@code void main(} is started
   * @param resources files it loads, by the path it loads them by
   * @return what went wrong, or null
   */
  public static String run(Map<String, String> sources, Map<String, Path> resources) throws IOException {
    String problem = compile(sources);
    String all = String.join("\n", sources.values());
    if (problem != null || !all.contains("void main(") || all.contains("extends Window")
        || all.contains("HeadlessGame")) {
      return problem;
    }
    Path dir = folder();
    try {
      return run(dir, sources, resources);
    } finally {
      delete(dir);
    }
  }

  private static Path folder() throws IOException {
    Files.createDirectories(WORK);
    return Files.createTempDirectory(WORK, "run-");
  }

  private static List<File> write(Path dir, Map<String, String> sources) throws IOException {
    var files = new ArrayList<File>();
    for (var source : sources.entrySet()) {
      files.add(Files.writeString(dir.resolve(source.getKey()), source.getValue()).toFile());
    }
    return files;
  }

  private static String run(Path dir, Map<String, String> sources, Map<String, Path> resources)
      throws IOException {
    var shortened = new LinkedHashMap<String, String>();
    String main = null;
    for (var source : sources.entrySet()) {
      shortened.put(source.getKey(), shortened(source.getValue(), dir, resources.keySet()));
      if (source.getValue().contains("void main(")) {
        main = source.getKey().replaceFirst("\\.java$", "");
      }
    }
    for (var resource : resources.entrySet()) {
      Path file = dir.resolve(resource.getKey());
      Files.createDirectories(file.getParent());
      Files.copy(resource.getValue(), file);
    }
    String problem = compile(dir, write(dir, shortened));
    return problem != null ? problem : start(dir, main);
  }

  /** The program with a headless window, without waits, and with what it saves in {@code dir}. */
  private static String shortened(String source, Path dir, Set<String> resources) {
    return SAVED_FILE.matcher(source)
        .replaceAll(m -> Matcher.quoteReplacement(resources.contains(m.group(1))
            ? m.group() : "\"" + dir.toString().replace("\\", "/") + "/" + m.group(1) + "\""))
        .replace("new Window(", "docs.HeadlessProgram.window(")
        .replaceAll("while \\(true\\)", "for (int again = 0; again < 3; again++)")
        .replaceAll("\\bwaitSeconds\\([^;]*\\);", "waitSeconds(0);");
  }

  private static void delete(Path dir) throws IOException {
    try (var walk = Files.walk(dir)) {
      for (Path file : walk.sorted(java.util.Comparator.reverseOrder()).toList()) {
        Files.deleteIfExists(file);
      }
    }
  }

  static String compile(Path dir, List<File> files) throws IOException {
    var compiler = ToolProvider.getSystemJavaCompiler();
    if (compiler == null) {
      return null; // no compiler on this JVM, nothing to say
    }
    var diagnostics = new DiagnosticCollector<JavaFileObject>();
    try (var manager = compiler.getStandardFileManager(diagnostics, Locale.ENGLISH, StandardCharsets.UTF_8)) {
      var options = List.of("-d", dir.toString(), "-nowarn", "-proc:none",
          "-classpath", System.getProperty("java.class.path"));
      if (compiler.getTask(null, manager, diagnostics, options, null,
          manager.getJavaFileObjectsFromFiles(files)).call()) {
        return null;
      }
    }
    return diagnostics.getDiagnostics().stream()
        .filter(d -> d.getKind() == Diagnostic.Kind.ERROR)
        .map(d -> "    " + new File(d.getSource().getName()).getName() + ":" + d.getLineNumber() + " "
            + d.getMessage(Locale.ENGLISH))
        .limit(4)
        .collect(Collectors.joining("\n"));
  }

  private static String start(Path dir, String main) throws IOException {
    try (var loader = new URLClassLoader(urls(dir), NATIVES)) {
      return (String) loader.loadClass(HeadlessProgram.class.getName())
          .getMethod("startHere", String.class).invoke(null, main);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }

  /** One loader for all programs: native libraries cannot be loaded and unloaded with each. */
  private static final ClassLoader NATIVES = new URLClassLoader(classPath(true).toArray(URL[]::new),
      ClassLoader.getPlatformClassLoader());

  private static URL[] urls(Path dir) throws MalformedURLException {
    var urls = classPath(false);
    urls.add(0, dir.toUri().toURL());
    return urls.toArray(URL[]::new);
  }

  private static List<URL> classPath(boolean natives) {
    var urls = new ArrayList<URL>();
    for (String entry : System.getProperty("java.class.path").split(File.pathSeparator)) {
      var file = new File(entry);
      if (file.getName().startsWith("lwjgl") == natives) {
        try {
          urls.add(file.toURI().toURL());
        } catch (MalformedURLException e) {
          throw new IllegalStateException(e);
        }
      }
    }
    return urls;
  }

  // ---- inside the program's own class loader

  private static HeadlessGame headless;

  /** What a program's {@code new Window(...)} becomes. */
  public static Window window() {
    return window(480, 360);
  }

  /** What a program's {@code new Window(...)} becomes. */
  public static Window window(int width, int height) {
    headless = new HeadlessGame(width, height);
    return headless.getWindow();
  }

  /** What a program's {@code new Window(...)} becomes. */
  public static Window window(int width, int height, String assets) {
    return window(width, height);
  }

  /** What a program's {@code new Window(...)} becomes. */
  public static Window window(String assets) {
    return window();
  }

  /** Runs a program whose classes this class's loader finds; called by reflection. */
  public static String startHere(String main) throws InterruptedException {
    ClassLoader loader = HeadlessProgram.class.getClassLoader();
    var thrown = new Throwable[1];
    // the learner's main has a thread of its own, and files are looked for in its class path
    var thread = new Thread(() -> {
      try {
        callMain(loader.loadClass(main));
      } catch (Throwable e) {
        thrown[0] = e;
      }
    }, "main of " + main);
    thread.setDaemon(true);
    thread.setContextClassLoader(loader);
    thread.start();
    thread.join(300);
    ClassLoader before = Thread.currentThread().getContextClassLoader();
    Thread.currentThread().setContextClassLoader(loader);
    try {
      // it waits for something in the game
      long until = System.currentTimeMillis() + MAIN_MILLIS;
      while (thread.isAlive() && System.currentTimeMillis() < until) {
        if (headless != null) {
          headless.runTicks(1);
        }
        thread.join(5);
      }
      if (thrown[0] == null && headless != null) {
        headless.runTicks(TICKS);
        Game.current().drawList();
      }
    } catch (RuntimeException | Error e) {
      thrown[0] = e;
    } finally {
      Thread.currentThread().setContextClassLoader(before);
    }
    return thrown[0] == null ? null : describe(thrown[0], main);
  }

  /** As {@code java} starts it: a static main or one of an object, with or without arguments. */
  private static void callMain(Class<?> program) throws Throwable {
    for (var method : program.getDeclaredMethods()) {
      if (!method.getName().equals("main")) {
        continue;
      }
      method.setAccessible(true);
      Object self = null;
      if (!java.lang.reflect.Modifier.isStatic(method.getModifiers())) {
        var constructor = program.getDeclaredConstructor();
        constructor.setAccessible(true);
        self = constructor.newInstance();
      }
      try {
        method.invoke(self, method.getParameterCount() == 0 ? new Object[0] : new Object[] { new String[0] });
      } catch (java.lang.reflect.InvocationTargetException e) {
        throw e.getCause();
      }
      return;
    }
    throw new NoSuchMethodException("main in " + program.getName());
  }

  private static String describe(Throwable e, String main) {
    var where = new LinkedHashMap<String, String>();
    for (StackTraceElement at : e.getStackTrace()) {
      if (at.getFileName() != null && at.getFileName().equals(main + ".java")) {
        where.putIfAbsent("at", " (line " + at.getLineNumber() + ")");
      }
    }
    return "    " + e + where.getOrDefault("at", "");
  }
}
