package org.openpatch.scratch.internal.audio;

import java.io.IOException;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import org.openpatch.scratch.internal.platform.AudioDevice;
import org.openpatch.scratch.internal.platform.Platform;

/**
 * The one sound output of the process (the platform's {@link AudioDevice}): every sound uploads
 * once into a buffer and plays on a pool of sources, so the same sound can ring out many times at
 * once. A streamed sound ({@link SoundData#isStreamed()}) plays on a pool source too, from a short
 * queue of buffers that {@link #update} refills while it plays; a thread of the engine's calls it
 * while anything streams or fades.
 *
 * <p>Every sound belongs to one of two groups with a volume each: sounds (what sprites and stages
 * play) and music ({@code Window.playMusic}). A source's gain is its own volume times its group's.
 */
public final class AudioEngine {

  private static final int POOL = 32;
  /** Buffers per stream: four of a quarter second each, so a second of sound is always queued. */
  private static final int STREAM_BUFFERS = 4;
  private static final double STREAM_BUFFER_SECONDS = 0.25;
  private static final long PUMP_MILLIS = 10;

  private static AudioEngine instance;

  private final boolean silent;
  private final AudioDevice device;
  private final int[] sources = new int[POOL];
  private final long[] started = new long[POOL]; // when each source last started
  private final double[] volumes = new double[POOL]; // the per-sound gain, the group's volume on top
  private final boolean[] music = new boolean[POOL]; // in the music group, else the sound group
  private final int[] handles = new int[POOL]; // the live handle of each source, 0 when none
  private final Stream[] streams = new Stream[POOL]; // what a streaming source plays, else null
  private final Fade[] fades = new Fade[POOL]; // a volume change in progress, else null
  private final Map<SoundData, Integer> buffers = new IdentityHashMap<>(); // identity: a sound uploads once
  private final Map<SoundData, SoundData> wholes = new IdentityHashMap<>(); // streamed sounds decoded whole
  private final Map<Integer, Integer> slots = new HashMap<>(); // handle -> pool slot
  private double soundVolume = 1.0;
  private double musicVolume = 1.0;
  private boolean closed;
  private int nextHandle;
  private Thread pump;
  /** Whether a thread of the engine's calls {@link #update}; tests call it themselves. */
  boolean pumping = true;

  /**
   * The one engine of the process, created on first use. On a machine without an audio device the
   * engine is silent: every method does nothing or returns a default, and never throws.
   */
  public static synchronized AudioEngine get() {
    if (AudioEngine.instance == null) {
      AudioDevice device;
      try {
        device = Platform.get().openAudio();
      } catch (Throwable t) {
        // a machine that cannot open a device must not take the library down: go silent instead
        device = null;
      }
      AudioEngine.instance = new AudioEngine(device);
    }
    return AudioEngine.instance;
  }

  /** An engine on {@code device}, silent for null; tests build their own. */
  AudioEngine(AudioDevice device) {
    this.device = device;
    this.silent = device == null;
    if (this.silent) {
      // the one and only reaction to a machine without audio: stay silent, never throw
      System.err.println("Scratch for Java: no audio device, sounds stay silent.");
    }
  }

  /**
   * Uploads {@code data} and returns the buffer id, 0 on a silent engine. The same sound data
   * uploads once, whatever it is asked for. A streamed sound is decoded whole for it.
   */
  public synchronized int buffer(SoundData data) {
    if (this.silent || this.closed || data == null) {
      return 0;
    }
    Integer cached = this.buffers.get(data);
    if (cached != null) {
      return cached;
    }
    SoundData whole = this.whole(data);
    if (whole == null) {
      return 0;
    }
    // 8-bit is unsigned and 16-bit signed little-endian in WAV and on every device: as is
    int buffer = this.device.createBuffer(whole.pcm(), whole.channels(), whole.bits(), whole.sampleRate());
    this.buffers.put(data, buffer);
    return buffer;
  }

  /**
   * Plays a sound on a free source, or the one that started longest ago. A streamed sound streams
   * where the device can, else it is decoded whole once. The returned handle stays valid until its
   * source is reused or stopped; a silent engine returns 0.
   *
   * @param volume the sound's own volume, 0..1
   * @param loop whether it starts over at its end
   * @param music whether it is in the music group (else the sound group)
   */
  public synchronized int play(SoundData data, double volume, boolean loop, boolean music) {
    if (this.silent || this.closed || data == null) {
      return 0;
    }
    boolean stream = data.isStreamed() && this.device.canStream();
    int buffer = stream ? 0 : this.buffer(data);
    if (!stream && buffer == 0) {
      return 0;
    }
    this.createPool();
    int pick = 0;
    for (int i = 0; i < POOL; i++) {
      if (!this.isBusy(i)) {
        pick = i; // a free source is always better than stealing one
        break;
      }
      if (this.started[i] < this.started[pick]) {
        pick = i; // all busy: steal the one that started longest ago
      }
    }
    this.release(pick); // a reused source ends the old handle and keeps no settings
    int handle = ++this.nextHandle;
    this.handles[pick] = handle;
    this.slots.put(handle, pick);
    this.volumes[pick] = clamp(volume);
    this.music[pick] = music;
    this.started[pick] = System.nanoTime();
    if (stream) {
      try {
        this.streams[pick] = new Stream(this.sources[pick], data.openStream(), loop, this.gain(pick));
      } catch (IOException | RuntimeException e) {
        System.err.println("Scratch for Java: could not play " + e.getMessage());
        this.release(pick);
        return 0;
      }
      this.startPump();
    } else {
      this.device.play(this.sources[pick], buffer, (float) this.gain(pick), loop);
    }
    return handle;
  }

  /** Stops the sound behind {@code handle}, if it still plays. */
  public synchronized void stop(int handle) {
    Integer slot = this.slots.get(handle);
    if (slot == null || this.silent || this.closed) {
      return;
    }
    this.release(slot);
  }

  /** Whether the sound behind {@code handle} still plays; a reused or stopped handle does not. */
  public synchronized boolean isPlaying(int handle) {
    Integer slot = this.slots.get(handle);
    if (slot == null || this.silent || this.closed) {
      return false;
    }
    return this.isBusy(slot);
  }

  /** Sets the volume of the sound behind {@code handle}, 0..1, ending a fade; its group's on top. */
  public synchronized void setVolume(int handle, double volume) {
    Integer slot = this.slots.get(handle);
    if (slot == null || this.silent || this.closed) {
      return;
    }
    this.fades[slot] = null;
    this.volumes[slot] = clamp(volume);
    this.applyGain(slot);
  }

  /**
   * Changes the volume of the sound behind {@code handle} to {@code volume} over {@code seconds},
   * and stops it there when {@code stop} is set. No time stops or sets it at once.
   */
  public synchronized void fade(int handle, double volume, double seconds, boolean stop) {
    Integer slot = this.slots.get(handle);
    if (slot == null || this.silent || this.closed) {
      return;
    }
    if (!(seconds > 0)) {
      if (stop) {
        this.release(slot);
      } else {
        this.setVolume(handle, volume);
      }
      return;
    }
    long now = System.nanoTime();
    this.fades[slot] = new Fade(this.volumes[slot], clamp(volume), now, now + (long) (seconds * 1e9), stop);
    this.startPump();
  }

  /** Stops every sound, music included, and ends every handle. */
  public synchronized void stopAll() {
    if (this.silent || this.closed) {
      return;
    }
    for (int i = 0; i < POOL; i++) {
      if (this.sources[i] != 0) {
        this.release(i);
      }
    }
  }

  /** Sets the volume of the sound group, 0..1, for the sounds playing now and the ones to come. */
  public synchronized void setSoundVolume(double volume) {
    this.soundVolume = clamp(volume);
    this.applyGains();
  }

  /** The sound group's volume, 0..1. */
  public synchronized double getSoundVolume() {
    return this.soundVolume;
  }

  /** Sets the volume of the music group, 0..1, for the music playing now and to come. */
  public synchronized void setMusicVolume(double volume) {
    this.musicVolume = clamp(volume);
    this.applyGains();
  }

  /** The music group's volume, 0..1. */
  public synchronized double getMusicVolume() {
    return this.musicVolume;
  }

  /** Whether this machine has no audio device and the engine stays silent. */
  public synchronized boolean isSilent() {
    return this.silent;
  }

  /**
   * Refills the queues of streaming sources, restarts one that ran dry, moves fades on and ends
   * streams that played out. The engine's thread calls it every few milliseconds.
   *
   * @param now {@link System#nanoTime()}
   * @return whether anything still streams or fades
   */
  public synchronized boolean update(long now) {
    if (this.silent || this.closed) {
      return false;
    }
    boolean active = false;
    for (int i = 0; i < POOL; i++) {
      Fade fade = this.fades[i];
      if (fade != null) {
        double t = fade.end <= fade.start ? 1 : (now - fade.start) / (double) (fade.end - fade.start);
        t = Math.max(0, Math.min(1, t));
        this.volumes[i] = fade.from + (fade.to - fade.from) * t;
        if (t >= 1) {
          this.fades[i] = null;
          if (fade.stop) {
            this.release(i);
            continue;
          }
        }
        this.applyGain(i);
      }
      Stream stream = this.streams[i];
      if (stream != null) {
        stream.update(this.gain(i));
        if (stream.finished) {
          stream.close();
          this.streams[i] = null; // the handle stays, and no longer plays
        }
      }
      active |= this.fades[i] != null || this.streams[i] != null;
    }
    return active;
  }

  /** Stops and deletes sources and buffers, destroys the context and closes the device. */
  public synchronized void close() {
    if (this.closed) {
      return;
    }
    if (!this.silent) {
      for (int i = 0; i < POOL; i++) {
        if (this.sources[i] != 0) {
          this.release(i);
        }
      }
    }
    this.closed = true;
    if (this.silent) {
      return;
    }
    for (int source : this.sources) {
      if (source != 0) {
        this.device.deleteSource(source);
      }
    }
    for (int buffer : this.buffers.values()) {
      this.device.deleteBuffer(buffer);
    }
    this.device.close();
  }

  // ---- inside ------------------------------------------------------------------------------

  private SoundData whole(SoundData data) {
    if (!data.isStreamed()) {
      return data;
    }
    SoundData whole = this.wholes.get(data);
    if (whole == null) {
      try {
        whole = data.decodedWhole();
      } catch (IOException e) {
        System.err.println("Scratch for Java: could not decode " + e.getMessage());
        return null;
      }
      this.wholes.put(data, whole);
    }
    return whole;
  }

  private boolean isBusy(int slot) {
    if (this.sources[slot] == 0) {
      return false;
    }
    Stream stream = this.streams[slot];
    return stream != null ? !stream.finished : this.device.isPlaying(this.sources[slot]);
  }

  /** Stops a slot's source, ends its handle, stream and fade. */
  private void release(int slot) {
    if (this.handles[slot] != 0) {
      this.slots.remove(this.handles[slot]);
      this.handles[slot] = 0;
    }
    this.fades[slot] = null;
    this.device.stop(this.sources[slot]); // also lets go of a stream's queue
    if (this.streams[slot] != null) {
      this.streams[slot].close();
      this.streams[slot] = null;
    }
  }

  private double gain(int slot) {
    return this.volumes[slot] * (this.music[slot] ? this.musicVolume : this.soundVolume);
  }

  private void applyGain(int slot) {
    if (this.sources[slot] != 0) {
      this.device.setGain(this.sources[slot], (float) this.gain(slot));
    }
  }

  private void applyGains() {
    if (this.silent || this.closed) {
      return;
    }
    for (int i = 0; i < POOL; i++) {
      this.applyGain(i);
    }
  }

  private void createPool() {
    if (this.sources[0] != 0) {
      return;
    }
    for (int i = 0; i < POOL; i++) {
      this.sources[i] = this.device.createSource();
    }
  }

  /** Runs {@link #update} every few milliseconds until nothing streams or fades. */
  private void startPump() {
    if (this.pump != null || !this.pumping) {
      return;
    }
    Thread thread = new Thread(() -> {
      while (true) {
        synchronized (this) {
          if (!this.update(System.nanoTime())) {
            this.pump = null;
            return;
          }
        }
        try {
          Thread.sleep(PUMP_MILLIS);
        } catch (InterruptedException e) {
          synchronized (this) {
            this.pump = null;
          }
          return;
        }
      }
    }, "scratch4j-audio");
    thread.setDaemon(true);
    this.pump = thread;
    thread.start();
  }

  private static double clamp(double volume) {
    return Math.max(0.0, Math.min(1.0, volume));
  }

  private record Fade(double from, double to, long start, long end, boolean stop) {}

  /** A streamed sound on one source: a decoder and the buffers queued on the source. */
  private final class Stream {

    private final int source;
    private final Platform.VorbisStream decoder;
    private final boolean loop;
    private final int[] own = new int[STREAM_BUFFERS];
    private final byte[] chunk; // the piece being queued
    private int queued;
    private boolean ended; // the decoder has nothing more
    boolean finished; // played out

    Stream(int source, Platform.VorbisStream decoder, boolean loop, double gain) {
      this.source = source;
      this.decoder = decoder;
      this.loop = loop;
      int frames = Math.max(1, (int) (decoder.sampleRate() * STREAM_BUFFER_SECONDS));
      this.chunk = new byte[frames * decoder.channels() * 2];
      for (int i = 0; i < STREAM_BUFFERS; i++) {
        this.own[i] = AudioEngine.this.device.createBuffer(new byte[0], decoder.channels(), 16,
            decoder.sampleRate());
        this.refill(this.own[i]);
      }
      if (this.queued == 0) {
        this.finished = true;
        return;
      }
      AudioEngine.this.device.playQueued(source, (float) gain);
    }

    /** Decodes the next piece into {@code buffer} and queues it; nothing at the end. */
    private void refill(int buffer) {
      int length = this.read();
      if (length > 0) {
        AudioDevice device = AudioEngine.this.device;
        device.fillBuffer(buffer, this.chunk, length, this.decoder.channels(), 16, this.decoder.sampleRate());
        device.queue(this.source, buffer);
        this.queued++;
      }
    }

    /** Fills {@link #chunk} as far as it goes, starting over at the end when looping. */
    private int read() {
      int length = 0;
      boolean rewound = false;
      while (!this.ended && length < this.chunk.length) {
        int got = this.decoder.read(this.chunk, length, this.chunk.length - length);
        if (got > 0) {
          length += got;
          rewound = false;
        } else if (this.loop && !rewound) {
          this.decoder.rewind();
          rewound = true; // a second empty read in a row: the file has no samples at all
        } else {
          this.ended = true;
        }
      }
      return length;
    }

    void update(double gain) {
      if (this.finished) {
        return;
      }
      AudioDevice device = AudioEngine.this.device;
      for (int buffer = device.unqueueProcessed(this.source); buffer != 0;
          buffer = device.unqueueProcessed(this.source)) {
        this.queued--;
        this.refill(buffer);
      }
      if (!device.isPlaying(this.source)) {
        if (this.queued > 0) {
          device.playQueued(this.source, (float) gain); // ran dry for a moment (a long hitch): on again
        } else {
          this.finished = true;
        }
      }
    }

    void close() {
      AudioDevice device = AudioEngine.this.device;
      device.stop(this.source); // lets go of the queue, so the buffers can go
      for (int buffer : this.own) {
        if (buffer != 0) {
          device.deleteBuffer(buffer);
        }
      }
      this.decoder.close();
    }
  }
}
