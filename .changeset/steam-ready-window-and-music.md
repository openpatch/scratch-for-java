---
type: minor
---

Background music and volume settings for options menus. `Window.playMusic(path)` plays a
track on a loop that keeps playing across stages; asking again for the track that plays lets it
play on, and `playMusic(path, seconds)` crossfades to a new one. `stopMusic()` and
`isMusicPlaying()` go with it. `Window.setMusicVolume` and `Window.setSoundVolume` (0 to 100) set
the volume of the music and of every sound sprites and stages play, on top of their own volumes.

Long sounds stream: an Ogg file longer than 20 seconds keeps only its encoded file in memory and
is decoded while it plays, for music and for sounds of sprites and stages alike. A 3-minute song
takes about 1 MB instead of 32 MB. Nothing changes for programs.

`Window.setFullScreen(boolean)` and `Window.isFullScreen()` switch between full screen and a
window while the game runs, e.g. from an options menu (F11 and Alt+Enter still work). In the
browser, full screen stays the output panel's button.

A released game (`-Dscratch4j.release`, set by Studio's export) shows its name in the title bar
instead of "Scratch for Java", names its window after the game for Linux desktops (X11 class,
Wayland app id) and, with `-Dscratch4j.icon=<png>`, shows the game's icon in the title bar and
taskbar on Windows and Linux (X11).
