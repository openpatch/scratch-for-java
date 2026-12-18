package org.openpatch.scratch;

import java.util.List;

/**
 * How big a text is when it is drawn: its lines as they wrap, the size of the words and of the box
 * around them. All sizes are in stage pixels, the same on every screen. Get one from {@link
 * Text#measure()}, or from {@link Text#measure(String)} to try other words before showing them.
 *
 * @param lines the lines as they wrap, left to right
 * @param width the width of the widest line
 * @param height the height of all lines: {@code lineCount() * lineHeight}
 * @param lineHeight how far one line's baseline is below the one before
 * @param baseline how far the first line's baseline is below the top of the words
 * @param boxWidth the width of the box or bubble around the words; for plain text the width of
 *     the words
 * @param boxHeight the height of the box or bubble; for plain text the height of the words
 * @param padding the space between the box's edge and the words; 0 for plain text
 */
public record TextMetrics(List<String> lines, double width, double height, double lineHeight,
    double baseline, double boxWidth, double boxHeight, double padding) {

  /** @return how many lines the text has */
  public int lineCount() {
    return this.lines.size();
  }

  /**
   * @param width the room there is
   * @param height the room there is
   * @return whether the box (for plain text: the words) fits into that room
   */
  public boolean fitsIn(double width, double height) {
    return this.boxWidth <= width && this.boxHeight <= height;
  }
}
