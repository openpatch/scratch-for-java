/** Menus: buttons, sliders, toggles and choices with keyboard, mouse and controller focus. */
module org.openpatch.scratch.ui {
  requires transitive org.openpatch.scratch;
  requires transitive org.openpatch.scratch.drawing;
  requires transitive org.openpatch.scratch.actions;

  exports org.openpatch.scratch.ui;

  provides org.openpatch.scratch.extension.Extension with org.openpatch.scratch.ui.UiExtension;
}
