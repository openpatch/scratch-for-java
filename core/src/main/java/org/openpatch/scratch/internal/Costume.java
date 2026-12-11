package org.openpatch.scratch.internal;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.openpatch.scratch.internal.image.Image;

/**
 * A named costume or backdrop. Its image is shared with clones and never changed.
 *
 * @param name the name learners switch to
 * @param image the pixels
 * @param density image pixels per costume pixel: 1, or N for a file named {@code name@Nx.png}.
 *     A costume's size, rotation centre, nine-slice insets, hitbox and cut-out regions are in
 *     costume pixels; the renderer draws the image's own, finer pixels, so a {@code @2x} picture
 *     stays sharp on a screen twice the stage's size.
 */
public record Costume(String name, Image image, double density) {

  private static final Pattern DENSITY = Pattern.compile("@(\\d+(?:\\.\\d+)?)x\\.[A-Za-z0-9]+$");

  public Costume(String name, Image image) {
    this(name, image, 1);
  }

  public Costume {
    if (!(density > 0)) {
      density = 1;
    }
  }

  /**
   * The density a file's name declares: {@code hero@2x.png} has 2 image pixels per costume pixel,
   * {@code hero.png} 1. The suffix comes right before the extension, as on the web and in iOS.
   */
  public static double densityOf(String path) {
    Matcher m = DENSITY.matcher(path);
    return m.find() ? Double.parseDouble(m.group(1)) : 1;
  }

  /** The costume's width in costume pixels. */
  public double width() {
    return this.image.getWidth() / this.density;
  }

  /** The costume's height in costume pixels. */
  public double height() {
    return this.image.getHeight() / this.density;
  }

  /**
   * The default hitbox: the rectangle around the painted pixels (alpha above 0), as a ring in
   * costume pixels (origin top left, y down). Costumes are often drawn into a larger canvas, and
   * touching that empty space looks like a bug. A costume without any painted pixel gets its full
   * rectangle.
   */
  public double[] outline() {
    return ContentBounds.of(this.image);
  }
}
