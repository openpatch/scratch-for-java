package reference;
import org.openpatch.scratch.*;

public class StageWhenCharacterTyped {
  class CustomStage extends Stage {
    private String name = "";

    public CustomStage() {
      this.display("Type your name");
    }

    @Override
    public void whenCharacterTyped(String character) {
      this.name = this.name + character;
      this.display("Name: " + this.name);
    }

    @Override
    public void whenKeyPressed(KeyCode keyCode) {
      if (keyCode == KeyCode.BACKSPACE && this.name.length() > 0) {
        this.name = this.name.substring(0, this.name.length() - 1);
        this.display("Name: " + this.name);
      }
    }
  }

  public StageWhenCharacterTyped() {
    Window myWindow = new Window(600, 240);
    myWindow.setStage(new CustomStage());
  }

  public static void main(String[] args) {
    new StageWhenCharacterTyped();
  }
}
