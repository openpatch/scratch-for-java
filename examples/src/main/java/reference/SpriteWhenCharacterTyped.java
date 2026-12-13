package reference;
import org.openpatch.scratch.*;

public class SpriteWhenCharacterTyped {
  class Writer extends Sprite {
    private String text = "";

    public Writer() {
      this.addCostume("slime", "slimeGreen");
    }

    @Override
    public void whenCharacterTyped(String character) {
      this.text = this.text + character;
      this.say(this.text);
    }
  }

  public SpriteWhenCharacterTyped() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    myStage.add(new Writer());
  }

  public static void main(String[] args) {
    new SpriteWhenCharacterTyped();
  }
}
