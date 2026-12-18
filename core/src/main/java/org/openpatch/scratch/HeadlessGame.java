package org.openpatch.scratch;

import java.util.function.BooleanSupplier;
import org.openpatch.scratch.internal.Game;
import org.openpatch.scratch.internal.LearnerError;
import org.openpatch.scratch.internal.input.InputEvent;

/**
 * Runs a game without a window, for tests and bots: tick by tick, with keys and the mouse played
 * by code, and pictures taken with {@link Pixels} or {@link Snapshot}. Everything a player sees
 * is computed the same way as with a window (collisions, colours, texts), so a test can check
 * what a game does at a given moment.
 *
 * <pre>{@code
 * HeadlessGame game = new HeadlessGame(480, 360);
 * MyStage stage = new MyStage();
 * game.setStage(stage);
 * game.pressKey(KeyCode.RIGHT);
 * game.runSeconds(1);
 * game.releaseKey(KeyCode.RIGHT);
 * game.click(100, 50);
 * game.runTicks(1);
 * }</pre>
 *
 * <p>Coordinates are the stage's: (0, 0) in the centre, y up, before the camera. Input given to
 * the game is handed out at the start of the next tick, in the order it was given. The thread
 * that runs the ticks is the game thread. A headless game replaces the previous one, and {@link
 * Window#getInstance()} returns its window, so code that switches stages through the window works.
 * An exception in the game's code is thrown again by the method that ran the tick.
 * @desktop-only
 */
public final class HeadlessGame {

  private final Game game;
  private final Window window;
  private double mouseX, mouseY;

  /**
   * A game without a window.
   *
   * @param width the stage's width
   * @param height the stage's height
   *
   * @example.files HeadlessGameRun.java
   */
  public HeadlessGame(int width, int height) {
    this.game = Game.headless(width, height);
    this.window = new Window(this.game);
  }

  /** @return the window without a screen: the same as {@link Window#getInstance()} */
  public Window getWindow() {
    return this.window;
  }

  /**
   * Shows a stage at once.
   *
   * @param stage the stage
   *
   * @example.files HeadlessGameRun.java
   */
  public void setStage(Stage stage) {
    this.game.setStage(stage);
  }

  /** @return the stage shown now */
  public Stage getStage() {
    return this.game.getStage();
  }

  /** @return the ticks run so far; 60 make a second */
  public long getTicks() {
    return this.game.getTickCount();
  }

  /** @return whether the program ended through {@link Window#exit()} */
  public boolean hasEnded() {
    return this.game.hasEnded();
  }

  /**
   * Runs ticks, each 1/60 of a second of game time. The input given before is handed out in the
   * first of them.
   *
   * @param ticks how many
   * @throws RuntimeException the exception the game's code threw, which stops the game
   *
   * @example.files HeadlessGameRun.java
   */
  public void runTicks(int ticks) {
    this.game.runTicks(Math.max(0, ticks));
    LearnerError error = this.game.getStopped();
    if (error != null) {
      Throwable t = error.error();
      throw t instanceof RuntimeException r ? r : new RuntimeException(t);
    }
  }

  /**
   * Runs game time.
   *
   * @param seconds how long, rounded to whole ticks
   *
   * @example.files HeadlessGameRun.java
   */
  public void runSeconds(double seconds) {
    this.runTicks((int) Math.round(seconds * 60));
  }

  /**
   * Runs ticks until a condition holds, checked before each tick.
   *
   * @param condition what to wait for
   * @param maxTicks the most ticks to run
   * @return whether the condition holds at the end
   *
   * @example.files HeadlessGameRun.java
   */
  public boolean runUntil(BooleanSupplier condition, int maxTicks) {
    for (int i = 0; i < maxTicks && !condition.getAsBoolean() && !this.game.hasEnded(); i++) {
      this.runTicks(1);
    }
    return condition.getAsBoolean();
  }

  /**
   * @param key the key to press; it stays down until {@link #releaseKey(KeyCode)}
   *
   * @example.files HeadlessGameRun.java
   */
  public void pressKey(KeyCode key) {
    this.game.post(new InputEvent.Key(key, true));
  }

  /** @param key the key to let go of */
  public void releaseKey(KeyCode key) {
    this.game.post(new InputEvent.Key(key, false));
  }

  /**
   * Types text, character by character, as {@code whenCharacterTyped} receives it. It presses no
   * keys: use {@link #pressKey(KeyCode)} for Enter or Backspace.
   *
   * @param text the characters
   */
  public void typeText(String text) {
    text.codePoints().forEach(cp -> this.game.post(new InputEvent.Typed(cp)));
  }

  /**
   * Moves the mouse pointer.
   *
   * @param x stage x
   * @param y stage y
   *
   * @example.files HeadlessGameRun.java
   */
  public void moveMouse(double x, double y) {
    this.mouseX = x;
    this.mouseY = y;
    this.game.post(new InputEvent.Move(x, y));
  }

  /** @param button the button to press where the pointer is */
  public void pressMouse(MouseCode button) {
    this.game.post(new InputEvent.Button(button, true, this.mouseX, this.mouseY));
  }

  /** @param button the button to let go of where the pointer is */
  public void releaseMouse(MouseCode button) {
    this.game.post(new InputEvent.Button(button, false, this.mouseX, this.mouseY));
  }

  /**
   * Moves the pointer to a point and clicks there with the left button: pressed and released,
   * both handed out at the next tick.
   *
   * @param x stage x
   * @param y stage y
   *
   * @example.files HeadlessGameRun.java
   */
  public void click(double x, double y) {
    this.moveMouse(x, y);
    this.pressMouse(MouseCode.LEFT);
    this.releaseMouse(MouseCode.LEFT);
  }

  /** @param steps notches to turn the wheel; positive is towards the player */
  public void turnMouseWheel(double steps) {
    this.game.post(new InputEvent.Wheel(steps));
  }

  /**
   * @return what the stage shows now, as {@link Pixels#of(Stage)}
   *
   * @example.files HeadlessGameRun.java
   */
  public Pixels getPixels() {
    return Pixels.of(this.game.getStage());
  }
}
