---
name: Ein Scratch-Projekt fortsetzen
translationOf: c4c2938088
---

# Ein Scratch-Projekt in Java fortsetzen

Studio importiert aus einer `.sb3`-Datei Kostüme, Klänge, Figuren und die
Skripte, die es übersetzen kann. Im Tab **Scratch-Migration** prüfst du
Zeitabläufe, gleichzeitig laufende Skripte und Blöcke, die es nicht übersetzen
konnte. Jede Aufgabe öffnet den erzeugten Java-Code und zeigt die ID und die
Daten des ursprünglichen Blocks. Das Projekt behält das ganze Archiv unter
`.scratch4j/original.sb3`. Öffne es in Scratch, um das ursprüngliche Skript und
die Blöcke drumherum zu sehen.

Aufgabenkommentare markieren den erzeugten Code. Studio findet sie wieder, wenn
das Projekt nach Änderungen neu geöffnet wird. Lass die Kommentare stehen, bis
das Verhalten umgesetzt und getestet ist. Archiv, Aufgaben und Prüfungen
bleiben erhalten, wenn das Projekt als ZIP weitergegeben wird. Vergleiche das
importierte Spiel mit dem Original.

<a id="timing"></a>

## Zeitabläufe

In Scratch kann ein Skript warten, während andere Skripte weiterlaufen. Die
Ereignismethoden in Java kehren zurück, bevor das nächste Bild gezeichnet wird.
Ein `say`, `glide` oder Klang mit Zeitangabe startet seine Wirkung, und eine
Anweisung danach kann sofort laufen. Die Importaufgaben zeigen solche Abfolgen.

Bilde eine Abfolge mit einem Attribut ab, das sich den Schritt merkt, und geh in
`run()` weiter, wenn ein Timer abgelaufen ist:

```java
import org.openpatch.scratch.*;

class Greeting extends Sprite {
    int phase = 0;
    Timer greeting = new Timer();
    public void run() {
        if (phase == 0) {
            this.say("Hallo!", 2);
            greeting.reset();
            phase = 1;
        } else if (phase == 1 && greeting.after(2)) {
            this.changeX(20);
            phase = 2;
        }
    }
}
```

Die Bibliothek ruft `run()` 60-mal pro Sekunde Spielzeit auf. Halte jeden Aufruf
kurz. Eine endliche Schleife über ein Array ist in Ordnung; eine Endlosschleife
oder Warten in `run()` hält das nächste Bild auf. Pause, Geschwindigkeit und
Einzelschritt steuern die Spielzeit.

<a id="shared-state"></a>

## Gemeinsame Daten

Scratch-Skripte können sich überlappen. Importierte Java-Hilfsmethoden laufen
nacheinander. Bühnenvariablen werden zu gemeinsamen Attributen der Bühne,
Figurenvariablen gehören zu dieser Figur. Klone kopieren die Attribute,
einschließlich Verweisen auf gemeinsame Objekte, während Timer und Ähnliches für
jeden Klon eigen sind. Entscheide, welche Spieldaten geteilt werden und welche
zu jedem Klon gehören.

`broadcast()` ruft die Empfänger sofort auf. Wenn ein Empfänger etwas mit
Zeitangabe startet, wartet der Aufrufer nicht, bis es fertig ist. Bilde das
Fertigwerden als Zustand oder als spätere Nachricht ab. Teste eine Abfolge
zuerst mit zwei Figuren.

<a id="unsupported-blocks"></a>

## Nicht übersetzte Blöcke

Ein TODO oder ein Platzhalter braucht eine Umsetzung in Java. Öffne den
ursprünglichen Block der Aufgabe und das aufbewahrte Scratch-Archiv. Finde
heraus, was der Block bekommt, was er liefert und was man von ihm sieht, und
ersetze den Platzhalter durch eine Methode oder einen Zustandswechsel. Bei einem
nicht übersetzten Werteblock ist die erzeugte `0` nur ein Platzhalter.

Prüfe die Bewegung nach einer festen Zahl von Bildern, Berührungen mit den
echten Kostümen, Änderungen am Punktestand und den Zustand von Klonen. Setze
einen festen Startwert für Zufallszahlen, um Fehler nachzustellen. Siehe
[Unterschiede zu Scratch](/coming-from-scratch/differences) und
[Unterrichten](/teaching).
