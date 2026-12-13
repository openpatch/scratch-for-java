package reference;
import org.openpatch.scratch.*;


public class WindowClipboard {
  public WindowClipboard() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);
    myWindow.setClipboard("Copied by Scratch for Java");
    while (true) {
      myStage.display("On the clipboard: " + myWindow.getClipboard());
      myStage.waitSeconds(1);
    }
  }

  public static void main(String[] args) {
    new WindowClipboard();
  }
}
