package org.openpatch.scratch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The public driver for games without a window. */
class HeadlessGameTest {

  @Test
  void keysTypingAndClicksReachTheGameAtTheNextTick() {
    HeadlessGame game = new HeadlessGame(480, 360);
    List<String> events = new ArrayList<>();
    Stage stage = new Stage() {
      @Override
      public void whenKeyPressed(KeyCode key) {
        events.add("key " + key);
      }

      @Override
      public void whenCharacterTyped(String character) {
        events.add("typed " + character);
      }
    };
    Sprite button = new Sprite("red", SceneTest.RED) {
      @Override
      public void whenClicked(MouseCode b) {
        events.add("clicked " + b + " at " + Math.round(this.getMouseX()) + "," + Math.round(this.getMouseY()));
      }

      @Override
      public void run() {
        if (this.isKeyPressed(KeyCode.RIGHT)) {
          this.changeX(1);
        }
      }
    };
    stage.add(button);
    game.setStage(stage);
    assertSame(stage, game.getStage());

    game.pressKey(KeyCode.RIGHT);
    game.typeText("hü");
    assertTrue(events.isEmpty(), "nothing before a tick");
    game.runSeconds(1);
    game.releaseKey(KeyCode.RIGHT);
    game.runTicks(1);
    assertEquals(60, button.getX(), 1e-9, "a second of holding the key");
    assertEquals(List.of("key RIGHT", "typed h", "typed ü"), events);

    events.clear();
    game.click(61, 2);
    game.runTicks(1);
    assertEquals(List.of("clicked LEFT at 61,2"), events);
    assertEquals(new Color(255, 0, 0), game.getPixels().getColor(240 + 60, 180));
    assertEquals(62, game.getTicks());
  }

  @Test
  void theWindowSwitchesStagesAndEndsTheProgram() {
    HeadlessGame game = new HeadlessGame(480, 360);
    assertSame(game.getWindow(), Window.getInstance());
    Stage first = new Stage();
    Stage second = new Stage();
    game.setStage(first);
    Window.getInstance().transitionToStage(second, 0.5);
    assertTrue(game.runUntil(() -> game.getStage() == second, 120), "the transition ends");
    Window.getInstance().exit();
    assertTrue(game.hasEnded());
    long ticks = game.getTicks();
    game.runTicks(10);
    assertEquals(ticks, game.getTicks(), "no ticks after the end");
  }

  @Test
  void anExceptionInTheGameIsThrownByTheTick() {
    HeadlessGame game = new HeadlessGame(480, 360);
    game.setStage(new Stage() {
      @Override
      public void run() {
        throw new IllegalStateException("broken");
      }
    });
    IllegalStateException e = assertThrows(IllegalStateException.class, () -> game.runTicks(1));
    assertEquals("broken", e.getMessage());
  }
}
