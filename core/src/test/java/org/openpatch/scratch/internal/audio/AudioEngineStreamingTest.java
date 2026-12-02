package org.openpatch.scratch.internal.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openpatch.scratch.internal.image.Images;
import org.openpatch.scratch.internal.platform.AudioDevice;

/**
 * Streaming, groups and fades against a device that behaves like OpenAL's queues and lets the test
 * decide how much has been played.
 */
class AudioEngineStreamingTest {

  private static final String OGG = "sounds/impact/impactMining_002.ogg";

  private FakeDevice device;
  private AudioEngine engine;
  private SoundData streamed;
  private int wholeBytes;

  @BeforeEach
  void setUp() throws Exception {
    this.device = new FakeDevice();
    this.engine = new AudioEngine(this.device);
    this.engine.pumping = false; // the test plays and pumps
    this.streamed = SoundData.streamed(Images.read(OGG), OGG);
    this.wholeBytes = SoundData.load(OGG).pcm().length;
  }

  @Test
  void aStreamPlaysEverySampleOnceAndLetsGoOfItsBuffers() {
    assertTrue(this.streamed.isStreamed());
    int handle = this.engine.play(this.streamed, 1, false, false);
    int source = this.device.lastSource;
    for (int i = 0; i < 1000 && this.engine.isPlaying(handle); i++) {
      this.device.consume(source, 1);
      this.engine.update(System.nanoTime());
    }
    assertFalse(this.engine.isPlaying(handle));
    assertEquals(this.wholeBytes, this.device.played(source), "every sample once, none lost");
    assertEquals(0, this.device.liveStreamBuffers(), "the stream's buffers are deleted");
    assertFalse(this.engine.update(System.nanoTime()), "nothing left to pump");
  }

  @Test
  void aLoopingStreamStartsOverWithoutAGap() {
    int handle = this.engine.play(this.streamed, 1, true, true);
    int source = this.device.lastSource;
    for (int i = 0; i < 200; i++) {
      this.device.consume(source, 1);
      this.engine.update(System.nanoTime());
    }
    assertTrue(this.engine.isPlaying(handle));
    assertTrue(this.device.played(source) > 3L * this.wholeBytes, "looped several times");
    assertEquals(0, this.device.played(source) % 2, "whole samples");
  }

  @Test
  void aStreamThatRanDryStartsAgain() {
    int handle = this.engine.play(this.streamed, 1, true, true);
    int source = this.device.lastSource;
    this.device.consume(source, 100); // a long hitch: everything queued is played
    assertFalse(this.device.isPlaying(source));
    this.engine.update(System.nanoTime());
    assertTrue(this.device.isPlaying(source));
    assertTrue(this.engine.isPlaying(handle));
  }

  @Test
  void stoppingAStreamLetsGoOfItsQueueAndBuffers() {
    int handle = this.engine.play(this.streamed, 1, true, true);
    this.engine.stop(handle);
    assertFalse(this.engine.isPlaying(handle));
    assertEquals(0, this.device.liveStreamBuffers());
  }

  @Test
  void musicAndSoundsHaveAVolumeEach() {
    SoundData whole = SoundData.load(OGG);
    this.engine.play(whole, 0.5, false, false);
    int sound = this.device.lastSource;
    this.engine.play(this.streamed, 1, true, true);
    int music = this.device.lastSource;
    this.engine.setMusicVolume(0.25);
    assertEquals(0.5f, this.device.gain(sound), 1e-6);
    assertEquals(0.25f, this.device.gain(music), 1e-6);
    this.engine.setSoundVolume(0.5);
    assertEquals(0.25f, this.device.gain(sound), 1e-6);
    assertEquals(0.25f, this.device.gain(music), 1e-6);
  }

  @Test
  void aFadeChangesTheVolumeOverTimeAndMayStop() {
    int music = this.engine.play(this.streamed, 1, true, true);
    int source = this.device.lastSource;
    long start = System.nanoTime();
    this.engine.fade(music, 0, 2, true);
    this.engine.update(start + 1_000_000_000L);
    assertEquals(0.5f, this.device.gain(source), 0.01);
    assertTrue(this.engine.isPlaying(music));
    this.engine.update(start + 2_100_000_000L);
    assertFalse(this.engine.isPlaying(music));
    assertEquals(0, this.device.liveStreamBuffers());
  }

  @Test
  void aStreamedSoundIsDecodedWholeOnADeviceThatCannotStream() {
    this.device.streaming = false;
    int handle = this.engine.play(this.streamed, 1, false, false);
    assertNotEquals(0, handle);
    assertEquals(this.wholeBytes, this.device.staticBytes(this.device.lastSource));
  }

  /** OpenAL's queue rules, with the playing done by {@link #consume}. */
  private static final class FakeDevice implements AudioDevice {

    boolean streaming = true;
    int lastSource; // the source the latest play started
    private int next;
    private final Map<Integer, Integer> bufferBytes = new HashMap<>();
    private final Map<Integer, Source> sources = new HashMap<>();
    private final List<Integer> streamBuffers = new ArrayList<>(); // created empty: a stream's

    private static final class Source {
      final List<Integer> queue = new ArrayList<>();
      int processed;
      boolean playing;
      Integer single;
      float gain;
      long played;
    }

    @Override
    public int createBuffer(byte[] samples, int channels, int bits, int sampleRate) {
      int id = ++this.next;
      this.bufferBytes.put(id, samples.length);
      if (samples.length == 0) {
        this.streamBuffers.add(id);
      }
      return id;
    }

    @Override
    public void deleteBuffer(int buffer) {
      for (Source s : this.sources.values()) {
        if (s.queue.contains(buffer) || Integer.valueOf(buffer).equals(s.single)) {
          throw new IllegalStateException("buffer " + buffer + " deleted while a source holds it");
        }
      }
      this.bufferBytes.remove(buffer);
      this.streamBuffers.remove(Integer.valueOf(buffer));
    }

    @Override
    public int createSource() {
      int id = ++this.next;
      this.sources.put(id, new Source());
      return id;
    }

    @Override
    public void deleteSource(int source) {
      this.sources.remove(source);
    }

    @Override
    public void play(int source, int buffer, float gain, boolean loop) {
      Source s = this.sources.get(source);
      if (s.playing) {
        throw new IllegalStateException("AL_BUFFER on a playing source");
      }
      s.queue.clear();
      s.processed = 0;
      s.single = buffer;
      s.gain = gain;
      s.playing = true;
      this.lastSource = source;
    }

    @Override
    public void stop(int source) {
      Source s = this.sources.get(source);
      s.playing = false;
      s.queue.clear();
      s.processed = 0;
      s.single = null;
    }

    @Override
    public boolean isPlaying(int source) {
      return this.sources.get(source).playing;
    }

    @Override
    public void setGain(int source, float gain) {
      this.sources.get(source).gain = gain;
    }

    @Override
    public void close() {}

    @Override
    public boolean canStream() {
      return this.streaming;
    }

    @Override
    public void fillBuffer(int buffer, byte[] samples, int length, int channels, int bits, int sampleRate) {
      for (Source s : this.sources.values()) {
        if (s.queue.contains(buffer)) {
          throw new IllegalStateException("filling a queued buffer");
        }
      }
      this.bufferBytes.put(buffer, length);
    }

    @Override
    public void queue(int source, int buffer) {
      this.sources.get(source).queue.add(buffer);
    }

    @Override
    public int unqueueProcessed(int source) {
      Source s = this.sources.get(source);
      if (s.processed == 0) {
        return 0;
      }
      s.processed--;
      return s.queue.remove(0);
    }

    @Override
    public void playQueued(int source, float gain) {
      this.lastSource = source;
      Source s = this.sources.get(source);
      s.gain = gain;
      s.playing = s.queue.size() > s.processed;
    }

    /** Plays {@code buffers} more queued buffers; a source that plays all of them stops. */
    void consume(int source, int buffers) {
      Source s = this.sources.get(source);
      for (int i = 0; i < buffers && s.playing && s.processed < s.queue.size(); i++) {
        s.played += this.bufferBytes.get(s.queue.get(s.processed));
        s.processed++;
      }
      if (s.processed == s.queue.size()) {
        s.playing = false;
      }
    }

    long played(int source) {
      return this.sources.get(source).played;
    }

    float gain(int source) {
      return this.sources.get(source).gain;
    }

    int staticBytes(int source) {
      return this.bufferBytes.get(this.sources.get(source).single);
    }

    int liveStreamBuffers() {
      return this.streamBuffers.size();
    }
  }
}
