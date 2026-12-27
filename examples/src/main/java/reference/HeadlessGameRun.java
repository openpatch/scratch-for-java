package reference;
import org.openpatch.scratch.*;

/** @example.codebude false */
public class HeadlessGameRun {
  public HeadlessGameRun() {
    // a test of a game without a window: walk right for a second, then click the slime
    HeadlessGame game = new HeadlessGame(480, 360);
    Stage stage = new Stage();
    Sprite slime = new Sprite("slime", "slimeGreen") {
      public void run() {
        if (this.isKeyPressed(KeyCode.RIGHT)) {
          this.changeX(2);
        }
      }

      public void whenClicked() {
        this.say("Ouch!");
      }
    };
    stage.add(slime);
    game.setStage(stage);

    game.pressKey(KeyCode.RIGHT);
    game.runSeconds(1);
    game.releaseKey(KeyCode.RIGHT);
    game.runTicks(1);
    System.out.println("x after a second: " + slime.getX()); // 120

    game.click(slime.getX(), slime.getY() - 10);
    game.runTicks(1);
    boolean done = game.runUntil(() -> slime.getX() > 100, 10);
    System.out.println("clicked, done: " + done);
    Pixels picture = game.getPixels();
    System.out.println("pixel in the middle of the slime: " + picture.getColor(240 + 120, 180 + 10));
  }

  public static void main(String[] args) {
    new HeadlessGameRun();
  }
}
