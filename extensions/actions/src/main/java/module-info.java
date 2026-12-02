/** Input actions: named actions on keys, mouse and controllers, rebindable (Actions, ActionListener). */
module org.openpatch.scratch.actions {
  requires transitive org.openpatch.scratch;
  requires transitive org.openpatch.scratch.gamepad;
  requires org.openpatch.scratch.save;

  exports org.openpatch.scratch.actions;

  // SaveData (Jackson) reads and writes the saved bindings' public fields
  opens org.openpatch.scratch.actions;

  provides org.openpatch.scratch.extension.Extension with org.openpatch.scratch.actions.ActionsExtension;
}
