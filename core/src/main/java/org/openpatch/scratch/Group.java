package org.openpatch.scratch;

import java.util.ArrayList;
import java.util.List;

/**
 * Sprites, texts and smaller groups that belong together, such as a button made of a panel, an
 * icon and a label, or a card with its title: they move, show, hide and leave the stage together,
 * and keep where they are from each other.
 *
 * <pre>{@code
 * Group card = new Group();
 * card.add(new Sprite("card", "panel.png"));
 * card.add(new Text("Fire", 0, 20, 0));
 * card.add(new Sprite("icon", "flame.png"), 0, -10); // 10 below the group's position
 * stage.add(card);
 * card.setPosition(100, 50); // everything moves along
 * card.hide();
 * }</pre>
 *
 * <p>A group has a position of its own, (0, 0) when it is made. What is added with an offset is
 * placed that far from it; what is added without one stays where it is. Members can still move
 * on their own: moving the group moves each of them by as much as the group moved.
 */
public class Group {

  private final List<Sprite> sprites = new ArrayList<>();
  private final List<Text> texts = new ArrayList<>();
  private final List<Group> groups = new ArrayList<>();
  private Stage stage;
  private double x, y;
  private boolean visible = true;

  /** An empty group at (0, 0). */
  public Group() {}

  /**
   * An empty group at a position.
   *
   * @param x its x
   * @param y its y
   */
  public Group(double x, double y) {
    this.x = x;
    this.y = y;
  }

  /**
   * Adds a sprite where it is. If the group is on a stage, the sprite goes onto it too.
   *
   * @param sprite the sprite
   *
   * @example.files GroupAdd.java
   */
  public void add(Sprite sprite) {
    if (!this.sprites.contains(sprite)) {
      this.sprites.add(sprite);
      if (this.stage != null) {
        this.stage.add(sprite);
      }
      if (!this.visible) {
        sprite.hide();
      }
    }
  }

  /**
   * Adds a sprite at an offset from the group's position.
   *
   * @param sprite the sprite
   * @param dx how far right of the group's position
   * @param dy how far above it
   *
   * @example.files GroupAdd.java
   */
  public void add(Sprite sprite, double dx, double dy) {
    sprite.setPosition(this.x + dx, this.y + dy);
    this.add(sprite);
  }

  /**
   * Adds a text where it is.
   *
   * @param text the text
   *
   * @example.files GroupAdd.java
   */
  public void add(Text text) {
    if (!this.texts.contains(text)) {
      this.texts.add(text);
      if (this.stage != null) {
        this.stage.add(text);
      }
      if (!this.visible) {
        text.hide();
      }
    }
  }

  /**
   * Adds a text at an offset from the group's position.
   *
   * @param text the text
   * @param dx how far right of the group's position
   * @param dy how far above it
   *
   * @example.files GroupAdd.java
   */
  public void add(Text text, double dx, double dy) {
    text.setPosition(this.x + dx, this.y + dy);
    this.add(text);
  }

  /**
   * Adds a smaller group where it is.
   *
   * @param group the group
   */
  public void add(Group group) {
    if (group != this && !this.groups.contains(group)) {
      this.groups.add(group);
      if (this.stage != null) {
        this.stage.add(group);
      }
      if (!this.visible) {
        group.hide();
      }
    }
  }

  /**
   * Takes a sprite out of the group and off the stage.
   *
   * @param sprite the sprite
   */
  public void remove(Sprite sprite) {
    if (this.sprites.remove(sprite)) {
      sprite.remove();
    }
  }

  /**
   * Takes a text out of the group and off the stage.
   *
   * @param text the text
   */
  public void remove(Text text) {
    if (this.texts.remove(text)) {
      text.remove();
    }
  }

  /**
   * Takes the group and everything in it off its stage. It can be added again.
   *
   * @example.files GroupAdd.java
   */
  public void remove() {
    Stage stage = this.stage;
    if (stage != null) {
      stage.remove(this);
    }
  }

  /** Called by the stage: puts every member on it, or takes every member off it (null). */
  void setStage(Stage stage) {
    Stage old = this.stage;
    this.stage = stage;
    for (Sprite s : this.sprites) {
      if (stage != null) {
        stage.add(s);
      } else if (old != null) {
        old.remove(s);
      }
    }
    for (Text t : this.texts) {
      if (stage != null) {
        stage.add(t);
      } else if (old != null) {
        old.remove(t);
      }
    }
    for (Group g : this.groups) {
      g.setStage(stage);
    }
  }

  /** @return the stage the group is on, or null */
  public Stage getStage() {
    return this.stage;
  }

  /** @return the group's sprites, its smaller groups' not included */
  public List<Sprite> getSprites() {
    return List.copyOf(this.sprites);
  }

  /** @return the group's texts, its smaller groups' not included */
  public List<Text> getTexts() {
    return List.copyOf(this.texts);
  }

  /**
   * Moves the group: every member moves by as much.
   *
   * @param x the new x
   * @param y the new y
   *
   * @example.files GroupAdd.java
   */
  public void setPosition(double x, double y) {
    this.changePosition(x - this.x, y - this.y);
  }

  /**
   * @param dx how far to move right
   * @param dy how far to move up
   */
  public void changePosition(double dx, double dy) {
    this.x += dx;
    this.y += dy;
    for (Sprite s : this.sprites) {
      s.setPosition(s.getX() + dx, s.getY() + dy);
    }
    for (Text t : this.texts) {
      t.setPosition(t.getX() + dx, t.getY() + dy);
    }
    for (Group g : this.groups) {
      g.changePosition(dx, dy);
    }
  }

  /** @param x the new x */
  public void setX(double x) {
    this.setPosition(x, this.y);
  }

  /** @param y the new y */
  public void setY(double y) {
    this.setPosition(this.x, y);
  }

  /** @return the group's x */
  public double getX() {
    return this.x;
  }

  /** @return the group's y */
  public double getY() {
    return this.y;
  }

  /**
   * Shows every member.
   *
   * @example.files GroupAdd.java
   */
  public void show() {
    this.visible = true;
    this.sprites.forEach(Sprite::show);
    this.texts.forEach(Text::show);
    this.groups.forEach(Group::show);
  }

  /**
   * Hides every member.
   *
   * @example.files GroupAdd.java
   */
  public void hide() {
    this.visible = false;
    this.sprites.forEach(Sprite::hide);
    this.texts.forEach(Text::hide);
    this.groups.forEach(Group::hide);
  }

  /** @return whether the group is shown */
  public boolean isVisible() {
    return this.visible;
  }

  /**
   * Puts every member on a layer, keeping their order.
   *
   * @param layer the layer
   */
  public void setLayer(Layer layer) {
    this.sprites.forEach(s -> s.setLayer(layer));
    this.texts.forEach(t -> t.setLayer(layer));
    this.groups.forEach(g -> g.setLayer(layer));
  }

  /** Brings every member to the front of its layer, keeping their order. */
  public void goToFrontLayer() {
    this.sprites.forEach(Sprite::goToFrontLayer);
    this.texts.forEach(Text::goToFrontLayer);
    this.groups.forEach(Group::goToFrontLayer);
  }

  /**
   * @param x stage x
   * @param y stage y
   * @return whether a visible sprite of the group (or of a smaller group) is at the point
   */
  public boolean contains(double x, double y) {
    for (Sprite s : this.sprites) {
      if (s.isVisible() && s.getStage() != null) {
        Shape hitbox = s.getHitbox();
        if (hitbox != null && hitbox.contains(x, y)) {
          return true;
        }
      }
    }
    for (Group g : this.groups) {
      if (g.contains(x, y)) {
        return true;
      }
    }
    return false;
  }
}
