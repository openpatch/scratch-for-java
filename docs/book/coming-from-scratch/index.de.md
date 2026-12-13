---
name: Von Scratch kommend
translationOf: 546c929081
---

# Von Scratch kommend

Du kennst Scratch? Dann kennst du schon das meiste von Scratch for Java. Dieser
Abschnitt hat drei Teile:

- **Diese Seite:** welche Java-Zeile welchen Block ersetzt.
- **[Unterschiede zu Scratch](/coming-from-scratch/differences):** die wenigen
  Stellen, an denen Java anderes Denken verlangt. Lies sie vor deinem ersten
  Spiel.
- **[Ein Scratch-Projekt fortsetzen](/coming-from-scratch/continue-a-project):**
  eine `.sb3`-Datei in Studio holen und in Java fertig machen.

## Spickzettel

In einer Figuren- oder Bühnenklasse wird jede Methode an `this` aufgerufen: Aus
`gehe (10) er Schritt` wird `this.move(10);`. Jede Zeile endet mit einem
Semikolon. Schlag eine Methode in der [Referenz](/reference) nach, um den Block,
eine Erklärung und ein Beispiel zum Ausprobieren zu sehen.

:::alert{info}
Zeiten sind in **Sekunden** angegeben, wie in Scratch: `0.5` ist eine halbe
Sekunde.
:::

### Ereignisse

| Scratch | Java |
| --- | --- |
| :scratchblock[Wenn @greenFlag angeklickt wird] (zum Einrichten) | der Konstruktor: `public Cat() { ... }` |
| :scratchblock[Wenn @greenFlag angeklickt wird] :scratchblock[wiederhole fortlaufend] | `public void run() { ... }` |
| :scratchblock[Wenn Taste [Leertaste v] gedrückt wird] | `public void whenKeyPressed(KeyCode key) { if (key == KeyCode.SPACE) { ... } }` |
| :scratchblock[Wenn diese Figur angeklickt wird] | `public void whenClicked() { ... }` |
| :scratchblock[Wenn die Bühne angeklickt wird] | in der Bühne: `public void whenMouseClicked(MouseCode button) { ... }` |
| :scratchblock[Wenn das Bühnenbild zu [Nacht v] wechselt] | `public void whenBackdropSwitches(String name) { if (name.equals("Nacht")) { ... } }` |
| :scratchblock[sende [start v] an alle] | `this.broadcast("start");` |
| :scratchblock[Wenn ich [start v] empfange] | `public void whenIReceive(String message) { if (message.equals("start")) { ... } }` |

### Bewegung

| Scratch | Java |
| --- | --- |
| :scratchblock[gehe (10) er Schritt] | `this.move(10);` |
| :scratchblock[drehe dich @turnRight um (15) Grad] | `this.turnRight(15);` |
| :scratchblock[drehe dich @turnLeft um (15) Grad] | `this.turnLeft(15);` |
| :scratchblock[gehe zu x: (0) y: (0)] | `this.setPosition(0, 0);` |
| :scratchblock[gehe zu [Zufallsposition v]] | `this.goToRandomPosition();` |
| :scratchblock[gehe zu [Mauszeiger v]] | `this.goToMousePointer();` |
| :scratchblock[gleite in (1) Sek. zu x:(100)  y:(0)] | `this.glide(1, 100, 0);` |
| :scratchblock[setze Richtung auf (90) Grad] | `this.setDirection(90);` |
| :scratchblock[drehe dich zu [Mauszeiger v]] | `this.pointTowardsMousePointer();` |
| :scratchblock[ändere x um (10)] | `this.changeX(10);` |
| :scratchblock[setze x auf (0)] | `this.setX(0);` |
| :scratchblock[ändere y um (10)] | `this.changeY(10);` |
| :scratchblock[setze y auf (0)] | `this.setY(0);` |
| :scratchblock[pralle vom Rand ab] | `this.ifOnEdgeBounce();` |
| :scratchblock[setze Drehtyp auf [links-rechts v]] | `this.setRotationStyle(RotationStyle.LEFT_RIGHT);` |
| :scratchblock[(x-Position)] :scratchblock[(y-Position)] :scratchblock[(Richtung)] | `this.getX()`, `this.getY()`, `this.getDirection()` |

### Aussehen

| Scratch | Java |
| --- | --- |
| :scratchblock[sage [Hallo!] für (2) Sekunden] | `this.say("Hallo!", 2);` |
| :scratchblock[sage [Hallo!]] | `this.say("Hallo!");` |
| :scratchblock[denke [Hmm...]] | `this.think("Hmm...");` |
| *(ein Kostüm hinzufügen)* | im Konstruktor: `this.addCostume("bunny1_stand");` |
| :scratchblock[wechsle zu Kostüm [bunny1_jump v]] | `this.switchCostume("bunny1_jump");` |
| :scratchblock[wechsle zum nächsten Kostüm] | `this.nextCostume();` |
| *(ein Bühnenbild hinzufügen)* | im Konstruktor der Bühne: `this.addBackdrop("background");` |
| :scratchblock[wechsle zu Bühnenbild [Nacht v]] | in der Bühne: `this.switchBackdrop("Nacht");` |
| :scratchblock[wechsle zum nächsten Bühnenbild] | in der Bühne: `this.nextBackdrop();` |
| :scratchblock[ändere Größe um (10)] | `this.changeSize(10);` |
| :scratchblock[setze Größe auf (50)] | `this.setSize(50);` |
| :scratchblock[ändere Effekt [Farbe v] um (25)] | `this.changeColorEffect(25);` |
| :scratchblock[setze Effekt [Durchsichtigkeit v] auf (50)] | `this.setTransparency(50);` |
| :scratchblock[zeige dich] :scratchblock[verstecke dich] | `this.show();` / `this.hide();` |
| :scratchblock[gehe zu [vorderste v] Ebene] | `this.goToFrontLayer();` |
| :scratchblock[(Kostüm [name v])] :scratchblock[(Größe)] | `this.getCurrentCostumeName()`, `this.getSize()` |

### Klang

| Scratch | Java |
| --- | --- |
| *(einen Klang hinzufügen)* | im Konstruktor: `this.addSound("handleCoins");` |
| :scratchblock[spiele Klang [handleCoins v]] | `this.playSound("handleCoins");` |
| :scratchblock[stoppe alle Klänge] | `this.stopAllSounds();` |
| :scratchblock[setze Lautstärke auf (50)%] | `this.setVolume(50);` |
| :scratchblock[ändere Lautstärke um (-10)] | `this.changeVolume(-10);` |

### Steuerung

| Scratch | Java |
| --- | --- |
| :scratchblock[wiederhole fortlaufend] | `run()` wird schon wiederholt, siehe [Unterschiede zu Scratch](/coming-from-scratch/differences) |
| :scratchblock[warte (1) Sekunden] | `if (this.getTimer().every(1)) { ... }` in `run()` |
| :scratchblock[wiederhole (10) mal] | `for (int i = 0; i < 10; i++) { ... }` |
| :scratchblock[falls <>, dann] | `if (...) { ... }` |
| :scratchblock[falls <>, dann] … sonst | `if (...) { ... } else { ... }` |
| :scratchblock[warte bis <>] | `if (...) { ... }` in `run()`: Es wird in jedem Bild neu geprüft (60-mal pro Sekunde) |
| :scratchblock[wiederhole bis <>] | `while (!...) { ... }`, aber nie in `run()`. Meistens ist ein `if` in `run()` das, was du willst. |
| :scratchblock[stoppe [alles v]] | `Window.getInstance().exit();` |
| :scratchblock[erzeuge Klon von [mir selbst v]] | `this.createClone();` |
| :scratchblock[Wenn ich als Klon entstehe] | `public void whenStartsAsClone() { ... }` |
| :scratchblock[lösche diesen Klon] | `this.deleteThisClone();` |

### Fühlen

| Scratch | Java |
| --- | --- |
| :scratchblock[<wird [Coin v] berührt?>] | `this.isTouchingSprite(Coin.class)` |
| :scratchblock[<wird [Mauszeiger v] berührt?>] | `this.isTouchingMousePointer()` |
| :scratchblock[<wird [Rand v] berührt?>] | `this.isTouchingEdge()` |
| :scratchblock[(Entfernung von [Mauszeiger v])] | `this.distanceToMousePointer()` |
| :scratchblock[frage [Wie heißt du?] und warte] | `this.ask("Wie heißt du?");` und warten, bis `this.isAsking()` falsch wird |
| :scratchblock[(Antwort)] | `this.getAnswer()` |
| :scratchblock[<Taste [Leertaste v] gedrückt?>] | `this.isKeyPressed(KeyCode.SPACE)` |
| :scratchblock[<Maustaste gedrückt?>] | `this.isMouseDown()` |
| :scratchblock[setze Ziehbarkeit auf [ziehbar v]] | `this.setDraggable(true);`, danach wird `whenDropped()` aufgerufen, wo sie losgelassen wird |
| :scratchblock[(Maus x-Position)] :scratchblock[(Maus y-Position)] | `this.getMouseX()`, `this.getMouseY()` |
| :scratchblock[(Stoppuhr)] | `this.getTimer().getSeconds()` |
| :scratchblock[setze Stoppuhr zurück] | `this.getTimer().reset();`, danach ist `this.getTimer().after(30)` nach 30 Sekunden wahr |

### Operatoren

| Scratch | Java |
| --- | --- |
| :scratchblock[(() + ())] :scratchblock[(() - ())] :scratchblock[(() * ())] :scratchblock[(() / ())] | `a + b`, `a - b`, `a * b`, `a / b` (Vorsicht: `7 / 2` ist `3`, aber `7.0 / 2` ist `3.5`) |
| :scratchblock[(Zufallszahl von (1) bis (10))] | `this.pickRandom(1, 10)` |
| :scratchblock[<() > ()>] :scratchblock[<() < ()>] | `a > b`, `a < b` |
| :scratchblock[<() = ()>] bei Zahlen | `a == b` |
| :scratchblock[<[] = []>] bei Text | `a.equals(b)` |
| :scratchblock[<<> und <>>] :scratchblock[<<> oder <>>] :scratchblock[<nicht <>>] | `... && ...`, `... \|\| ...`, `!...` |
| :scratchblock[(verbinde [Hallo ] und [Welt])] | `"Hallo " + "Welt"` |
| :scratchblock[(Zeichen (1) von [Apfel])] | `"Apfel".charAt(0)`: Java zählt ab 0 |
| :scratchblock[(Länge von [Apfel])] | `"Apfel".length()` |
| :scratchblock[<[Apfel] enthält [a]?>] | `"Apfel".contains("a")` |
| :scratchblock[(() mod ())] | `a % b` |
| :scratchblock[((2.6) gerundet)] | `Operators.round(2.6)` |
| :scratchblock[([Wurzel v] von (9))] | `Operators.sqrtOf(9)` |

### Variablen

Eine Variable für eine Figur steht oben in ihrer Klasse. Eine Variable für alle
Figuren gehört in die Bühne.
[Unterschiede zu Scratch](/coming-from-scratch/differences#variablen-gehren-zu-einem-objekt)
zeigt beides.

| Scratch | Java |
| --- | --- |
| Neue Variable [score] | `private int score = 0;` oben in der Klasse (`int` für ganze Zahlen, `double` für Kommazahlen, `String` für Text, `boolean` für wahr/falsch) |
| :scratchblock[setze [score v] auf (0)] | `this.score = 0;` |
| :scratchblock[ändere [score v] um (1)] | `this.score = this.score + 1;` |
| :scratchblock[zeige Variable [score v]] | `this.showVariable("score", () -> this.score);` |
| Neue Liste [names] | `private ArrayList<String> names = new ArrayList<>();` mit `import java.util.ArrayList;` |
| :scratchblock[füge [Ada] zu [names v] hinzu] | `this.names.add("Ada");` |
| :scratchblock[(Element (1) von [names v])] | `this.names.get(0)`: Gezählt wird ab 0 |
| :scratchblock[(Länge von [names v])] | `this.names.size()` |

### Malstift

Jede Figur hat ihren eigenen Stift, der überall zeichnet, wo die Figur hingeht.

| Scratch | Java |
| --- | --- |
| :scratchblock[schalte Stift ein] :scratchblock[schalte Stift aus] | `this.getPen().down();` / `this.getPen().up();` |
| :scratchblock[setze Stiftdicke auf (5)] | `this.getPen().setSize(5);` |
| :scratchblock[lösche alles] | in der Bühne: `this.eraseAll();` |
| :scratchblock[hinterlasse Abdruck] | `this.stamp();` |
