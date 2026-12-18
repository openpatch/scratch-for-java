package org.openpatch.scratch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openpatch.scratch.internal.Game;
import org.openpatch.scratch.internal.draw.CanvasDraw;
import org.openpatch.scratch.internal.draw.LayerDraw;

/** Pens with canvases of their own, and snapshots of the world without the camera. */
class CanvasAndSnapshotTest {

  static final Color RED = new Color(255, 0, 0);
  static final Color BLUE = new Color(0, 0, 255);
  static final Color BLACK = new Color(0, 0, 0);
  static final Color WHITE = new Color(255, 255, 255);

  Game game;
  Stage stage;

  @BeforeEach
  void setUp() {
    this.game = Game.headless(480, 360);
    this.stage = new Stage();
    this.game.setStage(this.stage);
  }

  Pen pen(Layer layer, String canvas, Color color, double size) {
    Pen pen = new Pen();
    this.stage.add(pen);
    pen.setLayer(layer);
    pen.setCanvas(canvas);
    pen.setColor(color);
    pen.setSize(size);
    return pen;
  }

  static void line(Pen pen, double x0, double y0, double x1, double y1) {
    pen.setPosition(x0, y0);
    pen.down();
    pen.setPosition(x1, y1);
    pen.up();
  }

  @Test
  void aNamedCanvasLiesAboveItsLayersCanvasAndIsErasedOnItsOwn() {
    Pen paint = this.pen(Layer.MAIN, null, RED, 40);
    Pen ink = this.pen(Layer.MAIN, "ink", BLACK, 4);
    line(ink, -100, 0, 100, 0);
    line(paint, -100, 0, 100, 0); // painted later, but the ink's canvas is above
    assertEquals(BLACK, Pixels.of(this.stage).getColor(240, 180), "ink on top");
    assertEquals(RED, Pixels.of(this.stage).getColor(240, 180 - 10), "paint beside it");

    // an eraser on the paint's canvas leaves the ink
    Pen wipe = this.pen(Layer.MAIN, null, RED, 60);
    wipe.setErasing(true);
    line(wipe, -100, 0, 100, 0);
    assertEquals(BLACK, Pixels.of(this.stage).getColor(240, 180));
    assertEquals(WHITE, Pixels.of(this.stage).getColor(240, 180 - 10));

    // erasing the ink's canvas leaves the layer's canvas alone
    line(paint, -100, 0, 100, 0);
    ink.eraseAll();
    assertEquals(RED, Pixels.of(this.stage).getColor(240, 180));
    line(ink, -100, 0, 100, 0);
    this.stage.eraseCanvas("ink");
    assertEquals(RED, Pixels.of(this.stage).getColor(240, 180));
    this.stage.eraseAll();
    assertEquals(WHITE, Pixels.of(this.stage).getColor(240, 180));
  }

  @Test
  void namedCanvasesKeepTheOrderTheyWereMadeInAndGoIntoTheDrawList() {
    Pen first = this.pen(Layer.MAIN, "first", RED, 10);
    Pen second = this.pen(Layer.MAIN, "second", BLUE, 10);
    line(second, -50, 0, 50, 0);
    line(first, -50, 0, 50, 0);
    assertEquals(BLUE, Pixels.of(this.stage).getColor(240, 180), "made second, lies on top");
    // a sprite of the layer is still in front of its canvases
    Sprite s = new Sprite("red", SceneTest.RED);
    this.stage.add(s);
    s.setLayer(Layer.MAIN);
    assertEquals(RED, Pixels.of(this.stage).getColor(240, 180));

    LayerDraw main = this.game.drawList().layers().get(Layer.MAIN.ordinal());
    List<CanvasDraw> named = main.namedCanvases();
    assertEquals(2, named.size());
    assertFalse(main.canvas(), "the layer's own canvas was never used");
    assertEquals(named.get(0).id() < named.get(1).id(), true);
  }

  @Test
  void aSpritesStampLandsOnItsPensCanvas() {
    Sprite s = new Sprite("red", SceneTest.RED);
    this.stage.add(s);
    s.getPen().setCanvas("stamps");
    s.stamp();
    s.hide();
    assertEquals(RED, Pixels.of(this.stage).getColor(240, 180));
    this.stage.eraseCanvas("stamps");
    assertEquals(WHITE, Pixels.of(this.stage).getColor(240, 180));
  }

  @Test
  void aSnapshotTakesTheWorldWithoutTheCameraAndChangesNothing() {
    this.stage.usePensInWorld(1200, 600);
    Pen paint = this.pen(Layer.MAIN, null, RED, 20);
    line(paint, 500, 250, 500, 250); // a dot near the top right corner of the world
    Pen hint = this.pen(Layer.BACKGROUND, null, BLUE, 20);
    line(hint, -500, -250, -500, -250);
    Sprite s = new Sprite("red", SceneTest.RED);
    this.stage.add(s);
    this.stage.getCamera().setPosition(300, 100);
    this.stage.getCamera().setZoom(150);

    Pixels all = Snapshot.of(this.stage).take();
    assertEquals(1200, all.getWidth());
    assertEquals(600, all.getHeight());
    assertEquals(RED, all.getColor(600 + 500, 300 - 250), "the dot, where it is in the world");
    assertEquals(BLUE, all.getColor(600 - 500, 300 + 250));
    assertEquals(RED, all.getColor(600, 300), "the sprite at (0, 0)");

    Pixels paintOnly = Snapshot.of(this.stage).layers(Layer.MAIN).withoutSprites().size(600, 300).take();
    assertEquals(600, paintOnly.getWidth());
    assertEquals(RED, paintOnly.getColor(300 + 250, 150 - 125), "half the size");
    assertEquals(WHITE, paintOnly.getColor(300 - 250, 150 + 125), "the background layer left out");
    assertEquals(WHITE, paintOnly.getColor(300, 150), "no sprites");

    assertEquals(300, this.stage.getCamera().getX(), 1e-9, "the camera stayed");
    assertEquals(150, this.stage.getCamera().getZoom(), 1e-9);
    assertEquals(true, s.isVisible());
  }

  @Test
  void aSnapshotOfOneCanvasIsTransparentElsewhere() {
    Pen ink = this.pen(Layer.MAIN, "ink", BLACK, 10);
    line(ink, 0, 0, 0, 0);
    Pen paint = this.pen(Layer.MAIN, null, RED, 40);
    line(paint, 100, 0, 100, 0);
    Pixels only = Snapshot.of(this.stage).onlyCanvas("ink").take();
    assertEquals(0xff000000, only.getArgb(240, 180));
    assertEquals(0, only.getArgb(340, 180), "the paint is not on the ink's canvas");

    Pixels noInk = Snapshot.of(this.stage).withoutCanvas("ink").withoutBackdrop().take();
    assertEquals(0, noInk.getArgb(240, 180) >>> 24, "nothing there without the ink and the stage colour");
    assertEquals(RED, noInk.getColor(340, 180));
  }

  @Test
  void aSnapshotBecomesACostumeWithoutAFile() {
    Pen paint = this.pen(Layer.MAIN, null, RED, 40);
    line(paint, 0, 0, 0, 0);
    Pixels picture = Snapshot.of(this.stage).area(-20, -20, 40, 40).withoutBackdrop().take();
    this.stage.eraseAll();
    Sprite copy = new Sprite();
    copy.addCostume("copy", picture);
    this.stage.add(copy);
    copy.setPosition(100, 0);
    assertEquals(40, copy.getWidth(), 1e-9);
    assertEquals(RED, Pixels.of(this.stage).getColor(240 + 100, 180));
    assertEquals(WHITE, Pixels.of(this.stage).getColor(240, 180), "the drawing itself is gone");
  }
}
