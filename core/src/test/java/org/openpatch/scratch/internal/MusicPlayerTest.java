package org.openpatch.scratch.internal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** What learners see of the music: a track counts from playMusic until stopMusic. */
class MusicPlayerTest {

  private final MusicPlayer music = MusicPlayer.get();

  @AfterEach
  void stop() {
    this.music.stop(0);
  }

  @Test
  void playsFromPlayUntilStop() {
    assertFalse(this.music.isPlaying());
    this.music.play("jingles_NES00", 0);
    assertTrue(this.music.isPlaying());
    this.music.play("jingles_NES01", 1.5); // a crossfade, on a silent engine too
    assertTrue(this.music.isPlaying());
    this.music.stop(0);
    assertFalse(this.music.isPlaying());
  }

  @Test
  void aMissingFileEndsTheMusicOnceItIsLookedFor() throws Exception {
    this.music.play("no/such/music.ogg", 0);
    for (int i = 0; i < 200 && this.music.isPlaying(); i++) {
      Thread.sleep(10); // read on a thread of its own
    }
    assertFalse(this.music.isPlaying());
  }
}
