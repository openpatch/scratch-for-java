package reference;
import org.openpatch.scratch.*;

public class GroupAdd {
  public GroupAdd() {
    Window myWindow = new Window(600, 240);
    Stage myStage = new Stage();
    myWindow.setStage(myStage);

    // a badge: a slime with a name above it, moved and hidden as one
    Group badge = new Group(-200, 0);
    badge.add(new Sprite("slime", "slimeGreen"), 0, 0);
    badge.add(new Text("Slimy", 0, 0, 0), 0, 50);
    myStage.add(badge);

    while (true) {
      badge.changePosition(4, 0);
      if (badge.getX() > 200) {
        badge.hide();
        badge.setPosition(-200, 0);
        myStage.waitSeconds(0.5);
        badge.show();
      }
      myStage.waitSeconds(0.02);
    }
  }

  public static void main(String[] args) {
    new GroupAdd();
  }
}
