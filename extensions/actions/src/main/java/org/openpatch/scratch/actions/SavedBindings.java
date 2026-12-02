package org.openpatch.scratch.actions;

/**
 * The save format of the player's key bindings: one line per action they chose,
 * {@code jump=K:SPACE,B:A}. Public for {@code SaveData}; not part of the learner API.
 *
 * @ignore-in-docs
 */
public final class SavedBindings {

  /** The lines. */
  public String[] bindings = new String[0];

  /** Empty. */
  public SavedBindings() {}
}
