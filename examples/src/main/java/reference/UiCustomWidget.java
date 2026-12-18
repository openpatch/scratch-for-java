package reference;
import org.openpatch.scratch.*;
import org.openpatch.scratch.ui.*;

public class UiCustomWidget {
  public UiCustomWidget() {
    Window window = new Window(480, 360);
    Stage stage = new Stage();
    stage.setColor(new Color(30, 30, 40));

    // the panel from pictures, nine-sliced: the corners keep their size at any width
    Button start = new Button("Start") {
      @Override
      public void whenPressed() {
        this.setLabel("Started!");
      }
    };
    start.setPanel("buttonBlue", "buttonGreen", 12);
    start.setTextSize(20);
    start.setTextColor(new Color(30, 40, 70)); // dark letters on the light pictures
    start.setWidth(260);
    start.setHeight(50);
    start.setPosition(0, 40);

    Button quit = new Button("Quit");
    quit.setPanel("buttonRed", 12);
    quit.setTextColor(new Color(90, 20, 20));
    quit.setPosition(0, -40);

    stage.add(start);
    stage.add(quit);
    start.focus();
    window.setStage(stage);
  }

  public static void main(String[] args) {
    new UiCustomWidget();
  }
}
