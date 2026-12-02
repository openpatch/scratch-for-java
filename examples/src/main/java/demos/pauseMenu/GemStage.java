package demos.pauseMenu;

import org.openpatch.scratch.Sprite;
import org.openpatch.scratch.Stage;
import org.openpatch.scratch.Text;
import org.openpatch.scratch.actions.ActionListener;
import org.openpatch.scratch.actions.Actions;

/** Collect gems; the menu action pauses the hunt under a menu. */
public class GemStage extends Stage implements ActionListener {
  private Sprite player = new Sprite("player", "alienGreen_stand");
  private Sprite gem = new Sprite();
  private Text score = new Text();
  private Text help = new Text();
  private int gems = 0;
  private String colour = "Blue";

  public GemStage() {
    this.addBackdrop("background");
    this.addSound("handleCoins");
    this.gem.addCostume("Blue", "gemBlue");
    this.gem.addCostume("Green", "gemGreen");
    this.gem.addCostume("Red", "gemRed");
    this.gem.addCostume("Yellow", "gemYellow");
    this.player.setSize(40);
    this.gem.setSize(60);
    this.add(this.gem);
    this.add(this.player);
    this.score.setPosition(0, 200);
    this.score.setTextSize(20);
    this.add(this.score);
    this.help.setPosition(0, -215);
    this.add(this.help);
    this.placeGem();
  }

  public void run() {
    // keys give -1, 0 or 1; a stick everything between
    double speed = Actions.isPressed("hurry") ? 8 : 4;
    this.player.changeX(speed * Actions.getAxis("left", "right"));
    this.player.changeY(speed * Actions.getAxis("down", "up"));
    this.player.ifOnEdgeBounce();
    if (this.player.isTouchingSprite(this.gem)) {
      this.gems++;
      this.playSound("handleCoins");
      this.placeGem();
    }
    this.score.showText("Gems: " + this.gems);
    // the keys the player chose, or the controller's buttons while one is used
    this.help.showText("Arrows: move   " + Actions.getBindingName("hurry") + ": hurry   "
        + Actions.getBindingName("menu") + ": menu");
  }

  public void whenActionPressed(String action) {
    if (action.equals("menu")) {
      // the hunt stands still and shows through until the menu closes
      this.pauseWith(new GemMenu(this));
    }
  }

  public String getColour() {
    return this.colour;
  }

  public void setColour(String colour) {
    this.colour = colour;
    this.gem.switchCostume(colour);
  }

  private void placeGem() {
    this.gem.setPosition(this.pickRandom(-280, 280), this.pickRandom(-170, 160));
  }
}
