package org.openpatch.scratch.internal.platform;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.stb.STBVorbisInfo;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/**
 * scratch-desktop's {@code StbVorbisStream} for the core's tests (desktop cannot be a test
 * dependency): an Ogg Vorbis file decoded a piece at a time with stb_vorbis.
 */
final class TestVorbisStream implements Platform.VorbisStream {

  private final ByteBuffer encoded; // stb_vorbis reads from it until close
  private final long decoder;
  private final int channels;
  private final int sampleRate;
  private final double seconds;
  private ShortBuffer samples; // reused between reads
  private boolean closed;

  private TestVorbisStream(ByteBuffer encoded, long decoder, int channels, int sampleRate, double seconds) {
    this.encoded = encoded;
    this.decoder = decoder;
    this.channels = channels;
    this.sampleRate = sampleRate;
    this.seconds = seconds;
  }

  static TestVorbisStream open(byte[] file, String name) throws IOException {
    ByteBuffer encoded = MemoryUtil.memAlloc(Math.max(1, file.length)).put(file).flip();
    long decoder;
    try (MemoryStack stack = MemoryStack.stackPush()) {
      IntBuffer error = stack.mallocInt(1);
      decoder = STBVorbis.stb_vorbis_open_memory(encoded, error, null);
      if (decoder == 0) {
        MemoryUtil.memFree(encoded);
        throw new IOException("stb_vorbis could not open " + name + " (error " + error.get(0) + ")");
      }
      STBVorbisInfo info = STBVorbisInfo.malloc(stack);
      STBVorbis.stb_vorbis_get_info(decoder, info);
      double seconds = STBVorbis.stb_vorbis_stream_length_in_seconds(decoder);
      return new TestVorbisStream(encoded, decoder, info.channels(), info.sample_rate(), seconds);
    }
  }

  @Override
  public int channels() {
    return this.channels;
  }

  @Override
  public int sampleRate() {
    return this.sampleRate;
  }

  @Override
  public double seconds() {
    return this.seconds;
  }

  @Override
  public int read(byte[] out, int offset, int length) {
    if (this.closed) {
      return 0;
    }
    int frames = length / (2 * this.channels);
    if (frames == 0) {
      return 0;
    }
    if (this.samples == null || this.samples.capacity() < frames * this.channels) {
      if (this.samples != null) {
        MemoryUtil.memFree(this.samples);
      }
      this.samples = MemoryUtil.memAllocShort(frames * this.channels);
    }
    int written = 0; // frames
    while (written < frames) {
      this.samples.clear().limit(frames * this.channels).position(written * this.channels);
      int got = STBVorbis.stb_vorbis_get_samples_short_interleaved(this.decoder, this.channels, this.samples);
      if (got == 0) {
        break; // the end
      }
      written += got;
    }
    int count = written * this.channels;
    for (int i = 0; i < count; i++) {
      short sample = this.samples.get(i);
      out[offset + 2 * i] = (byte) sample; // little-endian: the low byte first
      out[offset + 2 * i + 1] = (byte) (sample >> 8);
    }
    return count * 2;
  }

  @Override
  public void rewind() {
    if (!this.closed) {
      STBVorbis.stb_vorbis_seek_start(this.decoder);
    }
  }

  @Override
  public void close() {
    if (this.closed) {
      return;
    }
    this.closed = true;
    STBVorbis.stb_vorbis_close(this.decoder);
    MemoryUtil.memFree(this.encoded);
    if (this.samples != null) {
      MemoryUtil.memFree(this.samples);
    }
  }
}
