package org.openpatch.scratch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openpatch.scratch.internal.Game;

/** Sprites, texts and groups that move, show and leave together. */
class GroupTest {

  Game game;
  Stage stage;

  @BeforeEach
  void setUp() {
    this.game = Game.headless(480, 360);
    this.stage = new Stage();
    this.game.setStage(this.stage);
  }

  @Test
  void membersMoveShowAndLeaveTogether() {
    Group card = new Group(10, 10);
    Sprite panel = new Sprite("red", SceneTest.RED);
    Text title = new Text("Fire", 0, 0, 0);
    card.add(panel, 0, 0);
    card.add(title, 0, 20);
    Group badge = new Group();
    Sprite icon = new Sprite("red", SceneTest.RED);
    icon.setPosition(40, 40);
    badge.add(icon);
    card.add(badge);
    assertEquals(10, panel.getX(), 1e-9);
    assertEquals(30, title.getY(), 1e-9);

    this.stage.add(card);
    assertSame(this.stage, panel.getStage());
    assertSame(this.stage, title.getStage());
    assertSame(this.stage, icon.getStage(), "smaller groups come along");

    icon.changeX(5); // a member moves on its own ...
    card.setPosition(110, -10); // ... and with the group
    assertEquals(110, panel.getX(), 1e-9);
    assertEquals(-10, panel.getY(), 1e-9);
    assertEquals(10, title.getY(), 1e-9);
    assertEquals(145, icon.getX(), 1e-9);
    assertEquals(20, icon.getY(), 1e-9);
    assertTrue(card.contains(110, -10));
    assertFalse(card.contains(0, 0));

    card.hide();
    assertFalse(panel.isVisible());
    assertFalse(title.isVisible());
    assertFalse(icon.isVisible());
    assertFalse(card.contains(110, -10), "hidden members are not hit");
    Sprite late = new Sprite("red", SceneTest.RED);
    card.add(late);
    assertSame(this.stage, late.getStage(), "added to a group on a stage: on the stage");
    assertFalse(late.isVisible(), "and hidden like the group");
    card.show();
    assertTrue(late.isVisible());

    card.remove();
    assertNull(panel.getStage());
    assertNull(title.getStage());
    assertNull(icon.getStage());
    assertNull(card.getStage());
    Stage other = new Stage();
    other.add(card);
    assertSame(other, panel.getStage(), "a group can be added again");
  }
}
