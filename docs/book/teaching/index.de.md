---
name: Unterrichten
translationOf: 7f9c3a148f
---

# Für Lehrkräfte

Scratch for Java ist für den Moment gemacht, in dem eine Klasse über Scratch
hinausgewachsen ist, aber noch nicht bereit ist, Java mit einer leeren Datei zu
beginnen. Bühne, Figur, Kostüm, `move`, `say`, `when key pressed`: Die Namen
bleiben gleich. So bringen deine Schülerinnen und Schüler mit, was sie schon
können, und richten ihre Aufmerksamkeit auf das wirklich Neue: Klassen, Objekte,
Methoden und Variablen.

Diese Seite hilft dir, eine Unterrichtsreihe damit zu planen.

## Wo deine Lerngruppe arbeitet

| | Gut für | Was du vorbereitest |
| --- | --- | --- |
| **Browser** | Die ersten Stunden, Hausaufgaben, Computer, auf denen du nichts installieren kannst | Nichts. Der Editor ist in jedes Tutorial eingebaut. |
| **Studio** | Eine ganze Reihe auf Schulcomputern, offline | [Studio](/install#scratch-for-java-studio) installieren. Java und die Bibliothek sind dabei. |
| **VS Code** | Kurse, die es schon benutzen, oder ein anderer Java-Editor | Die Bibliothek einbinden, wie unter [Installieren](/install#vs-code) beschrieben. |

Fang im Browser an und nutze den [Studio-Export](/install#vom-browser-zu-studio),
wenn die Klasse zu Desktop-Projekten wechselt.

:::alert{warn}
Was im Browser entsteht, wird **nur in diesem Browser auf diesem Computer**
gespeichert. Mach das Sichern zu einem festen Teil des Stundenendes: Projekt
herunterladen oder von Anfang an in Studio arbeiten.
:::

## Die sieben Tutorials als Reihe

Jedes Tutorial fügt den vorigen eine Idee hinzu und endet mit dem ganzen Projekt,
das auf der Seite läuft. Plane ungefähr eine Stunde pro Tutorial. Das Igelspiel
und das letzte Kapitel brauchen länger.

| | Tutorial | Baut auf (Scratch) | Neu in Java | Typische Stolpersteine |
| --- | --- | --- | --- | --- |
| 1 | [Dein erstes Programm](/tutorials/getting-started) | Figuren, Kostüme, „wiederhole fortlaufend“ | Eine Klasse für die Bühne, `new`, `run()` | `this.add(...)` vergessen; Tippfehler in Kostümnamen |
| 2 | [Lauf los](/tutorials/make-it-walk) | „nächstes Kostüm“, „warte“ | Timer statt „warte“, Animationen, ein `boolean` | Ein „warte“ in `run()` haben wollen |
| 3 | [Münzen fangen](/tutorials/catch-the-coins) | Variablen, „Zufallszahl“, „wird berührt?“ | Attribute, eine `for`-Schleife, eine Klasse für viele Münzen | Wo der Punktestand wohnt und wie eine Münze an ihn kommt |
| 4 | [Ochs am Berg](/tutorials/red-light-green-light) | „sende an alle“, „Wenn ich empfange“ | Konstruktorparameter, `String.equals` | Texte mit `==` vergleichen |
| 5 | [Zahlenraten](/tutorials/guess-the-number) | „frage und warte“, „Antwort“ | `if`/`else if`, Text in eine Zahl umwandeln | `ask` wartet nicht: Die Antwort kommt in einem späteren Bild an |
| 6 | [Hüpfender Igel](/tutorials/bouncy-hedgehog) | Ein ganzes kleines Spiel | Alles verbinden, eigene Bilder benutzen | Bilddateien im falschen Ordner |
| 7 | [Weich den Felsen aus](/tutorials/dodge-the-rocks) | Mehrere Bühnenbilder als Bildschirme | Mehrere Bühnen und ein `Window` | Ein Spiel von Hand zurücksetzen wollen |

Jede Tutorialseite nennt den Scratch-Block, den sie ersetzt. So behalten deine
Schülerinnen und Schüler den Wortschatz, den sie schon haben. Der
[Spickzettel](/coming-from-scratch) stellt alle Blöcke auf einer Seite zusammen
und eignet sich zum Austeilen.
[Unterschiede zu Scratch](/coming-from-scratch/differences) erklärt die wenigen
Stellen, an denen Java anderes Denken verlangt. Die wichtigste: Es gibt kein
„wiederhole fortlaufend“ und kein „warte“ in einer Figur.

Lass in der ersten Stunde alle das Beispiel starten, ihre Änderung erklären
und ihr Projekt speichern. In den späteren Stunden können die Lernenden unter
**Zum Ausprobieren** selbstständig weiterarbeiten. Lass sie zeigen, welche
Stelle im Java-Code ihre Änderung bewirkt.

## Einen Zugang wählen

Du kannst Objekte ab der ersten Stunde einführen oder mit einer Klasse anfangen
und Klassen später dazunehmen. Beides funktioniert mit dieser Bibliothek.
[Multiple Approach Design](/teaching/approaches) zeigt dasselbe Projekt in jedem
Stil, damit du den wählen kannst, der zu deinem Kurs passt.

Arbeitet dein Kurs mit den Klassen des Zentralabiturs NRW (`List`, `Queue`,
`Graph`, …), dann nimm die NRW-Version der Bibliothek:
[Abiturklassen NRW](/teaching/abitur-nrw).

## Weiteres Material auf Deutsch

In [Hyperbook Informatik](https://informatik.openpatch.org) gibt es:

- [Grundlagen der Programmierung mit Java](https://informatik.openpatch.org/oberstufe/oop/01-grundlagen),
  einen Lernpfad vom ersten Programm bis zu Klassen und Objekten.
- die [Spielwerkstatt](https://informatik.openpatch.org/projekte/spielwerkstatt),
  in der alle über die Einführungsphase bis in die Qualifikationsphase hinein ein
  eigenes 2D-Abenteuerspiel bauen, mit einem Entwicklertagebuch zur Reflexion.

Die Spielwerkstatt ist ein natürlicher nächster Schritt nach den sieben
Tutorials. Jedes Kapitel des Lernpfads endet mit Spielmechaniken, die das gerade
Gelernte anwenden, und jede und jeder wählt eine davon für das eigene Spiel.

## Die Arbeit bewerten

Ein fertiges Tutorial zeigt, dass jemand die Schritte befolgt hat. Es zeigt
nicht, dass er oder sie sie verstanden hat. Bewerte stattdessen die **eigene
Änderung** und die **Erklärung** dazu:

| | Im Aufbau | Sicher | Darüber hinaus |
| --- | --- | --- | --- |
| **Java-Modell** | Kann auf die Bühne und eine Figur zeigen | Erklärt Attribute, Methoden und was ein Aufruf von `run()` tut | Erklärt, warum sich zwei Objekte derselben Klasse unabhängig verhalten |
| **Abläufe** | Benutzt ein funktionierendes Beispiel | Benutzt Timer und Variablen statt zu warten | Erklärt, in welcher Reihenfolge Ereignisse passieren |
| **Testen** | Startet es einmal und schaut zu | Testet Ränder, Berührungen und Punkte gezielt | Schreibt auf, was getestet wurde und was passiert ist |
| **Reflexion** | Beschreibt die Änderung | Begründet sie | Vergleicht zwei Lösungswege und begründet die Wahl |

## Offline arbeiten: das Kurspaket

[Lade das Kurspaket herunter](/scratch-to-java-course.zip). Es enthält jedes
Tutorial als normales Java-Projekt, einmal als **Start** (das Ergebnis der
Stunde davor) und einmal als **Zwischenstand** (der fertige Stand), mit dem
Lektionstext, diesen Hinweisen für Lehrkräfte und dem Bewertungsraster. Die Texte
im Kurspaket sind auf Englisch.

In Studio kopiert **Projekt → Kurspaket importieren…** die Bibliothek in jedes
Projekt. Im Unterricht muss also nichts heruntergeladen werden. Gib allen eine
eigene Kopie des Ordners. Die Zwischenstände helfen, wenn jemand festhängt. Sie
sind nicht zum Abgeben da.

Probier es vor der ersten Stunde einmal auf einem Schulcomputer ohne Internet
aus: Kurspaket importieren, das erste Projekt starten, speichern, Studio
schließen und wieder öffnen.

## Wenn etwas schiefgeht

[Es geht nicht!](/guides/troubleshooting) sammelt die Fehler, die Anfänger am
häufigsten machen, und erklärt die Fehlermeldungen. Die Seite ist für
Schülerinnen und Schüler geschrieben. Du kannst sie also zuerst dorthin
schicken.
