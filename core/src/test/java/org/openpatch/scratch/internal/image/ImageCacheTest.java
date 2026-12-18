package org.openpatch.scratch.internal.image;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A game that loads a new picture every round keeps a bounded number of them. */
class ImageCacheTest {

  @TempDir
  Path dir;

  @Test
  void theCacheKeepsTheImagesUsedLastWithinItsLimit() throws Exception {
    long old = Images.setLimit(3 * 100 * 100);
    try {
      long before = Images.cachedPixels();
      String[] paths = new String[20];
      for (int i = 0; i < paths.length; i++) {
        Path file = this.dir.resolve("painting" + i + ".png");
        int[] argb = new int[100 * 100];
        java.util.Arrays.fill(argb, 0xff000000 | i);
        new Image(100, 100, argb).writePng(file);
        paths[i] = file.toString();
        Images.load(paths[i]);
        assertTrue(Images.cachedPixels() <= 3 * 100 * 100 + Math.max(0, before), "bounded after " + i);
      }
      // the newest are still there: loading them again gives the same image
      Image last = Images.load(paths[19]);
      assertSame(last, Images.load(paths[19]));
      // the oldest was let go of and is decoded again
      Image first = Images.load(paths[0]);
      assertEquals(0xff000000, first.getArgb()[0]);
      // a file written again is read again once forgotten
      new Image(100, 100, new int[100 * 100]).writePng(Path.of(paths[0]));
      Images.forget(paths[0]);
      assertNotSame(first, Images.load(paths[0]));
      assertEquals(0, Images.load(paths[0]).getArgb()[0]);
      assertTrue(Files.exists(Path.of(paths[0])));
    } finally {
      Images.setLimit(old);
    }
  }
}
