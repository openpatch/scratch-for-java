package org.openpatch.scratch;

import org.openpatch.scratch.internal.Game;
import org.openpatch.scratch.internal.OpenSimplex2S;

/**
 * The Random class provides various methods for generating random values and noise. It includes
 * methods for generating Open Simplex noise, random vectors, random coordinates, and random numbers
 * within specified ranges.
 *
 * <p>Methods in this class are static and can be accessed directly without creating an instance of
 * the class.
 *
 * <p>Example usage:
 *
 * <pre>{@code
 * double noiseValue = Random.noise(10.0);
 * Vector2 randomVector = Random.randomVector2();
 * double randomX = Random.randomX();
 * double randomY = Random.randomY();
 * Vector2 randomPosition = Random.randomPosition();
 * double randomDouble = Random.random();
 * int randomInt = Random.randomInt(100);
 * double randomDoubleInRange = Random.random(5.0, 10.0);
 * }</pre>
 *
 * <p>Note: The noise methods use Open Simplex noise, and the random methods use java.util.Random.
 *
 * @see java.util.Random
 * @see OpenSimplex2S
 *
 * @example.files RandomAll.java
 * @level advanced
 */
public class Random {
  private static java.util.Random internalRandom;
  private static long noiseSeed = 1L;

  private Random() {}

  /**
   * Returns the Open Simplex noise value at specified coordinates
   *
   * @param x x-coordinate
   * @return the noise value between 0 and 1
   *
   * @example.files RandomNoise.java
   */
  public static double noise(double x) {
    return OpenSimplex2S.noise2(noiseSeed, x, x);
  }

  /**
   * Returns the Open Simplex noise value at specified coordinates
   *
   * @param x x-coordinate
   * @param y y-coordinate
   * @return the noise value
   *
   * @example.files RandomNoise.java
   */
  public static double noise(double x, double y) {
    return OpenSimplex2S.noise2(noiseSeed, x, y);
  }

  /**
   * Returns the Open Simplex noise value at specified coordinates
   *
   * @param x x-coordinate
   * @param y y-coordinate
   * @param z z-coordinate
   * @return the noise value
   *
   * @example.files RandomNoise.java
   */
  public static double noise(double x, double y, double z) {
    return OpenSimplex2S.noise3_ImproveXY(noiseSeed, x, y, z);
  }

  /**
   * Sets the seed for the noise method.
   *
   * @param noiseSeed the seed
   *
   * @example.files RandomNoiseSeed.java
   */
  public static void noiseSeed(long noiseSeed) {
    Random.noiseSeed = noiseSeed;
  }

  /**
   * Returns a random unit vector
   *
   * @return a random unit vector
   *
   * @example.files RandomRandomVector2.java
   */
  public static Vector2 randomVector2() {
    return new Vector2(random(), random()).unitVector();
  }

  /**
   * Return a random x coordinate with respect to the width of the window.
   *
   * @return a random x coordinate
   *
   * @example.files RandomRandomX.java
   */
  public static double randomX() {
    return Random.random(
        -Game.current().getWidth() / 2.0, Game.current().getWidth() / 2.0);
  }

  /**
   * Return a random y coordinate with respect to the width of the window.
   *
   * @return a random y coordinate
   *
   * @example.files RandomRandomY.java
   */
  public static double randomY() {
    return Random.random(
        -Game.current().getHeight() / 2.0,
        Game.current().getHeight() / 2.0);
  }

  /**
   * Returns a random position with respect to the width of the window.
   *
   * @return a random position vector
   *
   * @example.files RandomRandomPosition.java
   */
  public static Vector2 randomPosition() {
    return new Vector2(randomX(), randomY());
  }

  /**
   * Returns a random double between 0 and 1.
   *
   * @return a random double
   *
   * @example.files RandomRandom.java
   */
  public static double random() {
    return getRandom().nextDouble();
  }

  /**
   * Returns a random integer between 0 and max.
   *
   * @param max the maximum integer
   * @return a random integer
   *
   * @example.files RandomRandomInt.java
   */
  public static int randomInt(int max) {
    return getRandom().nextInt(max + 1);
  }

  /**
   * Returns a random double between 0 and max.
   *
   * @param max the maximum double
   * @return a random double
   *
   * @example.files RandomRandom.java
   */
  public static double random(double max) {
    return getRandom().nextDouble() * max;
  }

  /**
   * Returns a random integer between min and max.
   *
   * @param min the minimum integer
   * @param max the maximum integer
   * @return a random integer
   *
   * @scratchblock (pick random (min) to (max))
   */
  public static int randomInt(int min, int max) {
    max += 1;
    return getRandom().nextInt(max - min) + min;
  }

  /**
   * Returns a random double between min and max.
   *
   * @param min the minimum double
   * @param max the maximum double
   * @return a random double
   *
   * @scratchblock (pick random (min) to (max))
   */
  public static double random(double min, double max) {
    return getRandom().nextDouble() * (max - min) + min;
  }

  private static java.util.Random getRandom() {
    if (internalRandom == null) {
      internalRandom = new java.util.Random();
    }
    return internalRandom;
  }

  /**
   * Sets the seed for the random method.
   *
   * @param seed the seed
   *
   * @example.files RandomRandomSeed.java
   */
  public static void randomSeed(long seed) {
    getRandom().setSeed(seed);
  }
}
