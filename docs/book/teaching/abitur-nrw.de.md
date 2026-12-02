---
name: Abiturklassen NRW
translationOf: 1b5d0f2acd
---

# Abiturklassen NRW

In Nordrhein-Westfalen bringt das Zentralabitur Informatik eigene Klassen mit:
`List`, `Queue`, `Stack`, `BinaryTree`, `BinarySearchTree`,
`ComparableContent`, `Graph`, `Vertex`, `Edge`, `DatabaseConnector` und
`QueryResult`. Die Schülerinnen und Schüler arbeiten die ganze Oberstufe damit,
und die Abituraufgaben sind auf sie hin geschrieben.

Du kannst sie zusammen mit Scratch for Java benutzen. Die Abiturklassen nehmen
dann die Figuren deines Spiels auf, zum Beispiel alle Gegner auf der Bühne in
einer `List`.

## Zwei Versionen von Scratch for Java

Scratch for Java gibt es in zwei Versionen. Sie unterscheiden sich in drei
Methoden, die dir eine Liste von Figuren geben:

| JAR                             | `find`, `getAll` und `getTouchingSprites` geben zurück |
| ------------------------------- | ------------------------------------------------------ |
| `scratch-<version>-all.jar`     | Javas eigene `java.util.List`                          |
| `scratch-<version>-nrw-all.jar` | die `List` der Abiturklassen                           |

Alles andere ist in beiden gleich. Wenn dein Kurs die Abiturklassen benutzt,
nimm die NRW-Version:

::download[Bibliothek (NRW)]{src="https://github.com/openpatch/scratch-for-java/releases/latest/download/scratch-{{VERSION}}-nrw-all.jar"}

## Ein Projekt einrichten

1. Lade oben die NRW-Bibliothek herunter und lege sie in den Ordner `+libs`
   deines Projekts, wie unter [Installieren](/install#vs-code) beschrieben.
2. Besorg dir die Abiturklassen. QUA-LiS NRW veröffentlicht sie im
   Lehrplannavigator als
   [Implementationen von Klassen für das Zentralabitur ab 2018](https://lehrplannavigator.nrw.de/system/files/media/document/file/2020-03-11_implementationen_von_klassen_fuer_das_zentralabitur_ab_2018.zip)
   (ZIP). Vielleicht verteilt deine Lehrkraft sie auch.
3. Kopiere die `.java`-Dateien, die du brauchst, in dein Projekt, neben deine
   eigenen Klassen. `List.java` braucht Scratch for Java. Nimm die anderen, wie
   dein Kurs sie benutzt. `Graph.java` braucht `List.java`, und
   `DatabaseConnector.java` braucht `Queue.java` und `QueryResult.java`.

Ein Projekt sieht dann so aus:

```text
MeinSpiel/
  +libs/
    scratch-<version>-nrw-all.jar
  List.java           <- aus den Abiturklassen
  Queue.java          <- aus den Abiturklassen, wenn du sie benutzt
  MyStage.java        <- deine Klassen
  Gegner.java
  Muenze.java
```

Leg die Abiturklassen nicht in ein Paket und nicht in `+libs`. Sie müssen neben
deinen eigenen Klassen liegen. Ändere die Dateien auch nicht. Benutze sie genau
so, wie sie veröffentlicht werden.

## Die List benutzen

Mit der NRW-Version schreibst du links die `List` des Abiturs, und die Figuren
kommen darin zurück.

In einer Bühne gibt dir `find` alle Figuren einer Klasse:

```java
List<Gegner> gegner = find(Gegner.class);
gegner.toFirst();
while (gegner.hasAccess()) {
  gegner.getContent().changeY(-5);
  gegner.next();
}
```

`getAll` gibt dir alle Figuren auf der Bühne:

```java
List<Sprite> alle = getAll();
alle.toFirst();
while (alle.hasAccess()) {
  alle.getContent().hide();
  alle.next();
}
```

In einer Figur gibt dir `getTouchingSprites` die Figuren, die sie gerade
berührt:

```java
List<Muenze> muenzen = getTouchingSprites(Muenze.class);
muenzen.toFirst();
while (muenzen.hasAccess()) {
  getStage().remove(muenzen.getContent());
  muenzen.next();
}
```

Jeder Aufruf gibt eine neue Liste zurück. Wenn du etwas hinzufügst oder
entfernst, kommen keine Figuren auf die Bühne und verschwinden keine. Dafür
benutzt du `add` und `remove` auf der Bühne, wie im letzten Beispiel.

## Die anderen Abiturklassen benutzen

Die anderen Abiturklassen brauchen nichts Besonderes. Erzeuge sie selbst und
leg Figuren hinein wie jedes andere Objekt. Mit einer `Queue` kommen Gegner zum
Beispiel der Reihe nach dran:

```java
Queue<Gegner> warteschlange = new Queue<>();

List<Gegner> gegner = find(Gegner.class);
gegner.toFirst();
while (gegner.hasAccess()) {
  warteschlange.enqueue(gegner.getContent());
  gegner.next();
}

// später, immer wenn der nächste Gegner dran ist
Gegner amZug = warteschlange.front();
warteschlange.dequeue();
amZug.move(20);
warteschlange.enqueue(amZug);
```

## Wie es funktioniert

Die Abiturklassen sind **kein** Teil von Scratch for Java. Die NRW-Version
erwartet nur eine Klasse namens `List` in deinem Projekt. Bei jedem Aufruf von
`find`, `getAll` oder `getTouchingSprites` sucht sie diese Klasse, erzeugt mit
`new List()` eine leere Liste, fügt die Figuren mit `append` hinzu und gibt dir
die Liste.

Deshalb muss `List.java` in deinem Projekt liegen, und deshalb funktioniert es
mit den Dateien genau so, wie QUA-LiS sie veröffentlicht. Es wird immer deine
Kopie der Abiturklassen benutzt, nie eine andere.

## Fehlersuche

**`incompatible types: java.util.List<…> cannot be converted to List<…>`**

Du benutzt die normale JAR. Ersetze sie durch `scratch-<version>-nrw-all.jar`.

**`There is no class List in your project.`**

`List.java` fehlt, steht in einem Paket oder liegt in `+libs`. Kopiere sie neben
deine eigenen Klassen.

**`var` funktioniert nicht**

`var gegner = find(Gegner.class);` sagt Java nicht, welche Liste du willst.
Schreib den Typ aus: `List<Gegner> gegner = find(Gegner.class);`.

**Die Beispiele in der Referenz lassen sich nicht übersetzen**

Die Beispiele in der Referenz sind für die normale Version geschrieben, zum
Beispiel `find(Coin.class).size()`. Mit der NRW-Version gehst du die Liste
stattdessen mit `toFirst`, `hasAccess` und `next` durch.

## Die Abiturklassen mit der normalen Version benutzen

Du kannst auch die normale JAR behalten und die Abiturklassen trotzdem für alles
andere benutzen. Dann geben `find`, `getAll` und `getTouchingSprites` Javas Liste
zurück. Der Name `List` meint die Liste des Abiturs, also schreibst du Javas
Liste mit ihrem vollen Namen:

```java
java.util.List<Gegner> gegner = find(Gegner.class);
for (Gegner g : gegner) {
  g.hide();
}
```
