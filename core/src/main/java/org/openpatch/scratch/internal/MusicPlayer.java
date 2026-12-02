package org.openpatch.scratch.internal;

import org.openpatch.scratch.internal.audio.AudioEngine;
import org.openpatch.scratch.internal.audio.SoundData;

/**
 * The game's background music ({@code Window.playMusic}): one track at a time that loops and
 * keeps playing across stages, in the engine's music group. A long Ogg file streams. A file not
 * loaded yet (not in the preloaded assets folder) is read on a thread of its own, so a slow drive
 * does not stall the game; until then the track counts as playing.
 */
public final class MusicPlayer {

  private static final MusicPlayer INSTANCE = new MusicPlayer();

  private String path; // the track asked for, null when none
  private int handle; // what plays it, 0 while loading or when none
  private int generation; // changes with every request: a late load of an old one is dropped

  private MusicPlayer() {}

  public static MusicPlayer get() {
    return INSTANCE;
  }

  /**
   * Plays {@code path} on a loop instead of the current track, fading over {@code seconds} (0:
   * at once). The track playing already plays on.
   */
  public synchronized void play(String path, double seconds) {
    if (path == null) {
      throw new IllegalArgumentException("playMusic needs a sound file, e.g. \"assets/theme.ogg\"");
    }
    if (path.equals(this.path)) {
      return;
    }
    this.fadeOut(seconds);
    this.path = path;
    int request = ++this.generation;
    SoundData loaded = SoundBank.loaded(path);
    if (loaded != null) {
      this.start(loaded, seconds);
      return;
    }
    Thread loader = new Thread(() -> {
      SoundData data;
      try {
        data = SoundBank.load(path, "music");
      } catch (RuntimeException e) {
        System.err.println("Scratch for Java: could not play the music " + path + ": " + e.getMessage());
        synchronized (this) {
          if (request == this.generation) {
            this.path = null;
          }
        }
        return;
      }
      synchronized (this) {
        if (request == this.generation) {
          this.start(data, seconds);
        }
      }
    }, "scratch4j-music");
    loader.setDaemon(true);
    loader.start();
  }

  /** Stops the music, fading over {@code seconds} (0: at once). */
  public synchronized void stop(double seconds) {
    this.fadeOut(seconds);
    this.path = null;
    this.generation++;
  }

  /** Whether a track was asked for and not stopped (also while it still loads). */
  public synchronized boolean isPlaying() {
    return this.path != null;
  }

  private void start(SoundData data, double seconds) {
    AudioEngine engine = AudioEngine.get();
    boolean fade = seconds > 0;
    this.handle = engine.play(data, fade ? 0 : 1, true, true);
    if (fade) {
      engine.fade(this.handle, 1, seconds, false);
    }
  }

  private void fadeOut(double seconds) {
    if (this.handle != 0) {
      AudioEngine.get().fade(this.handle, 0, seconds, true);
      this.handle = 0;
    }
  }
}
