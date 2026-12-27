---
name: Pixel-Art und Vollbild
translationOf: bf4c4c4013
---

# Pixel-Art und Vollbild

## Die Bühnengröße und das Fenster

`new Window(480, 360)` legt die Größe der **Bühne** fest: 480 × 360
Bühnenpixel. Wenn der Spieler das Fenster vergrößert oder im Vollbild spielt,
wird die Bühne passend hochskaliert. Dein Code ändert sich nicht: x geht weiter
von -240 bis 240.

Wähle eine Bühnengröße im Format der meisten Bildschirme, 16 : 9, wenn dein
Spiel einen ganzen Bildschirm füllen soll: zum Beispiel 480 × 270 oder
640 × 360.

## Pixel-Art

Kleine Pixelbilder sehen verschwommen aus, wenn sie weich hochskaliert werden.
Der Pixel-Art-Modus hält jedes Pixel als scharfes Quadrat. Rufe ihn **vor**
`new Window` auf:

:::codebude{height="440px"}

```java Pixels.java
import org.openpatch.scratch.*;

void main() {
  Window.useSmoothPixelArt();
  Window window = new Window(160, 90);
  Stage stage = new Stage();
  stage.setColor(90, 160, 220);
  stage.add(new Bee());
  window.setStage(stage);
}

class Bee extends Sprite {
  public Bee() {
    this.addCostume("bee");
    this.addCostume("bee_move");
    this.setSize(25);
    this.setRotationStyle(RotationStyle.LEFT_RIGHT);
  }

  public void run() {
    this.move(0.5);
    this.ifOnEdgeBounce();
    if (this.getTimer().every(0.2)) {
      this.nextCostume();
    }
  }
}
```

:::

Es gibt zwei Pixel-Art-Modi:

| | `Window.useSmoothPixelArt()` | `Window.usePixelArt()` |
| --- | --- | --- |
| Pixel | scharfe Quadrate | scharfe Quadrate |
| Skalierung | füllt das Fenster bei jeder Größe | nur ganze Zahlen (2×, 3×, …), mit schwarzen Rändern |
| Bewegung | gleitet weich | springt von Pixel zu Pixel |
| Gut für | die meisten Spiele und jedes Spiel mit bewegter Kamera | einen strengen Retro-Look |

Beide benutzen eine Pixelschrift für Texte.

## Vollbild

- `Window.useFullScreen()` vor `new Window` startet das Spiel im Vollbild.
- Spieler wechseln mit **F11** oder **Alt+Enter**.
- `Window.getInstance().setFullScreen(true)` wechselt aus deinem
  Einstellungsmenü, und `isFullScreen()` fragt nach.

Vollbild ist ein randloses Fenster in Bildschirmgröße. Mit Alt+Tab kommst du wie
gewohnt zu anderen Programmen.

Im Browser darf eine Seite nur direkt nach einem Klick oder Tastendruck ins
Vollbild wechseln. Benutze dort den Vollbild-Knopf der Seite.

## Weiter

- [Menüs](/guides/menus): ein Schalter für das Vollbild
- [Dein Spiel weitergeben](/guides/sharing)
