package org.openpatch.scratch.internal.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openpatch.scratch.internal.draw.Effects;
import org.openpatch.scratch.internal.image.Image;

/** A canvas with more pixels than the stage draws the same picture, only finer. */
class CanvasResolutionTest {

  private static final int RED = 0xffff0000;

  @Test
  void aSharperCanvasHasMorePixelsForTheSameStage() {
    Canvas c = new Canvas(480, 360, 2);
    assertEquals(960, c.getWidth());
    assertEquals(720, c.getHeight());
    assertEquals(2, c.getScale(), 1e-9);
  }

  @Test
  void linesLandWhereTheyDoAtStageResolution() {
    Canvas fine = new Canvas(480, 360, 2), plain = new Canvas(480, 360);
    for (Canvas c : new Canvas[] {fine, plain}) {
      c.line(-100, 20, 100, 20, 10, RED);
    }
    for (double[] p : new double[][] {{0, 20}, {-95, 22}, {95, 17}, {0, 40}, {150, 20}, {0, 25.5}}) {
      assertEquals(plain.at(p[0], p[1]), fine.at(p[0], p[1]), "at " + p[0] + ", " + p[1]);
    }
    // and the edge is twice as fine: the half-covered rim is thinner in stage units
    assertTrue(fine.at(0, 24.8) >>> 24 > 0);
  }

  @Test
  void colourSensingLooksAtOnePointPerStagePixel() {
    Canvas fine = new Canvas(480, 360, 2), plain = new Canvas(480, 360);
    for (Canvas c : new Canvas[] {fine, plain}) {
      c.line(-50, 0, 50, 0, 20, RED);
    }
    for (int px = 180; px < 300; px += 7) {
      for (int py = 165; py < 196; py += 3) {
        int a = plain.atStagePixel(px, py) >>> 24, b = fine.atStagePixel(px, py) >>> 24;
        if (a == 0 || a == 255) {
          // the anti-aliased rim may differ; fully in or out it is the same
          assertEquals(a, b, "at " + px + ", " + py);
        }
      }
    }
  }

  @Test
  void stampsCoverTheSameStageArea() {
    int[] px = new int[10 * 10];
    java.util.Arrays.fill(px, RED);
    Image square = new Image(10, 10, px);
    // costume pixels to screen: size 100, top left at (-5, 5)
    double[] m = {1, 0, 0, -1, -5, 5};
    Canvas fine = new Canvas(480, 360, 2), plain = new Canvas(480, 360);
    fine.stamp(square, m, Effects.NONE);
    plain.stamp(square, m, Effects.NONE);
    assertEquals(RED, fine.at(0, 0));
    assertEquals(RED, fine.at(4.9, -4.9));
    assertEquals(0, fine.at(5.1, 0));
    assertEquals(plain.at(-4.5, 4.5), fine.at(-4.5, 4.5));
  }

  @Test
  void erasingWorksOnTheFinePixelsToo() {
    Canvas fine = new Canvas(480, 360, 2);
    fine.line(-100, 0, 100, 0, 20, RED);
    fine.eraseLine(0, -50, 0, 50, 10, 255);
    assertEquals(0, fine.at(0, 0) >>> 24);
    assertEquals(255, fine.at(20, 0) >>> 24);
  }
}
