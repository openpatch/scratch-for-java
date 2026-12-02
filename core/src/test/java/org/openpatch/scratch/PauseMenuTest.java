package org.openpatch.scratch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openpatch.scratch.internal.Game;
import org.openpatch.scratch.internal.draw.DrawList;
import org.openpatch.scratch.internal.input.InputEvent;

/** Stage.pauseWith: only the menu runs and hears input, drawn over the paused stage. */
class PauseMenuTest {

  Game game;
  final List<String> log = new ArrayList<>();

  class Logged extends Stage {
    final String name;

    Logged(String name) {
      this.name = name;
    }

    @Override
    public void run() {
      PauseMenuTest.this.log.add(this.name);
    }

    @Override
    public void whenKeyPressed(KeyCode key) {
      PauseMenuTest.this.log.add(this.name + " key");
    }
  }

  Logged level;
  Logged menu;

  @BeforeEach
  void setUp() {
    this.game = Game.headless(480, 360);
    this.level = new Logged("level");
    this.menu = new Logged("menu");
    this.game.setStage(this.level);
  }

  @Test
  void onlyTheMenuRunsAndHearsKeysUntilItCloses() {
    this.game.runTicks(1);
    this.level.pauseWith(this.menu);
    this.game.post(new InputEvent.Key(KeyCode.SPACE, true));
    this.game.runTicks(2);
    assertSame(this.menu, this.game.getStage());
    assertSame(this.level, this.menu.getPausedStage());
    this.menu.close();
    assertNull(this.menu.getPausedStage());
    this.game.runTicks(1);
    assertEquals(List.of("level", "menu key", "menu", "menu", "level"), this.log);
    assertSame(this.level, this.game.getStage());
  }

  @Test
  void theMenuIsDrawnOverThePausedStageDarkened() {
    this.level.pauseWith(this.menu);
    DrawList list = this.game.drawList();
    assertNotNull(list.under());
    assertEquals(DrawList.PAUSE_DIM, list.stageColor());
    this.menu.close();
    assertNull(this.game.drawList().under());
  }

  @Test
  void switchingToAnotherStageEndsBoth() {
    this.level.pauseWith(this.menu);
    Logged title = new Logged("title");
    this.game.setStage(title);
    assertNull(this.menu.getPausedStage());
    this.menu.close(); // no menu any more: nothing happens
    assertSame(title, this.game.getStage());
    assertNull(this.game.drawList().under());
  }

  @Test
  void onlyTheStageOnScreenPausesAndOneMenuAtATime() {
    assertThrows(IllegalStateException.class, () -> this.menu.pauseWith(new Logged("other")));
    this.level.pauseWith(this.menu);
    assertThrows(IllegalStateException.class, () -> this.menu.pauseWith(new Logged("second")));
    assertThrows(IllegalArgumentException.class, () -> this.level.pauseWith(this.level));
    new Logged("plain").close(); // no pause menu: nothing happens
    assertSame(this.menu, this.game.getStage());
  }
}
