package org.openpatch.scratch.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import org.openpatch.scratch.MouseCode;
import org.openpatch.scratch.Stage;
import org.openpatch.scratch.actions.Actions;
import org.openpatch.scratch.extension.ExtensionContext.MouseEvent;

/**
 * The focus of one stage's widgets, moved once per tick (game thread) by the {@code ui_*}
 * actions and the mouse. Navigation is spatial: up, down, left and right go to the nearest
 * widget in that direction, wrapping around at the edge; held, they repeat.
 */
final class Focus {

  /** Held this many ticks, a direction repeats ... */
  static final int REPEAT_AFTER = 24;
  /** ... every this many ticks. */
  static final int REPEAT_EVERY = 6;

  private static final Map<Stage, Focus> BY_STAGE = Collections.synchronizedMap(new WeakHashMap<>());
  private static final String[] DIRECTIONS = {"ui_up", "ui_down", "ui_left", "ui_right"};
  private static final int[][] VECTORS = {{0, 1}, {0, -1}, {-1, 0}, {1, 0}};

  private Widget focused;
  private boolean visible; // keyboard or controller in use: the ring shows
  private Widget dragging;
  private final int[] held = new int[DIRECTIONS.length];
  private boolean acceptHeld;

  static Focus of(Stage stage) {
    return BY_STAGE.computeIfAbsent(stage, s -> new Focus());
  }

  Widget focused() {
    return this.focused;
  }

  boolean isVisible() {
    return this.visible;
  }

  void focus(Widget widget) {
    this.focused = widget;
  }

  /**
   * One tick on the stage on screen: labels, mouse, then the actions.
   *
   * @param mice the mouse events since the last tick
   * @param learner runs learner code (whenPressed, whenChanged) as learner code
   */
  void update(Stage stage, List<MouseEvent> mice, Consumer<Runnable> learner) {
    List<Widget> usable = new ArrayList<>();
    for (Widget widget : Widget.all()) {
      if (widget.getStage() == stage) {
        widget.syncLabel(stage);
        if (widget.focusWhenAdded) {
          widget.focusWhenAdded = false;
          this.focused = widget;
        }
        if (widget.isVisible() && widget.isEnabled()) {
          usable.add(widget);
        }
      } else if (widget.labelStage() == stage) {
        widget.dropLabel(stage); // removed from this stage
      }
    }
    if (this.focused != null && !usable.contains(this.focused)) {
      this.focused = null;
    }
    if (this.dragging != null && !usable.contains(this.dragging)) {
      this.dragging = null;
    }

    for (MouseEvent event : mice) {
      Widget under = at(usable, event.x(), event.y());
      switch (event.kind()) {
        case MOVE -> {
          if (this.dragging != null) {
            Widget target = this.dragging;
            learner.accept(() -> target.dragTo(event.x()));
          } else if (under != null && (this.focused == null || !this.focused.holdsKeyboard())) {
            this.focused = under; // pointing moves the focus, but not away from a field typed into
            this.visible = false;
          }
        }
        case PRESS -> {
          if (this.focused != null && this.focused != under && event.button() == MouseCode.LEFT) {
            Widget left = this.focused;
            learner.accept(left::pressedElsewhere);
          }
          if (under != null && event.button() == MouseCode.LEFT) {
            this.focused = under;
            this.visible = false;
            this.dragging = under instanceof Slider ? under : null;
            learner.accept(() -> under.pressAt(event.x()));
          }
        }
        case RELEASE -> {
          if (this.dragging != null && event.button() == MouseCode.LEFT) {
            Widget target = this.dragging;
            learner.accept(target::released);
          }
          this.dragging = null;
        }
        default -> { }
      }
    }

    // a text field being typed into keeps the keys: WASD, Space and Enter are letters there
    if (this.focused != null && this.focused.holdsKeyboard()) {
      java.util.Arrays.fill(this.held, 1);
      this.acceptHeld = true;
      return;
    }
    for (int d = 0; d < DIRECTIONS.length; d++) {
      if (!Actions.isPressed(DIRECTIONS[d])) {
        this.held[d] = 0;
        continue;
      }
      int ticks = ++this.held[d];
      boolean fires = ticks == 1 || ticks > REPEAT_AFTER && (ticks - REPEAT_AFTER) % REPEAT_EVERY == 0;
      if (!fires || usable.isEmpty()) {
        continue;
      }
      this.visible = true;
      if (this.focused == null) {
        this.focused = first(usable);
        continue;
      }
      int[] v = VECTORS[d];
      if (v[0] != 0) {
        Widget target = this.focused;
        boolean[] used = {false};
        learner.accept(() -> used[0] = target.step(v[0]));
        if (used[0]) {
          continue;
        }
      }
      Widget next = nearest(usable, this.focused, v[0], v[1]);
      if (next != null) {
        this.focused = next;
      }
    }

    boolean accept = Actions.isPressed("ui_accept");
    if (accept && !this.acceptHeld && !usable.isEmpty()) {
      this.visible = true;
      if (this.focused == null) {
        this.focused = first(usable);
      } else {
        Widget target = this.focused;
        learner.accept(target::accept);
      }
    }
    this.acceptHeld = accept;
  }

  static Widget at(List<Widget> widgets, double x, double y) {
    Widget hit = null;
    for (Widget widget : widgets) {
      if (widget.contains(x, y)) {
        hit = widget; // the later one: added later, drawn in front
      }
    }
    return hit;
  }

  /** The top one, the left one of those. */
  static Widget first(List<Widget> widgets) {
    Widget best = null;
    for (Widget w : widgets) {
      if (best == null || w.getY() > best.getY() + 1
          || Math.abs(w.getY() - best.getY()) <= 1 && w.getX() < best.getX()) {
        best = w;
      }
    }
    return best;
  }

  /**
   * The nearest widget in direction (dx, dy): ahead counts once, off to the side twice. With none
   * ahead it wraps around to the farthest one behind, nearest to the line.
   */
  static Widget nearest(List<Widget> widgets, Widget from, int dx, int dy) {
    Widget best = null;
    double bestScore = Double.MAX_VALUE;
    Widget wrap = null;
    double wrapScore = Double.MAX_VALUE;
    for (Widget w : widgets) {
      if (w == from) {
        continue;
      }
      double ax = w.getX() - from.getX(), ay = w.getY() - from.getY();
      double ahead = ax * dx + ay * dy;
      double side = Math.abs(ax * dy - ay * dx);
      if (ahead > 1) {
        double score = ahead + 2 * side;
        if (score < bestScore) {
          bestScore = score;
          best = w;
        }
      } else if (ahead < -1) {
        double score = ahead + 2 * side; // the farthest behind: most negative
        if (score < wrapScore) {
          wrapScore = score;
          wrap = w;
        }
      }
    }
    return best != null ? best : wrap;
  }
}
