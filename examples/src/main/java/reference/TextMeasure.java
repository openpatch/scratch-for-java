package reference;
import org.openpatch.scratch.*;

public class TextMeasure {
  public TextMeasure() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    Text label = new Text("", 0, 0, 0, TextStyle.BOX);
    myStage.add(label);
    // the longest title that fits into 200 pixels
    String[] titles = {"The Great Gallery of Every Painting", "Gallery of Paintings", "Gallery"};
    for (String title : titles) {
      TextMetrics m = label.measure(title);
      if (m.fitsIn(200, 40)) {
        label.showText(title);
        break;
      }
    }
    TextMetrics shown = label.measure();
    myStage.display("box: " + Math.round(shown.boxWidth()) + " x " + Math.round(shown.boxHeight())
        + ", lines: " + shown.lineCount());
  }

  public static void main(String[] args) {
    new TextMeasure();
  }
}
