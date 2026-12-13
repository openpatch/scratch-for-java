---
name: Coming from Scratch
index: 30
---

# Coming from Scratch

You know Scratch? Then you know most of Scratch for Java already. This section
has three parts:

- **This page:** which Java line replaces which block.
- **[Differences to Scratch](/coming-from-scratch/differences):** the few places
  where Java asks you to think differently. Read it before your first game.
- **[Continue a Scratch project](/coming-from-scratch/continue-a-project):** bring
  an `.sb3` file into Studio and finish it in Java.

## Cheat sheet

Inside a sprite or stage class, every method is called on `this`:
`move (10) steps` becomes `this.move(10);`. Each line ends with a semicolon. Look a method up in the [documentation](/reference) to see
the block, an explanation and an example you can run.

:::alert{info}
Times are in **seconds**, as in Scratch: `0.5` is half a second.
:::

### Events

| Scratch | Java |
| --- | --- |
| :scratchblock[when green flag clicked] (setting up) | the constructor: `public Cat() { ... }` |
| :scratchblock[when green flag clicked] :scratchblock[forever] | `public void run() { ... }` |
| :scratchblock[when [space v] key pressed] | `public void whenKeyPressed(KeyCode key) { if (key == KeyCode.SPACE) { ... } }` |
| :scratchblock[when this sprite clicked] | `public void whenClicked() { ... }` |
| :scratchblock[when stage clicked] | in the stage: `public void whenMouseClicked(MouseCode button) { ... }` |
| :scratchblock[when backdrop switches to [night v]] | `public void whenBackdropSwitches(String name) { if (name.equals("night")) { ... } }` |
| :scratchblock[broadcast [start v]] | `this.broadcast("start");` |
| :scratchblock[when I receive [start v]] | `public void whenIReceive(String message) { if (message.equals("start")) { ... } }` |

### Motion

| Scratch | Java |
| --- | --- |
| :scratchblock[move (10) steps] | `this.move(10);` |
| :scratchblock[turn cw (15) degrees] | `this.turnRight(15);` |
| :scratchblock[turn ccw (15) degrees] | `this.turnLeft(15);` |
| :scratchblock[go to x: (0) y: (0)] | `this.setPosition(0, 0);` |
| :scratchblock[go to [random position v]] | `this.goToRandomPosition();` |
| :scratchblock[go to [mouse-pointer v]] | `this.goToMousePointer();` |
| :scratchblock[glide (1) secs to x: (100) y: (0)] | `this.glide(1, 100, 0);` |
| :scratchblock[point in direction (90)] | `this.setDirection(90);` |
| :scratchblock[point towards [mouse-pointer v]] | `this.pointTowardsMousePointer();` |
| :scratchblock[change x by (10)] | `this.changeX(10);` |
| :scratchblock[set x to (0)] | `this.setX(0);` |
| :scratchblock[change y by (10)] | `this.changeY(10);` |
| :scratchblock[set y to (0)] | `this.setY(0);` |
| :scratchblock[if on edge, bounce] | `this.ifOnEdgeBounce();` |
| :scratchblock[set rotation style [left-right v]] | `this.setRotationStyle(RotationStyle.LEFT_RIGHT);` |
| :scratchblock[(x position)] :scratchblock[(y position)] :scratchblock[(direction)] | `this.getX()`, `this.getY()`, `this.getDirection()` |

### Looks

| Scratch | Java |
| --- | --- |
| :scratchblock[say [Hello!] for (2) seconds] | `this.say("Hello!", 2);` |
| :scratchblock[say [Hello!]] | `this.say("Hello!");` |
| :scratchblock[think [Hmm...]] | `this.think("Hmm...");` |
| *(adding a costume)* | in the constructor: `this.addCostume("bunny1_stand");` |
| :scratchblock[switch costume to [bunny1_jump v]] | `this.switchCostume("bunny1_jump");` |
| :scratchblock[next costume] | `this.nextCostume();` |
| *(adding a backdrop)* | in the stage's constructor: `this.addBackdrop("background");` |
| :scratchblock[switch backdrop to [night v]] | in the stage: `this.switchBackdrop("night");` |
| :scratchblock[next backdrop] | in the stage: `this.nextBackdrop();` |
| :scratchblock[change size by (10)] | `this.changeSize(10);` |
| :scratchblock[set size to (50) %] | `this.setSize(50);` |
| :scratchblock[change [color v] effect by (25)] | `this.changeColorEffect(25);` |
| :scratchblock[set [ghost v] effect to (50)] | `this.setTransparency(50);` |
| :scratchblock[show] :scratchblock[hide] | `this.show();` / `this.hide();` |
| :scratchblock[go to [front v] layer] | `this.goToFrontLayer();` |
| :scratchblock[(costume [name v])] :scratchblock[(size)] | `this.getCurrentCostumeName()`, `this.getSize()` |

### Sound

| Scratch | Java |
| --- | --- |
| *(adding a sound)* | in the constructor: `this.addSound("handleCoins");` |
| :scratchblock[start sound [handleCoins v]] | `this.playSound("handleCoins");` |
| :scratchblock[stop all sounds] | `this.stopAllSounds();` |
| :scratchblock[set volume to (50) %] | `this.setVolume(50);` |
| :scratchblock[change volume by (-10)] | `this.changeVolume(-10);` |

### Control

| Scratch | Java |
| --- | --- |
| :scratchblock[forever] | `run()` is already repeated, see [Differences to Scratch](/coming-from-scratch/differences) |
| :scratchblock[wait (1) seconds] | `if (this.getTimer().every(1)) { ... }` inside `run()` |
| :scratchblock[repeat (10)] | `for (int i = 0; i < 10; i++) { ... }` |
| :scratchblock[if <> then] | `if (...) { ... }` |
| :scratchblock[if <> then] … else | `if (...) { ... } else { ... }` |
| :scratchblock[wait until <>] | `if (...) { ... }` inside `run()`: it is checked again every tick (60 times a second) |
| :scratchblock[repeat until <>] | `while (!...) { ... }`, but never inside `run()`. Usually an `if` in `run()` is what you want. |
| :scratchblock[stop [all v]] | `Window.getInstance().exit();` |
| :scratchblock[create clone of [myself v]] | `this.createClone();` |
| :scratchblock[when I start as a clone] | `public void whenStartsAsClone() { ... }` |
| :scratchblock[delete this clone] | `this.deleteThisClone();` |

### Sensing

| Scratch | Java |
| --- | --- |
| :scratchblock[<touching [Coin v]?>] | `this.isTouchingSprite(Coin.class)` |
| :scratchblock[<touching [mouse-pointer v]?>] | `this.isTouchingMousePointer()` |
| :scratchblock[<touching [edge v]?>] | `this.isTouchingEdge()` |
| :scratchblock[(distance to [mouse-pointer v])] | `this.distanceToMousePointer()` |
| :scratchblock[ask [What's your name?] and wait] | `this.ask("What's your name?");` and wait for `this.isAsking()` to become false |
| :scratchblock[(answer)] | `this.getAnswer()` |
| :scratchblock[<key [space v] pressed?>] | `this.isKeyPressed(KeyCode.SPACE)` |
| :scratchblock[<mouse down?>] | `this.isMouseDown()` |
| :scratchblock[set drag mode [draggable v]] | `this.setDraggable(true);`, then `whenDropped()` is called where it is let go |
| :scratchblock[(mouse x)] :scratchblock[(mouse y)] | `this.getMouseX()`, `this.getMouseY()` |
| :scratchblock[(timer)] | `this.getTimer().getSeconds()` |
| :scratchblock[reset timer] | `this.getTimer().reset();`, then `this.getTimer().after(30)` is true after 30 seconds |

### Operators

| Scratch | Java |
| --- | --- |
| :scratchblock[(() + ())] :scratchblock[(() - ())] :scratchblock[(() * ())] :scratchblock[(() / ())] | `a + b`, `a - b`, `a * b`, `a / b` (careful: `7 / 2` is `3`, but `7.0 / 2` is `3.5`) |
| :scratchblock[(pick random (1) to (10))] | `this.pickRandom(1, 10)` |
| :scratchblock[<() > ()>] :scratchblock[<() < ()>] | `a > b`, `a < b` |
| :scratchblock[<() = ()>] for numbers | `a == b` |
| :scratchblock[<[] = []>] for text | `a.equals(b)` |
| :scratchblock[<<> and <>>] :scratchblock[<<> or <>>] :scratchblock[<not <>>] | `... && ...`, `... \|\| ...`, `!...` |
| :scratchblock[(join [Hello ] [world])] | `"Hello " + "world"` |
| :scratchblock[(letter (1) of [apple])] | `"apple".charAt(0)`: Java counts from 0 |
| :scratchblock[(length of [apple])] | `"apple".length()` |
| :scratchblock[<[apple] contains [a]?>] | `"apple".contains("a")` |
| :scratchblock[(() mod ())] | `a % b` |
| :scratchblock[(round (2.6))] | `Operators.round(2.6)` |
| :scratchblock[([sqrt v] of (9))] | `Operators.sqrtOf(9)` |

### Variables

A variable for one sprite goes at the top of its class. A variable for all
sprites goes into the stage. [Differences to Scratch](/coming-from-scratch/differences#variables-belong-to-an-object)
shows both.

| Scratch | Java |
| --- | --- |
| make a variable [score] | `private int score = 0;` at the top of the class (`int` for whole numbers, `double` for decimals, `String` for text, `boolean` for true/false) |
| :scratchblock[set [score v] to (0)] | `this.score = 0;` |
| :scratchblock[change [score v] by (1)] | `this.score = this.score + 1;` |
| :scratchblock[show variable [score v]] | `this.showVariable("score", () -> this.score);` |
| make a list [names] | `private ArrayList<String> names = new ArrayList<>();` with `import java.util.ArrayList;` |
| :scratchblock[add [Ada] to [names v]] | `this.names.add("Ada");` |
| :scratchblock[(item (1) of [names v])] | `this.names.get(0)`: counting starts at 0 |
| :scratchblock[(length of [names v])] | `this.names.size()` |

### Pen

Every sprite has a pen of its own, which draws wherever the sprite goes.

| Scratch | Java |
| --- | --- |
| :scratchblock[pen down] :scratchblock[pen up] | `this.getPen().down();` / `this.getPen().up();` |
| :scratchblock[set pen size to (5)] | `this.getPen().setSize(5);` |
| :scratchblock[erase all] | in the stage: `this.eraseAll();` |
| :scratchblock[stamp] | `this.stamp();` |
