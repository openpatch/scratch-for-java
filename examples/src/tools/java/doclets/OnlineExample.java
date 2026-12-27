package doclets;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Rewrites a reference example into a program Codebude can run, so that
 * the documentation can embed the example itself rather than a recording of it.
 *
 * <p>
 * The examples under {@code examples/src/main/java/reference} are ordinary desktop
 * programs. The interactive one is a {@code void main()} beside the classes, the
 * Java 25 form, with the imports it needs on top: that is what a reader can copy
 * into a file and run, and an IDE in the browser that runs standard Java needs
 * them as well. Two shapes of example have to be turned into that:
 *
 * <ul>
 * <li>A single file whose class extends nothing is a wrapper: it exists only to
 * give the example a {@code main}. Its constructor body <em>is</em> the program,
 * so it becomes the body of that {@code main}, and any class nested inside it is
 * lifted out to the top level.</li>
 * <li>A folder of files - {@code MyStage}, {@code MySprite}, {@code MyWindow} -
 * is already a set of top-level classes. They are kept as they are, the window
 * is dropped, and the program is the one line that builds the stage.</li>
 * </ul>
 *
 * <p>
 * In both cases the recording scaffolding goes: the {@code GifRecorder}, the
 * {@code exit()}, the {@code main}, and the {@code while (...forMillis(3000))}
 * loop that only ran for as long as the GIF needed. Where that loop had a body
 * it becomes the endless loop the example always meant; where it had none it
 * disappears, because in the browser the program keeps running by itself.
 *
 * <p>
 * Nothing here parses Java. The examples all share these two shapes, and a
 * transformation that only understands them fails loudly - by producing
 * something that does not compile - rather than quietly producing a program that
 * does the wrong thing. {@code OnlineExampleTest} compiles what comes out of it
 * and starts it.
 */
final class OnlineExample {

    private OnlineExample() {
    }

    private static final Path REFERENCE = findReference();

    /**
     * Where the examples live. Javadoc runs in its own process and does not
     * promise to start in the project directory, so the folder is looked for from
     * wherever it did start, upwards, rather than assumed to be right here.
     */
    private static Path findReference() {
        Path relative = Path.of("examples", "src", "main", "java", "reference");
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent()) {
            Path candidate = dir.resolve(relative);
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
        }
        return relative;
    }

    /**
     * Lines that do not stay where they are: the program is in no package, and
     * the imports of all its files go on top of it, see {@link #imports}.
     */
    private static final Pattern SCAFFOLDING = Pattern.compile(
            "^\\s*(?:package\\b|import\\b).*");

    private static final Pattern IMPORT = Pattern.compile(
            "^\\s*import\\s+((?:static\\s+)?[\\w.]+?)\\.(\\w+|\\*)\\s*;", Pattern.MULTILINE);

    private static final String LIBRARY = "org.openpatch.scratch";

    private static final Pattern WINDOW_SIZE = Pattern.compile(
            "^\\s*super\\(\\s*(\\d+\\s*,\\s*\\d+)\\s*\\)\\s*;");

    private static final Pattern TYPE_DECLARATION = Pattern.compile(
            "^\\s*(?:(?:public|private|protected|static|abstract|final)\\s+)*"
                    + "(?:class|interface|enum|record)\\s+(\\w+)(\\s+extends\\s+(\\w+))?");

    private static final Pattern MAIN_METHOD = Pattern.compile(
            "^\\s*public static void main\\s*\\(");

    /** A file under {@code reference/assets} that an example loads by path. */
    private static final Pattern ASSET = Pattern.compile("\"(assets/[^\"]+)\"");

    /** The number in the path of a font made of pictures: {@code assets/font/%03d.png}. */
    private static final Pattern NUMBER = Pattern.compile("%0?\\d*d");

    /** A picture a Tiled map draws, by a path that starts at the map. */
    private static final Pattern MAP_IMAGE = Pattern.compile("<image\\s[^>]*source=\"([^\"]+)\"");

    /** Where the files an example brings along are served from. */
    private static final Path PUBLIC = REFERENCE.resolve("../../../../../docs/public/reference").normalize();

    /**
     * The example as one program, or {@code null} when it cannot be expressed as
     * one. The files it loads come along: see {@link #files}.
     */
    static String of(String folder, List<String> fileNames) {
        if (fileNames.isEmpty()) {
            return null;
        }

        List<String> sources = read(folder, fileNames);
        if (sources == null) {
            return null; // no source, no interactive example
        }
        for (String source : sources) {
            if (source.contains("@example.online false")) {
                return null;
            }
        }

        // A folder example is a Stage subclass plus a Window that only exists to
        // put it on screen; the browser builds the stage itself, so that window
        // goes. An example about the Window class subclasses it too, but brings
        // no Stage subclass along - which is what tells the two apart.
        boolean windowIsAWrapper = sources.stream().anyMatch(OnlineExample::declaresAStage);

        var types = new ArrayList<String>();
        var statements = new ArrayList<String>();
        var stages = new ArrayList<String>();
        var windowSize = new ArrayList<String>();
        for (String source : sources) {
            unwrap(source, types, statements, stages, windowIsAWrapper, windowSize);
        }

        // A folder example has no loose statements of its own: the window built
        // the stage, and here those two lines are the whole program.
        if (statements.isEmpty() && !stages.isEmpty()) {
            String size = windowSize.isEmpty() ? "480, 360" : windowSize.get(0);
            statements.add("Window myWindow = new Window(" + size + ");");
            statements.add("myWindow.setStage(new " + stages.get(0) + "());");
        }
        if (statements.isEmpty() && types.isEmpty()) {
            return null;
        }

        // The program goes in a `void main()` beside the classes, which is a
        // whole program in Java 25 - a compact source file. Copied into a file
        // of the reader's own it stays one; the loose statements it used to be
        // were only ever a program in the browser.
        var out = new StringBuilder();
        if (!statements.isEmpty()) {
            out.append("void main() {\n");
            for (String statement : statements) {
                out.append(statement.isBlank() ? statement : "  " + statement).append("\n");
            }
            out.append("}\n");
        }
        for (String type : types) {
            out.append("\n").append(type).append("\n");
        }
        String program = out.toString().strip() + "\n";
        return imports(sources, program) + program;
    }

    /**
     * The import lines on top of the program, with an empty line behind them.
     * Its files import what they use; of that stays what is still used after the
     * recording is gone. The library's own package is imported as a whole, the
     * way the tutorials do it.
     */
    private static String imports(List<String> sources, String program) {
        var names = new TreeMap<String, TreeSet<String>>();
        for (String source : sources) {
            Matcher line = IMPORT.matcher(source);
            while (line.find()) {
                if (!line.group().endsWith("// @ignore") && !line.group(1).equals(LIBRARY + ".recorder")) {
                    names.computeIfAbsent(line.group(1), p -> new TreeSet<>()).add(line.group(2));
                }
            }
        }
        names.put(LIBRARY, new TreeSet<>(List.of("*")));
        var out = new StringBuilder();
        names.forEach((from, classes) -> {
            for (String name : classes.contains("*") ? List.of("*") : classes) {
                if (name.equals("*") || Pattern.compile("\\b" + name + "\\b").matcher(program).find()) {
                    out.append("import ").append(from).append(".").append(name).append(";\n");
                }
            }
        });
        return out.append("\n").toString();
    }

    /**
     * The files under {@code reference/assets} the example loads, as the paths
     * it loads them by - {@code assets/waves.frag}. The page hands them to
     * Codebude with an {@code @file} line each, from where {@link #publish}
     * put them. A Tiled map brings the pictures of its tiles, and a path with a
     * number in it all the files it can stand for.
     */
    static List<String> files(String folder, List<String> fileNames) {
        List<String> sources = read(folder, fileNames);
        var files = new ArrayList<String>();
        if (sources == null) {
            return files;
        }
        for (String source : sources) {
            Matcher asset = ASSET.matcher(source);
            while (asset.find()) {
                for (String file : filesBehind(asset.group(1))) {
                    if (!files.contains(file)) {
                        files.add(file);
                    }
                }
            }
        }
        return files;
    }

    private static List<String> filesBehind(String path) {
        try {
            if (NUMBER.matcher(path).find()) {
                Path pattern = Path.of(path);
                String name = NUMBER.matcher(pattern.getFileName().toString()).replaceAll("\\\\d+");
                try (var list = Files.list(REFERENCE.resolve(pattern.getParent()))) {
                    return list.map(file -> file.getFileName().toString()).filter(file -> file.matches(name)).sorted()
                            .map(file -> path.substring(0, path.lastIndexOf('/') + 1) + file).toList();
                }
            }
            var files = new ArrayList<>(List.of(path));
            if (path.endsWith(".tmx")) {
                Matcher image = MAP_IMAGE.matcher(Files.readString(REFERENCE.resolve(path)));
                while (image.find()) {
                    files.add(path.substring(0, path.lastIndexOf('/') + 1) + image.group(1));
                }
            }
            return files;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Copies the files an example brings along to where its page loads them. */
    static void publish(List<String> files) throws IOException {
        for (String file : files) {
            Path destination = PUBLIC.resolve(file);
            Files.createDirectories(destination.getParent());
            Files.copy(REFERENCE.resolve(file), destination, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static List<String> read(String folder, List<String> fileNames) {
        var sources = new ArrayList<String>();
        for (String fileName : fileNames) {
            Path path = folder.isEmpty()
                    ? REFERENCE.resolve(fileName)
                    : REFERENCE.resolve(folder).resolve(fileName);
            try {
                sources.add(Files.readString(path));
            } catch (IOException e) {
                return null;
            }
        }
        return sources;
    }

    /** Whether a file declares a class extending {@code Stage}. */
    private static boolean declaresAStage(String source) {
        for (String line : source.split("\n", -1)) {
            Matcher type = TYPE_DECLARATION.matcher(line);
            if (type.find() && type.group(3) != null && isStage(type.group(3))) {
                return true;
            }
        }
        return false;
    }

    /** Splits one example file into the classes it declares and the program itself. */
    private static void unwrap(String source, List<String> types, List<String> statements,
            List<String> stages, boolean windowIsAWrapper, List<String> windowSize) {
        var lines = List.of(source.split("\n", -1));

        int depth = 0;
        boolean inWrapper = false;
        boolean inConstructor = false;
        String wrapper = null;
        var keptBody = new ArrayList<String>();
        int keptDepth = -1;
        int skipDepth = -1;
        var body = new ArrayList<String>();

        for (String raw : lines) {
            String line = raw.stripTrailing();
            int before = depth;
            depth += count(line, '{') - count(line, '}');

            // a class being dropped whole (the Window wrapper of a folder example)
            if (skipDepth >= 0) {
                // the dropped window's size is the one the program's window gets
                Matcher size = WINDOW_SIZE.matcher(line);
                if (size.find() && windowSize.isEmpty()) {
                    windowSize.add(size.group(1));
                }
                if (depth <= skipDepth) {
                    skipDepth = -1;
                }
                continue;
            }

            // a class being kept whole - its own body needs the same clean-up
            if (keptDepth >= 0) {
                if (!isScaffolding(line)) {
                    keptBody.add(dedent(line, keptDepth));
                }
                if (depth <= keptDepth) {
                    types.add(String.join("\n", cleanUp(keptBody)).stripTrailing());
                    keptBody.clear();
                    keptDepth = -1;
                }
                continue;
            }

            if (isScaffolding(line)) {
                continue;
            }

            Matcher type = TYPE_DECLARATION.matcher(line);
            if (type.find()) {
                String name = type.group(1);
                String base = type.group(3);

                if ("Window".equals(base) && windowIsAWrapper) {
                    skipDepth = before; // it only existed to show the stage
                    continue;
                }
                if (base == null && !inWrapper) {
                    inWrapper = true; // the class that only holds a main
                    wrapper = name;
                    continue;
                }
                if (base != null && isStage(base)) {
                    stages.add(name);
                }
                keptDepth = before;
                keptBody.add(dedent(stripModifiers(line), before));
                continue;
            }

            if (!inWrapper) {
                continue;
            }
            if (MAIN_METHOD.matcher(line).find()) {
                inConstructor = false;
                skipDepth = before;
                continue;
            }
            if (line.matches("^\\s*(?:public\\s+)?" + wrapper + "\\(\\s*\\)\\s*\\{\\s*$")) {
                inConstructor = true;
                continue;
            }
            if (inConstructor) {
                if (before == 2 && line.strip().equals("}")) {
                    inConstructor = false;
                    continue;
                }
                body.add(dedent(line, 2));
            }
        }

        statements.addAll(cleanUp(body));
    }

    private static boolean isScaffolding(String line) {
        return SCAFFOLDING.matcher(line).matches() || line.endsWith("// @ignore");
    }

    private static List<String> cleanUp(List<String> lines) {
        var out = new ArrayList<>(lines);
        trimTrailingBlanks(out);
        return out;
    }

    /** Stage subclasses are what a folder example's program has to build. */
    private static boolean isStage(String base) {
        return base.equals("Stage") || base.endsWith("Stage");
    }

    private static void trimTrailingBlanks(List<String> lines) {
        while (!lines.isEmpty() && lines.get(lines.size() - 1).isBlank()) {
            lines.remove(lines.size() - 1);
        }
    }

    /**
     * A class beside the main needs no modifiers, unless it is {@code static}:
     * then the library makes its objects, as {@code spawn} and {@code load} do,
     * and to save an object its class has to be public as well.
     */
    private static String stripModifiers(String line) {
        return line.matches("\\s*(?:\\w+\\s+)?static\\s.*") ? line
                : line.replaceFirst("^(\\s*)(?:(?:public|private|protected|final)\\s+)+", "$1");
    }

    private static String dedent(String line, int levels) {
        String indent = "  ".repeat(levels);
        return line.startsWith(indent) ? line.substring(indent.length()) : line;
    }

    private static int count(String line, char c) {
        int n = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == c) {
                n++;
            }
        }
        return n;
    }
}
