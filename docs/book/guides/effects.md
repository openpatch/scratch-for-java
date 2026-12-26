---
name: Effects
index: 90
---

# Effects

Effects change how a sprite looks without a new costume: a flash when it is hit,
a ghost that fades away, a red tint for an angry enemy.

## Colour, ghost and tint

Move the mouse left and right over the stage:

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
    // 0 at the left edge, 100 at the right edge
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

| Method | What it does |
| --- | --- |
| `setColorEffect(50)` | Scratch's colour effect: shifts every colour. 200 is all the way round. |
| `setTransparency(50)` | Scratch's ghost effect: 0 is solid, 100 is invisible. |
| `setTint(255, 0, 0)` | keeps only the red of the costume. White (255, 255, 255) is no tint. |

`changeColorEffect` and `changeTransparency` change by an amount, as in Scratch.
The stage has the same methods.

## Shaders

A shader is a small program that the graphics card runs for every pixel of a
sprite or of the stage. It can blur, pixelate, glow or wobble. Shaders are
written in GLSL, in a `.frag` file:

```glsl
uniform vec2 pixels;

void main(void) {
  vec2 p = uv;
  p.x -= mod(p.x, 1.0 / pixels.x);
  p.y -= mod(p.y, 1.0 / pixels.y);
  color = texture(costume, p);
}
```

`uv` is the position in the costume, from 0 to 1. `costume` is its picture.
`color` is what the pixel becomes. `pixels` is a value your Java code sets:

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
    // fewer blocks the further left the mouse is
    double blocks = 4 + (this.getMouseX() + 240) / 480 * 60;
    this.shader.set("pixels", blocks, blocks);
  }
}
```

:::

- `getShaders().add(name, file)` adds a shader and switches it on.
- `shader.set(name, value)` sets one of the shader's `uniform` values.
- `getShaders().deactivate(name)` and `activate(name)` switch it off and on.

The [shader example](/examples/shader) has seven more shaders to copy from.

## Next

- [Pixel art and full screen](/guides/pixel-art)
- [setColorEffect](/reference/Sprite/setColorEffect) and
  [Shaders](/reference/Shaders) in the reference
