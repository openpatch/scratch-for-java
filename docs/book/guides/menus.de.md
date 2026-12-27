---
name: Menüs und Pausemenüs
translationOf: f28b13e241
---

# Menüs und Pausemenüs

Knöpfe, Schalter, Schieberegler und Auswahlen sind fertige Figuren. Spieler
bedienen sie mit der Maus, der Tastatur oder einem Controller. Du sagst nur, was
jedes Element tut.

## Ein Einstellungsmenü

Klicke auf die Bühne. Benutze dann die Maus oder die Pfeiltasten und Enter:

:::codebude{height="440px"}

```java Settings.java
import org.openpatch.scratch.*;
import org.openpatch.scratch.ui.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Settings());
}

class Settings extends Stage {
  public Settings() {
    this.setColor(30, 30, 60);

    Slider music = new Slider("Musik", 0, 100, 50) {
      public void whenChanged(double value) {
        Window.getInstance().setMusicVolume(value);
      }
    };
    music.setPosition(0, 120);

    Toggle sound = new Toggle("Klänge", true) {
      public void whenChanged(boolean on) {
        Window.getInstance().setSoundVolume(on ? 100 : 0);
      }
    };
    sound.setPosition(0, 50);

    Choice level = new Choice("Schwierigkeit", "Leicht", "Normal", "Schwer");
    level.setPosition(0, -20);

    Button start = new Button("Start") {
      public void whenPressed() {
        this.setLabel("Start: " + level.getSelected());
      }
    };
    start.setPosition(0, -110);

    this.add(music);
    this.add(sound);
    this.add(level);
    this.add(start);
    music.focus();
  }
}
```

:::

Jedes Element wird mit `new` erzeugt, und der Code in `{ … }` direkt dahinter
sagt, was passiert:

| Element | Wird geändert durch | Du schreibst |
| --- | --- | --- |
| `Button("Start")` | Klick, Enter, Leertaste, A | `whenPressed()` |
| `Toggle("Klänge", true)` | Klick, Enter, Leertaste, A | `whenChanged(boolean on)` |
| `Slider("Musik", 0, 100, 50)` | links und rechts, Klicken oder Ziehen | `whenChanged(double value)` |
| `Choice("Schwierigkeit", "Leicht", …)` | links und rechts oder ein Klick | `whenChanged(String option)` |

- Die Pfeiltasten (oder das Steuerkreuz) bewegen die Markierung zum nächsten
  Element in dieser Richtung. `focus()` bestimmt, wo sie anfängt.
- `getSelected()`, `getValue()` und `isOn()` fragen nach der aktuellen
  Einstellung.
- Es sind Figuren: `setPosition`, `hide` und `remove` funktionieren wie
  gewohnt.
- `setLabel` ändert den Text, `setEnabled(false)` graut ein Element aus.
- `setBackgroundColor`, `setFocusColor` und `setTextColor` ändern die Farben.

## Ein Pausemenü

Ein Pausemenü ist eine eigene Bühne. `pauseWith(menu)` zeigt es über dem Spiel.
Das Spiel steht still und scheint abgedunkelt durch. `close()` auf dem Menü lässt
das Spiel dort weiterlaufen, wo es stand. Klicke auf die Bühne und drücke
Escape:

:::codebude{height="440px"}

```java Pause.java
import org.openpatch.scratch.*;
import org.openpatch.scratch.actions.*;
import org.openpatch.scratch.ui.*;

void main() {
  Window window = new Window(480, 360);
  window.setStage(new Level());
}

class Level extends Stage implements ActionListener {
  public Level() {
    this.addBackdrop("background");
    this.add(new Runner());
    this.display("Escape: Pause");
  }

  public void whenActionPressed(String action) {
    if (action.equals("ui_back")) {
      this.pauseWith(new PauseMenu());
    }
  }
}

class Runner extends Sprite {
  public Runner() {
    this.addAnimation("walk", "alienGreen_walk%d", 2);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
    this.setY(-80);
  }

  public void run() {
    this.playAnimation("walk");
    this.move(3);
    this.ifOnEdgeBounce();
  }
}

class PauseMenu extends Stage implements ActionListener {
  public PauseMenu() {
    Button resume = new Button("Weiter") {
      public void whenPressed() {
        this.getStage().close();
      }
    };
    resume.setPosition(0, 30);

    Button restart = new Button("Neu starten") {
      public void whenPressed() {
        Window.getInstance().setStage(new Level());
      }
    };
    restart.setPosition(0, -40);

    this.add(resume);
    this.add(restart);
    resume.focus();
  }

  public void whenActionPressed(String action) {
    if (action.equals("ui_back")) {
      this.close();
    }
  }
}
```

:::

- `ui_back` ist Escape, die Rücktaste oder B auf einem Controller. Es ist eine
  der [Aktionen](/guides/input#aktionen), die jedes Spiel hat.
- Solange das Menü offen ist, läuft nur das Menü und hört die Tasten. Musik,
  Klänge und Timer laufen weiter.
- `getPausedStage()` auf dem Menü gibt dir das Spiel, das es pausiert hat.
- `setStage` mit einer anderen Bühne, wie bei „Neu starten“, schließt das Menü
  mit.
- Es gibt nur ein Menü zur Zeit.

## Weiter

- [Pausemenü-Beispiel](/examples/pause-menu): ein ganzes Spiel mit
  Einstellungen, Tastenwahl und Vollbild
- [Speichern](/guides/saving): die Einstellungen für das nächste Mal behalten
- [Button](/reference/ui/Button), [Slider](/reference/ui/Slider) und
  [pauseWith](/reference/Stage/pauseWith) in der Referenz
