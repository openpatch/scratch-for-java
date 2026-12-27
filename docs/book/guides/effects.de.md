---
name: Effekte
translationOf: 40a9ee4ef2
---

# Effekte

Effekte ändern, wie eine Figur aussieht, ohne ein neues Kostüm: ein Aufblitzen,
wenn sie getroffen wird, ein Geist, der verblasst, ein roter Ton für einen
wütenden Gegner.

## Farbe, Durchsichtigkeit und Tönung

Bewege die Maus über die Bühne nach links und rechts:

:::codebude{height="440px"}

```java Ghosts.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.addBackdrop("background");
  for (int i = 0; i < 3; i++) {
    Ghost ghost = new Ghost(i);
    ghost.setPosition(-150 + i * 150, 0);
    stage.add(ghost);
  }
  window.setStage(stage);
}

class Ghost extends Sprite {
  private int kind;

  public Ghost(int kind) {
    this.kind = kind;
    this.addCostume("alienBeige_stand");
  }

  public void run() {
    // 0 am linken Rand, 100 am rechten Rand
    double amount = (this.getMouseX() + 240) / 480 * 100;
    if (this.kind == 0) {
      this.setColorEffect(amount * 2);
    } else if (this.kind == 1) {
      this.setTransparency(amount);
    } else {
      this.setTint(255, 255 - amount * 2.5, 255 - amount * 2.5);
    }
  }
}
```

:::

| Methode | Was sie tut |
| --- | --- |
| `setColorEffect(50)` | Farbeffekt aus Scratch: verschiebt alle Farben. Bei 200 ist er einmal herum. |
| `setTransparency(50)` | Durchsichtigkeit aus Scratch: 0 ist deckend, 100 unsichtbar. |
| `setTint(255, 0, 0)` | behält nur das Rot des Kostüms. Weiß (255, 255, 255) heißt keine Tönung. |

`changeColorEffect` und `changeTransparency` ändern um einen Betrag, wie in
Scratch. Die Bühne hat dieselben Methoden.

## Shader

Ein Shader ist ein kleines Programm, das die Grafikkarte für jedes Pixel einer
Figur oder der Bühne ausführt. Er kann weichzeichnen, verpixeln, leuchten
lassen oder wabern. Shader schreibt man in GLSL, in eine `.frag`-Datei:

```glsl
uniform vec2 pixels;

void main(void) {
  vec2 p = uv;
  p.x -= mod(p.x, 1.0 / pixels.x);
  p.y -= mod(p.y, 1.0 / pixels.y);
  color = texture(costume, p);
}
```

`uv` ist die Stelle im Kostüm, von 0 bis 1. `costume` ist sein Bild. `color`
ist, was aus dem Pixel wird. `pixels` ist ein Wert, den dein Java-Code setzt:

:::codebude{height="440px"}

::file{path="pixelate.frag" src="/examples/shader/pixelate.frag"}

```java Blocks.java
import org.openpatch.scratch.*;

void main() {
  Window window = new Window(480, 360);
  Stage stage = new Stage();
  stage.addBackdrop("background");
  stage.add(new Blocky());
  window.setStage(stage);
}

class Blocky extends Sprite {
  private Shader shader;

  public Blocky() {
    this.addCostume("alienGreen_stand");
    this.setSize(200);
    this.shader = this.getShaders().add("pixelate", "pixelate.frag");
  }

  public void run() {
    // weniger Blöcke, je weiter links die Maus ist
    double blocks = 4 + (this.getMouseX() + 240) / 480 * 60;
    this.shader.set("pixels", blocks, blocks);
  }
}
```

:::

- `getShaders().add(name, file)` fügt einen Shader hinzu und schaltet ihn ein.
- `shader.set(name, value)` setzt einen der `uniform`-Werte des Shaders.
- `getShaders().deactivate(name)` und `activate(name)` schalten ihn aus und ein.

Das [Shader-Beispiel](/examples/shader) hat sieben weitere Shader zum
Abschauen.

## Weiter

- [Pixel-Art und Vollbild](/guides/pixel-art)
- [setColorEffect](/reference/Sprite/setColorEffect) und
  [Shaders](/reference/Shaders) in der Referenz
