package org.openpatch.scratch.internal.audio;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.openpatch.scratch.internal.image.Images;
import org.openpatch.scratch.internal.platform.Platform;

/**
 * A sound ready for the audio device: decoded to raw PCM, 8- or 16-bit, mono or stereo,
 * little-endian as WAV stores it (8-bit unsigned, 16-bit signed). An Ogg file longer than
 * {@link #STREAM_SECONDS} is <em>streamed</em> instead where the platform can: only the encoded
 * file is kept, and each playback decodes it a piece at a time (a 3-minute song is ~3 MB instead
 * of ~32 MB).
 */
public final class SoundData {

  /** Ogg files longer than this stream instead of being decoded whole. */
  public static final double STREAM_SECONDS = 20;

  private final int channels;
  private final int sampleRate;
  private final int bits;
  private final byte[] pcm; // null when streamed
  private final byte[] encoded; // the Ogg file when streamed, else null
  private final String name;
  private final double seconds;

  private SoundData(int channels, int sampleRate, int bits, byte[] pcm) {
    this.channels = channels;
    this.sampleRate = sampleRate;
    this.bits = bits;
    this.pcm = pcm;
    this.encoded = null;
    this.name = null;
    this.seconds = pcm.length / (channels * sampleRate * (bits / 8.0));
  }

  private SoundData(int channels, int sampleRate, double seconds, byte[] encoded, String name) {
    this.channels = channels;
    this.sampleRate = sampleRate;
    this.bits = 16;
    this.pcm = null;
    this.encoded = encoded;
    this.name = name;
    this.seconds = seconds;
  }

  /** Whether this sound streams: {@link #pcm()} is null, {@link #openStream()} decodes it. */
  public boolean isStreamed() {
    return this.encoded != null;
  }

  /**
   * A new decoder for a streamed sound, from its first sample; each playback has its own.
   *
   * @throws IOException when it cannot be decoded
   */
  public Platform.VorbisStream openStream() throws IOException {
    if (this.encoded == null) {
      throw new IllegalStateException("not a streamed sound");
    }
    return Platform.get().openVorbis(this.encoded, this.name);
  }

  /** An Ogg file as a streamed sound whatever its length (tests: the built-in sounds are short). */
  static SoundData streamed(byte[] ogg, String name) throws IOException {
    try (Platform.VorbisStream probe = Platform.get().openVorbis(ogg, name)) {
      return new SoundData(probe.channels(), probe.sampleRate(), probe.seconds(), ogg, name);
    }
  }

  /** A streamed sound decoded whole, for an audio device that cannot stream; else this. */
  public SoundData decodedWhole() throws IOException {
    return this.encoded == null ? this : decodeOggWhole(this.encoded, this.name);
  }

  /** The channel count: 1 for mono, 2 for stereo. */
  public int channels() {
    return this.channels;
  }

  /** The sample rate in hertz. */
  public int sampleRate() {
    return this.sampleRate;
  }

  /** The bits per sample: 8 (unsigned) or 16 (signed). */
  public int bits() {
    return this.bits;
  }

  /** The decoded PCM, null for a streamed sound. Callers must not modify the returned array. */
  public byte[] pcm() {
    return this.pcm;
  }

  /** How long the sound plays, in seconds. */
  public double seconds() {
    return this.seconds;
  }

  /**
   * Decodes the bytes of a sound file, a PCM WAV or an OGG.
   *
   * @param file the bytes of the whole file
   * @param name the path or label of the sound, used in error messages
   * @throws IOException when the bytes are neither a PCM WAV nor an OGG, or malformed
   */
  public static SoundData decode(byte[] file, String name) throws IOException {
    if (file.length >= 12 && startsWith(file, 0, "RIFF") && startsWith(file, 8, "WAVE")) {
      return decodeWav(file, name);
    }
    if (file.length >= 4 && startsWith(file, 0, "OggS")) {
      return decodeOgg(file, name);
    }
    throw new IOException(name + ": only WAV (PCM) and OGG sounds are supported");
  }

  /**
   * Reads and decodes the sound at {@code path}: a file relative to the working directory, else a
   * resource on the classpath.
   *
   * @throws IllegalArgumentException when there is no such sound or it cannot be decoded
   */
  public static SoundData load(String path) {
    // a built-in sound by name ("click"), as a sprite costume can be a built-in sprite
    if (org.openpatch.scratch.internal.BuiltinAssets.isBuiltinName(path)) {
      String resource = org.openpatch.scratch.internal.BuiltinSounds.get(path);
      if (resource != null) {
        path = resource;
      }
    }
    byte[] bytes = Images.read(path);
    if (bytes == null) {
      throw new IllegalArgumentException("Sound not found: " + path);
    }
    try {
      return decode(bytes, path);
    } catch (IOException e) {
      throw new IllegalArgumentException(e.getMessage(), e);
    }
  }

  private static boolean startsWith(byte[] file, int offset, String magic) {
    for (int i = 0; i < magic.length(); i++) {
      if (file[offset + i] != magic.charAt(i)) {
        return false;
      }
    }
    return true;
  }

  /** RIFF/WAVE by hand: PCM only, the one variant Scratch projects ship. */
  private static SoundData decodeWav(byte[] file, String name) throws IOException {
    ByteBuffer buffer = ByteBuffer.wrap(file).order(ByteOrder.LITTLE_ENDIAN);
    buffer.position(12); // behind "RIFF", the size and "WAVE"
    int formatTag = 0;
    int channels = 0;
    int rate = 0;
    int bits = 0;
    byte[] samples = null;
    while (buffer.remaining() >= 8) {
      int id = buffer.getInt();
      int size = buffer.getInt();
      // chunks are word aligned: an odd body carries a pad byte before the next header
      long end = (long) buffer.position() + (size & 0xFFFFFFFFL) + (size & 1);
      int next = (int) Math.min(end, buffer.limit());
      if (id == 0x20746D66 /* "fmt " */ && size >= 16 && buffer.remaining() >= 16) {
        formatTag = buffer.getShort() & 0xFFFF;
        channels = buffer.getShort() & 0xFFFF;
        rate = buffer.getInt();
        buffer.getInt(); // byte rate, follows from the rest
        buffer.getShort(); // block align
        bits = buffer.getShort() & 0xFFFF;
        if (formatTag == 0xFFFE /* WAVE_FORMAT_EXTENSIBLE */ && size >= 26 && buffer.remaining() >= 10) {
          // the real format tag hides in the sub-format GUID, behind the extra fields
          buffer.getShort(); // cbSize
          buffer.getShort(); // valid bits per sample
          buffer.getInt(); // channel mask
          formatTag = buffer.getShort() & 0xFFFF;
        }
      } else if (id == 0x61746164 /* "data" */) {
        int length = (int) Math.min(size & 0xFFFFFFFFL, buffer.remaining());
        samples = new byte[length];
        buffer.get(samples);
      }
      buffer.position(next); // skips unknown chunks and their pad byte
    }
    if (formatTag != 1 /* PCM */ || (bits != 8 && bits != 16) || (channels != 1 && channels != 2)
        || rate <= 0 || samples == null) {
      throw new IOException(name + " is not an 8- or 16-bit PCM mono/stereo WAV");
    }
    return new SoundData(channels, rate, bits, samples);
  }

  private static SoundData decodeOgg(byte[] file, String name) throws IOException {
    Platform.VorbisStream probe = Platform.get().openVorbis(file, name);
    if (probe != null) {
      try {
        if (probe.seconds() > STREAM_SECONDS && (probe.channels() == 1 || probe.channels() == 2)) {
          return new SoundData(probe.channels(), probe.sampleRate(), probe.seconds(), file, name);
        }
      } finally {
        probe.close();
      }
    }
    return decodeOggWhole(file, name);
  }

  private static SoundData decodeOggWhole(byte[] file, String name) throws IOException {
    Platform.Pcm pcm = Platform.get().decodeVorbis(file, name);
    if (pcm.channels() != 1 && pcm.channels() != 2) {
      throw new IOException(name + ": only mono and stereo sounds are supported");
    }
    return new SoundData(pcm.channels(), pcm.sampleRate(), 16, pcm.samples());
  }
}
