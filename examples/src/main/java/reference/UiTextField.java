package reference;
import org.openpatch.scratch.*;
import org.openpatch.scratch.ui.*;

public class UiTextField {
  public UiTextField() {
    Window window = new Window(480, 360);
    Stage stage = new Stage();
    stage.setColor(new Color(60, 90, 140));
    Text greeting = new Text("", 0, -80, 0);
    stage.add(greeting);

    // click it (or Enter) and type; Enter ends typing, Escape gives up, Ctrl+V pastes
    TextField name = new TextField("Your name") {
      @Override
      public void whenChanged(String text) {
        greeting.showText("typing: " + text);
      }

      @Override
      public void whenSubmitted(String text) {
        greeting.showText("Hello, " + text + "!");
      }
    };
    name.setMaxLength(16);
    name.setPosition(0, 40);
    stage.add(name);
    name.startEditing();
    window.setStage(stage);
  }

  public static void main(String[] args) {
    new UiTextField();
  }
}
