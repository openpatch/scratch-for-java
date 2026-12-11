package org.openpatch.scratch;

/**
 * The RotationStyle enum represents the different rotation styles that a sprite can have in
 * Scratch.
 */
public enum RotationStyle {
  /** Sprite can only face left or right */
  LEFT_RIGHT,
  /** Sprite does not rotate at all */
  DONT,
  /** Sprite can rotate in all 360 degrees */
  ALL_AROUND,
  /**
   * Sprite rotates in all 360 degrees but never shows upside down: pointing left (a direction
   * over 180), its costume is mirrored top to bottom. For things that aim, such as a weapon or a
   * tool held by a character, drawn pointing right.
   */
  ALL_AROUND_UPRIGHT
}
