package org.openpatch.scratch.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openpatch.scratch.KeyCode;
import org.openpatch.scratch.MouseCode;
import org.openpatch.scratch.Stage;
import org.openpatch.scratch.actions.ActionsExtension;
import org.openpatch.scratch.internal.Game;
import org.openpatch.scratch.internal.input.InputEvent;

/** Widgets on a headless game: focus by keys and mouse, pressing, changing, a pause menu. */
class UiTest {

  Game game;
  Stage stage;
  final List<String> log = new ArrayList<>();

  class Logged extends Button {
    Logged(String text, double y) {
      super(text);
      this.setPosition(0, y);
    }

    @Override
    public void whenPressed() {
      UiTest.this.log.add(this.getLabel());
    }
  }

  Logged top;
  Logged middle;
  Logged bottom;

  @BeforeEach
  void setUp() {
    this.game = Game.headless(480, 360);
    this.game.getExtensions().install(List.of(new ActionsExtension(), new UiExtension()));
    this.stage = new Stage();
    this.game.setStage(this.stage);
    this.top = new Logged("top", 100);
    this.middle = new Logged("middle", 0);
    this.bottom = new Logged("bottom", -100);
    this.stage.add(this.bottom); // not in order on purpose: the focus goes by position
    this.stage.add(this.top);
    this.stage.add(this.middle);
    this.tick();
  }

  void tick() {
    this.game.getExtensions().poll();
    this.game.getExtensions().handOver();
    this.game.runTicks(1);
  }

  void tap(KeyCode key) {
    this.game.post(new InputEvent.Key(key, true));
    this.tick();
    this.game.post(new InputEvent.Key(key, false));
    this.tick();
  }

  Widget focused() {
    return Focus.of(this.game.getStage()).focused();
  }

  @Test
  void theFirstPressFocusesTheTopWidgetThenTheFocusMovesAndWraps() {
    assertNull(this.focused());
    this.tap(KeyCode.DOWN);
    assertSame(this.top, this.focused());
    this.tap(KeyCode.DOWN);
    assertSame(this.middle, this.focused());
    this.tap(KeyCode.S);
    assertSame(this.bottom, this.focused());
    this.tap(KeyCode.DOWN);
    assertSame(this.top, this.focused(), "wraps around");
    this.tap(KeyCode.UP);
    assertSame(this.bottom, this.focused());
    assertTrue(Focus.of(this.stage).isVisible(), "keys show the ring");
  }

  @Test
  void aHeldDirectionRepeats() {
    this.middle.focus();
    this.game.post(new InputEvent.Key(KeyCode.DOWN, true));
    for (int i = 0; i < Focus.REPEAT_AFTER + Focus.REPEAT_EVERY; i++) {
      this.tick();
    }
    // once on the press, once more after the delay: bottom, then wrapped to top
    assertSame(this.top, this.focused());
  }

  @Test
  void enterPressesTheFocusedButtonAndTheMousePressesTheOneUnderIt() {
    this.middle.focus();
    this.tick();
    this.tap(KeyCode.ENTER);
    this.game.post(new InputEvent.Move(10, -100));
    this.tick();
    assertSame(this.bottom, this.focused(), "pointing focuses");
    assertFalse(Focus.of(this.stage).isVisible(), "the mouse hides the ring");
    this.game.post(new InputEvent.Button(MouseCode.LEFT, true, 10, -100));
    this.tick();
    this.game.post(new InputEvent.Button(MouseCode.LEFT, false, 10, -100));
    this.tick();
    this.game.post(new InputEvent.Button(MouseCode.LEFT, true, 300, 0)); // beside every button
    this.tick();
    assertEquals(List.of("middle", "bottom"), this.log);
  }

  @Test
  void slidersChooseAndTogglesChangeWithLeftRightAndTheMouse() {
    List<Object> changes = new ArrayList<>();
    Slider volume = new Slider("Volume", 0, 100, 50) {
      @Override
      public void whenChanged(double value) {
        changes.add(value);
      }
    };
    Choice level = new Choice("Level", "Easy", "Hard") {
      @Override
      public void whenChanged(String option) {
        changes.add(option);
      }
    };
    Toggle full = new Toggle("Full", false) {
      @Override
      public void whenChanged(boolean on) {
        changes.add(on);
      }
    };
    volume.setPosition(0, -160);
    level.setPosition(0, 160);
    full.setPosition(0, 170); // never mind the overlap
    this.stage.add(volume);
    this.stage.add(level);
    this.stage.add(full);
    volume.focus();
    this.tick();
    this.tap(KeyCode.RIGHT);
    this.tap(KeyCode.LEFT);
    this.tap(KeyCode.LEFT);
    assertEquals(45.0, volume.getValue());
    this.game.post(new InputEvent.Button(MouseCode.LEFT, true, volume.getX() + 150 - 16, -160)); // the bar's end
    this.tick();
    this.game.post(new InputEvent.Move(volume.getX() + 4, -160)); // dragged to its start
    this.tick();
    this.game.post(new InputEvent.Button(MouseCode.LEFT, false, volume.getX() + 4, -160));
    this.tick();
    assertEquals(0.0, volume.getValue());
    assertEquals("Volume: 0", volume.labelText());

    level.focus();
    this.tick();
    this.tap(KeyCode.RIGHT);
    this.tap(KeyCode.RIGHT); // wraps
    assertEquals("Level:  < Easy >", level.labelText());
    full.focus();
    this.tick();
    this.tap(KeyCode.SPACE);
    assertTrue(full.isOn());
    assertEquals(List.of(55.0, 50.0, 45.0, 100.0, 0.0, "Hard", "Easy", true), changes);
  }

  @Test
  void hiddenDisabledAndRemovedWidgetsGetNoFocus() {
    this.middle.hide();
    this.bottom.setEnabled(false);
    this.tick();
    this.tap(KeyCode.DOWN);
    assertSame(this.top, this.focused());
    this.tap(KeyCode.DOWN);
    assertSame(this.top, this.focused(), "nothing else to go to");
    this.top.remove();
    this.tick();
    assertNull(this.focused());
    assertEquals(null, this.top.labelStage(), "its label went with it");
  }

  @Test
  void aPauseMenuRunsOverTheGameAndClosesFromAButton() {
    Stage level = this.stage;
    Stage menu = new Stage();
    Button resume = new Button("Resume") {
      @Override
      public void whenPressed() {
        menu.close();
      }
    };
    menu.add(resume);
    resume.focus();
    level.pauseWith(menu);
    this.tick();
    assertSame(resume, this.focused());
    this.tap(KeyCode.ENTER);
    assertSame(level, this.game.getStage());
    assertTrue(this.log.isEmpty(), "the game's buttons heard nothing");
  }

  void type(String text) {
    text.codePoints().forEach(cp -> this.game.post(new InputEvent.Typed(cp)));
    this.tick();
  }

  void click(double x, double y) {
    this.game.post(new InputEvent.Move(x, y));
    this.game.post(new InputEvent.Button(MouseCode.LEFT, true, x, y));
    this.tick();
    this.game.post(new InputEvent.Button(MouseCode.LEFT, false, x, y));
    this.tick();
  }

  @Test
  void aTextFieldTakesTheKeysWhileTypedIntoAndHandsThemBack() {
    List<String> submitted = new ArrayList<>();
    TextField name = new TextField("Your name") {
      @Override
      public void whenSubmitted(String text) {
        submitted.add(text);
      }
    };
    name.setPosition(0, 50);
    name.setMaxLength(12);
    this.stage.add(name);
    this.tick();
    assertEquals("Your name", name.labelText(), "the placeholder while empty");

    this.click(0, 50);
    assertTrue(name.isEditing());
    this.type("wasd ");
    this.tap(KeyCode.DOWN); // not a letter, but it does not move the focus either
    assertSame(name, this.focused());
    this.tap(KeyCode.ENTER);
    assertFalse(name.isEditing());
    assertEquals(List.of("wasd "), submitted);
    assertTrue(this.log.isEmpty(), "Enter and Space pressed no button");

    // Escape gives up and puts the old text back
    this.tap(KeyCode.SPACE); // the focused field: starts typing
    assertTrue(name.isEditing());
    this.tap(KeyCode.BACKSPACE);
    this.type("ö and more than twelve");
    assertEquals("wasdö and mo", name.getValue(), "cut at twelve characters");
    this.tap(KeyCode.ESCAPE);
    assertEquals("wasd ", name.getValue());
    assertEquals(1, submitted.size());

    // pasting, then a click on a button ends typing and presses the button
    this.click(0, 50);
    this.game.setClipboard("SEED-42\nsecond line");
    this.game.post(new InputEvent.Key(KeyCode.CTRL, true));
    this.tap(KeyCode.V);
    this.game.post(new InputEvent.Key(KeyCode.CTRL, false));
    this.tick();
    assertEquals("wasd SEED-42", name.getValue());
    this.click(0, -100);
    assertFalse(name.isEditing());
    assertEquals(List.of("wasd ", "wasd SEED-42"), submitted);
    assertEquals(List.of("bottom"), this.log);
  }

  @Test
  void aSliderSaysWhenThePlayerIsDoneChangingIt() {
    List<Double> finished = new ArrayList<>();
    Slider volume = new Slider("Volume", 0, 100, 50) {
      @Override
      public void whenChangeFinished(double value) {
        finished.add(value);
      }
    };
    volume.setPosition(0, -160);
    this.stage.add(volume);
    this.game.post(new InputEvent.Button(MouseCode.LEFT, true, volume.getX() + 150 - 16, -160));
    this.tick();
    this.game.post(new InputEvent.Move(volume.getX() + 60, -160));
    this.tick();
    assertTrue(finished.isEmpty(), "still dragging");
    this.game.post(new InputEvent.Button(MouseCode.LEFT, false, volume.getX() + 60, -160));
    this.tick();
    assertEquals(List.of(volume.getValue()), finished);
    this.tap(KeyCode.RIGHT);
    assertEquals(2, finished.size(), "a keyboard step is finished at once");
  }
}
