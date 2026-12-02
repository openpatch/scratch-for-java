package org.openpatch.scratch.ui;

import java.util.ArrayList;
import java.util.List;
import org.openpatch.scratch.Stage;
import org.openpatch.scratch.extension.Extension;
import org.openpatch.scratch.extension.ExtensionContext;

/**
 * Registers the ui extension; found through ServiceLoader, learners never see it. Moves the focus
 * of the widgets on the stage on screen once per tick, before {@code run()}, and calls the
 * widgets' learner code through {@code dispatch}, so an exception there stops the game like any
 * learner exception instead of switching the menus off.
 *
 * @ignore-in-docs
 */
public final class UiExtension implements Extension {

  private final List<ExtensionContext.MouseEvent> mice = new ArrayList<>();

  @Override
  public String id() {
    return "ui";
  }

  @Override
  public String name() {
    return "UI";
  }

  @Override
  public String version() {
    return Extension.coreVersion();
  }

  /** First-party extensions are released together with the core. */
  @Override
  public String requires() {
    return Extension.coreVersion();
  }

  @Override
  public void install(ExtensionContext ctx) {
    ctx.onMouse(this.mice::add);
    ctx.beforeTick(stage -> {
      List<ExtensionContext.MouseEvent> events = List.copyOf(this.mice);
      this.mice.clear();
      Focus.of(stage).update(stage, events,
          task -> ctx.dispatch(stage, Stage.class, s -> task.run())); // once: only the stage is a Stage
    });
    ctx.onExit(this.mice::clear);
  }
}
