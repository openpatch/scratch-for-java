package org.openpatch.scratch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.openpatch.scratch.internal.Costume;
import org.openpatch.scratch.internal.image.Image;

/**
 * A sprite with rotation style LEFT_RIGHT is drawn mirrored when it faces left,
 * so its hitbox has to be mirrored with it: otherwise a costume whose painted
 * part is not in the middle of its canvas collides with empty space.
 */
class HitboxMirrorTest {

  private static final double DELTA = 1e-6;

  /**
   * A sprite wearing a 10 x 4 costume of which only the two leftmost columns are
   * painted, standing at the origin.
   */
  private static Sprite spritePaintedOnTheLeft() throws Exception {
    int[] pixels = new int[40];
    for (int y = 0; y < 4; y++) {
      pixels[y * 10] = 0xff000000;
      pixels[y * 10 + 1] = 0xff000000;
    }
    Image picture = new Image(10, 4, pixels);

    Sprite sprite = new Sprite();
    Field costumes = Sprite.class.getDeclaredField("costumes");
    costumes.setAccessible(true);
    @SuppressWarnings("unchecked")
    List<Costume> list = (List<Costume>) costumes.get(sprite);
    list.add(new Costume("left", picture));
    sprite.setRotationStyle(RotationStyle.LEFT_RIGHT);
    return sprite;
  }

  @Test
  void facingRightTheHitboxCoversThePaintedColumns() throws Exception {
    Sprite sprite = spritePaintedOnTheLeft();

    Bounds bounds = sprite.getHitbox().getBounds();
    assertEquals(-5, bounds.x(), DELTA);
    assertEquals(2, bounds.width(), DELTA);
  }

  @Test
  void facingLeftTheHitboxIsMirroredLikeTheCostume() throws Exception {
    Sprite sprite = spritePaintedOnTheLeft();
    sprite.setDirection(-90);

    Bounds bounds = sprite.getHitbox().getBounds();
    assertEquals(3, bounds.x(), DELTA);
    assertEquals(2, bounds.width(), DELTA);
  }

  @Test
  void turningLeftAfterTheHitboxWasAskedForMirrorsIt() throws Exception {
    Sprite sprite = spritePaintedOnTheLeft();
    sprite.getHitbox();
    sprite.setDirection(-90);

    assertEquals(3, sprite.getHitbox().getBounds().x(), DELTA);
  }

  @Test
  void aHitboxOfYourOwnIsMirroredAsWell() throws Exception {
    Sprite sprite = spritePaintedOnTheLeft();
    // just the painted columns, in the costume's own pixels
    sprite.setHitbox(new Polygon(new double[] {0, 2, 2, 0}, new double[] {0, 0, 4, 4}));
    sprite.setDirection(-90);

    Bounds bounds = sprite.getHitbox().getBounds();
    assertEquals(3, bounds.x(), DELTA);
    assertEquals(2, bounds.width(), DELTA);
  }

  @Test
  void turningAllAroundIsLeftToTheRotation() throws Exception {
    Sprite sprite = spritePaintedOnTheLeft();
    sprite.setRotationStyle(RotationStyle.DONT);
    sprite.setDirection(-90);

    Bounds bounds = sprite.getHitbox().getBounds();
    assertEquals(-5, bounds.x(), DELTA);
  }

  // ---- rotation center ----
  // Hitboxes are in Scratch's coordinates, y up (6.x had Processing's, y down): a costume
  // hanging down from its rotation center lies below the sprite's y.

  @Test
  void theRotationCenterIsThePointAtTheSpritesPosition() throws Exception {
    Sprite sprite = spritePaintedOnTheLeft();
    sprite.setRotationCenter(0, 0); // the top left corner

    Bounds bounds = sprite.getHitbox().getBounds();
    assertEquals(0, bounds.x(), DELTA);
    assertEquals(-4, bounds.y(), DELTA);
    assertEquals(2, bounds.width(), DELTA);
  }

  @Test
  void theRotationCenterGrowsWithTheSprite() throws Exception {
    Sprite sprite = spritePaintedOnTheLeft();
    sprite.setRotationCenter(10, 4); // the bottom right corner
    sprite.setSize(200);

    Bounds bounds = sprite.getHitbox().getBounds();
    assertEquals(-20, bounds.x(), DELTA);
    assertEquals(0, bounds.y(), DELTA);
    assertEquals(4, bounds.width(), DELTA);
  }

  @Test
  void aSpriteFacingLeftIsMirroredAboutItsRotationCenter() throws Exception {
    Sprite sprite = spritePaintedOnTheLeft();
    sprite.setRotationCenter(0, 0);
    sprite.setDirection(-90);

    Bounds bounds = sprite.getHitbox().getBounds();
    assertEquals(-2, bounds.x(), DELTA);
    assertEquals(2, bounds.width(), DELTA);
  }

  @Test
  void aHitboxOfYourOwnFollowsTheRotationCenter() throws Exception {
    Sprite sprite = spritePaintedOnTheLeft();
    sprite.setHitbox(new Polygon(new double[] {0, 2, 2, 0}, new double[] {0, 0, 4, 4}));
    sprite.setRotationCenter(0, 0);

    Bounds bounds = sprite.getHitbox().getBounds();
    assertEquals(0, bounds.x(), DELTA);
    assertEquals(-4, bounds.y(), DELTA);
  }

  @Test
  void aSpriteTurnsAboutItsRotationCenter() throws Exception {
    Sprite sprite = spritePaintedOnTheLeft();
    sprite.setRotationStyle(RotationStyle.ALL_AROUND);
    sprite.setRotationCenter(0, 0);
    sprite.setDirection(180); // a quarter turn clockwise

    // the 2 x 4 painted columns hang down from the corner, now lying to its left
    Bounds bounds = sprite.getHitbox().getBounds();
    assertEquals(-4, bounds.x(), DELTA);
    assertEquals(-2, bounds.y(), DELTA);
    assertEquals(4, bounds.width(), DELTA);
    assertEquals(2, bounds.height(), DELTA);
  }

  /** A 10 x 4 costume painted only in its top left 2 x 2 corner: the back top of a thing pointing right. */
  private static Sprite spritePaintedTopLeft(RotationStyle style) throws Exception {
    int[] pixels = new int[40];
    for (int y = 0; y < 2; y++) {
      pixels[y * 10] = 0xff000000;
      pixels[y * 10 + 1] = 0xff000000;
    }
    Sprite sprite = new Sprite();
    Field costumes = Sprite.class.getDeclaredField("costumes");
    costumes.setAccessible(true);
    @SuppressWarnings("unchecked")
    List<Costume> list = (List<Costume>) costumes.get(sprite);
    list.add(new Costume("corner", new Image(10, 4, pixels)));
    sprite.setRotationStyle(style);
    return sprite;
  }

  @Test
  void theUprightStyleKeepsTheTopUpWhenPointingLeft() throws Exception {
    Sprite upright = spritePaintedTopLeft(RotationStyle.ALL_AROUND_UPRIGHT);
    upright.setDirection(-90);
    Bounds b = upright.getHitbox().getBounds();
    assertEquals(3, b.x(), DELTA, "the back is on the right now");
    assertEquals(0, b.y(), DELTA, "and still on top");

    Sprite turned = spritePaintedTopLeft(RotationStyle.ALL_AROUND);
    turned.setDirection(-90);
    assertEquals(-2, turned.getHitbox().getBounds().y(), DELTA, "all around: upside down");
  }

  @Test
  void theUprightStyleTurnsLikeAllAroundWhenPointingRight() throws Exception {
    for (double direction : new double[] {0, 45, 90, 135, 180}) {
      Sprite upright = spritePaintedTopLeft(RotationStyle.ALL_AROUND_UPRIGHT);
      Sprite around = spritePaintedTopLeft(RotationStyle.ALL_AROUND);
      upright.setDirection(direction);
      around.setDirection(direction);
      assertEquals(around.getHitbox().getBounds(), upright.getHitbox().getBounds());
    }
  }

  @Test
  void theUprightStylePointsWhereItIsTurned() throws Exception {
    // pointing up-left, the costume's right end (its tip) is up and left of the centre
    int[] pixels = new int[40];
    for (int y = 0; y < 4; y++) {
      pixels[y * 10 + 9] = 0xff000000;
    }
    Sprite sprite = new Sprite();
    Field costumes = Sprite.class.getDeclaredField("costumes");
    costumes.setAccessible(true);
    @SuppressWarnings("unchecked")
    List<Costume> list = (List<Costume>) costumes.get(sprite);
    list.add(new Costume("tip", new Image(10, 4, pixels)));
    sprite.setRotationStyle(RotationStyle.ALL_AROUND_UPRIGHT);
    sprite.setDirection(-45);
    Bounds b = sprite.getHitbox().getBounds();
    assertEquals(true, b.x() + b.width() / 2 < -2, "left");
    assertEquals(true, b.y() + b.height() / 2 > 2, "up");
  }
}
