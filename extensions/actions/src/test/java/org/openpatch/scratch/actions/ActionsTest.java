package org.openpatch.scratch.actions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.openpatch.scratch.KeyCode;
import org.openpatch.scratch.MouseCode;
import org.openpatch.scratch.Stage;
import org.openpatch.scratch.gamepad.GamepadAxis;
import org.openpatch.scratch.gamepad.GamepadButton;
import org.openpatch.scratch.gamepad.GamepadExtension;
import org.openpatch.scratch.gamepad.GamepadState;
import org.openpatch.scratch.gamepad.GamepadStick;
import org.openpatch.scratch.internal.Game;
import org.openpatch.scratch.internal.input.InputEvent;

/** The actions extension on a headless game, with posted keys and made-up controllers. */
class ActionsTest {

  Game game;
  Events stage;
  GamepadState pads = new GamepadState();

  /** A stage that records what it is told and may start a rebinding from a key. */
  static class Events extends Stage implements ActionListener {
    final List<String> log = new ArrayList<>();
    String rebindOnKey;

    @Override
    public void whenActionPressed(String action) {
      this.log.add("pressed " + action);
    }

    @Override
    public void whenActionReleased(String action) {
      this.log.add("released " + action);
    }

    @Override
    public void whenKeyPressed(KeyCode key) {
      if (this.rebindOnKey != null) {
        Actions.rebind(this.rebindOnKey);
        this.rebindOnKey = null;
      }
    }
  }

  @BeforeEach
  void setUp() {
    ActionState.get().reset();
    this.game = Game.headless(480, 360);
    this.game.getExtensions().install(List.of(new ActionsExtension()));
    GamepadExtension.useSource(into -> into.copyFrom(this.pads));
    this.stage = new Events();
    this.game.setStage(this.stage);
    Actions.bind("jump", KeyCode.SPACE, KeyCode.W);
    Actions.bind("jump", GamepadButton.A);
    Actions.bind("left", KeyCode.LEFT);
    Actions.bind("left", GamepadAxis.LEFT_STICK_LEFT);
    Actions.bind("right", KeyCode.RIGHT);
    Actions.bind("right", GamepadAxis.LEFT_STICK_RIGHT);
    Actions.bind("shoot", MouseCode.LEFT);
    this.pads.setConnected(1, true);
  }

  @AfterEach
  void tearDown() {
    GamepadExtension.useSource(into -> { });
    ActionState.get().reset();
  }

  /** What the stage was told about one action (Space and A are also the menus' ui_accept). */
  List<String> told(String action) {
    return this.stage.log.stream().filter(line -> line.endsWith(" " + action)).toList();
  }

  void tick() {
    this.game.getExtensions().poll();
    this.game.getExtensions().handOver();
    this.game.runTicks(1);
  }

  void key(KeyCode key, boolean down) {
    this.game.post(new InputEvent.Key(key, down));
    this.tick();
  }

  void pad(GamepadButton button, boolean down) {
    this.pads.setPressed(1, button, down);
    this.tick();
  }

  @Test
  void keysAndButtonsPressTheirAction() {
    this.key(KeyCode.SPACE, true);
    assertTrue(Actions.isPressed("jump"));
    this.key(KeyCode.SPACE, false);
    assertFalse(Actions.isPressed("jump"));
    this.pad(GamepadButton.A, true);
    assertTrue(Actions.isPressed("jump"));
    this.pad(GamepadButton.A, false);
    assertEquals(List.of("pressed jump", "released jump", "pressed jump", "released jump"), this.told("jump"));
  }

  @Test
  void aTapShorterThanATickPressesForOneTick() {
    this.game.post(new InputEvent.Key(KeyCode.SPACE, true));
    this.game.post(new InputEvent.Key(KeyCode.SPACE, false));
    this.tick();
    assertTrue(Actions.isPressed("jump"));
    this.tick();
    assertFalse(Actions.isPressed("jump"));
    assertEquals(List.of("pressed jump", "released jump"), this.told("jump"));
  }

  @Test
  void twoInputsOnOneActionPressItOnce() {
    this.key(KeyCode.SPACE, true);
    this.pad(GamepadButton.A, true);
    this.key(KeyCode.SPACE, false);
    assertTrue(Actions.isPressed("jump"), "A still holds it");
    assertEquals(List.of("pressed jump"), this.told("jump"));
  }

  @Test
  void sticksAreAnalogAndPressAtHalfWayWithoutFlickering() {
    this.pads.setStick(1, GamepadStick.LEFT, -0.3, 0);
    this.tick();
    assertEquals(-0.3, Actions.getAxis("left", "right"), 1e-9);
    assertFalse(Actions.isPressed("left"));
    this.pads.setStick(1, GamepadStick.LEFT, -0.8, 0);
    this.tick();
    assertTrue(Actions.isPressed("left"));
    this.pads.setStick(1, GamepadStick.LEFT, -0.45, 0);
    this.tick();
    assertTrue(Actions.isPressed("left"), "between release and press: stays pressed");
    this.pads.setStick(1, GamepadStick.LEFT, -0.3, 0);
    this.tick();
    assertFalse(Actions.isPressed("left"));
    this.key(KeyCode.RIGHT, true);
    assertEquals(1 - 0.3, Actions.getAxis("left", "right"), 1e-9);
  }

  @Test
  void mouseButtonsPressTheirAction() {
    this.game.post(new InputEvent.Button(MouseCode.LEFT, true, 0, 0));
    this.tick();
    assertTrue(Actions.isPressed("shoot"));
    this.game.post(new InputEvent.Button(MouseCode.LEFT, false, 0, 0));
    this.tick();
    assertFalse(Actions.isPressed("shoot"));
  }

  @Test
  void bindingNamesFollowTheDeviceInUse() {
    assertEquals("Space", Actions.getBindingName("jump"));
    assertEquals("Left arrow", Actions.getBindingName("left"));
    this.pad(GamepadButton.A, true);
    assertTrue(Actions.isUsingGamepad());
    assertEquals("A", Actions.getBindingName("jump"));
    assertEquals("Left stick left", Actions.getBindingName("left"));
    this.key(KeyCode.W, true);
    assertFalse(Actions.isUsingGamepad());
    assertEquals("Enter", Actions.getBindingName("ui_accept"));
  }

  @Test
  void rebindingTakesTheNextInputForItsSideAndStaysQuiet() {
    Actions.rebind("jump");
    this.tick(); // armed
    this.key(KeyCode.K, true);
    assertFalse(Actions.isRebinding());
    assertFalse(Actions.isPressed("jump"), "the new key does not jump while it is still held");
    this.key(KeyCode.K, false);
    this.key(KeyCode.K, true);
    assertTrue(Actions.isPressed("jump"));
    this.key(KeyCode.K, false);
    this.key(KeyCode.SPACE, true);
    assertFalse(Actions.isPressed("jump"), "the keyboard side was replaced");
    this.key(KeyCode.SPACE, false);
    this.pad(GamepadButton.A, true);
    assertTrue(Actions.isPressed("jump"), "the controller side was kept");
    assertEquals(List.of("pressed jump", "released jump", "pressed jump"), this.told("jump"));
  }

  @Test
  void theKeyThatAsksForARebindingIsNotTaken() {
    this.stage.rebindOnKey = "jump";
    this.key(KeyCode.ENTER, true); // whenKeyPressed starts the rebinding in this very tick
    assertTrue(Actions.isRebinding());
    this.key(KeyCode.ENTER, false);
    this.key(KeyCode.J, true);
    assertFalse(Actions.isRebinding());
    assertEquals("J", Actions.getBindingName("jump"));
  }

  @Test
  void escapeCancelsARebindingAndBackDoesNotFire() {
    Actions.rebind("jump");
    this.tick();
    this.key(KeyCode.ESCAPE, true);
    assertFalse(Actions.isRebinding());
    this.key(KeyCode.ESCAPE, false);
    assertEquals("Space", Actions.getBindingName("jump"));
    assertFalse(this.stage.log.contains("pressed ui_back"));
  }

  @Test
  void menuActionsExistWithoutBinding() {
    this.key(KeyCode.DOWN, true);
    assertTrue(Actions.isPressed("ui_down"));
    this.key(KeyCode.DOWN, false);
    this.pad(GamepadButton.B, true);
    assertTrue(Actions.isPressed("ui_back"));
  }

  @Test
  void anUnknownActionIsNeverPressed() {
    assertFalse(Actions.isPressed("fly"));
    assertEquals(0, Actions.getValue("fly"));
    assertEquals("", Actions.getBindingName("fly"));
  }

  @Test
  void choicesAreSavedAndLoadedBeforeOrAfterBinding(@TempDir Path dir) {
    String before = System.getProperty("scratch4j.saveDataRoot");
    System.setProperty("scratch4j.saveDataRoot", dir.toString());
    try {
      Actions.rebind("jump");
      this.tick();
      this.key(KeyCode.K, true);
      this.key(KeyCode.K, false);
      assertTrue(Actions.saveBindings("org.example.test"));

      ActionState.get().reset(); // a new run: the game loads first, binds later
      assertTrue(Actions.loadBindings("org.example.test"));
      Actions.bind("jump", KeyCode.SPACE);
      Actions.bind("jump", GamepadButton.A);
      assertEquals("K", Actions.getBindingName("jump"));

      Actions.resetBindings();
      assertEquals("Space", Actions.getBindingName("jump"));
      assertFalse(Actions.loadBindings("org.example.nothing"));
    } finally {
      if (before == null) {
        System.clearProperty("scratch4j.saveDataRoot");
      } else {
        System.setProperty("scratch4j.saveDataRoot", before);
      }
    }
  }
}
