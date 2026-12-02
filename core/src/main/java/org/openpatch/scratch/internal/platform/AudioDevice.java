package org.openpatch.scratch.internal.platform;

/**
 * A sound output: buffers of samples, sources that play them. OpenAL on the desktop, Web Audio in
 * the browser. Handles are ints; 0 is none.
 */
public interface AudioDevice {

  /**
   * Uploads samples: 8-bit unsigned or 16-bit signed little-endian, interleaved for stereo.
   *
   * @return the buffer
   */
  int createBuffer(byte[] samples, int channels, int bits, int sampleRate);

  void deleteBuffer(int buffer);

  int createSource();

  void deleteSource(int source);

  /** Plays {@code buffer} on {@code source} from the start, stopping what it played. */
  void play(int source, int buffer, float gain, boolean loop);

  /** Stops {@code source} and lets go of the buffers it held or had queued. */
  void stop(int source);

  boolean isPlaying(int source);

  void setGain(int source, float gain);

  // ---- streaming: a source plays a queue of buffers that is refilled while it plays ----

  /** Whether the streaming methods below work; without them every sound is decoded whole. */
  default boolean canStream() {
    return false;
  }

  /** Puts {@code length} bytes of samples into a buffer that no source holds, replacing its own. */
  default void fillBuffer(int buffer, byte[] samples, int length, int channels, int bits, int sampleRate) {
    throw new UnsupportedOperationException("no streaming");
  }

  /** Appends {@code buffer} to the queue of a source that plays queued buffers. */
  default void queue(int source, int buffer) {
    throw new UnsupportedOperationException("no streaming");
  }

  /** Takes one buffer the source has finished off its queue; 0 when it finished none. */
  default int unqueueProcessed(int source) {
    throw new UnsupportedOperationException("no streaming");
  }

  /** Starts a stopped source on what it has queued, at {@code gain}; also after it ran dry. */
  default void playQueued(int source, float gain) {
    throw new UnsupportedOperationException("no streaming");
  }

  /** Stops everything and lets go of the device. */
  void close();
}
