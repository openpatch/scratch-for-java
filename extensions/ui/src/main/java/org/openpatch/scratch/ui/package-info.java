/**
 * Menus for games: {@link Button}, {@link Slider}, {@link Toggle} and {@link Choice} are sprites on
 * the UI layer that players use with the mouse, the keyboard or a controller. The arrow keys,
 * WASD, the D-pad and the left stick move the focus to the nearest widget in that direction;
 * Enter, Space or A press it; left and right change a slider or choice. These are the actions
 * {@code ui_up}, {@code ui_down}, {@code ui_left}, {@code ui_right} and {@code ui_accept} of
 * {@link org.openpatch.scratch.actions.Actions}, so players can rebind them too.
 *
 * <p>For a pause menu, put the widgets on a stage of their own and open it with
 * {@link org.openpatch.scratch.Stage#pauseWith(org.openpatch.scratch.Stage)}.
 *
 * <p>In the {@code -all} jar and Studio; with Maven add the artifact {@code scratch-ui}.
 *
 * @name-in-docs UI
 */
package org.openpatch.scratch.ui;
