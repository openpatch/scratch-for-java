---
name: Dein Spiel weitergeben
translationOf: 26d73a1d53
---

# Dein Spiel weitergeben

Dein Spiel ist fertig, und andere sollen es spielen. Dafür brauchen sie weder
Studio noch Java.

Für eine kurze Präsentation im Unterricht reicht oft ein
[Bild oder ein GIF der Bühne](/guides/recording).

## Eine App für deinen Computer

Wähle in Studio **Datei → Exportieren… → App-Ordner (dieser Computer)**. Du
bekommst einen Ordner mit deinem Spiel und dem Java, das es braucht. Kopiere den
ganzen Ordner auf einen USB-Stick oder pack ihn in ein ZIP und verschicke es. Um
das Spiel zu starten, öffnest du die Datei mit dem Namen des Spiels.

## Eine App für einen anderen Computer

**Datei → Exportieren… → App für einen anderen Computer** erzeugt denselben
Ordner für **Windows**, **macOS** oder **Linux**. Beim ersten Mal lädt Studio
Java für dieses System herunter (etwa 50 MB).

**Version und Symbol…** im selben Dialog legt die Versionsnummer und das Bild in
der Taskleiste fest. Der Name der App ist der Name des Projekts.

Ein exportiertes Spiel

- zeigt seinen Namen und sein Symbol in der Titelleiste und der Taskleiste,
- schreibt, was es ausgibt, in eine Logdatei im Datenordner des Spielers
  (`<Spiel>/logs/latest.log`),
- zeigt beim Absturz eine Meldung, wo die Logdatei liegt, statt sich einfach
  zu schließen.

Wenn dir ein Spieler sagt, dass das Spiel abgestürzt ist, lass dir diese
Logdatei schicken.

## Eine Webseite

**Datei → Exportieren… → Webseite…** erzeugt einen Ordner mit deinem Spiel als
Webseite und ein ZIP davon. Lade das ZIP auf [itch.io](https://itch.io) hoch
oder den Ordner auf eine beliebige Webseite oder GitHub Pages. Die Spieler
starten das Spiel in ihrem Browser.

Eine Webseite muss von einem Webserver kommen. Die Datei direkt zu öffnen,
klappt nicht. **Im Browser öffnen** in Studio startet einen auf deinem Computer,
zum Ausprobieren.

Exportierte Spiele können [Aktionen](/guides/input#aktionen) und
[Menüs](/guides/menus) verwenden. Controller funktionieren in Browsern, die
sie mit einem Standardlayout bereitstellen. Schließe den Controller an,
klicke ins Spiel und drücke eine Taste am Controller, damit der Browser ihn
erkennt.

## Auf Steam verkaufen?

Ja, ein Spiel aus Scratch for Java kann auf Steam erscheinen. Die exportierten
Ordner haben schon die Form, die Steam will: ein Ordner pro System, mit einer
Datei, die das Spiel startet.

Spieler auf Steam erwarten:

- [Controller und Tasten, die sie ändern können](/guides/input#aktionen),
- ein [Pausemenü](/guides/menus#ein-pausemen),
- [Lautstärke für Musik und Klänge](/guides/sound-and-music#lautstrke-fr-spieler),
- [Vollbild](/guides/pixel-art#vollbild) mit Alt+Enter,
- einen Spielstand, der [gespeichert](/guides/saving) wird.

Spielstände und gewählte Tasten liegen im Datenordner des Spielers. Steam Cloud
kann diesen Ordner zwischen Computern abgleichen, ohne dass du dein Spiel ändern
musst.

Veröffentlichen ist nicht nur eine Frage des Codes:

- Steam braucht einen Vertrag mit einem Erwachsenen: einem Elternteil, der
  Lehrkraft oder der Schule.
- Jedes Spiel kostet eine Gebühr, und Valve prüft die Shopseite und das Spiel.
- Prüfe bei eigenen Bildern, Klängen und Schriften, ob du sie im Spiel
  verkaufen darfst. Die eingebauten Bilder und Klänge stehen unter CC0.
  Für die Schriften gelten eigene Lizenzen. Ubuntu Mono nutzt die Ubuntu
  Font Licence 1.0, Jersey 10 die SIL Open Font Licence 1.1. Die Texte
  findest du in den [Lizenzhinweisen der Bibliothek](https://github.com/openpatch/scratch-for-java/blob/main/all/src/main/resources/THIRD-PARTY-NOTICES.txt).

Lies vor dem Start die aktuelle
[Steamworks-Dokumentation](https://partner.steamgames.com/doc/gettingstarted)
von Valve.

## Weiter

- [Pausemenü-Beispiel](/examples/pause-menu): ein kleines Spiel mit allem, was
  Spieler auf Steam erwarten
