package org.openpatch.scratch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openpatch.scratch.internal.Game;
import org.openpatch.scratch.internal.draw.DrawList;
import org.openpatch.scratch.internal.draw.LayerDraw;
import org.openpatch.scratch.internal.draw.SpriteDraw;
import org.openpatch.scratch.internal.input.InputEvent;

/** The scene without a window: ticks, clones, layers, touching, pens, input, learner errors. */
class SceneTest {

  static final String RED = "costumes/red10.png";
  static final String LEFT4 = "costumes/left4.png";

  Game game;
  Stage stage;
  final List<String> log = new ArrayList<>();

  @BeforeEach
  void setUp() {
    this.game = Game.headless(480, 360);
    this.stage = new Stage() {
      @Override
      public void run() {
        SceneTest.this.log.add("stage");
      }
    };
    this.game.setStage(this.stage);
  }

  class Logged extends Sprite {
    final String name;

    Logged(String name) {
      super("red", RED);
      this.name = name;
    }

    @Override
    public void run() {
      SceneTest.this.log.add(this.name);
    }
  }

  @Test
  void theStageRunsFirstThenTheSpritesBackToFront() {
    Logged main = new Logged("main"), back = new Logged("back"), ui = new Logged("ui");
    this.stage.add(main);
    this.stage.add(ui);
    this.stage.add(back);
    ui.setLayer(Layer.UI);
    back.setLayer(Layer.BACKGROUND);
    this.game.runTicks(1);
    assertEquals(List.of("stage", "back", "main", "ui"), this.log);
  }

  @Test
  void aSpriteRemovedDuringATickDoesNotRunAnyMore() {
    Logged second = new Logged("second");
    Sprite first = new Sprite() {
      @Override
      public void run() {
        second.remove();
      }
    };
    this.stage.add(first);
    this.stage.add(second);
    this.game.runTicks(1);
    assertEquals(List.of("stage"), this.log);
  }

  static class Bullet extends Sprite {
    int speed = 3;
    int constructed;
    boolean startedAsClone;

    Bullet() {
      super("red", RED);
      this.constructed++;
    }

    @Override
    public void whenStartsAsClone() {
      this.startedAsClone = true;
    }
  }

  @Test
  void aCloneCopiesTheVariablesWithoutRunningTheConstructor() {
    Bullet original = new Bullet();
    original.speed = 7;
    original.setPosition(30, 40);
    this.stage.add(original);
    Bullet clone = original.createClone();
    assertEquals(7, clone.speed);
    assertEquals(1, clone.constructed);
    assertTrue(clone.startedAsClone);
    assertTrue(clone.isClone());
    assertFalse(original.isClone());
    assertEquals(30, clone.getX());
    assertSame(this.stage, clone.getStage());
    // behind the original, as in Scratch
    assertEquals(List.of(clone, original), this.stage.getAll());
    clone.deleteThisClone();
    original.deleteThisClone();
    assertEquals(List.of(original), this.stage.getAll());
  }

  @Test
  void goToFrontLayerMeansTheFrontOfTheSpritesOwnLayer() {
    Sprite a = new Sprite("red", RED), b = new Sprite("red", RED), c = new Sprite("red", RED);
    this.stage.add(a);
    this.stage.add(b);
    this.stage.add(c);
    c.setLayer(Layer.FOREGROUND);
    a.goToFrontLayer();
    assertEquals(List.of(b, a, c), this.stage.getAll());
    a.goLayersBackwards(1);
    assertEquals(List.of(a, b, c), this.stage.getAll());
  }

  @Test
  void theHitboxFollowsEveryChangeOfTheSprite() {
    Sprite a = new Sprite("red", RED), b = new Sprite("red", RED);
    b.addCostume("wide", "costumes/left4.png"); // 20 x 10
    this.stage.add(a);
    this.stage.add(b);
    b.setX(12); // 2 pixels apart
    assertFalse(a.isTouchingSprite(b));
    assertSame(b.getHitbox(), b.getHitbox(), "unchanged: the same hitbox");
    b.switchCostume("wide");
    assertTrue(a.isTouchingSprite(b), "a wider costume");
    b.switchCostume("red");
    assertFalse(a.isTouchingSprite(b));
    b.setSize(200);
    assertTrue(a.isTouchingSprite(b), "grown");
    b.setSize(100);
    b.setDirection(45);
    assertTrue(a.isTouchingSprite(b), "turned: the corner reaches over");
    b.setDirection(90);
    assertFalse(a.isTouchingSprite(b));
    b.setHitbox(new Polygon(new double[] {-5, 10, 10, -5}, new double[] {0, 0, 10, 10}));
    assertTrue(a.isTouchingSprite(b), "a hitbox of its own");
    b.setHitbox(null);
    b.changeX(-2.5);
    assertTrue(a.isTouchingSprite(b), "moved");
  }

  @Test
  void touchingEdgesIsNotTouching() {
    Sprite a = new Sprite("red", RED), b = new Sprite("red", RED);
    this.stage.add(a);
    this.stage.add(b);
    b.setX(10);
    assertFalse(a.isTouchingSprite(b));
    b.setX(9);
    assertTrue(a.isTouchingSprite(b));
    b.hide();
    assertFalse(a.isTouchingSprite(b));
    b.show();
    b.setLayer(Layer.UI);
    assertFalse(a.isTouchingSprite(b), "the UI never touches the world");
  }

  @Test
  void theHitboxWrapsThePaintedPixels() {
    Sprite s = new Sprite("left", LEFT4);
    this.stage.add(s);
    Bounds b = s.getHitbox().getBounds();
    // 20 wide, centred on 0: painted columns 0..3 are x = -10..-6
    assertEquals(-10, b.x(), 1e-9);
    assertEquals(4, b.width(), 1e-9);
    assertEquals(-5, b.y(), 1e-9);
    assertEquals(10, b.height(), 1e-9);
  }

  @Test
  void facingLeftWithTheLeftRightStyleMirrorsTheHitbox() {
    Sprite s = new Sprite("left", LEFT4);
    this.stage.add(s);
    s.setRotationStyle(RotationStyle.LEFT_RIGHT);
    s.setDirection(270);
    Bounds b = s.getHitbox().getBounds();
    assertEquals(6, b.x(), 1e-9);
    assertEquals(4, b.width(), 1e-9);
  }

  @Test
  void turningAllAroundTurnsTheHitboxClockwise() {
    Sprite s = new Sprite("left", LEFT4);
    this.stage.add(s);
    s.setDirection(180); // a quarter turn clockwise from 90: the left columns end up on top
    Bounds b = s.getHitbox().getBounds();
    assertEquals(-5, b.x(), 1e-9);
    assertEquals(10, b.width(), 1e-9);
    assertEquals(6, b.y(), 1e-9);
    assertEquals(4, b.height(), 1e-9);
  }

  @Test
  void aSpritesSizeScalesItsHitbox() {
    Sprite s = new Sprite("red", RED);
    this.stage.add(s);
    s.setSize(200);
    assertEquals(20, s.getHitbox().getBounds().width(), 1e-9);
    assertEquals(20, s.getWidth(), 1e-9);
  }

  @Test
  void moveFollowsScratchsDirections() {
    Sprite s = new Sprite();
    this.stage.add(s);
    s.move(10);
    assertEquals(10, s.getX(), 1e-9);
    s.setDirection(0);
    s.move(10);
    assertEquals(10, s.getY(), 1e-9);
    s.pointTowards(new Vector2(10, -100));
    assertEquals(180, s.getDirection(), 1e-9);
  }

  @Test
  void aGlideOfOneSecondTakesSixtyTicks() {
    Sprite s = new Sprite();
    this.stage.add(s);
    s.glide(1, 60, 0);
    this.game.runTicks(30);
    assertEquals(30, s.getX(), 1e-9);
    assertTrue(s.isGliding());
    this.game.runTicks(30);
    assertEquals(60, s.getX(), 1e-9);
    assertFalse(s.isGliding());
  }

  @Test
  void penAndStampsChangeTheCanvasAtOnceInProgramOrder() {
    Sprite s = new Sprite("red", RED);
    this.stage.add(s);
    s.stamp();
    assertEquals(0xffff0000, this.stage.canvas(Layer.BACKGROUND).at(0.5, 0.5));
    this.stage.eraseAll();
    assertEquals(0, this.stage.canvas(Layer.BACKGROUND).at(0.5, 0.5));
    s.setX(100);
    s.stamp();
    // an erase removes exactly what came before it
    assertEquals(0xffff0000, this.stage.canvas(Layer.BACKGROUND).at(100.5, 0.5));
    s.getPen().setColor(new Color(0, 255, 0));
    s.getPen().setSize(3);
    s.getPen().down();
    s.setX(150);
    assertEquals(0xff00ff00, this.stage.canvas(Layer.BACKGROUND).at(130, 0));
  }

  @Test
  void aKeyPressReachesTheStageAndEverySpriteOnce() {
    List<KeyCode> seen = new ArrayList<>();
    Sprite s = new Sprite() {
      @Override
      public void whenKeyPressed(KeyCode key) {
        seen.add(key);
      }
    };
    this.stage.add(s);
    this.game.post(new InputEvent.Key(KeyCode.SPACE, true));
    this.game.runTicks(3);
    assertEquals(List.of(KeyCode.SPACE), seen);
    assertTrue(s.isKeyPressed(KeyCode.SPACE));
  }

  @Test
  void aNewStageGetsNoReleaseForAPressOnTheOldOne() {
    List<String> seen = new ArrayList<>();
    this.game.post(new InputEvent.Key(KeyCode.A, true));
    this.game.runTicks(1);
    Stage next = new Stage() {
      @Override
      public void whenKeyReleased(KeyCode key) {
        seen.add("released " + key);
      }
    };
    this.game.setStage(next);
    this.game.post(new InputEvent.Key(KeyCode.A, false));
    this.game.runTicks(1);
    assertEquals(List.of(), seen);
    assertFalse(next.isKeyPressed(KeyCode.A));
  }

  @Test
  void aKeyReleasedDuringATransitionIsNotHeldAfterIt() {
    List<String> seen = new ArrayList<>();
    this.game.post(new InputEvent.Key(KeyCode.RIGHT, true));
    this.game.runTicks(1);
    Stage next = new Stage() {
      @Override
      public void whenKeyReleased(KeyCode key) {
        seen.add("released " + key);
      }
    };
    this.game.transition(() -> next, "fade", null, 0.5);
    this.game.runTicks(2);
    this.game.post(new InputEvent.Key(KeyCode.RIGHT, false));
    this.game.runTicks(1);
    assertTrue(this.game.isTransitioning());
    this.game.runTicks(40);
    assertFalse(this.game.isTransitioning());
    assertFalse(next.isKeyPressed(KeyCode.RIGHT));
    assertEquals(List.of(), seen);
  }

  @Test
  void aTransitionShowsTheOldStageAsItWasBeforeTheSupplierRan() {
    Logged hero = new Logged("hero");
    this.stage.add(hero);
    this.game.runTicks(1);
    Stage next = new Stage();
    // the supplier takes the sprite along to the new stage, as a warp does
    this.game.transition(() -> {
      next.add(hero);
      return next;
    }, "fade", null, 0.5);
    this.game.runTicks(1);
    DrawList from = this.game.drawList().transition().from();
    long sprites = from.layers().stream().flatMap(l -> l.items().stream()).filter(i -> i instanceof SpriteDraw).count();
    assertEquals(1, sprites, "the old stage's picture still shows the sprite");
  }

  @Test
  void onlyTheFrontmostSpriteUnderThePointerIsClicked() {
    List<String> clicked = new ArrayList<>();
    class Clickable extends Sprite {
      final String name;

      Clickable(String name) {
        super("red", RED);
        this.name = name;
      }

      @Override
      public void whenClicked() {
        clicked.add(this.name);
      }
    }
    this.stage.add(new Clickable("back"));
    this.stage.add(new Clickable("front"));
    this.game.post(new InputEvent.Button(MouseCode.LEFT, true, 1, 1));
    this.game.runTicks(1);
    assertEquals(List.of("front"), clicked);
  }

  @Test
  void aReleaseComesToEveryoneAtItsOwnPositionAndToTheSpriteThatWasClicked() {
    List<String> events = new ArrayList<>();
    Stage stage = new Stage() {
      @Override
      public void whenMouseReleased(MouseCode button) {
        events.add("stage " + button + " at " + this.getMouseX() + "," + this.getMouseY());
      }
    };
    class Card extends Sprite {
      final String name;

      Card(String name, double x) {
        super("red", RED);
        this.name = name;
        this.setPosition(x, 0);
      }

      @Override
      public void whenMouseReleased(MouseCode button) {
        events.add(this.name + " saw " + button);
      }

      @Override
      public void whenReleased() {
        events.add(this.name + " released at " + this.getMouseX());
      }
    }
    stage.add(new Card("a", 0));
    stage.add(new Card("b", 100));
    this.game.setStage(stage);
    // pressed on a, released far away within the same batch: the release keeps its own position
    this.game.post(new InputEvent.Button(MouseCode.LEFT, true, 1, 1));
    this.game.post(new InputEvent.Move(60, 0));
    this.game.post(new InputEvent.Button(MouseCode.LEFT, false, 50, 5));
    this.game.post(new InputEvent.Move(70, 0));
    this.game.runTicks(1);
    assertEquals(List.of("stage LEFT at 50.0,5.0", "a saw LEFT", "b saw LEFT", "a released at 50.0"), events);
    events.clear();
    // a press on no sprite: only the stage-wide release
    this.game.post(new InputEvent.Button(MouseCode.RIGHT, true, -100, 0));
    this.game.post(new InputEvent.Button(MouseCode.RIGHT, false, 1, 1));
    this.game.runTicks(1);
    assertEquals(List.of("stage RIGHT at 1.0,1.0", "a saw RIGHT", "b saw RIGHT"), events);
  }

  @Test
  void theClickedSpriteHearsWhichButtonClickedItAndEachButtonIsReleasedOnItsOwn() {
    List<String> events = new ArrayList<>();
    class Card extends Sprite {
      final String name;

      Card(String name) {
        super("red", RED);
        this.name = name;
      }

      @Override
      public void whenClicked(MouseCode button) {
        events.add(this.name + " clicked " + button);
      }

      @Override
      public void whenReleased(MouseCode button) {
        events.add(this.name + " released " + button);
      }
    }
    this.stage.add(new Card("back"));
    this.stage.add(new Card("front"));
    // left held, right pressed and released meanwhile, then left released away from the sprite
    this.game.post(new InputEvent.Button(MouseCode.LEFT, true, 1, 1));
    this.game.post(new InputEvent.Button(MouseCode.RIGHT, true, 1, 1));
    this.game.post(new InputEvent.Button(MouseCode.RIGHT, false, 1, 1));
    this.game.post(new InputEvent.Button(MouseCode.LEFT, false, 200, 100));
    this.game.runTicks(1);
    assertEquals(List.of("front clicked LEFT", "front clicked RIGHT", "front released RIGHT",
        "front released LEFT"), events);
  }

  @Test
  void aSpriteThatOnlyKnowsTheOldClickHearsEveryButtonOnce() {
    List<String> events = new ArrayList<>();
    Sprite card = new Sprite("red", RED) {
      @Override
      public void whenClicked() {
        events.add("clicked");
      }

      @Override
      public void whenReleased() {
        events.add("released");
      }
    };
    this.stage.add(card);
    this.game.post(new InputEvent.Button(MouseCode.RIGHT, true, 1, 1));
    this.game.post(new InputEvent.Button(MouseCode.RIGHT, false, 1, 1));
    this.game.runTicks(1);
    assertEquals(List.of("clicked", "released"), events);
  }

  @Test
  void aDraggableSpriteFollowsThePointerAndIsDroppedWhereItWasLetGo() {
    List<String> events = new ArrayList<>();
    Sprite back = new Sprite("red", RED);
    Sprite card = new Sprite("red", RED) {
      @Override
      public void whenDropped() {
        events.add("dropped at " + this.getX() + "," + this.getY());
      }
    };
    card.setDraggable(true);
    card.setPosition(-3, 0);
    this.stage.add(card);
    this.stage.add(back); // in front of the card, but not where it is pressed
    back.setPosition(40, 0);
    this.game.post(new InputEvent.Button(MouseCode.LEFT, true, 0, 0)); // 3 to the right of its centre
    this.game.runTicks(1);
    assertSame(card, this.stage.spritesInOrder().get(this.stage.spritesInOrder().size() - 1), "brought to the front");
    this.game.post(new InputEvent.Move(20, 10));
    this.game.runTicks(1);
    assertEquals(17, card.getX(), 1e-9);
    assertEquals(10, card.getY(), 1e-9);
    this.game.post(new InputEvent.Button(MouseCode.LEFT, false, 30, 20));
    this.game.post(new InputEvent.Move(90, 90));
    this.game.runTicks(1);
    assertEquals(List.of("dropped at 27.0,20.0"), events);
    assertEquals(27, card.getX(), 1e-9, "no longer follows the pointer");
  }

  @Test
  void aSpriteThatIsNotDraggableStaysPut() {
    Sprite card = new Sprite("red", RED);
    this.stage.add(card);
    this.game.post(new InputEvent.Button(MouseCode.LEFT, true, 0, 0));
    this.game.post(new InputEvent.Move(20, 10));
    this.game.runTicks(1);
    assertEquals(0, card.getX(), 1e-9);
  }

  @Test
  void theMouseStaysDownWhileDragging() {
    this.game.post(new InputEvent.Button(MouseCode.LEFT, true, 0, 0));
    this.game.post(new InputEvent.Move(30, 30));
    this.game.runTicks(1);
    assertTrue(this.stage.isMouseDown());
    this.game.post(new InputEvent.Button(MouseCode.LEFT, false, 30, 30));
    this.game.runTicks(1);
    assertFalse(this.stage.isMouseDown());
  }

  @Test
  void aLearnerExceptionStopsTheGameAndNamesTheLearnersLine() {
    int[] runs = {0};
    Sprite s = new Sprite() {
      @Override
      public void run() {
        runs[0]++;
        if (runs[0] == 2) {
          throw new IllegalStateException("boom");
        }
      }
    };
    this.stage.add(s);
    this.game.runTicks(10);
    assertEquals(2, runs[0]);
    assertNotNull(this.game.getStopped());
    assertTrue(this.game.getStopped().learnerFrame().getClassName().startsWith(SceneTest.class.getName()));
    assertTrue(this.game.getStopped().message().contains("boom"));
  }

  @Test
  void theDrawListHasTheSpritesLayerByLayerAndCopiesTheirState() {
    Sprite a = new Sprite("red", RED), b = new Sprite("red", RED);
    this.stage.add(a);
    this.stage.add(b);
    b.setLayer(Layer.BACKGROUND);
    a.setPosition(5, 6);
    a.setSize(50);
    this.game.runTicks(1);
    DrawList list = this.game.drawList();
    assertEquals(1, list.tick());
    SpriteDraw drawnA = (SpriteDraw) list.layers().get(Layer.MAIN.ordinal()).items().get(0);
    assertEquals(5, drawnA.x());
    assertEquals(0.5, drawnA.scaleX());
    assertEquals(1, list.layers().get(Layer.BACKGROUND.ordinal()).items().size());
    a.setPosition(100, 100);
    assertEquals(5, drawnA.x(), "the draw list does not change with the sprite");
    a.hide();
    assertTrue(this.game.drawList().layers().get(Layer.MAIN.ordinal()).items().isEmpty());
  }

  @Test
  void colourSensingSeesTheStageColourAndOtherSprites() {
    Sprite me = new Sprite("red", RED), other = new Sprite("left", LEFT4);
    this.stage.add(me);
    this.stage.add(other);
    assertTrue(me.isTouchingColor(new Color(255, 255, 255)), "the white stage around nothing else");
    other.setX(100);
    assertFalse(me.isTouchingColor(new Color(0, 0, 255)));
    other.setX(12); // its blue columns now cover x = 2..6, under me
    assertTrue(me.isTouchingColor(new Color(0, 0, 255)));
    assertTrue(me.isColorTouchingColor(new Color(255, 0, 0), new Color(0, 0, 255)));
    assertFalse(me.isColorTouchingColor(new Color(0, 255, 0), new Color(0, 0, 255)));
    // hitboxes of their own, far from where the costumes meet, do not narrow what colours see
    me.setHitbox(new Polygon(new double[] {0, 1, 1, 0}, new double[] {0, 0, 1, 1}));
    other.setHitbox(new Polygon(new double[] {19, 20, 20, 19}, new double[] {9, 9, 10, 10}));
    assertTrue(me.isTouchingColor(new Color(0, 0, 255)));
    other.hide();
    assertFalse(me.isTouchingColor(new Color(0, 0, 255)));
  }

  @Test
  void colourSensingSeesPenStrokesInStatementOrder() {
    Sprite me = new Sprite("red", RED);
    Sprite painter = new Sprite();
    this.stage.add(me);
    this.stage.add(painter);
    Color green = new Color(0, 255, 0);
    painter.getPen().setColor(green);
    painter.getPen().setSize(4);
    painter.setPosition(-20, 0);
    painter.getPen().down();
    painter.setPosition(20, 0);
    assertTrue(me.isTouchingColor(green), "the line drawn by the statement before");
    this.stage.eraseAll();
    assertFalse(me.isTouchingColor(green), "erased by the statement before");
  }

  @Test
  void aScreenPenStaysOnTheScreenWhenTheCameraMoves() {
    Pen pen = new Pen();
    this.stage.add(pen);
    pen.setColor(new Color(255, 0, 0));
    pen.setSize(20);
    pen.down();
    pen.up();
    this.stage.getCamera().setX(100);
    assertEquals(new Color(255, 0, 0), Pixels.of(this.stage).getColor(240, 180), "Scratch's pen: on the screen");
  }

  @Test
  void aPenInTheWorldDrawsBeyondTheStageAndMovesWithTheCamera() {
    this.stage.usePensInWorld(2000, 1000);
    Pen pen = new Pen();
    this.stage.add(pen);
    pen.setColor(new Color(255, 0, 0));
    pen.setSize(20);
    pen.setPosition(700, 300); // far outside the 480 × 360 stage
    pen.down();
    pen.up();
    Camera camera = this.stage.getCamera();
    assertEquals(new Color(255, 255, 255), Pixels.of(this.stage).getColor(240, 180), "not on the screen yet");
    camera.setPosition(700, 300);
    assertEquals(new Color(255, 0, 0), Pixels.of(this.stage).getColor(240, 180), "the camera went to it");
    camera.setZoom(200);
    assertEquals(new Color(255, 0, 0), Pixels.of(this.stage).getColor(240 + 15, 180), "zoomed: twice as wide");

    LayerDraw layer = this.game.drawList().layers().get(Layer.BACKGROUND.ordinal());
    assertTrue(layer.canvasInWorld());
    assertEquals(2000, layer.canvasAreaWidth());
    assertEquals(1000, layer.canvasAreaHeight());
    assertFalse(this.game.drawList().layers().get(Layer.UI.ordinal()).canvasInWorld(), "the UI pen stays on screen");
  }

  @Test
  void aStampInTheWorldStaysWhereTheSpriteWas() {
    this.stage.usePensInWorld(1000, 1000);
    Sprite s = new Sprite("red", RED);
    this.stage.add(s);
    s.setPosition(300, 0);
    s.stamp();
    s.hide();
    this.stage.getCamera().setX(300);
    assertEquals(new Color(255, 0, 0), Pixels.of(this.stage).getColor(240, 180));
  }

  @Test
  void anErasingPenWipesOnlyWhereItMoves() {
    Pen pen = new Pen();
    this.stage.add(pen);
    pen.setColor(new Color(255, 0, 0));
    pen.setSize(40);
    pen.setPosition(-100, 0);
    pen.down();
    pen.setPosition(100, 0);
    pen.up();
    pen.setErasing(true);
    assertTrue(pen.isErasing());
    pen.setSize(20);
    pen.setPosition(0, -50);
    pen.down();
    pen.setPosition(0, 50);
    pen.up();
    Pixels p = Pixels.of(this.stage);
    assertEquals(new Color(255, 255, 255), p.getColor(240, 180), "erased down to the stage colour");
    assertEquals(new Color(255, 0, 0), p.getColor(240 + 50, 180), "beside the eraser the line stays");

    pen.setTransparency(50);
    pen.setPosition(-50, -50);
    pen.down();
    pen.setPosition(-50, 50);
    Color half = Pixels.of(this.stage).getColor(240 - 50, 180);
    assertEquals(255, half.getRed(), 1);
    assertEquals(128, half.getGreen(), 2, "half the opacity is gone: red over white turns pink");
  }

  @Test
  void anErasingDotRevealsTheBackdropTexture() {
    this.stage.addBackdrop("floor", "costumes/sheet.png", true);
    Pixels floor = Pixels.of(this.stage);
    Pen paint = new Pen();
    this.stage.add(paint);
    paint.setSize(100);
    paint.down();
    paint.up();
    Color blue = new Color(0, 0, 255);
    Pixels painted = Pixels.of(this.stage);
    assertEquals(blue, painted.getColor(230, 180));
    assertEquals(blue, painted.getColor(250, 180));
    assertEquals(blue, painted.getColor(275, 180));

    Pen mop = new Pen();
    this.stage.add(mop);
    mop.setErasing(true);
    mop.setSize(40);
    mop.down();
    mop.up();

    Pixels cleaned = Pixels.of(this.stage);
    assertEquals(floor.getColor(230, 180), cleaned.getColor(230, 180));
    assertEquals(floor.getColor(250, 180), cleaned.getColor(250, 180));
    assertEquals(blue, cleaned.getColor(275, 180));
  }

  @Test
  void theGhostEffectHidesOthersButNotTheSensingSprite() {
    Sprite me = new Sprite("red", RED), other = new Sprite("red", RED);
    this.stage.add(me);
    this.stage.add(other);
    other.setColorEffect(133.3333); // two thirds of the way round: red becomes blue
    assertTrue(me.isTouchingColor(new Color(0, 0, 255)));
    other.setTransparency(100);
    assertFalse(me.isTouchingColor(new Color(0, 0, 255)));
    me.setTransparency(100);
    other.setTransparency(0);
    assertTrue(me.isTouchingColor(new Color(0, 0, 255)));
  }

  @Test
  void pixelsOfTheStageShowWhatColourSensingSees() {
    Sprite s = new Sprite("red", RED);
    this.stage.add(s);
    s.setColorEffect(66.6667); // a third of the way round: red becomes green
    Pixels p = Pixels.of(this.stage);
    assertEquals(480, p.getWidth());
    assertEquals(new Color(255, 255, 255), p.getColor(0, 0));
    assertEquals(new Color(0, 255, 0), p.getColor(240, 180));
  }

  @Test
  void aScreenshotWaitsForItsStagesFrameAndIsWrittenOnTheGameThread(
      @org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
    Stage other = new Stage();
    java.nio.file.Path file = dir.resolve("shots/menu.png");
    List<Thread> doneOn = new ArrayList<>();
    this.stage.saveScreenshot(file.toString(), () -> doneOn.add(Thread.currentThread()));
    int id = this.game.drawList().stageId();
    // the window draws another stage first: nothing for it
    assertTrue(this.game.takeScreenshots(id + 1000).isEmpty());
    List<Game.Screenshot> shots = this.game.takeScreenshots(id);
    assertEquals(1, shots.size());
    assertTrue(this.game.takeScreenshots(id).isEmpty(), "taken once");
    int[] red = new int[480 * 360];
    java.util.Arrays.fill(red, 0xffff0000);
    this.game.screenshotTaken(shots.get(0), 480, 360, red);
    assertFalse(java.nio.file.Files.exists(file), "written at the next tick");
    this.game.runTicks(1);
    assertEquals(List.of(this.game.getGameThread()), doneOn);
    Pixels saved = Pixels.of(file.toString());
    assertEquals(480, saved.getWidth());
    assertEquals(0xffff0000, saved.getArgb(10, 10));
    other.saveScreenshot(dir.resolve("other.png").toString());
    assertTrue(this.game.takeScreenshots(id).isEmpty(), "another stage's screenshot waits for that stage");
  }

  @Test
  void pixelsCanBeSavedAndReadBack(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
    Pen pen = new Pen();
    this.stage.add(pen);
    pen.setColor(new Color(0, 0, 255));
    pen.setSize(30);
    pen.down();
    String file = dir.resolve("drawings/dot.png").toString();
    Pixels.of(this.stage).save(file);
    Pixels back = Pixels.of(file);
    assertEquals(480, back.getWidth());
    assertEquals(new Color(0, 0, 255), back.getColor(240, 180));
    assertEquals(new Color(255, 255, 255), back.getColor(10, 10));
  }

  @Test
  void theColourEffectTintsWhiteLikeScratch() {
    // Scratch forces white to 9% saturation before the turn: a quarter round gives (244, 255, 232)
    Sprite s = new Sprite("white", "costumes/white8.png");
    this.stage.add(s);
    s.setColorEffect(50);
    Pixels p = Pixels.of(this.stage);
    assertEquals(new Color(244, 255, 232), p.getColor(240, 180));
  }

  @Test
  void sharperPensLookTheSameToColourSensing() {
    Window.usePenResolution(2);
    try {
      Stage fine = new Stage();
      this.game.setStage(fine);
      Pen pen = new Pen();
      fine.add(pen);
      pen.setColor(new Color(255, 0, 0));
      pen.setSize(20);
      pen.setPosition(-100, 0);
      pen.down();
      pen.setPosition(100, 0);
      Pixels p = Pixels.of(fine);
      assertEquals(new Color(255, 0, 0), p.getColor(240, 180));
      assertEquals(new Color(255, 255, 255), p.getColor(240, 180 - 20));
      // the draw list carries the canvas at its own size, for the renderer
      var layer = this.game.drawList().layers().get(Layer.BACKGROUND.ordinal());
      assertEquals(960, layer.canvasWidth());
      assertEquals(720, layer.canvasHeight());
    } finally {
      Window.usePenResolution(1);
    }
  }

  @Test
  void aDensePictureIsAsBigAsItsPlainTwin(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
    // a 20 x 10 picture and the same at double density (40 x 20 pixels)
    int[] plain = new int[20 * 10], dense = new int[40 * 20];
    java.util.Arrays.fill(plain, 0xff0000ff);
    java.util.Arrays.fill(dense, 0xff0000ff);
    String a = dir.resolve("bar.png").toString(), b = dir.resolve("bar@2x.png").toString();
    new org.openpatch.scratch.internal.image.Image(20, 10, plain).writePng(java.nio.file.Path.of(a));
    new org.openpatch.scratch.internal.image.Image(40, 20, dense).writePng(java.nio.file.Path.of(b));
    Sprite one = new Sprite("bar", a), two = new Sprite("bar", b);
    this.stage.add(one);
    this.stage.add(two);
    for (Sprite s : new Sprite[] {one, two}) {
      s.setSize(200);
    }
    assertEquals(one.getWidth(), two.getWidth(), 1e-9);
    assertEquals(40, two.getWidth(), 1e-9);
    assertEquals(one.getHitbox().getBounds(), two.getHitbox().getBounds());
    // a rotation centre and a hitbox are given in costume pixels, whatever the density
    one.setRotationCenter(0, 0);
    two.setRotationCenter(0, 0);
    assertEquals(one.getHitbox().getBounds(), two.getHitbox().getBounds());
    Shape box = new Rectangle(0, 0, 10, 5);
    one.setHitbox(box);
    two.setHitbox(box);
    assertEquals(one.getHitbox().getBounds(), two.getHitbox().getBounds());
    // the renderer gets the fine pixels, drawn at half the scale
    SpriteDraw d = two.toDraw();
    assertEquals(40, d.costume().getWidth());
    assertEquals(1.0, d.scaleX(), 1e-9);
    assertEquals(1.0, org.openpatch.scratch.internal.Costume.densityOf("hero@1x.png"), 1e-9);
    assertEquals(4.0, org.openpatch.scratch.internal.Costume.densityOf("assets/hero@4x.png"), 1e-9);
    assertEquals(1.0, org.openpatch.scratch.internal.Costume.densityOf("a@2x/hero.png"), 1e-9);
  }

  @Test
  void eachMouseButtonCanBeAskedAbout() {
    Sprite s = new Sprite("red", RED);
    this.stage.add(s);
    this.game.post(new InputEvent.Button(MouseCode.RIGHT, true, 0, 0));
    this.game.runTicks(1);
    assertTrue(this.stage.isMouseDown(MouseCode.RIGHT));
    assertTrue(s.isMouseDown(MouseCode.RIGHT));
    assertFalse(this.stage.isMouseDown(MouseCode.LEFT));
    assertFalse(s.isMouseDown(MouseCode.LEFT));
    assertTrue(this.stage.isMouseDown(), "any button");
    this.game.post(new InputEvent.Button(MouseCode.RIGHT, false, 0, 0));
    this.game.runTicks(1);
    assertFalse(this.stage.isMouseDown(MouseCode.RIGHT));
  }
}
