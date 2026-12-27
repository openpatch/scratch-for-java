package doclets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import docs.HeadlessProgram;

/**
 * Compiles the interactive version of every reference example.
 *
 * <p>
 * The reference pages no longer show a recording of an example, they embed the
 * example itself, and what they embed is what {@link OnlineExample} makes of the
 * desktop source. That rewrite is text manipulation over a shape, so the way it
 * breaks is by producing a program that no longer compiles - an example rewritten
 * into nonsense would otherwise sit on a documentation page until a reader
 * pressed the run button and got a wall of errors.
 *
 * <p>
 * Compiling proves the rewrite kept the example a valid program, imports
 * included: what is compiled is what the page shows and what a reader copies.
 * Starting it without a window ({@link docs.HeadlessProgram}) proves that it does
 * not end with an exception. Neither can prove the program does something worth
 * watching; that is what reading the page is for.
 */
class OnlineExampleTest {

  private static final Path REFERENCE = docs.Root.ROOT.resolve("examples/src/main/java/reference");

  @Test
  void desktopExamplesAreNotOfferedAsBrowserPrograms() {
    assertNull(OnlineExample.of("", List.of("HeadlessGameRun.java")));
  }

  @Test
  void examplesBringTheirFilesAlong() {
    assertEquals(List.of("assets/tiled-data.tmx", "assets/bitmap-font/048.png"),
        OnlineExample.files("", List.of("TiledMapData.java")));
    var glyphs = OnlineExample.files("", List.of("BitmapTextExample.java"));
    assertEquals(10, glyphs.size());
    assertEquals("assets/bitmap-font/048.png", glyphs.get(0));
  }

  @Test
  void everyReferenceExampleStaysAProgram() throws IOException {
    if (!Files.isDirectory(REFERENCE)) {
      return; // the examples are not part of every checkout
    }
    // The examples are compiled the way they are shown, and the way they are
    // shown is a compact source file: a `void main()` with the classes beside
    // it. That is Java 25, so an older compiler cannot judge them.
    assumeTrue(Runtime.version().feature() >= 25,
        "the interactive examples are Java 25 programs; this JDK is "
            + Runtime.version().feature());

    List<Path> entries;
    try (Stream<Path> list = Files.list(REFERENCE)) {
      entries = list.sorted().collect(Collectors.toList());
    }

    var checked = new AtomicInteger();
    // Each example closes its own URLClassLoader. With packaged dependencies,
    // a cached JarFile could otherwise be closed while another example reads it.
    boolean cacheJars = URLConnection.getDefaultUseCaches("jar");
    List<String> failures;
    try {
      URLConnection.setDefaultUseCaches("jar", false);
      failures = entries.parallelStream()
          .map(entry -> problemOf(entry, checked)).filter(Objects::nonNull).toList();
    } finally {
      URLConnection.setDefaultUseCaches("jar", cacheJars);
    }

    assertTrue(checked.get() > 0, "no reference examples were found to check");
    assertTrue(failures.isEmpty(),
        "reference examples do not work the way their page shows them:\n\n"
            + String.join("\n\n", failures));
  }

  /** What is wrong with an example, or null; one that is only for the desktop is not counted. */
  private String problemOf(Path entry, AtomicInteger checked) {
    try {
      String folder = "";
      List<String> files;
      String name = entry.getFileName().toString();
      if (Files.isDirectory(entry)) {
        folder = name;
        try (Stream<Path> list = Files.list(entry)) {
          files = list.map(p -> p.getFileName().toString())
              .filter(file -> file.endsWith(".java"))
              .sorted()
              .collect(Collectors.toList());
        }
      } else {
        files = name.endsWith(".java") ? List.of(name) : List.of();
      }

      String online = OnlineExample.of(folder, files);
      if (online == null) {
        return null;
      }
      checked.incrementAndGet();
      var resources = new LinkedHashMap<String, Path>();
      for (String file : OnlineExample.files(folder, files)) {
        resources.put(file, REFERENCE.resolve(file));
      }
      String problem = HeadlessProgram.run(Map.of("Example.java", online), resources);
      return problem == null ? null : name + "\n" + problem;
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
