package klondike.model.hw02;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.StringReader;
import klondike.controller.KlondikeTextualController;
import org.junit.Before;
import org.junit.Test;

/**
 * Comprehensive test class for KlondikeTextualController implementation.
 * Tests controller behavior using a mock model to verify input/output interactions.
 */
public class KlondikeTextualControllerTests {

  private StringBuilder output;
  private StringBuilder log;

  /**
   * Sets up a new Readable and Appendable StringBuilder for testing each method.
   */
  @Before
  public void setUp() {
    output = new StringBuilder();
    log = new StringBuilder();
  }

  // Test Constructor

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorThrowsExceptionForNullReadable() {
    new KlondikeTextualController(null, output);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorThrowsExceptionForNullAppendable() {
    new KlondikeTextualController(new StringReader("q"), null);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorThrowsExceptionForBothNull() {
    new KlondikeTextualController(null, null);
  }

  @Test
  public void testConstructorAcceptsValidArguments() {
    KlondikeTextualController controller =
        new KlondikeTextualController(new StringReader("q"), output);
    assertTrue(true);
  }


  @Test(expected = IllegalArgumentException.class)
  public void testPlayGameThrowsExceptionForNullModel() {
    StringReader input = new StringReader("q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    controller.playGame(null, null, false, 7, 3);
  }

  @Test(expected = IllegalStateException.class)
  public void testPlayGameThrowsExceptionWhenCannotStartGame() {
    StringReader input = new StringReader("q");

    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    mock.setThrowOnStart(true);
    controller.playGame(mock, mock.getDeck(), false, 7, 3);
  }

  @Test
  public void testQuitAtStartOfGame() {
    StringReader input = new StringReader("q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);

    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();

    assertTrue(out.contains("Game quit!"));
    assertTrue(out.contains("State of game when quit:"));
    assertTrue(out.contains("Score:"));
  }

  @Test
  public void testQuitIsCaseInsensitiveUpperCase() {
    StringReader input = new StringReader("Q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);

    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();

    assertTrue(out.contains("Game quit!"));
  }

  @Test
  public void testQuitDuringMppCommand() {
    StringReader input = new StringReader("mpp q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);

    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();

    assertTrue(out.contains("Game quit!"));
    assertFalse(log.toString().contains("movePile"));
  }

  @Test
  public void testQuitDuringMdCommand() {
    StringReader input = new StringReader("md q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();

    assertTrue(out.contains("Game quit!"));
    assertFalse(log.toString().contains("moveDraw"));
  }

  @Test
  public void testQuitDuringMpfCommand() {
    StringReader input = new StringReader("mpf 1 q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);

    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();
    assertTrue(out.contains("Game quit!"));

    assertFalse(log.toString().contains("moveToFoundation"));
  }

  @Test
  public void testQuitDuringMdfCommand() {
    StringReader input = new StringReader("mdf q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);

    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();
    assertTrue(out.contains("Game quit!"));
    assertFalse(log.toString().contains("moveDrawToFoundation"));
  }

  // ==================== Valid Command Tests ====================

  @Test
  public void testMovePileCommandConvertsIndicesCorrectly() {
    StringReader input = new StringReader("mpp 1 2 3 q");

    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    assertTrue(log.toString().contains("movePile src=0 numCards=2 dest=2"));
  }

  @Test
  public void testMovePileWithLargeNumbers() {
    StringReader input = new StringReader("mpp 7 5 9 q");

    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 10, 1);

    assertTrue(log.toString().contains("movePile src=6 numCards=5 dest=8"));
  }

  @Test
  public void testMoveDrawCommandConvertsIndexCorrectly() {
    StringReader input = new StringReader("md 2 q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    assertTrue(log.toString().contains("moveDraw dest=1"));
  }



  @Test
  public void testMovePileToFoundationConvertsIndicesCorrectly() {
    StringReader input = new StringReader("mpf 3 2 q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 5, 1);

    assertTrue(log.toString().contains("moveToFoundation src=2 foundation=1"));
  }

  @Test
  public void testMoveDrawToFoundationConvertsIndexCorrectly() {
    StringReader input = new StringReader("mdf 4 q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    assertTrue(log.toString().contains("moveDrawToFoundation foundation=3"));
  }

  @Test
  public void testMoveDrawToFoundationWithFoundation1() {
    StringReader input = new StringReader("mdf 1 q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    assertTrue(log.toString().contains("moveDrawToFoundation foundation=0"));
  }

  @Test
  public void testDiscardDrawCommand() {
    StringReader input = new StringReader("dd q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    assertTrue(log.toString().contains("discardDraw"));
  }

  @Test
  public void testMultipleDiscardDrawCommands() {
    StringReader input = new StringReader("dd dd dd q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String logStr = log.toString();
    int count = 0;
    int index = 0;
    while ((index = logStr.indexOf("discardDraw", index)) != -1) {
      count++;
      index++;
    }
    assertEquals(3, count);
  }

  @Test
  public void testInvalidCommandProducesErrorMessage() {
    StringReader input = new StringReader("invalid q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();
    assertTrue(out.contains("Invalid move. Play again."));
  }


  @Test
  public void testModelThrowsExceptionProducesErrorMessage() {
    StringReader input = new StringReader("mpp 1 1 2 q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    mock.setThrowOnMovePile(true);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();

    assertTrue(out.contains("Invalid move. Play again."));
  }


  @Test
  public void testGameOverDetectsWin() {
    StringReader input = new StringReader("");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    mock.setGameOver(true);
    mock.setAllPilesEmpty(true);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();
    assertTrue(out.contains("You win!"));

    assertFalse(out.contains("Game over."));
  }

  @Test
  public void testGameOverDetectsLoss() {
    StringReader input = new StringReader("");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    mock.setGameOver(true);

    mock.setAllPilesEmpty(false);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();
    assertTrue(out.contains("Game over. Score:"));
    assertFalse(out.contains("You win!"));
  }


  @Test
  public void testGameOverStopsReadingInput() {
    StringReader input = new StringReader("mpp 1 1 1");

    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    mock.setGameOver(true);

    mock.setAllPilesEmpty(false);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    assertFalse(log.toString().contains("movePile"));
  }


  @Test(expected = IllegalStateException.class)
  public void testRunOutOfInputThrowsException() {
    StringReader input = new StringReader("");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);

    MockKlondikeModel mock = new MockKlondikeModel(log);
    mock.setGameOver(false);

    controller.playGame(mock, mock.getDeck(), false, 3, 1);
  }

  @Test(expected = IllegalStateException.class)
  public void testRunOutOfInputDuringCommandThrowsException() {
    StringReader input = new StringReader("mpp 1");

    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);
  }


  @Test
  public void testMultipleDifferentCommands() {
    StringReader input = new StringReader("dd md 1 mpp 2 1 3 q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 5, 1);

    String logStr = log.toString();
    assertTrue(logStr.contains("discardDraw"));
    assertTrue(logStr.contains("moveDraw dest=0"));
    assertTrue(logStr.contains("movePile src=1 numCards=1 dest=2"));
  }

  @Test
  public void testCommandSequenceWithInvalidCommand() {
    StringReader input = new StringReader("dd invalid md 1 q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);

    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String logStr = log.toString();
    assertTrue(logStr.contains("discardDraw"));
    assertTrue(logStr.contains("moveDraw dest=0"));

    String out = output.toString();
    assertTrue(out.contains("Invalid move. Play again."));
  }

  @Test
  public void testLongSequenceOfCommands() {
    StringReader input = new StringReader("dd dd md 1 mpf 1 1 mdf 2 dd q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);

    controller.playGame(mock, mock.getDeck(), false, 5, 1);

    String logStr = log.toString();
    int ddCount = 0;
    int index = 0;
    while ((index = logStr.indexOf("discardDraw", index)) != -1) {
      ddCount++;
      index++;
    }
    assertEquals(3, ddCount);
    assertTrue(logStr.contains("moveDraw dest=0"));
    assertTrue(logStr.contains("moveToFoundation src=0 foundation=0"));
    assertTrue(logStr.contains("moveDrawToFoundation foundation=1"));
  }

  // ==================== Output Format Tests ====================

  @Test
  public void testOutputContainsDrawLine() {
    StringReader input = new StringReader("q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();
    assertTrue(out.contains("Draw:"));
  }

  @Test
  public void testOutputContainsFoundationLine() {
    StringReader input = new StringReader("q");

    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);

    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();
    assertTrue(out.contains("Foundation:"));
  }

  @Test
  public void testOutputContainsScore() {
    StringReader input = new StringReader("q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);

    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();
    assertTrue(out.contains("Score:"));
  }

  @Test
  public void testScorePrintedAfterEachMove() {
    StringReader input = new StringReader("dd dd q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);

    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();
    int scoreCount = 0;

    for (String line : out.split("\n")) {
      if (line.startsWith("Score:")) {
        scoreCount++;
      }
    }
    assertTrue(scoreCount >= 3); // Initial + after each dd + at quit
  }



  @Test
  public void testEmptyCommandLineIgnored() {
    StringReader input = new StringReader("  \n  \n q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();
    assertTrue(out.contains("Game quit!"));
  }

  @Test
  public void testMixedCaseQuitCommands() {
    StringReader input = new StringReader("dd Q");
    KlondikeTextualController controller = new KlondikeTextualController(input, output);
    MockKlondikeModel mock = new MockKlondikeModel(log);
    controller.playGame(mock, mock.getDeck(), false, 3, 1);

    String out = output.toString();
    assertTrue(out.contains("Game quit!"));
    assertTrue(log.toString().contains("discardDraw"));
  }
}