---
name: Weich den Felsen aus
translationOf: 48b8dfca89
---

# Weich den Felsen aus

Jedes Projekt bisher war ein einziger Bildschirm, der beim Starten losgeht und
nie endet. Richtige Spiele haben einen Titel, ein Spiel und einen Moment, in dem
sie dir sagen, wie du warst. In diesem Kapitel geht es um **mehrere Bildschirme
in einem Fenster**.

![ein Titelbildschirm, ein Alien, das fallenden Felsen ausweicht, und ein Game-Over-Bildschirm](/assets/dodge-the-rocks.gif)

Hier brauchst du keine heruntergeladene Datei.

## Schritt 1: Ein eigenes Fenster

Seit dem ersten Kapitel öffnet `main` ein Fenster und setzt eine Bühne hinein.
Eine Bühne ist ein Bildschirm deines Projekts. Das **Fenster** ist das Ding auf
deinem Desktop, in das der Bildschirm gezeichnet wird. Dieses Spiel bekommt drei
Bildschirme, einen Titel, das Spiel und einen Game-Over-Bildschirm, aber es hat
immer noch ein Fenster.

Bei mehr als einem Bildschirm hilft es, dem Fenster eine eigene Klasse zu geben,
die entscheidet, was zuerst gezeigt wird:

```java
import org.openpatch.scratch.*;

public class DodgeWindow extends Window {
  public DodgeWindow() {
    super(600, 400);
    this.setStage(new TitleStage("Weich den Felsen aus"));
  }

  public static void main(String[] args) {
    new DodgeWindow();
  }
}
```

Die Größe ist die des Fensters, und `setStage` sagt, welcher Bildschirm zuerst
gezeigt wird. Die Bühnen bekommen keine Größe, sie werden alle in dasselbe
Fenster gezeichnet.

:::alert{info}

Es gibt immer nur **ein** Fenster. Ein zweites `new Window(...)` ist ein Fehler,
und die Bibliothek sagt dir das. Bühnen kannst du so viele erzeugen, wie du
willst.

:::

## Schritt 2: Ein Bildschirm, der wartet

Der Titelbildschirm hat keine Figuren. Er besteht aus zwei Texten und einer
Sache, auf die er hört:

```java
import org.openpatch.scratch.*;

public class TitleStage extends Stage {
  public TitleStage(String message) {
    this.addBackdrop("background");

    Text title = new Text();
    title.setPosition(0, 60);
    title.setTextSize(30);
    title.setAlign(TextAlign.CENTER);
    title.showText(message);
    this.add(title);

    Text hint = new Text();
    hint.setPosition(0, 10);
    hint.setTextSize(18);
    hint.setAlign(TextAlign.CENTER);
    hint.showText("Leertaste zum Spielen");
    this.add(hint);
  }

  public void whenKeyPressed(KeyCode keyCode) {
    if (keyCode == KeyCode.SPACE) {
      Window.getInstance().setStage(new GameStage());
    }
  }
}
```

:::scratchblock
Wenn Taste [Leertaste v] gedrückt wird
:::

Bei zwei Dingen lohnt es sich, kurz anzuhalten.

`whenKeyPressed` auf einer **Bühne** ist derselbe Block, den du schon kennst, nur
hört ihn hier die Bühne statt einer Figur. Ein Titelbildschirm hat keine Figur,
an die man ihn hängen könnte. Genau deshalb können auch Bühnen zuhören.

Mit `Window.getInstance()` erreichst du das Fenster von überall in deinem
Projekt. Du hast es in `main` erzeugt, musst es aber nicht herumreichen: Es gibt
nur eines, also gibt die Bibliothek es dir, wenn du danach fragst.

Und die Meldung ist ein **Parameter**, das ist der ganze Trick dieses Kapitels.
Dieselbe Klasse ist der Titelbildschirm und der Game-Over-Bildschirm.

## Schritt 3: Das Spiel

Das Alien ist die Figur aus [Lauf los](/tutorials/make-it-walk), ein bisschen
kleiner und ein bisschen schneller:

```java
import org.openpatch.scratch.*;

public class Alien extends Sprite {
  public Alien() {
    this.addCostume("alienGreen_stand");
    this.addAnimation("walk", "alienGreen_walk%d", 2);
    this.setAnimationInterval(0.15);
    this.setSize(45);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setY(-140);
  }

  public void run() {
    boolean walking = false;

    if (this.isKeyPressed(KeyCode.RIGHT)) {
      this.setDirection(90);
      this.move(4);
      walking = true;
    }
    if (this.isKeyPressed(KeyCode.LEFT)) {
      this.setDirection(-90);
      this.move(4);
      walking = true;
    }

    if (walking) {
      this.playAnimation("walk");
    } else {
      this.switchCostume("alienGreen_stand");
    }

    this.ifOnEdgeBounce();
  }
}
```

Die Felsen fallen wie die Münzen in [Münzen fangen](/tutorials/catch-the-coins),
aber es gibt einen Punkt dafür, dass sie dich *verfehlen*, nicht dafür, dass sie
dich treffen:

```java
import org.openpatch.scratch.*;

public class Rock extends Sprite {
  public Rock() {
    this.addCostume("rock");
    this.setSize(40);
    this.dropFromTop();
  }

  private void dropFromTop() {
    this.setX(Random.randomInt(-280, 280));
    this.setY(Random.randomInt(220, 420));
  }

  public void run() {
    this.changeY(-3);

    if (this.isTouchingSprite(Alien.class)) {
      ((GameStage) this.getStage()).gameOver();
    }

    if (this.getY() < -200) {
      ((GameStage) this.getStage()).addDodge();
      this.dropFromTop();
    }
  }
}
```

Und die Bühne, auf der sie leben, zählt die Punkte, genau wie beim Fangspiel:

```java
import org.openpatch.scratch.*;

public class GameStage extends Stage {
  private Text scoreText = new Text();
  private int dodged = 0;

  public GameStage() {
    this.addBackdrop("background");

    this.scoreText.setPosition(0, 165);
    this.scoreText.setTextSize(20);
    this.scoreText.setAlign(TextAlign.CENTER);
    this.add(this.scoreText);
    this.showScore();

    this.add(new Alien());
    for (int i = 0; i < 3; i++) {
      this.add(new Rock());
    }
  }

  public void addDodge() {
    this.dodged = this.dodged + 1;
    this.showScore();
  }

  public void gameOver() {
    Window.getInstance().setStage(new TitleStage("Ausgewichen: " + this.dodged));
  }

  private void showScore() {
    this.scoreText.showText("Ausgewichen: " + this.dodged);
  }
}
```

Alle vier Klassen zusammen. Leertaste zum Starten, Pfeiltasten zum Ausweichen.
Wenn dich ein Felsen erwischt, wieder die Leertaste, auf einer Bühne, die
wirklich neu ist:

:::codebude{height="600px"}

```java DodgeWindow.java
import org.openpatch.scratch.*;

void main() {
  new DodgeWindow();
}

class DodgeWindow extends Window {
   public DodgeWindow() {
      super(600, 400);
      this.setStage(new TitleStage("Weich den Felsen aus"));
   }
}

class TitleStage extends Stage {
   public TitleStage(String message) {
      this.addBackdrop("background");

      Text title = new Text();
      title.setPosition(0, 60);
      title.setTextSize(30);
      title.setAlign(TextAlign.CENTER);
      title.showText(message);
      this.add(title);

      Text hint = new Text();
      hint.setPosition(0, -8);
      hint.setTextSize(18);
      hint.setAlign(TextAlign.CENTER);
      hint.showText("Leertaste zum Spielen");
      this.add(hint);
   }

   public void whenKeyPressed(KeyCode keyCode) {
      if (keyCode == KeyCode.SPACE) {
         Window.getInstance().setStage(new GameStage());
      }
   }
}

class GameStage extends Stage {
   private Text scoreText = new Text();
   private int dodged = 0;

   public GameStage() {
      this.addBackdrop("background");

      this.scoreText.setPosition(0, 165);
      this.scoreText.setTextSize(20);
      this.scoreText.setAlign(TextAlign.CENTER);
      this.add(this.scoreText);
      this.showScore();

      this.add(new Alien());
      for (int i = 0; i < 3; i++) {
         this.add(new Rock());
      }
   }

   public void addDodge() {
      this.dodged = this.dodged + 1;
      this.showScore();
   }

   public void gameOver() {
      Window.getInstance().setStage(new TitleStage("Ausgewichen: " + this.dodged));
   }

   private void showScore() {
      this.scoreText.showText("Ausgewichen: " + this.dodged);
   }
}

class Alien extends Sprite {
   public Alien() {
      this.addCostume("alienGreen_stand");
      this.addAnimation("walk", "alienGreen_walk%d", 2);
      this.setAnimationInterval(0.15);
      this.setSize(45);
      this.setRotationStyle(RotationStyle.LEFT_RIGHT);
      this.setY(-140);
   }

   public void run() {
      boolean walking = false;

      if (this.isKeyPressed(KeyCode.RIGHT)) {
         this.setDirection(90);
         this.move(4);
         walking = true;
      }
      if (this.isKeyPressed(KeyCode.LEFT)) {
         this.setDirection(-90);
         this.move(4);
         walking = true;
      }

      if (walking) {
         this.playAnimation("walk");
      } else {
         this.switchCostume("alienGreen_stand");
      }

      this.ifOnEdgeBounce();
   }
}

class Rock extends Sprite {
   public Rock() {
      this.addCostume("rock");
      this.setSize(40);
      this.dropFromTop();
   }

   private void dropFromTop() {
      this.setX(Random.randomInt(-280, 280));
      this.setY(Random.randomInt(220, 420));
   }

   public void run() {
      this.changeY(-3);

      if (this.isTouchingSprite(Alien.class)) {
         ((GameStage) this.getStage()).gameOver();
      }

      if (this.getY() < -200) {
         ((GameStage) this.getStage()).addDodge();
         this.dropFromTop();
      }
   }
}
```

:::

Achte darauf, was `gameOver` **nicht** tut. Es hält die Felsen nicht an, setzt
die Punkte nicht zurück und stellt das Alien nicht wieder in die Mitte. Es baut
eine `TitleStage` und gibt sie dem Fenster, und das alte Spiel mit Alien,
Felsen, Punkten und allem ist einfach weg.

**Zwischenstand prüfen.** Klicke ins Spielfeld. Drücke die Leertaste, weiche
einem Felsen aus und lass dich dann treffen. Du solltest den Titelbildschirm,
das Spiel und schließlich den Game-Over-Bildschirm sehen.

## Schritt 4: Neu anfangen kostet nichts

Drückst du auf dem Game-Over-Bildschirm die Leertaste, führt `TitleStage`
wieder `Window.getInstance().setStage(new GameStage())` aus. Dieses `new` gibt
dir eine brandneue Bühne: neue Punkte bei null, ein neues Alien an seinem
Startplatz, drei neue Felsen auf neuen zufälligen Höhen.

Deshalb lohnen sich Bildschirme. Ein Spiel von Hand zurückzusetzen heißt, an
jede einzelne Sache zu denken, die sich beim Spielen geändert hat, und der
Fehler, wenn man eine vergisst, ist mühsam zu finden. Den ganzen Bildschirm
wegzuwerfen und einen neuen zu bauen, kann nichts vergessen.

:::alert{info}

In Scratch ist ein Projekt eine Bühne, und neu anfangen heißt, jede Variable oben
im Skript mit der grünen Flagge von Hand zurückzusetzen. Einen Bildschirm
wegwerfen und einen neuen machen zu können, ist eine der wenigen Stellen, an
denen die Java-Fassung wirklich einfacher ist als die Blöcke.

:::

## Das fertige Projekt

Wenn etwas nicht läuft, kannst du mit der fertigen Fassung vergleichen. Sie
braucht keine Dateien, nur die Bibliothek.

::archive[Projekt: Weich den Felsen aus 100 %]{name="dodge-the-rocks-100"}

## Zum Ausprobieren

Teste deine Änderung auch nach einem Neustart. Zeig, wo der neue
Spielzustand angelegt wird.

### Ein Felsen, zwei Felsen

Der Game-Over-Bildschirm sagt „Ausgewichen: 1“. Lass ihn „1 Felsen
ausgewichen“ und „2 Felsen ausgewichen“ sagen, und bei keinem „Keinem Felsen
ausgewichen“.

:::collapsible{title="Tipp"}
Bau den Text in `gameOver` mit einem `if`: einen Text, wenn `dodged` `0` ist,
einen anderen sonst.
:::

:::collapsible{title="Lösung"}

```java
public void gameOver() {
  String text = this.dodged + " Felsen ausgewichen";
  if (this.dodged == 0) {
    text = "Keinem Felsen ausgewichen";
  }
  Window.getInstance().setStage(new TitleStage(text));
}
```

:::

### Ein Hilfebildschirm

Füge zwischen Titel und Spiel einen Bildschirm ein, der die Steuerung erklärt,
und lass die Leertaste durch Titel, Hilfe und Spiel führen.

:::collapsible{title="Tipp"}
Ein Bildschirm ist eine Bühne. Schreib eine `HelpStage` wie `TitleStage`, und
lass die Leertaste auf dem Titelbildschirm die Hilfe statt des Spiels öffnen.
:::

:::collapsible{title="Lösung"}

```java
import org.openpatch.scratch.*;

public class HelpStage extends Stage {
  public HelpStage() {
    this.addBackdrop("background");

    Text help = new Text();
    help.setPosition(0, 20);
    help.setTextSize(18);
    help.setAlign(TextAlign.CENTER);
    help.showText("Bewege dich mit den Pfeiltasten. Lass dich nicht treffen!");
    this.add(help);
  }

  public void whenKeyPressed(KeyCode keyCode) {
    if (keyCode == KeyCode.SPACE) {
      Window.getInstance().setStage(new GameStage());
    }
  }
}
```

In `TitleStage` öffnet die Leertaste jetzt die Hilfe:

```java
public void whenKeyPressed(KeyCode keyCode) {
  if (keyCode == KeyCode.SPACE) {
    Window.getInstance().setStage(new HelpStage());
  }
}
```

:::

### Schnellere Felsen

Mach die Felsen schneller, je höher die Punktzahl wird.

:::collapsible{title="Tipp"}
`dodged` liegt auf der Bühne, und die Felsen kommen schon an die Bühne heran: Sie
rufen dort `addDodge` auf. Gib `GameStage` eine Methode, die `dodged`
zurückgibt, und lass die Felsen sie in `changeY` benutzen.
:::

:::collapsible{title="Lösung"}
In `GameStage`:

```java
public int getDodged() {
  return this.dodged;
}
```

In `run()` von `Rock`, statt `this.changeY(-3);`:

```java
GameStage game = (GameStage) this.getStage();
this.changeY(-3 - game.getDodged() / 5.0);
```

Alle fünf Felsen, denen du ausgewichen bist, fallen die Felsen einen Schritt pro
Bild schneller.
:::

### Bestleistung

Merk dir die bisher beste Punktzahl. Sie kann nicht in `GameStage` stehen, weil
dieses Objekt nach jedem Spiel weggeworfen wird. Wo muss sie stattdessen hin?

:::collapsible{title="Tipp"}
Sie muss an einer Stelle stehen, die nicht weggeworfen wird. Das Fenster bleibt
das ganze Programm lang. Oder du benutzt ein `static`-Attribut: Es gehört zur
Klasse, nicht zu einem Objekt. Es gibt also nur eines, egal wie viele Spiele
gespielt werden.
:::

:::collapsible{title="Lösung"}
In `GameStage`:

```java
private static int best = 0;

public void gameOver() {
  if (this.dodged > best) {
    best = this.dodged;
  }
  Window.getInstance().setStage(new TitleStage("Ausgewichen: " + this.dodged + ". Rekord: " + best));
}
```

:::
