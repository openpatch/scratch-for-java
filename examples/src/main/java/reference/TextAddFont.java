package reference;
import org.openpatch.scratch.*;


public class TextAddFont {
  public TextAddFont() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    Text myText = new Text("Hello World", 0, 0, 400);
    myText.setTextSize(32);
    myStage.add(myText);

    // A font under a name of its own. It is a .ttf file of your project; this
    // pixel font comes with the library.
    myText.addFont("pixel", "Jersey10-Regular.ttf");
    myText.switchFont("pixel");
  }

  public static void main(String[] args) {
    new TextAddFont();
  }
}
