package reference;
import org.openpatch.scratch.*;
import org.openpatch.scratch.actions.*;
import org.openpatch.scratch.ui.*;

public class StagePauseWith {
  public StagePauseWith() {
    Window window = new Window(480, 360);
    window.setStage(new Level());
  }

  public static void main(String[] args) {
    new StagePauseWith();
  }
}

class Level extends Stage implements ActionListener {
  Sprite ufo = new Sprite();

  Level() {
    this.ufo.addCostume("ufo", "ufoBlue");
    this.add(this.ufo);
    this.display("Escape: pause");
  }

  @Override
  public void run() {
    // stands still while the menu is open: only the menu runs then
    this.ufo.turnRight(2);
  }

  @Override
  public void whenActionPressed(String action) {
    if (action.equals("ui_back")) {
      this.pauseWith(new PauseMenu());
    }
  }
}

class PauseMenu extends Stage implements ActionListener {
  PauseMenu() {
    Button resume = new Button("Resume") {
      @Override
      public void whenPressed() {
        this.getStage().close(); // the button sits on the menu
      }
    };
    resume.setPosition(0, 30);
    Button quit = new Button("Quit") {
      @Override
      public void whenPressed() {
        Window.getInstance().exit();
      }
    };
    quit.setPosition(0, -30);
    this.add(resume);
    this.add(quit);
    resume.focus();
  }

  @Override
  public void whenActionPressed(String action) {
    // Escape again: back to the game
    if (action.equals("ui_back")) {
      this.close();
    }
  }
}
