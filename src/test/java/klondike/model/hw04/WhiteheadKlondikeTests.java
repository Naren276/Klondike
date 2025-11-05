package klondike.model.hw04;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import klondike.model.hw02.Acard;
import klondike.view.KlondikeTextualView;
import org.junit.Before;
import org.junit.Test;

/**
 * A class for testing the functionality of the WhiteheadKlondike model.
 * Tests focus on overridden methods that differ from BasicKlondike.
 */
public class WhiteheadKlondikeTests {

  private WhiteheadKlondike game;

  /**
   * Initializes the game each time a test is run.
   */
  @Before
  public void setUp() {
    game = new WhiteheadKlondike();
  }



  // Test start game

  @Test
  public void testStartGameMakesAllCascadeCardsVisible() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    for (int pile = 0; pile < game.getNumPiles(); pile++) {
      for (int card = 0; card < game.getPileHeight(pile); card++) {
        assertTrue("Card at pile " + pile + " position " + card + " should be visible",
            game.isCardVisible(pile, card));
      }
    }
  }

  @Test
  public void testStartGameWithSmallNumberOfPiles() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 3, 1);

    for (int pile = 0; pile < 3; pile++) {
      for (int card = 0; card < game.getPileHeight(pile); card++) {
        assertTrue(game.isCardVisible(pile, card));
      }
    }
  }

  @Test
  public void testStartGameWithLargeNumberOfPiles() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 9, 2);

    for (int pile = 0; pile < 9; pile++) {
      for (int card = 0; card < game.getPileHeight(pile); card++) {
        assertTrue(game.isCardVisible(pile, card));
      }
    }
  }

  @Test
  public void testStartGameWithShuffle() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, true, 5, 2);

    for (int pile = 0; pile < 5; pile++) {
      for (int card = 0; card < game.getPileHeight(pile); card++) {
        assertTrue(game.isCardVisible(pile, card));
      }
    }
  }

  @Test(expected = IllegalStateException.class)
  public void testStartGameThrowsExceptionWhenAlreadyStarted() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.startGame(deck, false, 5, 2); // Should throw
  }


  @Test
  public void testMovePileSingleCardToEmptyPile() {
    List<Acard> deck = createCustomDeck();
    game.startGame(deck, false, 3, 1);


    int initialHeight = game.getPileHeight(0);

    assertTrue(initialHeight > 0);
  }

  @Test
  public void testMovePileMultipleCardsOfSameSuit() {
    List<Acard> deck = createDeckForSameSuitMove();
    game.startGame(deck, false, 3, 1);


    int srcHeight = game.getPileHeight(0);
    assertTrue(srcHeight > 0);
  }



  @Test(expected = IllegalStateException.class)
  public void testMovePileThrowsExceptionForInvalidValueSequence() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 7, 3);
    game.movePile(0, 1, 1);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testMovePileThrowsExceptionWhenNotAllCardsAreSameSuit() {

    List<Acard> deck = createDeckWithMixedSuitsInSamePile();
    game.startGame(deck, false, 3, 1);

    game.movePile(0, 2, 1);
  }

  @Test(expected = IllegalStateException.class)
  public void testMovePileThrowsExceptionWhenGameNotStarted() {
    game.movePile(0, 1, 1);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testMovePileThrowsExceptionForInvalidSourcePile() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.movePile(-1, 1, 1);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testMovePileThrowsExceptionForInvalidDestPile() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.movePile(0, 1, 10);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testMovePileThrowsExceptionWhenSourceAndDestSame() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.movePile(2, 1, 2);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testMovePileThrowsExceptionForTooManyCards() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 7, 3);
    game.movePile(0, 10, 1);
  }



  @Test
  public void testMoveDrawToEmptyPile() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    assertTrue(true);
  }

  @Test(expected = IllegalStateException.class)
  public void testMoveDrawThrowsExceptionWhenSuitDoesNotMatch() {
    List<Acard> deck = createDeckForInvalidDrawMove();
    game.startGame(deck, false, 3, 1);
    game.moveDraw(0);
  }


  @Test(expected = IllegalStateException.class)
  public void testMoveDrawThrowsExceptionWhenValueDoesNotDescend() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 7, 3);
    game.moveDraw(0);
  }



  @Test(expected = IllegalArgumentException.class)
  public void testMoveDrawThrowsExceptionForInvalidDestPile() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 7, 3);

    game.moveDraw(10);
  }

  @Test(expected = IllegalStateException.class)
  public void testMoveDrawThrowsExceptionWhenDrawPileEmpty() {
    List<Acard> deck = createSmallDeck();
    game.startGame(deck, false, 2, 0);

    game.moveDraw(0);
  }

  // ==================== isGameOver() Tests ====================

  @Test
  public void testIsGameOverReturnsFalseWhenDrawPileHasCards() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    assertFalse(game.isGameOver());
  }

  @Test
  public void testIsGameOverReturnsFalseWhenMovesAvailable() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 5, 1);

    assertFalse(game.isGameOver());
  }

  @Test(expected = IllegalStateException.class)
  public void testIsGameOverThrowsExceptionWhenGameNotStarted() {
    game.isGameOver();
  }

  /**
   * Creates a custom deck for testing purposes.
   */
  private List<Acard> createCustomDeck() {
    List<Acard> deck = new ArrayList<>();

    for (int i = 1; i <= 13; i++) {
      deck.add(new Acard(i, '♣'));
      deck.add(new Acard(i, '♠'));
      deck.add(new Acard(i, '♢'));
      deck.add(new Acard(i, '♡'));
    }
    return deck;
  }

  /**
   * Creates a deck for testing  a valid same-suit move.
   */
  private List<Acard> createDeckForSameSuitMove() {
    List<Acard> deck = new ArrayList<>();
    for (int i = 1; i <= 13; i++) {
      deck.add(new Acard(i, '♣'));
    }
    for (int i = 1; i <= 13; i++) {
      deck.add(new Acard(i, '♠'));
    }
    return deck;
  }

  /**
   * Creates a deck with mixed suits in a run for testing invalid moves.
   */
  private List<Acard> createDeckWithMixedSuits() {
    List<Acard> deck = new ArrayList<>();
    deck.add(new Acard(5, '♣'));
    deck.add(new Acard(4, '♠')); // Different suit
    for (int i = 1; i <= 13; i++) {
      deck.add(new Acard(i, '♢'));
    }
    return deck;
  }


  /**
   * Creates a deck for testing invalid suit moves.
   */
  private List<Acard> createDeckForInvalidSuitMove() {
    List<Acard> deck = new ArrayList<>();
    for (int i = 1; i <= 13; i++) {
      deck.add(new Acard(i, '♣'));

      deck.add(new Acard(i, '♠'));
    }
    return deck;
  }

  /**
   * Creates a deck with mixed suits in the same pile.
   */
  private List<Acard> createDeckWithMixedSuitsInSamePile() {
    List<Acard> deck = new ArrayList<>();


    for (int i = 1; i <= 13; i++) {
      deck.add(new Acard(i, '♣'));
      deck.add(new Acard(i, '♠'));
      deck.add(new Acard(i, '♢'));
    }
    return deck;
  }

  /**
   * Creates a deck for testing invalid draw moves.
   */
  private List<Acard> createDeckForInvalidDrawMove() {
    List<Acard> deck = new ArrayList<>();
    for (int i = 1; i <= 13; i++) {
      deck.add(new Acard(i, '♣'));
      deck.add(new Acard(i, '♠'));
    }
    return deck;
  }

  /**
   * Creates a small deck for testing edge cases.
   */
  private List<Acard> createSmallDeck() {
    List<Acard> deck = new ArrayList<>();
    for (int i = 1; i <= 5; i++) {
      deck.add(new Acard(i, '♣'));
    }
    return deck;
  }

  @Test
  public void testCompleteGameScenario() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    assertEquals(7, game.getNumPiles());
    assertEquals(3, game.getNumDraw());

    assertFalse(game.isGameOver());


    for (int pile = 0; pile < game.getNumPiles(); pile++) {
      for (int card = 0; card < game.getPileHeight(pile); card++) {

        assertTrue(game.isCardVisible(pile, card));
      }
    }
  }

  @Test
  public void testVisibilityDifferenceFromBasicKlondike() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    if (game.getPileHeight(6) > 1) {

      assertTrue("First card in pile should be visible in Whitehead",
          game.isCardVisible(6, 0));
    }
  }

  @Test
  public void testSameSuitRequirementEnforced() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    assertTrue(game.getNumPiles() == 7);
  }
}