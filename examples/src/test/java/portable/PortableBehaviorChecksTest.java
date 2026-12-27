package portable;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openpatch.scratch.internal.Game;

/**
 * Runs checks written the way a learner writes them, see course/behavior-checks.md. Sprites need
 * a game: a headless one.
 */
class PortableBehaviorChecksTest {

  Game game;

  @BeforeEach
  void setUp() {
    this.game = Game.headless(480, 360);
    this.game.setStage(new org.openpatch.scratch.Stage());
  }

  @AfterEach
  void tearDown() {
    this.game.setStage(null);
  }

  @Test
  void movementCollisionScoreCloneAndRandomness() {
    PortableBehaviorChecks.run();
  }
}
