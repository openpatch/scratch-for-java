package org.openpatch.scratch.internal.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** How big the world picture is drawn: at the screen's resolution unless crisp stage pixels are wanted. */
class WorldResolutionTest {

  @Test
  void normalModeDrawsTheWorldAtTheLetterboxResolution() {
    // a 960 x 540 stage in a 1920 x 1200 window: the letterbox scales by 2
    double[] frame = Renderer.letterbox(960, 540, 1920, 1200, false, false);
    assertEquals(2, frame[4], 1e-9);
    assertEquals(2, Renderer.worldScale(false, false, frame[4]), 1e-9);
  }

  @Test
  void pixelArtAndStageShadersKeepStagePixels() {
    assertEquals(1, Renderer.worldScale(true, false, 3), 1e-9, "pixel art scales the crisp stage up");
    assertEquals(1, Renderer.worldScale(false, true, 3), 1e-9, "shaders are written for stage pixels");
  }

  @Test
  void aWindowSmallerThanTheStageDrawsASmallerWorld() {
    assertEquals(0.5, Renderer.worldScale(false, false, 0.5), 1e-9);
    assertEquals(0.25, Renderer.worldScale(false, false, 0.01), 1e-9, "but never tiny");
  }
}
