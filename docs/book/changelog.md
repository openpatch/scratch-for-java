---
name: Changelog
index: 93
lang: en
---

## 7.4.0



`HeadlessGame` runs a game without a window, for tests and bots: `runTicks`, `runSeconds`, `runUntil`, keys (`pressKey`, `releaseKey`, `typeText`), the mouse (`moveMouse`, `pressMouse`, `releaseMouse`, `click`, `turnMouseWheel`) in stage coordinates (centre, y up), and `getPixels()`. `Window.getInstance()` returns its window, so stage switches and `exit()` work, and an exception in the game is thrown by the tick that ran it.


`Snapshot.of(stage)` takes a picture of an area of the world without the camera, at a size of your choice: `.area(x, y, width, height)`, `.size(w, h)`, `.layers(...)`, `.withoutSprites()`, `.withoutBackdrop()`, `.withoutCanvas(name)`, `.onlyCanvas(name)`, then `.take()` for its `Pixels`. Nothing on the stage changes for it, so a game can save the whole level or one canvas while the camera follows the player.


`Sprite.whenClicked(MouseCode)` and `Sprite.whenReleased(MouseCode)` tell the clicked sprite which button clicked it and which one was let go, so a sprite can react to the left button only or open a menu with the right one. When two buttons are held, each is released on its own. By default they call `whenClicked()` and `whenReleased()`, so existing programs behave as before.


`Text.measure()` and `Text.measure(String)` return a `TextMetrics`: the lines as they wrap, the size of the words and of the box or bubble around them, the line height and the first baseline. It measures exactly what the stage draws (font, fallback glyphs, wrapping, padding), also for words not shown yet, so a game can pick a label that fits instead of guessing from the number of characters.


Scratch's brightness effect for sprites and the backdrop: `setBrightnessEffect`, `changeBrightnessEffect` and `getBrightnessEffect`, from -100 (black) to 100 (white). The outline stays, so 100 gives a white silhouette for a hit flash without a second costume.


`Group` keeps sprites, texts and smaller groups together: added with or without an offset from the group's position, they move (`setPosition`, `changePosition`), show, hide, change layer and leave the stage together (`stage.add(group)`, `group.remove()`). A member added to a group on a stage goes onto the stage too, and `contains(x, y)` tells whether a visible member is at a point.


`Pen.setCanvas(String)` gives a pen a canvas of its own in its layer, above the layer's shared canvas and the canvases named before it, below the layer's sprites. Erasing with that pen and its `eraseAll()` only touch that canvas, and `Stage.eraseCanvas(String)` erases one canvas: paint can be wiped without wiping the ink drawn above it. A sprite's stamp lands on its pen's canvas.


`Sprite.addCostume(name, Pixels)` makes a costume from pixels, such as a `Snapshot` or a drawing, without writing a file. Loaded images are cached up to 24 million pixels and the least recently used go first, so a game that shows a new picture every round no longer keeps all of them; the GPU textures of images nothing uses any more are deleted. `Pixels.save` makes a later costume from the same path show the new picture.


The ui extension has a `TextField`: a click or Enter starts typing, Backspace deletes, Ctrl+V pastes, Enter or a click elsewhere ends typing (`whenSubmitted`), Escape gives up; while it is typed into, the keys do not move the focus. Widgets can be drawn from nine-sliced images with `setPanel(image, inset)` or `setPanel(image, focusedImage, inset)`, and their label takes `setFont` and `setTextSize`. `Slider.whenChangeFinished(value)` is called when the player lets go of the slider or makes a keyboard step. `Drawing.imageNineSlice` draws a nine-sliced image.


## 7.3.0



`Pen.setErasing(true)` makes the pen's lines and dots remove paint and stamps from its layer,
revealing the backdrop underneath. The pen's size controls the eraser width, and its transparency
controls how much opacity remains. Use `isErasing()` to check the current mode.


`isMouseDown(MouseCode button)` on stages and sprites says whether one mouse button is held down,
so a game can do one thing while the left button is held and another while the right one is.
`isMouseDown()` still says whether any button is.


Costumes and backdrops can come in high resolution: a file named `hero@2x.png` (or `@3x`, `@4x`)
holds that many pixels per costume pixel. The sprite is just as big as with a plain `hero.png`, but
it stays sharp on screens bigger than the stage. Sizes, rotation centres, hitboxes, nine-slice
insets and sprite-sheet frames stay in costume pixels.


`Stage.usePensInWorld(width, height)` lets pens and stamps draw into the world instead of onto the
screen. What they draw stays in place when the camera moves or zooms, and the area can be bigger
than the stage. That makes a trail, a painted floor or a drawn map possible in a world the camera
travels through. Colour sensing and `Pixels` see the drawing where the camera shows it. By default
pens still draw on the screen, as in Scratch.


`RotationStyle.ALL_AROUND_UPRIGHT` turns a sprite all around like `ALL_AROUND`, but it never
shows upside down: pointing left, the costume is mirrored top to bottom. For things that aim, such
as a weapon or a tool floating beside a character, drawn pointing right.


`Stage.saveScreenshot(path)` saves the next frame drawn of the stage as a PNG, at the stage's size
and with everything the window shows of it, also while the window is covered or minimised.
`saveScreenshot(path, done)` runs `done` once the file is written, for a tour that saves a picture
of every screen. `-Dscratch4j.capture.after=<ticks>` takes the capture of each stage that many
ticks after it is first shown, for screens whose sprites fly in.


`whenCharacterTyped(String character)` on stages and sprites is called for every character typed,
as the keyboard layout makes it ("a", "A", "ö", "€"). It makes a field to type a name into
possible, drawn in the game's own style; Backspace and Enter still come to `whenKeyPressed`. While
a question from `ask` is open, typing goes to its answer as before.


A clipboard: `setClipboard(text)` and `getClipboard()` on the window and on stages copy and paste
text, such as a level code, a seed or a score, without `java.awt`. Players can also paste into the
answer of `ask` with Ctrl+V (Cmd+V on a Mac). In a browser, a game reads the text pasted into the
page last, and copies only right after a click or key press.


Pen lines draw faster, diagonal and thick ones most: only the pixels near a line are visited, and
only its anti-aliased rim is measured exactly. The pixels drawn are the same as before.


`Window.usePenResolution(2)` keeps pen drawings and stamps at two pixels per stage pixel (up to 4),
so games that paint much of their picture with pens stay sharp on big screens. Colour sensing still
looks at one point per stage pixel. `Window.getPenResolution()` tells the setting; pixel art keeps 1.


The browser runs erasing pens (`Pen.setErasing`), `Pixels.save` and `RotationStyle.ALL_AROUND_UPRIGHT`
as the desktop does. In the browser, `Pixels.save` downloads the PNG, and the path reads back the
saved picture until the program ends.


Mouse releases come to the game, for drag and drop: `whenMouseReleased(MouseCode button)` on
stages and sprites is called for every release, with `getMouseX()` and `getMouseY()` where it
happened, and `whenReleased()` on the sprite that was clicked, even if the pointer has left it.
`setDraggable(true)` lets the player drag a sprite, as Scratch's "set drag mode", and
`whenDropped()` is called where it is let go. In the browser, a release now has its own position.


`Pixels.save(path)` writes the pixels as a PNG file, creating missing folders: together with
`Pixels.of(stage)` a game can keep what the stage shows, such as a drawing the player made. Desktop
only; in a web page it throws an `IOException`.


The world is now drawn at the screen's resolution. Sprites, shapes, the backdrop and pen drawings
used to be drawn at the stage's size and then stretched to the window, so on a big or high-density
screen they looked soft next to the sharp texts and UI. Now they are scaled once, from their own
pixels. Pixel art keeps its crisp stage pixels, and a stage with shaders keeps stage resolution,
because shaders are written for stage pixels. Captures (`Pixels.of`, previews, recordings) keep
the stage's size.


## 7.2.1



Web page export supports input actions, UI widgets and pause menus, including
the bundled Pause Menu demo. Exported games can use controllers that the browser
reports with a standard layout. Key bindings saved by the game use browser
storage.


## 7.2.0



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


Input actions: the new extension `scratch-actions` (in the `-all` jar and the online IDE) gives
what players do a name and binds keys, mouse buttons and controller buttons or sticks to it.
`Actions.bind("jump", KeyCode.SPACE)` and `Actions.bind("jump", GamepadButton.A)` add to an
action; `Actions.isPressed("jump")`, `Actions.getValue(...)` and `Actions.getAxis("left", "right")`
ask for it, the latter two analog on a stick. Stages and sprites that implement `ActionListener`
are told when an action starts and ends. A stick counts as pressed from half-way and lets go
below 40 %, so it does not flicker; a key tapped faster than a tick still presses its action.

Players can choose their own keys: `Actions.rebind("jump")` takes the next key or button for that
device (Escape cancels; no action reacts while it waits), `Actions.getBindingName("jump")` says
what to press for the device in use ("Space" or "A", see `Actions.isUsingGamepad()`), and
`Actions.saveBindings(gameId)` / `Actions.loadBindings(gameId)` keep the choices next to the
game's `SaveData`. Every game has the menu actions `ui_up`, `ui_down`, `ui_left`, `ui_right`,
`ui_accept` and `ui_back` with keyboard and controller defaults.

`GamepadAxis` (in `scratch-gamepad`) names one direction of a stick or a trigger, for binding.


Menus and pause menus.

`Stage.pauseWith(menu)` pauses the stage on screen under a menu stage: only the menu runs and
hears input, drawn over the paused stage, which stands still and shows through darkened (a
backdrop of the menu's covers it). `menu.close()` lets the paused stage run on where it stopped,
`menu.getPausedStage()` names it, and switching to another stage ends both.

The new extension `scratch-ui` (in the `-all` jar and the online IDE) has widgets for menus:
`Button` (`whenPressed()`), `Toggle` (`whenChanged(boolean)`), `Slider` (`whenChanged(double)`,
in steps) and `Choice` (`whenChanged(String)`). They are sprites on the UI layer that players use
with the mouse, the keyboard or a controller: the arrow keys, WASD, the D-pad or the left stick
move the focus to the nearest widget in that direction (wrapping around, repeating while held),
Enter, Space or A press, and left and right change a slider or choice. Navigation uses the menu
actions `ui_*` of `scratch-actions`, so players can rebind it. `focus()` chooses where the focus
starts; `setLabel`, `setEnabled` and the colour setters change a widget.

In the online IDE, `Drawing.polygon` now draws a colour's alpha, as on the desktop.


## 7.1.1



Fixed file paths with `..` segments in the web export. The page's virtual file
system now resolves `.` and `..` like a real file system does, so files that a
game opens through a path that reaches out of a folder — a Tiled tileset whose
image lies outside the map's folder (`maps/../../assets/…`) — are found. Before,
every such file load failed with "Image not found" on the web page only, which
switched the tiled extension's map drawing off.


## 7.1.0



Games can run in a web page. The core (`scratch`) no longer depends on LWJGL: the window,
OpenGL, sound and image decoding come from a platform module. `scratch-desktop` is the desktop
one (LWJGL, as before) and `scratch-web` the browser one: `org.openpatch.scratch.web.export.WebExport`
compiles a game and the library to WebAssembly with TeaVM and writes a page that runs it.
The fat jar (`scratch-<version>-all.jar`) contains the core and `scratch-desktop`, so programs that
use it change nothing. Maven projects that depend on `scratch` alone now also need `scratch-desktop`.
Text is drawn by a Java port of stb_truetype, pixel for pixel as before, on every platform.
Tiled maps work in a web page too: `scratch-tiled` reads .tmx and .tsx files itself and no longer
depends on Jackson (maps load exactly as before; checked on 78 maps and tilesets). `TiledMap.spawn`
takes the sprite classes it may make, `map.spawn("Objects", Player.class, Wall.class)`, instead of
looking classes up by the type names in the map, which a web page cannot do. NRW projects get
their own web jar, `scratch-<version>-nrw-web.jar`.
Saving needs no Jackson either: `SaveData` and `File` read and write JSON themselves (the same
rules as before: public fields, unknown or mistyped values are refused by `SaveData`). In a web
page, saves are kept in the browser's storage for that page. `File.saveXML`, `File.loadXML` and
`File.loadXMLOrCreate` are gone: use `File.save` and `File.load` (JSON). The web jar contains every
extension but gamepad.


## 7.0.0



Add the `scratch-gamepad` extension: controller support for up to four gamepads. `Gamepad` asks
anywhere for buttons, sticks (y up, as on the stage, with a dead zone), triggers and connections;
stages and sprites implementing `GamepadListener` are told about button presses, releases and
controllers connecting, at the same point of the tick as key events. Buttons are named in Xbox
positions (A, B, X, Y); controllers without a known layout are skipped and there is no rumble.


Smooth pixel art scales the window's letterbox to fit, like its camera zoom, instead of whole
numbers: with `Window.useSmoothPixelArt()` the stage fills the window at any size, while plain
`usePixelArt()` keeps stepping whole pixels.


Scratch for Java no longer runs on Processing. It draws with its own renderer on LWJGL (OpenGL 3.3, 4.1 on macOS), plays sound through OpenAL and needs no `java.desktop`. `run()` is called exactly 60 times per second of game time on every computer, and what a program sees (collisions, colour sensing, text layout) no longer depends on the graphics card or the screen.

The extensions are jars of their own: `scratch-tiled`, `scratch-save`, `scratch-recorder` and `scratch-drawing`, with short packages (`org.openpatch.scratch.tiled`, …). Camera, shaders, sound, pixels and sorting are part of `org.openpatch.scratch`. The `-all` jar still contains everything, and a public extension API lets others write extensions.

The API was cleaned up for learners, and programs written for 6.x need changes: time is in seconds everywhere (`say("Hi", 2)`, `waitSeconds(0.5)`, `timer.every(0.5)`), animations and nine-slicing are on every sprite (`AnimatedSprite` and `UISprite` are gone), `createClone()` replaces `clone()`, layers replace the UI flags, `Color` cannot be changed, the colour effect and the tint are separate, and shaders have a new, shorter format. The page "Moving from 6.x to 7.0" lists every change, and `scripts/migrate-7.py` makes the mechanical ones.

BlueJ is no longer supported; Scratch for Java Studio is the IDE.


## 6.5.0



A window loads a folder named `assets` while its loading screen shows, without the folder being passed to its constructor: `new Window(480, 360)` is enough. An assets folder that is passed but does not exist now gets a warning instead of being skipped in silence.

The images, sounds and fonts loaded in advance are now also found again when a sprite uses them. When the assets folder was on the classpath, they were stored under a different path than the one a sprite asks for, so each was loaded a second time on first use, in the middle of the game.

An assets folder inside a jar is now loaded in advance too, so a project that was packaged and shared starts with its assets ready.

In debug mode, each image, sound or font that is loaded only once the project is running is printed, together with the folder to put it in, so it can be loaded while the loading screen shows instead of in the middle of the game.


## 6.4.0

A stage can draw with several shaders at once, like Scratch's graphic effects. `getShaders().activate(name)` adds a shader to those already active and `deactivate(name)` removes one; `isActive(name)` and `getActive()` tell which are on. Active shaders take turns in the order they were added, each working on what the one before it drew, so a stage can be tinted and wobble at the same time.

`switchTo`, `next` and `reset` work as before and leave exactly one shader active (or none), and `getCurrent()` returns the first active one. A sprite draws with the first of its active shaders. The browser version behaves the same.

Draw large worlds faster. Stamps on the background and foreground and sprites that lie entirely outside the camera's view are no longer drawn, since they would not show anyway. A Tiled map stamped every frame now costs about as much as the part on screen instead of the whole map.

`isTouchingSprite(Class)`, `getTouchingSprite(Class)` and `Stage.find` check the stage's sprites with a plain loop, which is much cheaper on stages with hundreds of sprites. Sprites without variable monitors no longer create a list for them in every frame.

Update the documentation's pinned Online IDE to v2.2.1-hyperbook.37, matching the released desktop API and behavior.

## 6.3.0

Add optional drawing and bitmap text extensions: `DrawingSprite` draws cached images, filled polygons and rectangles with clipping in Scratch coordinates, and `BitmapText` displays and measures image glyphs without creating a sprite per letter.

Expose Tiled map properties, dimensions, tile IDs and tileset collision shapes, including positioned shapes with tile flips. Map data can be read without creating a window. Tiled object-layer spawning also works in the browser, with the same constructor choices and stage hooks.

Add `Sprite.playSoundCopy(name, volume)` and `Stage.playSoundCopy(name, volume)` for overlapping plays. Each returns a `SoundPlayback` with independent volume and stop controls; the owner's sound stop methods also stop its copies.

Allow discarded stages to be garbage collected while keeping retained stages reusable. The applet now keeps weak references to stage hooks, which otherwise retained their owning stages through the weak-key registry.

Clear all four Tiled tile-ID flags, including the hexagonal rotation flag that can remain after a map is changed to orthogonal orientation. Tile lookup, collision outlines, and stamping now resolve those IDs consistently with the browser runtime.

Redraw UI sprites, text and speech bubbles each frame so moving, changing or hiding them leaves no old pixels. UI pen marks and stamps remain until erased.

Add `Window.transitionToStage(Supplier<? extends Stage>, int)` to create the destination stage when the screen is black. Requests during an existing transition never invoke the supplier, so a warp can safely move its player and build the next room inside the supplier. `Window.isTransitioning()` reports both fade phases and destination construction. Update the Tiled example to use the lazy overload.

Update the documentation's pinned Online IDE to v2.2.1-hyperbook.36, matching the released desktop API and behavior.

## 6.2.1



Fix native audio streams accumulating when stages or sprites repeatedly add the same sounds. Prewarm one shared clip per sound file, open additional clips only for simultaneous playback, and close surplus clips when playback ends. Keep each sprite's playback and volume independent, return cancelled playback resources, and close partially opened clips after audio-device failures.

Update the documentation's embedded Online IDE to v2.2.1-hyperbook.33, which includes the matching browser audio fix and Scratch for Java 6.2.1 compatibility metadata.


## 6.2.0



Add `SaveData<T>` for game progress and named save slots. Desktop games store
public data fields as JSON in their user-data directory; the online IDE uses
IndexedDB through the same Java API. Missing slots use caller-supplied defaults,
while corrupt data and failed writes report errors without silently resetting
progress. Writes commit before the game continues.

The Coin Quest demo uses built-in assets and three slots, with controls to save,
load and start a fresh round. Its score and sprite positions survive a desktop
restart or browser reload.

The demo launcher checks compilation before running an example, so newly added
demos work even when older compiled classes are already present.


## 6.1.3



Recordings show the stage when the window is bigger than it, for example after
maximizing it: `GifRecorder`, `FrameRecorder` and `FFmpegRecorder` save the stage
at its own size, without the bars around it. A GIF that was started before the
window was maximized no longer shows only the window's top-left corner after it,
and recording a maximized window slows the program down far less, because the
frames are encoded at the stage's size.


## 6.1.2



Jackson 3.2.3, which fixes the denial-of-service and validation issues in
jackson-core and jackson-databind 3.2.1 that Scratch for Java used to read Tiled
maps and JSON files.


## 6.1.1



Polygon objects of a Tiled map keep their shape: `MapObject.getShape()` and
`TiledMap.spawn` used to see them as an empty rectangle, because the polygon
was never read from the map file. A wall drawn as a polygon now blocks, and a
spawned sprite without a costume no longer shows the missing-costume marker.
Polylines are read as well.


## 6.1.0



Editors can capture the stages of a running program: with
`-Dscratch4j.capture=<folder>` each stage is saved as
`<folder>/<Stage>/frame.png` and `stage.json` the first time it has run on
screen, and the program goes on as usual. `-Dscratch4j.capture.omit=Stage:a,b`
leaves the sprites of those fields out of the picture, not out of the window.


## 6.0.0



`TiledMap.spawn("Objects")` creates a sprite for each object of a layer whose
type (Tiled's "class") is the name of a sprite class, puts it where the object
is and adds it to the stage. Objects drawn as areas give their sprite that area
as its hitbox. The sprite class needs a constructor taking the `MapObject`, one
taking `(double x, double y)`, or one without parameters.


A sprite that only draws with its pen no longer shows the red "?" marker for a
missing costume. The marker (and its warning) now appears only for a sprite that
stays without a costume, a hitbox and a used pen for a second.


Editors can show a preview of a stage: started with
`-Dscratch4j.preview=<folder>`, a program draws the first frame of its stage,
saves it as `frame.png` with the sprites described in `stage.json`, and ends.
`-Dscratch4j.preview.stage=<Class>` previews another stage, and
`-Dscratch4j.preview.omit=<fields>` leaves the sprites in those fields out of
the picture.


💥 BREAKING CHANGE: A stage no longer opens the window itself. Create the window
first and put the stage into it:

```java
Window myWindow = new Window(480, 360);
myWindow.setStage(new MyStage());
```

`new Stage(width, height)` and `new Stage(width, height, assets)` are gone: a
stage is always as big as the window it is shown in, so the size (and the assets
folder) go to `new Window(...)`. Remove `super(width, height)` from your stages.
A stage made before there is a window says how to fix it, and a window nobody
put a stage into says so too.


## 5.8.0

Add the Scratch for Java cat as built-in sprites. Its animations - idle, walk, crouch, jump, fall, land, punch, hurt, ko, cheer and climb - load by name, for example `addAnimation("walk", "cat_walk_%d", 6)`. Coffee beans, a bug, a goal mug and hearts for a platformer come with it. The new Cat Platformer example shows them all in a game.

Distribute versioned API, asset and example catalogs, with stable documentation
identifiers, translation overrides and offline example artifacts.

Treat non-finite game speeds as zero and ignore negative elapsed frame time, keeping timers usable after invalid speed input.


## 5.7.1



Fix windows on Windows with display scaling: `Window.useFullScreen()` now fills the whole screen instead of a borderless part of it, and windows are centred on the screen instead of partly off it.


## 5.7.0



Sprites load their costumes without a window, so sizes, costume switching,
hitboxes and clones can be checked in plain unit tests. Without a window,
timers stand at 0.


Variable monitors, like Scratch's "show variable": `showVariable("score", () ->
score)` on a stage or a sprite shows the name and the current value in the top
left corner of the stage, updated every frame, and `hideVariable("score")`
takes it away. A sprite's monitor says whose variable it is, for example "Cat:
lives".


The game can be paused, stepped and slowed down: `Window.getInstance().pause()`,
`resume()`, `isPaused()`, `step()` (one frame while paused) and
`setGameSpeed(0.5)` for half speed. `run()`, timers, gliding, animations and
timed speech bubbles all follow, so the whole game stands still or runs in slow
motion while the window keeps drawing; keys and clicks still arrive, so a key
can resume the game. `Timer.millis()` and `getDeltaTime()` count game time,
which is the real time as long as the game is neither paused nor sped up.


Clones work like Scratch's. `clone()` makes a clone of the same class (a clone
of a `Cat` is a `Cat`, with a copy of its variables), puts it on the stage right
behind the original and runs its new `whenStartsAsClone()`, "when I start as a
clone". `deleteThisClone()` removes a clone and leaves the original alone, and
`isClone()` tells them apart.

```java
public void whenStartsAsClone() {
  this.goToRandomPosition();
}
```

Before, `clone()` returned a plain `Sprite` that was not on the stage, so it
neither showed up nor ran the class's `run()`. A copy made with `new
Sprite(other)` also drew with the other sprite's pen; it has its own now.


## 5.6.0



Tiled maps now load CSV and Base64 tile layers, including zlib and gzip compression, tile flips, external tilesets, grouped layers, and class properties. Unsupported map formats now give clearer errors.


## 5.5.0



A sprite with rotation style `LEFT_RIGHT` that faces left now has its hitbox
mirrored along with its costume. The costume was drawn flipped but the hitbox
was not, so a costume whose painted part is not in the middle of its canvas
collided with the empty side - and a hitbox set with `setHitbox` to cover, say,
only the front of a sprite stayed at its back after it turned around. Speech
and thought bubbles follow the mirrored costume as well. The Online IDE already
mirrored the hitbox.


Sprites can sense colours, like Scratch's `touching color?` and
`color is touching color?` blocks:

```java
if (this.isTouchingColor(HtmlColor.RED)) { ... }
if (this.isTouchingColor(255, 0, 0)) { ... }
if (this.isColorTouchingColor(HtmlColor.YELLOW, HtmlColor.BLUE)) { ... }
```

A sprite touches a colour when anything it paints lies over that colour on the
stage: on the backdrop, on what the pen drew, or on another sprite. Nearly
equal colours count, with the same tolerance as Scratch, so anti-aliased edges
still match. The check only looks at the pixels the sprite covers, so it costs
the same on a 480 x 360 stage as on a 1920 x 1080 one; a 128 x 128 sprite takes
well under a millisecond.


A sprite can turn around a point of its own choosing, like Scratch's rotation
center:

```java
this.setRotationCenter(54, 239); // in the costume's pixels, from its top left corner
```

The point sits at the sprite's position, the costume turns and mirrors around
it, and the hitbox, stamps, speech bubbles and colour sensing follow. It is
given like the points of `setHitbox`, grows with the sprite's size and holds
for every costume. Without it, a sprite turns around the middle of its costume
as before.


`getShaders().add(name, fragmentShaderPath, null)` works. Leaving out the
vertex shader is what the documentation shows, but it stopped the program with
a `NullPointerException`; Processing's default vertex shader is now used.


Every built-in sprite with a front now faces right, the way a sprite with
direction 90 faces in Scratch. The ships, lasers and other parts of the space
shooter sheet were drawn pointing up (the enemies down), and the bee, fly,
fishes, frog, ladybug, mouse, slimes, snail and worms of the platformer sheet
facing left. So a slime walking right with `move` walked backwards, and a ship
told to `pointTowardsMousePointer` pointed its side at the mouse. They are now
turned when they are loaded. A program that showed a ship pointing up at
direction 90 now shows it pointing right; `setDirection(0)` points it up, and
then `move` flies it up as well.


A broadcast now reaches every sprite on the stage and the stage itself, as in
Scratch and in the Online IDE. `Sprite.broadcast` left out the sprite that sent
it, and `Stage.broadcast` left out the stage, so a sprite or stage that reacts
to its own message in `whenIReceive` never heard it. A sprite that broadcasts
the same message from its own `whenIReceive` now calls itself again, as the
same script does in Scratch.


## 5.4.2



A speech or thought bubble now hangs off the top right corner of what is
painted on the sprite's costume, not off its hitbox. A sprite whose hitbox was
set to just its feet - so that it can stand in front of a tree without getting
stuck on it - got its bubble at its feet instead of above its head. The Online
IDE already placed the bubble this way. Collisions still use the hitbox.


## 5.4.1



A sprite's size now also applies to costumes added after `setSize(...)`.
`setSize` only resized the costumes the sprite already had, so a sprite that
set its size in the constructor and got its costume later, for example from a
subclass, was drawn at 100 %. `addCostume(...)` and `addCostumes(...)` now give
a new costume the sprite's current size, as the Online IDE already did.


## 5.4.0



Add an NRW version of the library, `scratch-<version>-nrw-all.jar`, for courses that use the classes of the NRW Zentralabitur. In it, `Stage.find`, `Stage.getAll` and `Sprite.getTouchingSprites` return the Abitur's `List` instead of `java.util.List`, so students can write `List<Gegner> gegner = find(Gegner.class);`. `List.java` from the Abitur classes has to be in the project's default package. The normal JAR is unchanged.


## 5.3.1



Stamps are visible again. Everything drawn with a stamp — the layers of a
`TiledMap`, and `Sprite.stamp(...)` — passed the ghost effect straight to
Processing as an alpha value, where 0 means "draw nothing" instead of "no ghost
effect". A fully opaque image was therefore stamped fully transparent, which is
why a tile map rendered as an empty stage.


## 5.3.0



Plain text now sits on the position it was given. It used to be drawn eight
pixels down and to the right of it - the padding a framed style needs between
its border and its words, which plain words have no use for - so a centred label
never landed on the thing it labelled: a number put at the middle of a line came
out beside it. The words are now centred on their position, the way a sprite put
there is.

A width too narrow to hold a single letter no longer wraps the words at all. It
used to turn them into a column of one letter per line: `new Text("42", x, y, 1)`
drew a 4 above a 2. Line breaks written into the text are still kept.

`Text` can also be layered like a sprite: `goToFrontLayer()`, `goToBackLayer()`,
`goLayersForwards(int)` and `goLayersBackwards(int)` decide which of several
overlapping texts is on top. Texts are drawn above the sprites, so this orders a
text against the other texts.


A class that extends `Window` and has a `main` method which is not static no
longer fails with "Cannot create multiple Windows!". Since Java 21 the JVM
builds an instance of such a class before it calls `main`, so the
`new MyWindow()` inside `main` was the second window and the project stopped
before it started. That window is now reused, and a note explains how to be rid
of the extra one by making `main` static. Two windows asked for by the project
itself are still an error.


## 5.2.0



Every `Text` is now centred on its position, whichever constructor built it and
whichever style it is in — the way a sprite put at the same place is, and the way
everything in a Scratch project is placed. Only `new Text()` used to be centred:
`new Text(words, x, y, width)` and the framed styles sat to the left of their
position instead, so the same words moved sideways depending on how they had been
created, and the browser port drew them somewhere else again.

The texts the library builds for itself keep the edge they are anchored by and
now say so where they are built: the stage's `display()` and `ask()` bands reach
from side to side, and a sprite's speech bubble hangs off the tail in its bottom
left corner.

Add `setAlign(TextAlign.LEFT)` to text that was relying on starting at its
position rather than being centred on it.


The box `Stage.ask()` puts the question in now reaches from one side of the
stage to the other and squares off the two corners sitting on the bottom edge,
the way the band `display()` writes into already did. It used to be only as wide
as the longest line it happened to hold, and it curved away at the bottom where
the stage ends.


Fix the `Stage.ask()` Javadoc, which said the question box appears at the top of
the stage. It appears at the bottom, where Scratch puts it too.


## 5.1.0



A text shows the words it was built with.

`new Text("Hello World", 0, 0, 400)` put nothing on the stage - the constructor
left it hidden until `showText()`. A text built with words is visible now; one
built with nothing to say still starts hidden, which is what a speech bubble
waiting for `say()` wants.


`Text.getStyle()` answers with the style a text is drawn in.

`setStyle` had no counterpart.


`changePosition` takes two numbers as well as a vector.

Moving by an amount worked only when the amount was already a `Vector2`, though
`setPosition` has taken two numbers all along.


Transparency is the Scratch ghost effect.

It ran from 0 to 255, where 0 was invisible and 255 the solid sprite you start
with — upside down and on the wrong scale next to the `set [ghost v] effect to`
shown beside it. It now runs 0 to 100, 0 solid and 100 invisible, and a value
outside that is pinned rather than wrapped.

`mySprite.setTransparency(50)` used to be nearly invisible; it is now half
see-through.


A `Color` says which colour it is.

Printing one gave `org.openpatch.scratch.Color@35432107`, which is the first
thing anyone tries when a tint looks wrong. It now reads
`Color[r=255.0, g=128.0, b=0.0]`, and two colours with the same channels are
equal.


A built-in sprite name works everywhere a picture is named.

`new Sprite("player", "slimeGreen")` threw `Could not load image: slimeGreen`:
the constructor took a path where `addCostume()` took either. It now takes
either, as do `Stage.setCursor`, `Window.useSplashLogo` and
`Sprite.addCostumes`. A string with a file extension is still a path.


A framed text is rounded on all four corners.

Only the top two were. The stage's display line keeps its bottom two square,
because they sit on the edge of the stage where a curve would only show what is
behind it.


Speech and thought bubbles work on a text of their own.

`setStyle(TextStyle.SPEAK)` on a text you placed yourself drew nothing: the
drawing gave up unless the text belonged to a sprite, because it took its
position from that sprite. Such a text now keeps the position it was given.


Speech and thought bubbles hang off the sprite's hitbox.

They were placed from the size of the costume, which is usually a canvas bigger
than what is painted on it, so the bubble floated up and to the right of its
sprite with its tail pointing at nothing. It now sits on the top right corner of
the hitbox. For the built-in slime that moves it 14 pixels left and 72 down, onto
its shoulder.


`setAlign` moves the frame, not only the words inside it.

The frame always started at the position it was given, so a centred box was not
centred on anything and its words sat half outside it. An aligned text also sat a
line too high, because choosing a horizontal alignment put the vertical one back
to the baseline.


`Stage.count` returns an `int`.

It returned the `long` a `Stream` happened to hand back, so
`int coins = myStage.count(Coin.class)` did not compile.


A stage's ghost and colour effects survive a change of backdrop.

`setTransparency`, `setTint` and `changeTint` reached only the backdrop that was
showing, so switching backdrop quietly undid them. They now reach all of them, as
a sprite's have always reached all its costumes.


`Window.addStage`, `switchStage` and `removeStage` are gone.

Deprecated since 4.0.0 in favour of `setStage`, which holds the stage you give it
rather than a name you have to remember, and `transitionToStage` when the change
should fade.

    myWindow.addStage("level", level);   // was
    myWindow.switchStage("level");
    myWindow.setStage(level);            // now

`removeStage` needs no replacement: a stage the window is not showing does not
run.


Operators.mod answers the way the Scratch block does.

It was Java's `%`, whose answer takes the sign of the first input, so
`mod(-7, 3)` was -1 where the block says 2. The answer now takes the sign of the
second input, which is what makes it wrap a value into a range without a special
case: `mod(-1, 10)` is 9.


Drawing a text no longer writes its measured size back into it.

A box drawn after a bubble came out the size of that bubble, and `getWidth()`
answered with whatever was last drawn rather than the width that was set.


A framed text is drawn around its words rather than filling the width it was given.

The width is where the words wrap. `new Text("Hello World", 0, 0, 400)` came out
as a mostly empty 400 pixel frame running off the side of the stage; it now comes
out as wide as "Hello World". The stage's display line still reaches from edge to
edge, because it is a band rather than a label.


A text built with words can be drawn at all.

`new Text(words, x, y, width)` never set a style, and drawing switches on one, so
a text built that way threw on every frame - from inside the loading screen,
which the program then never left. A white stage, nothing drawn, and no error
where anyone would look for it.


## 5.0.3



Draw stamps at the sprite's size.

A sprite scaled with `setSize` left stamps at the costume file's natural size:
shrink a sprite to a quarter and every stamp it left behind was still four
times too big. The stamp was drawn straight from the untouched source image,
which ignores the costume's current width and height.

Stamps now use the costume's size, so a stamp looks like the sprite that left
it.

A stamp drawn more than once also kept turning. Each draw subtracted 90 degrees
from the stamp's own heading and stored it back, so the angle drifted a quarter
turn per frame and a stamp on screen spun. The heading is now worked out
without changing the stamp.


## 5.0.2



Let the same sound be heard from several sprites at once.

Ten sheep that all added the sound `meh` and bleated together only made one
bleat. Every sound was cached as a single Java `Clip`, and a `Clip` is one
playback line: whichever sprite got there first held it, and the rest were
skipped until it was done.

Only the decoded samples are shared now. Each sound object gets a line of its
own, so ten sheep are ten bleats, while a single sheep still only bleats once at
a time, as before.

Lines are pooled and reused once a sound has finished, and are opened on a
background thread, so playing a sound never stalls the drawing of a frame -
opening one takes tens of milliseconds. A sound holds at most 16 lines, fewer
for a long one, which keeps a stage full of clones from filling memory with
copies of the same music.


## 5.0.1



Make stages with hundreds of sprites run at a usable frame rate.

Four things were costing more than they had to, all of them growing with the
number of sprites:

- Every sprite's costume ended its draw with `resetShader()`, which flushes the
  renderer. That turned what could be a few batched draw calls into one per
  sprite. The shader is now only reset when one was actually set.
- `getHitbox()` rebuilt the sprite's collision shape from scratch on every call,
  and collision checks call it once per pair - so a stage with 200 sprites built
  40,000 shapes a frame. A sprite that has not moved, turned, resized or changed
  costume now reuses the shape it had.
- `Shape.intersects` compared two outlines by building a `java.awt.geom.Area` for
  each. Sprite hitboxes are convex, so they are now compared with separating
  axes instead, which gives the same answer about 30x faster.
- Building a `Polygon` from a list of corners rebuilt its path once per corner.

A benchmark of 200 sprites moving, bouncing off the edges and checking collisions
against each other every frame went from 96ms per frame to 25ms.


## 5.0.0



Scratch for Java 5 is about what a beginner meets first.

Version 4 grew by addition. Every capability arrived as more public methods on
`Sprite` and `Stage`, more constructors, more public fields to assign before
starting, and more packages to import. A learner opening `Sprite` in BlueJ met
289 public methods, most of which had no Scratch block behind them, and a
mistyped costume name closed BlueJ itself.

v5 removes what nobody needed, moves what belonged elsewhere, and fills the
gaps that were actually stopping projects. `Sprite` and `Stage` are down from
**289 public methods to 193**, and everything a first course needs is behind one
import.

Nothing here is a rename for its own sake: every removal is either a second way
to do something that already had a first way, or something with no Scratch
equivalent and no demonstrated use.

### Migrating from v4

#### One import

Eight packages moved into `org.openpatch.scratch`, so `Pen`, `Text`, `Timer`,
`AnimatedSprite`, `Vector2`, `Random`, `Color`, `Hitbox` and the shapes all come
from one line:

```java
import org.openpatch.scratch.*;
```

Delete any `import org.openpatch.scratch.extensions.animation.*;` and its
siblings for `color`, `hitbox`, `math`, `pen`, `shape`, `text` and `timer`.

Five packages are still opt-in, for things a first course does not meet:
`camera`, `fs`, `recorder`, `shader` and `tiled`, joined by the new `pixels` and
`sorting`.

#### Handlers are overridden, not registered

The whole `setWhenX` family is gone — 16 setters across `Sprite`, `Stage` and
`Window`, and the 16 nested `When*Handler` interfaces that went with them. Every
event already had an overridable method, which is the form that matches Scratch:

```java
// v4
this.setWhenKeyPressed((keyCode) -> { ... });

// v5
public void whenKeyPressed(KeyCode keyCode) { ... }
```

`setRun` goes the same way — override `run()`. And `setOnEdgeBounce(true)`
becomes a call inside `run()`, the way the block works:

```java
this.ifOnEdgeBounce();
```

#### Settings are methods, chosen before the window opens

Public fields you assigned before starting did nothing at all if you assigned
them afterwards — no error, no warning. They are methods now, and they say so
when used too late:

| v4 | v5 |
|---|---|
| `new Stage(true, 800, 600)` | `Window.useFullScreen();` then `new Stage(800, 600)` |
| `Window.TEXTURE_SAMPLING_MODE = 2;` | `Window.useTextureSampling(TextureSampling.POINT);` |
| `Text.DEFAULT_FONT = "f.ttf";` | `Text.useFont("f.ttf");` |
| `Text.DEFAULT_FONT_SIZE = 11;` | `Text.useFont("f.ttf", 11);` |
| `Text.FONT_SIZES = new int[]{14, 20};` | `Text.useFontSizes(14, 20);` |
| `Text.SMOOTHING = false;` | `Text.useSmoothing(false);` |
| `Stage.setTextureSampling(...)` | `Window.useTextureSampling(...)` |

`TextureSampling` and `TextAlign` are enums rather than loose ints, so a wrong
value can no longer be written. Code that already said `TextAlign.LEFT` compiles
unchanged.

#### Methods that moved to a class of their own

Nine clock values and nine shader methods existed on **both** `Sprite` and
`Stage` — 36 methods for 18 ideas.

| v4 | v5 |
|---|---|
| `this.getCurrentYear()` | `Clock.getYear()` |
| `this.addShader(...)`, `this.switchShader(...)` | `this.getShaders().add(...)`, `.switchTo(...)` |
| `this.setSorter(...)`, `this.enableYSort()` | `this.getSorting().byY()` |
| `this.getPixels()` → `int[]` | `this.getPixels().main()` → `int[]` |
| `this.stampToUI()` | `this.stamp(Layer.UI)` |
| `this.getWindow()` | `Window.getInstance()` |
| `stage.countSpritesOf(C.class)` | `stage.count(C.class)` |
| `stage.findPensOf(C.class)` | `stage.find(C.class)` |

`Layer` is a new enum with `BACKGROUND`, `FOREGROUND` and `UI`, so choosing a
layer is something you say rather than a method name you pick.

#### Overloads that made the wrong thing easy

- `broadcast(Object)` and `whenIReceive(Object)` are gone. Broadcasting a
  non-`String` used to call only the `Object` handler, so a sprite overriding
  `whenIReceive(String)` silently heard nothing. Messages are names, as in
  Scratch.
- `whenAddedToStage(Stage)` and `whenRemovedFromStage(Stage)` are gone —
  override the no-argument forms; the argument is what `getStage()` returns.
- `setHitbox(Hitbox)` and `setHitbox(double[], double[])` are gone.
  `setHitbox(Shape)` and `setHitbox(double... points)` cover both.

#### Interface parts have their own class

Buttons and bars want to be drawn on top, ignore the camera, and be sized in
pixels rather than percent. That is now `UISprite`:

```java
public class Button extends UISprite {
  public Button() {
    this.addCostume("button", "ui/button.png");
    this.setNineSlice(12, 24, 12, 24);
    this.setWidth(600);
  }
}
```

`setWidth`, `setHeight`, `setNineSlice` and `disableNineSlice` are `protected` on
`Sprite` and public on `UISprite`; `changeWidth` and `changeHeight` are on
`UISprite` only; `isUI(boolean)` became `protected setUI(boolean)`; and
`Stage.goToUILayer` is gone.

#### Fewer constructors

`Stage` had seven and `Window` eight, four of each differing only by a leading
`boolean fullScreen`. `Stage` keeps `Stage()`, `Stage(width, height)` and
`Stage(width, height, assets)`; `Window` keeps those three plus
`Window(assets)`. Full screen is `Window.useFullScreen()`.

#### Plumbing that was public only to cross a package

`Stage.draw`, `pre`, `keyEvent` and `mouseEvent` were public only so the render
loop could reach them from another package. They are private now, reached
through an internal interface the stage hands over.

`Stage.stamp(Queue<Stamp>, Layer)` went the same way. It existed so `TiledMap`
could put a map's tiles into the stage's stamp queues, which meant a method
taking `internal.Stamp` — a type nobody outside the library can build — sat in
autocomplete next to the real blocks. `TiledMap` now goes through an internal
accessor, and the method is package-private.

Neither was reachable in any useful way before, so no project has to change.
`Sprite.stamp(Layer)` is still the stamp block.

### Behaviour that changed without the code changing

These need no edit, but a v4 project may look or behave differently:

- **Hitboxes now wrap the painted pixels**, not the whole costume. Costumes are
  often drawn into a larger canvas — a standing pose in a costume tall enough to
  hold a jumping one — and a sprite used to collide with that empty space.
  Collisions now match what a player can see. Hitboxes set with `setHitbox(...)`
  are unaffected.
- **A sprite with no costume is no longer invisible.** It draws a marked box and
  explains once on the console what to add, because drawing nothing looks exactly
  like a broken program. A sprite with a hitbox and no costume — an invisible
  wall — is left alone.
- **Asset failures throw `ScratchException` instead of calling `System.exit`.**
  Ending the process took BlueJ's virtual machine with it, so a mistyped costume
  name used to close everything the student had open.
- **The loading screen fades in and out**, which adds about half a second to
  starting a project.

### What is new

- **838 built-in sprites and 266 built-in sounds** from [kenney.nl](https://kenney.nl)
  ship inside the jar, so a first project needs no downloads at all:

  ```java
  this.addCostume("alienGreen_walk1");
  this.addAnimation("walk", "alienGreen_walk%d", 2);
  this.addSound("footstep_carpet_000");
  ```

  Names are matched ignoring case, a wrong name suggests the closest matches
  instead of reporting a missing file, and anything with a file extension is
  still treated as a path — so existing projects are unaffected. Ogg Vorbis is
  now a supported sound format.

- **`ask` and `answer`**, so a program can take typed input. Unlike Scratch it
  does not pause the script, so check `isAsking()` or wait for `getAnswer()` to
  change.

- **`glide(seconds, x, y)`** with `isGliding()`, **`setVolume` / `changeVolume` /
  `getVolume`**, and **`Stage.waitUntil(condition)`**.

- **Your own logo on the loading screen**, with `Window.useSplashLogo(...)`.

- **Named timers create themselves** — `getTimer("countdown")` no longer has to
  be declared with `addTimer` first.

`touching color` was attempted and dropped: it needs the whole screen read back
off the graphics card every frame, which is too slow for the machines this
library is meant for. `getPixels()` carries the same limitation, now written
down in its documentation.

### Fixes

- `ifOnEdgeBounce()` no longer leaves a sprite stuck half outside the stage. It
  used to reposition using the size of the hitbox alone, which only works while
  the hitbox is centred on the sprite; it now nudges the sprite by however far
  its hitbox pokes over the border.
- Setting a stage no longer makes the window flash. On a scaled or HiDPI screen
  the letterbox bars came out grey for one frame, because a render buffer's
  OpenGL framebuffer was being allocated after the canvas had already been
  painted black.
- `GifRecorder.stop()` no longer truncates the last frame of a recording.
- Ogg files below roughly 8 kB used to decode to silence with no error, which
  covers most short sound effects.
- The shaded "all" jar merges `META-INF/services`, so the Ogg decoder survives
  shading.
- Sprites can be constructed and tested without a running window.

### Documentation

The book is now seven tutorials, and every Java block on the hand-written pages
is compiled by `mvn test`, so an example cannot quietly stop working — which had
already happened twice.

- **Your first program**, **Make it Walk**, **Catch the Coins**, **Red Light,
  Green Light**, **Guess the Number**, **Bouncing Hedgehog**, **Dodge the
  Rocks**. All but the hedgehog need no downloaded files, and each links a
  finished project to compare against.
- **Browsable pages for the built-in sprites and sounds**, generated from the
  jar's own resources, searchable, with a click copying the `addCostume(...)` or
  `addSound(...)` line.
- **The reference site shows the Scratch block beside the Java call** on 113
  pages, and 108 pages now carry a worked example, against one before v5. 429
  stale pages for methods that no longer exist were deleted.
- `./scripts/run.sh` picks any of the 153 demos, finished projects and reference
  examples and runs it.


## 4.28.2



`Sprite` (and therefore `AnimatedSprite`) can now be constructed and used without a running `Window`/`Applet`, which previously crashed the whole JVM via `System.exit()`.

- **Root cause**: `Sprite()`'s constructor builds a `Text`, whose constructor eagerly loaded the library's default font through the Processing asset pipeline. With no live `Applet`, that load failed and the asset-error reporter called `System.exit()`. `Font` now defers loading the underlying font file until it is actually needed (the first `getFont()` call during rendering), instead of doing it synchronously in its constructor. This matches how the library already preloads assets in the background once a `Window` is running (`Applet.loadAssets()`), and doesn't change behavior for normal (non-test) usage.
- **`Sprite.ifOnEdgeBounce()`** used to throw a `NullPointerException` if called before the sprite was added to a stage (it read stage border fields unconditionally). It's now a no-op in that case, consistent with how other stage-dependent drawing code already guards on `stage == null`.

Together these make it possible to unit test a `Sprite` subclass's movement/geometry logic (and now `run()`, as long as it doesn't touch other stage-dependent queries) without spinning up a real window - which is exactly what the newly added `SpriteTest`, `AnimatedSpriteTest`, and `FontTest` do.

Note: sprites with costumes still require a live `Applet` to construct, since loading actual image pixel data (width/height) is inherent to adding a costume - this only unblocks bare `Sprite`/`AnimatedSprite` construction and costume-free logic.


## 4.28.1



Fix incorrect math in `Operators` and `Color`, found while adding a unit test suite for the library's pure-logic classes (`Operators`, `extensions/math`, `extensions/shape`, `extensions/hitbox`, `extensions/color`).

- **`Operators.asinOf`, `Operators.acosOf`, `Operators.atanOf`**: these applied the degrees conversion to the input before taking the inverse trig function, and never converted the result back to degrees, so `asinOf`/`acosOf` returned `NaN` for almost any real input, and `atanOf` returned radians instead of degrees. They now correctly return the degree-valued inverse of `sinOf`/`cosOf`/`tanOf` (e.g. `asinOf(1.0) == 90.0`).
- **`Operators.max(double...)`**: seeded its accumulator with `Double.MIN_VALUE` (the smallest *positive* double) instead of `Double.NEGATIVE_INFINITY`, so it returned the wrong result whenever every input was negative. Fixed to seed with `Double.NEGATIVE_INFINITY`.
- **`Color(double r, double g, double b)`**: passed `g` twice to `setRGB`, silently dropping the blue channel and replacing it with the green value. Fixed to pass `r, g, b`. This also corrects `GifRecorder.transparent`, which is constructed with this constructor.


Fix `Sprite.DIRECTION_RIGHT`/`DIRECTION_UP`/`DIRECTION_LEFT`/`DIRECTION_DOWN` (introduced in the previous release) having their degree values swapped relative to how `Sprite.move()` and `setDirection()` actually behave. A sprite's default direction is `90`, which moves it along +x ("right"), and `move()`'s trig confirms the real convention — matching real Scratch — is `0 = up, 90 = right, 180 = down, 270 = left`. The constants previously claimed `0 = right, 90 = up, 180 = left, 270 = down`, the opposite of reality. Also corrected the matching descriptions in `setDirection()`'s and `pointInDirection()`'s Javadoc, which had the same swap.

No shipped example or demo used these constants, so this only affects code written against the just-released values.


`MapObject.getProperty()` now throws a helpful error message naming the missing property and, when available, the properties that do exist on that map object — instead of a bare `NoSuchElementException` with no context. It also now gives a clear message when the map object has no custom properties at all, rather than a raw `NullPointerException`. This matches the library's existing beginner-friendly error reporting for missing assets.


## 4.28.0

Improve beginner-friendliness of the library.

- KeyCode enum: Replaced the static final int constants class with a proper Java enum. Key constants now have short, readable names (KeyCode.SPACE, KeyCode.UP, KeyCode.A, etc.) with full IDE auto-complete support. The whenKeyPressed(KeyCode), whenKeyReleased(KeyCode), and isKeyPressed(KeyCode) methods now accept KeyCode directly.
- Direction constants: Added Sprite.DIRECTION_RIGHT, Sprite.DIRECTION_UP, Sprite.DIRECTION_LEFT, and Sprite.DIRECTION_DOWN as named constants for setDirection().
- debug() method: Added debug(Object... values) to Sprite, Stage, and Window. Prints a prefixed message to stdout (e.g. [CatSprite] x = 100.0) only when debug mode is enabled (F12 or setDebug(true)).
- Better asset error messages: When an image, sound, or font file cannot be loaded, the error now shows the resolved absolute path, checks whether the parent folder exists, lists files in the same folder, and suggests a "did you mean?" correction for case mismatches.
- More helpful runtime warnings: Methods that previously failed silently now print a clear warning with a tip. Affected cases include calling broadcast(), layer methods, or visual methods (setTint, setTransparency, setHeight, setWidth) before a sprite is on a stage or has a costume; switchShader() with an unknown name; addTimer("default"); and setTextureSampling() with an invalid value.
- Suppress Processing noise: Internal Processing and JOGL messages (window resize notices, missing-file messages, X11 shutdown output) are now filtered from the console so beginners only see output relevant to their code.
- Fix debug mode font size: Enabling debug mode no longer changes the font size of sprites that display text.


## 4.26.0

- Update dependencies

## 4.25.0

- Add beginner-friendly error messages for common mistakes, such as missing
assets or incorrect file paths. This will help new users to quickly identify
and fix issues in their code.

## 4.24.2

- Fix jogl and gluegen dependencies.

## 4.24.1

- Fix wrong implemention of Polygon.

## 4.24.0

Move towards supporting Java modules. Therefore we added the shape extension
and remove public facing java.awt classes. This is a breaking change, since you
can not use the java.awt classes anymore. Instead, you can use the new shape
extension, which provides the same functionality.

```java
import org.openpatch.scratch.extensions.shape.Rectangle;
import org.openpatch.scratch.extensions.shape.Polygon;
import org.openpatch.scratch.extensions.shape.Shape;
import org.openpatch.scratch.extensions.shape.Circle;
import org.openpatch.scratch.extensions.shape.Ellipse;

Shape rect = new Rectangle(10, 10, 100, 50);
Shape poly = new Polygon(new double[] { 0, 100, 50 }, new double[] { 0, 0, 100 });
Shape circle = new Circle(50, 50, 25);
Shape ellipse = new Ellipse(50, 50, 100, 50);
Shape triangle = new Triangle(0, 0, 100, 0, 50, 100);
```

## 4.23.0

We moved the build tools from Ant to Maven. We also restructured the releases.
You can now find the final jar containing all depdencies and all operation
system dependent libraries at Github releases. This means, that you can more easily 
share your project with others, since you only need to include the final jar file.

We also released the library on Maven Central, so you can easily include it in
your project with Maven or Gradle.

## 4.22.0

- 🚀 Feat: Add functional interfaces to the Sprite and Stage class. This allows you to use lambda expressions for when methods and the run method. This is especially useful if you do not want to use inheritance. For example, you can now write:
```java
Sprite sprite = new Sprite();
sprite.setWhenKeyPressed((s, keyCode) -> {
    if (keyCode == KeyEvent.VK_SPACE) {
        s.move(10);
    }
});
```

All methods receive the sprite or stage as the first parameter, so you can access the sprite or stage directly in the lambda expression. If you use inheritance you are better off overwriting when and run methods, like before:

```java
class MySprite extends Sprite {
    @Override
    public void whenKeyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_SPACE) {
            this.move(10);
        }
    }
}

```

- 🚀 Feat: You can now check the library version with `getLibraryVersion()` on the window class. This is useful if you want to check the version of the library at runtime.

```java
window.getLibraryVersion(); // returns the version as a string
```

## 4.21.0

- 🚀 Feat: Add `addAnimation` with a builder function to the AnimatedSprite
class. This allows you to add animations with a more flexible API. The function
receives the frame number and returns the path to the image for that frame.
This is useful if you want to generate the image path dynamically or if you
want to use a naming convention for your images. To be consistant with the
pattern the frames start counting at 1.

```java
mySprite.addAnimation("run", frame -> "test" + frame + ".png", 10);
```


## 4.20.0

- 🚀 Feat: Add 9-Slice scaling to the Sprite class. This allows you to scale a sprite in a way that the corners are not stretched, but the middle part is stretched. This is useful for UI elements like buttons or panels.

```java
sprite.setNineSlice(10, 10, 10, 10); // top right bottom left;
sprite.disableNineSlice();
```

- 🚀 Feat: Add `setWidth`, `setHeight`, `changeWidth` and `changeHeight` methods to the Sprite class. This allows you to set the width and height of a sprite without changing the aspect ratio.

## 4.19.0

- 🚀 Feat: Add transitionToStage method to Window class.

You can now use the transitionToStage method for a smoothing transition between the current and the new stage.

```java
window.transitionToStage(new MyStage(), 500);
```

The DonutIO example shows the usage of the transitionToStage method.

## 4.18.1

- 🐛 Fix: isTouchingSprite not working correctly, when the sprite is resized.
- 🐛 Fix: The build is now comaptible with Java 17 again.
- 🐛 Fix: Missing previousCostume method on the Sprite class.

## 4.18.0

- 🚀 Feat: Add texture sampling modes. These are useful if you want for example develop a pixelart game. The texture sampling mode can be set via the new global settings.
- 🚀 Feat: Introducing global settings.

You can set theses static attributes in your main-method. Take a look at the [documentation](https://openpatch.github.io/scratch-for-java/) for more information.

```java
Window.TEXTURE_SAMPLING_MODE = 2;
Text.DEFAULT_FONT = "Tiled/assets/Retro Gaming.ttf";
Text.DEFAULT_FONT_SIZE = 11;
Text.FONT_SIZES = new int[] { 11 };
Text.SPEAK_BUBBLE_MAX_LIMIT = 200;
Text.SMOOTHING = false;
```


## 4.17.0

- 🚀 Feat: Add better fullscreen mode. You can now set a target resolution, when using the fullscreen mode. This renders the stage at this resolution and scales it to the fullscreen size keeping the aspect-ratio.

In the following code the stage is rendered at 800x600 and then scaled to fit the fullscreen window.

```java
public class MyWindow extends Window {
    public MyWindow() {
        super(true, 800, 600);
    }
}
``` 

This is also possible when you are working with only the stage class.

```java
public class MyStage extends Stage {
    public MyStage() {
        super(true, 800, 600);
    }
}
``` 

## 4.16.0

- 🚀 Feat: add Operators.round(value, precision) to round values. `Operators.round(2.3456, 2)` will return `2.35`.
- 🐛 Fix: Random.randomInt not return the maximum value.

## 4.15.1

- 🐛 Fix: Edge detection not working correctly.

## 4.15.0

- 🚀 Feat: All methods return a color now return a Color object.
- 🚀 Feat: Add `get`-method to color object for comparing pixels.

## 4.14.0

- 🚀 Feat: Add `enableYSort`-method to the stage. This sorts all sprites regarding their y-coordinate.

```java
Stage stage = new Stage();
stage.enableYSort();
```


## 4.13.0

- Update dependencies
    - Processing 4.3.1
    - Jackson 2.18.2
    - Jogl 2.5.0
    - Gluegen 2.5.0
- Add template for VSCode

## 4.12.0

- 🚀 Feat: There is a new color extension providing a color class and all named HTML colors for easy reference.

```java
Color c = new Color("#FF0000"); // red
mySprite.setTint(c);

mySprite.setTint(HtmlColor.AZURE);
```

- 🚀 Feat: Add shaders to sprites and to stages. You can find the shader example in the examples directory. For a quick overview you can look at the following code snippet, which works for sprites and for stages.

```java
class ShaderSprite extends Sprite {
    public ShaderSprite() {
        var shader = this.setShader("blur", "blur.glsl");
        shader.set("radius", 10.0);
        this.switchShader("blur");
    }

    public void whenKeyPressed(int keyCode) {
        if (keyCode == KeyEvent.VK_N) {
            this.nextShader();
        } else if (keyCode == KeyEvent.VK_R) {
            this.resetShader();
        }
    }
}
```

## 4.11.0

- 🚀 Feat: A broadcast and whenIReceive methods for the Object-class, which makes it possible to send anything as a broadcast.

```java
sprite1.broadcast(new Event());

class AnotherSprite extends Sprite {
    public void whenIReceive(Object message) {
        if (message instanceof Event) {
            // ...
        }
    }
}
```

## 4.10.0

- 🚀 Feat: Add new random methods for get a random position with respect to the window size.

```java
Random.randomPosition();
Random.randomX();
Random.randomY();
```

- 🐛 Fix: setSize not caching the new image, which lead to low framerates.


## 4.9.0

- 🚀 Feat: Add fullscreen mode. You can now define in the constructor of your window, if you want to operate in fullscreen mode.

```java
new Window(true); // fullscreen
new Window(true, assets) // fullscreen with assets loading
```

- 🐛 Fix: keyCodes for some keys were off.
- 🐛 Fix: File extension not working on Windows.

## 4.8.3

- 🐛 Fix: pointTowardsSprite pointing to the opposite direction 

## 4.8.2

- 🐛 Fix: Pen position and state when using the copy-constructor.

## 4.8.1

- 🐛 Fix: Debug text influencing text size of other texts.
- 🐛 Fix: Mouse tracking not working correctly when zooming in and out.

## 4.8.0

- 💥 BREAKING CHANGE: Pen behavior was changed to work more similar to the behavior of the scratch pen. 
    - You should double the size of your pen in your sketches to get the same visuals as in the previous versions. 
    - You should also put the pen down after you have set the initial position, since the pen now draws an initial point, when it is put down.

## 4.7.0

- 🚀 Feat: Add methods to the text class to be more consistent with the sprite class in regard to positioning.
- 🚀 Feat: Update sound library to add support for mp3 and ogg files
- 🐛 Fix: Think- and say-bubble were not at the right place

## 4.6.0

- 🚀 Feat: Add setCursor method to the stage class.
- 🚀 Feat: Add extension camera. The camera object allows you to move the view of the stage without manipulating the coordinates of e.g. sprites.

You can now get the camera from a stage object.

```java
var myStage = new Stage();
Camera myCamera = myStage.getCamera();
```

The three main abilities of the camera are:

1. Set the position of the camera (setX, setY, changeX, changeY, setPosition)
2. Set the zoom of the camera (setZoom, resetZoo, changeZoom, setZoomLimit)
3. Transform coordinates from local (Camera-Space) to global (Window-Space) (toLocalPosition, toLocalX, toLocalY, toGlobalPosition, toGlobalX, toGlobalY)

## 4.5.0

- 💥 BREAKING CHANGE: Only use double for methods instead of supporting both float and doubles. This was unnecessary and cluttered the BlueJ interface with "duplicated" methods. This could potentially break your project if you were using floats, just replace them with doubles, and you are good to go.

## 4.4.0

- 🚀 Feat: Revert BREAKING CHANGE and add addStage, removeStage and getStage again.
- 🚀 Feat: Add methods for counting sprites (countSprites, countSpritesOf), pens (countPens, countPensOf) and texts (countTexts, countTextsOf).
- 🚀 Feat: Add more methods for finding sprites (findSpritesOf), pens (findPensOf) and texts (findTextsOf) of a given class.
- 🚀 Feat: Add exit to Stage for easier access.
- 🚀 Feat: Add getDeltaTime to the Sprite and Stage class.
- 🚀 Feat: You can now stretch a backdrop to the window size by using `addBackdrop("name", "path", true)`.
- 🐛 Fix: Path resolution of assets
- 🐛 Fix: whenMouseMoved not working

## 4.3.0

- 🚀 Feat: Random can now create a new random unit vector (Random.randomVector2()).
- 🚀 Feat: You can now set the width of a text after calling the constructor (text.setWidth(40)).

## 4.2.1

- 🐛 Fix: AnimatedSprite throws an error, because the animationFrame is too high.

## 4.2.0

- 💥 BREAKING CHANGE: Replace addStage, removeStage and getStage in favour of setStage, which simplifies the handling of multiple stages.
- 🐛 Fix: First frame of an AnimatedSprite is skipped.

## 4.1.0

- 🚀 Feat: New extension tiled.
- 🐛 Fix: Fix isTouchingMousePointer.

## 4.0.2

- 🐛 Fix: Missing stamp method on Sprite

## 4.0.1

- 🐛 Fix: Scratch for Java Window not creating on Windows

## 4.0.0

- 💥 BREAKING CHANGE: Move (0, 0) to the center of the stage to be in-line with Scratch.
- 🚀 Feat: Add stamp method to the pen `pen.stamp()`. This is also available on a Sprite with `stamp()`, `stampToForeground()` or `stampToBackground()`.
- 🚀 Feat: Unify constructors of Window and Stage.
- 🚀 Feat: Load all tiles from a sprite sheet as costumes with addCostumes.
- 🚀 Feat: Add goToMousePointer to the sprite class.
- 🚀 Feat: Add goToRandomPosition to the sprite class.
- 🚀 Feat: switchCostumes now also accepts an integer for switching to a specific index.
- 🚀 Feat: Allow for custom sorting of sprites by providing a Comparator via the `setSorter`-method of the stage.
- 🐛 Fix: Random.randomInt did not work correct.

## 3.9.0

- 🚀 Feat: Add support for broadcast and when i receive blocks to the Sprite and the Stage class.

## 3.8.0

- 🚀 Feat: Support for vertical sprite sheets was added.
- 🚀 feat: Loading Animation got improved. The loading screen now shows the percentage of files, which are already loaded.

## 3.7.0

#scratch4j v3.7.0 got released:

- 💥 BREAKING CHANGE: AnimatedSprite, Hitbox, Text and Timer were moved into the org.openpatch.scratch.extensions package. Each extension got its package. For example, org.openpatch.scratch.extensions.animation. In the main package, we only want the classes with emulate the current Scratch behavior. This should lead to a smoother transition. The extensions package should be used, we the normal functionality is not enough.
- 🚀 Feat: New class Vector2 for the math extension. Every so often, it is easier to work with vectors. Therefore, this class got introduced. The Sprite class was updated to make use of the Vector2 class. You can, for example, call the move and setDirection methods with a Vector2.
- 🚀 Feat: New class Operators. This class has several simple methods for transforming data and working with mathematical operations – just like the Scratch operator blocks. For example, mapping values, lerping between values or using sine and cosine.
- 🚀 Feat: New class Random in the math extension. This class contains several methods for generating random numbers. This makes working with randomness outside a Sprite or Stage class easier.
- 🚀 Feat: Introduce the method ifOnEdgeBounce for the class Sprite. This method works like the if on edge, bounce-block in Scratch in is an alternative to the setOnEdgeBounce-method.
- 🚀 Feat: Introduce pointTowardsMousePointer and pointTowardsSprite methods for the class Sprite.
- 🐛 Fix: Jar files missing version information.
- 🐛 Fix: Speak and Think-bubble rendering. Speak and Think-bubbles now behave like they do in Scratch. Meaning, they will ever leave the Stage.
- 📝 Docs: Add more documentation

## 3.6.0

- 🚀 Feat: Add method `setTextSize` to the Text-class

```java
Text myText = new Text();
myText.setTextSize(48);
```

- 🚀 Feat: Allow custom fonts for Text-objects. Custom fonts can be added like a costume for a Sprite-object. Each Text-object does have a default font named `default`.

```java
Text myText = new Text();
myText.addFont("playful", "opensans.odt");
myText.switchFont("playful");

// get the text-object, which is used for the think and speak bubble
Text spriteText = new Sprite().getText();
```

- 📝 Docs: Add example `Shakespeare` which shows the usage of the new methods of the Text-class

## 3.5.0

- 💻 OS: Added Linux ARM 32-bit and ARM 64-bit versions

## 3.4.0

- 🧹 Chore: Update Processing core to version 4.2
- 💻 OS: Added MacOS aarch64 version

## 3.3.0

- 🚀 Feat: Added `isSoundPlaying` and `stopSound` to the Sprite and Stage Class.

## 3.2.2

- 🎨 Visual: Improve Pen rendering
- 🐎 Perf: Pen does not draw everything again, but only the last additions.
- 🐛 Fix: isTouchingSprite threw an error, if a sprite did not have a costume.
- 🐛 Fix: exit method not found for Window class.

## 3.2.1

- 🐛 Fix: Pen only drawing dots

## 3.2.0

- 🚀 Feat: Introducing the new class `Window`. Every Scratch for Java program can have on `Window`-object. A `Window`-object contains one stage object, which can be change during the runtime. This allows for using multiple stages in your program. For example, you could have one stage for the menu, one for the game and one for the credits.

```java
public class Prog {
    public static void main(String[] args) {
        Window myWindow = new Window();
        Stage stage1 = new Stage();
        Stage stage2 = new Stage();
        myWindow.addStage("one", stage1);
        myWindow.addStage("two", stage2);

        myWindow.switchStage("two");
    }
}
```

- 🚀 Feat: The class Text became more usable as a standalone Drawable. You can now create a Text-object with the default constructor `new Text()`. The created Text-object will in `TextStyle.PLAIN`, meaning having nothing drawn around it and be freely placeable on the stage.

  - The background color can now be set by passing a Color-object. `setBackgroundColor(Color c)`
  - The text color can now be set by passing a Color-object. `setTextColor(Color c)`

- 🐎 Perf: Scratch for Java now used an OpenGL renderer, which increases the performance by many times.
- 🐎 Perf: The collision detection got improved.
- 💥 BREAKING: `setSize` got removed from the Stage class. Since the switch to the OpenGL Renderer you can only set the size of the Stage or Window at the constructor.

```java
public class MyStage extends Stage {
    public MyStage() {
        super(800, 400)
        // this.setSize(800, 400);
    }
}
```

## 3.1.1

- 🐛 Fix: setSize did not affect getWidth and getHeight.

## 3.1.0

- 🚀 Feat: The debug modus now shows the current FPS.
- 🚀 Feat: `isTouchingSprite(Class)`. IsTouchingSprite accepts also a Class. So you can check the collision with all objects of this class.

## 3.0.0

Scratch for Java will from now on focus on being a standalone library. Therefore, it can not be used in Processing anymore.

## 2.1.0

### Changes

- 🚀 Feat: Image, Text and Pen can now be added without being used in a Sprite. Example:

```java
import org.openpatch.scratch.Stage;
import org.openpatch.scratch.extensions.Pen;

public class PenStandalone {
    public static void main(String[] args) {
        Stage s = new Stage(400, 400);
        Pen p = new Pen();
        p.down();
        p.setPosition(40, 40);
        p.setPosition(40, 100);
    }
}
```

- 🚀 Feat: AnimatedSprite and Sprite now support SpriteSheets. Example:

```java
import org.openpatch.scratch.AnimatedSprite;
import org.openpatch.scratch.Stage;

public class SpriteSheet {
    public static void main(String[] args) {
       Stage stage = new Stage() ;
       stage.add(new AnimatedBee());
    }
}

class AnimatedBee extends AnimatedSprite {
    public AnimatedBee() {
        this.addAnimation("idle", "bee_idle.png", 6, 36, 34);
    }

    public void run() {
        this.playAnimation("idle");
    }
}
```

- 🐛 Fix: Pen did not include the first point

### BREAKING CHANGES

- 💥 Prefix Scratch is removed. For exmaple: ScratchSprite -> Sprite, ScratchStage -> Stage
- 💥 getInstance and init got removed from Stage. You now have to instantiate a Stage like a normal Object `new Stage(this) // Processing` or `new Stage(400, 400) // Standalone`. Be aware that you can only have one Stage at a time.

## 2.0.0

- BREAKING CHANGE: Rename package to `org.openpatch.scratch`

## 1.15.0

- Add standalone version

## 1.14.1

- Improve Text rendering

## 1.14.0

- add think and say to Sprite
- add display to Stage
- add whenClicked to Sprite
- add whenBackdropSwitches to Sprite

## 1.13.0

- add stage.removeSprites
- add stage.findSprites
- use CopyOnWriteArrayList instead of ArrayList

## 1.4.0

- add more timer methods
- add a timer example
