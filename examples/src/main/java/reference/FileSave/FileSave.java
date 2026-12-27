package reference.FileSave;

import org.openpatch.scratch.save.*;

public class FileSave {

  public FileSave() {
    var settings = new Settings();
    settings.name = "Hi";
    settings.value = 10;
    File.save("settings.json", settings);

    Settings loadedSettings = File.load("settings.json", Settings.class);
    System.out.println(loadedSettings.name);
  }

  // static, because load makes the object. In a file of its own a class does
  // not need it.
  public static class Settings {

    public String name;
    public int value;
  }

  public static void main(String[] args) {
    new FileSave();
  }
}
