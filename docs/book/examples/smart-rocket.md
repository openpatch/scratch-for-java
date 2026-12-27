---
name: Smart Rocket
---

# Smart Rocket

An example which demonstrates the usage of the math classes Vector2 and Random.

![smart rocket example](/assets/smart-rocket.gif)

## Run it here

Every rocket flies by its own random genes. After each generation the rockets
that came closest to the target have the most children, and the swarm learns to
find it. Hold the mouse down to move the target.

<!-- demo: smartRocket -->
:::codebude{height="560px"}

::file{path="assets/rocket.png" src="/examples/smart-rocket/assets/rocket.png"}
::file{path="assets/target.png" src="/examples/smart-rocket/assets/target.png"}

```java SmartRocket.java
import org.openpatch.scratch.*;

public class SmartRocket extends Window {
  public SmartRocket() {
    super(800, 600, "assets");

    // begin project settings
    this.setStage(new Level());
    // end project settings
  }

  public static void main(String[] args) {
    // begin project settings
    // end project settings
    new SmartRocket();
  }
}
```

```java Level.java
import org.openpatch.scratch.*;

public class Level extends Stage {

  // begin stage designer
  // end stage designer

  private Text statistiken;

  private Ziel ziel;
  private Population population;
  private double mutationsrate = 0.01;
  private int populationsgroesse = 20;
  // Wie viele Frames lebt eine Generation?
  private int lebenszeit = 180;
  // Wie viele Frames sind vergangen?
  private int zeit = 0;

  public Level() {
    this.ziel = new Ziel();
    this.ziel.setPosition(100, 20);
    this.add(this.ziel);
    this.population = new Population(
        this,
        this.mutationsrate,
        this.populationsgroesse,
        new Vector2(0, -this.getHeight() + 20),
        this.ziel,
        this.lebenszeit);

    this.statistiken = new Text();
    // the four lines are centred on this point, so it is far enough below the
    // top edge for the first one to fit
    this.statistiken.setPosition(-this.getWidth() / 2 + 10, this.getHeight() / 2 - 40);
    this.statistiken.setAlign(TextAlign.LEFT);
    this.add(this.statistiken);

    // begin stage designer
    // end stage designer
  }

  public void run() {
    if (this.ziel != null && this.isMouseDown()) {
      this.ziel.setPosition(this.getMouseX(), this.getMouseY());
    }
    if (this.population != null) {
      if (this.zeit >= this.lebenszeit) {
        this.zeit = 0;
        this.population.berechneFit();
        this.population.natuerlicheSelektion();
        this.population.neueGeneration();
      } else {
        this.zeit++;
      }
      String statistikText = "";
      statistikText += "Generationen: " + this.population.gibGenerationen() + "\n";
      statistikText += "Lebenszeit: " + (this.lebenszeit - this.zeit) + "\n";
      statistikText += "Populationsgröße: " + this.populationsgroesse + "\n";
      statistikText += "Mutationsrate: " + Math.round(this.mutationsrate * 100) + "%\n";

      this.statistiken.showText(statistikText);
    }
  }
}
```

```java Ziel.java
import org.openpatch.scratch.*;

public class Ziel extends Sprite {

  public Ziel() {
    // begin sprite editor
    this.addCostume("target", "assets/target.png");
    this.setHitbox(new Polygon(new double[] {10, 10, 38, 38}, new double[] {38, 10, 10, 38}));
    // end sprite editor
  }
}
```

```java Population.java
import org.openpatch.scratch.*;

public class Population {
  private double mutationsrate;
  private Rocket[] population;
  private Rocket[] partnerpool;
  private int generationen;
  private Vector2 startPosition;
  private Ziel ziel;
  private int lebenszeit;
  private Level stage;

  public Population(
      Level pStage,
      double pMutationsrate,
      int pPopulationsgroesse,
      Vector2 pStartPosition,
      Ziel pZiel,
      int pLebenszeit) {
    mutationsrate = pMutationsrate;
    stage = pStage;
    population = new Rocket[pPopulationsgroesse];
    generationen = 0;
    startPosition = pStartPosition;
    lebenszeit = pLebenszeit;
    ziel = pZiel;

    for (int i = 0; i < population.length; i++) {
      population[i] = new Rocket(startPosition, new DNA(lebenszeit), ziel);
      stage.add(population[i]);
    }
  }

  public void berechneFit() {
    for (int i = 0; i < this.population.length; i++) {
      this.population[i].berechneFit();
    }
  }

  public void natuerlicheSelektion() {
    int noetigePlaetze = 0;
    double maxFit = gibMaxFit();
    for (int i = 0; i < this.population.length; i++) {
      int plaetze = (int) Operators.map(population[i].gibFit(), 0, maxFit, 0, 100);
      noetigePlaetze += plaetze;
    }
    this.partnerpool = new Rocket[noetigePlaetze];
    int naechsterPlatz = 0;
    for (int i = 0; i < this.population.length; i++) {
      int plaetze = (int) Operators.map(population[i].gibFit(), 0, maxFit, 0, 100);
      for (int j = 0; j < plaetze; j++) {
        this.partnerpool[naechsterPlatz] = this.population[i];
        naechsterPlatz++;
      }
    }
  }

  public void neueGeneration() {
    stage.remove(Rocket.class);

    for (int i = 0; i < this.population.length; i++) {
      int a = (int) (Math.random() * partnerpool.length);
      int b = (int) (Math.random() * partnerpool.length);
      Rocket partnerA = partnerpool[a];
      Rocket partnerB = partnerpool[b];
      DNA dna = partnerA.gibDNA().crossover(partnerB.gibDNA());
      dna.mutiere(mutationsrate);

      population[i] = new Rocket(startPosition, dna, ziel);
      stage.add(population[i]);
    }

    this.generationen += 1;
  }

  public int gibGenerationen() {
    return generationen;
  }

  public double gibMaxFit() {
    double max = 0;
    for (int i = 0; i < this.population.length; i++) {
      if (max < population[i].gibFit()) {
        max = population[i].gibFit();
      }
    }

    return max;
  }

  public double gibDurchschnittlichenFit() {
    double summe = 0;
    for (int i = 0; i < this.population.length; i++) {
      summe += this.population[i].gibFit();
    }

    return summe / this.population.length;
  }
}
```

```java Rocket.java
import org.openpatch.scratch.*;

public class Rocket extends Sprite {
  private Vector2 geschwindigkeit;
  private Vector2 beschleunigung;

  private double fit;
  private DNA dna;
  private int geneZaehler = 0;
  private Ziel ziel;

  public Rocket(Vector2 pPosition, DNA pDna, Ziel pZiel) {
    // begin sprite editor
    this.addCostume("rocket", "assets/rocket.png");
    this.setHitbox(new Polygon(new double[] {68, 68, 76, 76}, new double[] {27, 20, 21, 26}));
    // end sprite editor
    this.setPosition(pPosition);
    this.beschleunigung = new Vector2();
    this.geschwindigkeit = new Vector2();
    this.dna = pDna;
    this.ziel = pZiel;
  }

  public void berechneFit() {
    double d = this.distanceToSprite(ziel);
    fit = 1 / d * 1 / d;
  }

  public double gibFit() {
    return fit;
  }

  public DNA gibDNA() {
    return dna;
  }

  public void run() {
    if (!this.isTouchingSprite(ziel)) {
      beschleunigung = beschleunigung.add(dna.gibGene()[geneZaehler]);
      geneZaehler = (geneZaehler + 1) % dna.gibGene().length;
      geschwindigkeit = geschwindigkeit.add(beschleunigung);
      changePosition(geschwindigkeit);
      beschleunigung = beschleunigung.multiply(0);
    } else {
      this.setColorEffect(100);
    }
  }
}
```

```java DNA.java
import org.openpatch.scratch.*;

public class DNA {
  private Vector2[] gene;
  private double maximaleKraft = 0.5;

  public DNA(int pLebenszeit) {
    gene = new Vector2[pLebenszeit];
    for (int i = 0; i < gene.length; i++) {
      double winkel = Random.random(360);
      double kraft = Random.random(maximaleKraft);
      gene[i] = Vector2.fromPolar(kraft, winkel);
    }
  }

  public DNA(Vector2[] pGene) {
    this.gene = pGene;
  }

  public DNA crossover(DNA partner) {
    Vector2[] geneKind = new Vector2[gene.length];

    var cutoff = Random.random(gene.length);

    for (int i = 0; i < gene.length; i++) {
      if (i > cutoff) {
        geneKind[i] = gene[i];
      } else {
        geneKind[i] = partner.gene[i];
      }
    }

    return new DNA(geneKind);
  }

  public void mutiere(double mutationsrate) {
    for (int i = 0; i < gene.length; i++) {
      if (Random.random() < mutationsrate) {
        double winkel = Random.random(360);
        double kraft = Random.random(maximaleKraft);
        gene[i] = Vector2.fromPolar(kraft, winkel);
      }
    }
  }

  public Vector2[] gibGene() {
    return gene;
  }
}
```

:::

To run it on your own computer, copy the folder `assets` of the
[source code](https://github.com/openpatch/scratch-for-java/tree/main/examples/src/main/java/demos/smartRocket) next to the program.

## Source Code

- Java: https://github.com/openpatch/scratch-for-java/tree/main/examples/src/main/java/demos/smartRocket
