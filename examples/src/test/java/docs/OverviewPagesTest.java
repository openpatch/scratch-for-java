package docs;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import org.junit.jupiter.api.Test;

class OverviewPagesTest {
  // With navigation: page the overview is the only sidebar route to these pages.
  @Test
  void bothLanguagesLinkToEveryLessonGuideAndExample() throws IOException {
    for (String section : List.of("tutorials", "guides", "examples")) {
      var folder = Root.ROOT.resolve("docs/book").resolve(section);
      if (!Files.isDirectory(folder)) continue;
      try (var files = Files.newDirectoryStream(folder, "*.md")) {
        String english = Files.readString(folder.resolve("index.md"));
        String german = Files.readString(folder.resolve("index.de.md"));
        for (var file : files) {
          String name = file.getFileName().toString();
          if (name.startsWith("index.") || name.endsWith(".de.md")) continue;
          String link = "](/" + section + "/" + name.substring(0, name.length() - 3) + ")";
          assertTrue(english.contains(link), "Missing from English overview " + file);
          assertTrue(german.contains(link), "Missing from German overview " + file);
        }
      }
    }
  }
}
