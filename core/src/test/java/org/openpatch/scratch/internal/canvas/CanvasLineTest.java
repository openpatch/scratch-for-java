package org.openpatch.scratch.internal.canvas;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Random;
import org.junit.jupiter.api.Test;

/** Lines skip the pixels they cannot touch, but every pixel still comes out as if measured. */
class CanvasLineTest {

  @Test
  void aLineCoversEachPixelByItsDistance() {
    Random rnd = new Random(7);
    for (int n = 0; n < 300; n++) {
      double scale = n % 3 == 0 ? 2 : 1;
      Canvas c = new Canvas(120, 90, scale);
      double x0 = rnd.nextDouble() * 140 - 70, y0 = rnd.nextDouble() * 110 - 55;
      boolean flat = n % 5 == 0, dot = n % 11 == 0;
      double x1 = dot ? x0 : rnd.nextDouble() * 140 - 70, y1 = dot || flat ? y0 : rnd.nextDouble() * 110 - 55;
      double size = n % 7 == 0 ? rnd.nextDouble() : rnd.nextDouble() * 30;
      int alpha = n % 2 == 0 ? 255 : 90 + rnd.nextInt(160);
      c.line(x0, y0, x1, y1, size, alpha << 24 | 0x3366cc);
      double ax = (x0 + 60) * scale, ay = (45 - y0) * scale, bx = (x1 + 60) * scale, by = (45 - y1) * scale;
      double r = Math.max(size * scale, 0.5) / 2, dx = bx - ax, dy = by - ay, length2 = dx * dx + dy * dy;
      for (int py = 0; py < c.getHeight(); py++) {
        for (int px = 0; px < c.getWidth(); px++) {
          double cx = px + 0.5 - ax, cy = py + 0.5 - ay;
          double t = length2 == 0 ? 0 : Math.max(0, Math.min(1, (cx * dx + cy * dy) / length2));
          double coverage = Math.max(0, Math.min(1, r + 0.5 - Math.hypot(cx - t * dx, cy - t * dy)));
          int expected = coverage > 0 ? (int) Math.round(alpha * coverage) : 0;
          assertEquals(expected, c.get(px, py) >>> 24, "line " + n + " at " + px + ", " + py);
        }
      }
    }
  }
}
