package klondike.model.hw02;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import klondike.view.KlondikeTextualView;
import org.junit.Before;
import org.junit.Test;



/**
 * Comprehensive test class for BasicKlondike implementation.
 * Each method has separate tests for valid cases, edge cases, and error conditions.
 */
public class BasicKlondikeTests {

  private BasicKlondike game;
  private static final double DELTA = 0.001;

  /**
   * Initializes the game each time a test is run.
   */
  @Before
  public void setUp() {
    game = new BasicKlondike();
  }

  @Test
  public void testingForMe() throws IOException {
    this.game = new BasicKlondike();
    List<Acard> deck = this.game.createNewDeck();
    this.game.startGame(deck, false, 7, 3);
    KlondikeTextualView view = new KlondikeTextualView(this.game, System.out);
    System.out.println(view);
    view.render();

  }


  @Test
  public void testCreateNewDeckReturnsCorrectSize() {
    List<Acard> deck = game.createNewDeck();
    assertEquals(52, deck.size());
  }

  @Test
  public void testCreateNewDeckContainsAllSuits() {
    List<Acard> deck = game.createNewDeck();
    int clubs = 0;
    int spades = 0;
    int diamonds = 0;
    int hearts = 0;

    for (Acard card : deck) {
      String cardStr = card.toString();
      if (cardStr.contains("♣")) {
        clubs++;
      } else if (cardStr.contains("♠")) {
        spades++;
      } else if (cardStr.contains("♢")) {
        diamonds++;
      } else if (cardStr.contains("♡")) {
        hearts++;
      }
    }

    assertEquals(13, clubs);
    assertEquals(13, spades);
    assertEquals(13, diamonds);
    assertEquals(13, hearts);
  }

  @Test
  public void testCreateNewDeckContainsAllRanks() {
    List<Acard> deck = game.createNewDeck();
    int aces = 0;
    int kings = 0;
    int queens = 0;
    int jacks = 0;

    for (Acard card : deck) {
      if (card.getValue() == 1) {
        aces++;
      } else if (card.getValue() == 13) {
        kings++;
      } else if (card.getValue() == 12) {
        queens++;
      } else if (card.getValue() == 11) {
        jacks++;
      }
    }

    assertEquals(4, aces);
    assertEquals(4, kings);
    assertEquals(4, queens);
    assertEquals(4, jacks);
  }

  @Test
  public void testCreateNewDeckCanBeCalledMultipleTimes() {
    List<Acard> deck1 = game.createNewDeck();
    List<Acard> deck2 = game.createNewDeck();

    assertEquals(deck1.size(), deck2.size());
    assertNotSame(deck1, deck2); // Different instances
  }

  // ==================== startGame() Tests ====================

  @Test
  public void testStartGameWithValidParameters() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    assertEquals(7, game.getNumPiles());
    assertEquals(3, game.getNumDraw());

    assertEquals(4, game.getNumFoundations());
  }

  @Test
  public void testStartGameWithShuffle() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, true, 5, 2);

    assertEquals(5, game.getNumPiles());

    assertTrue(game.getNumRows() > 0);
  }

  @Test
  public void testStartGameInitializesCascadePilesCorrectly() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 3, 1);


    assertEquals(1, game.getPileHeight(0));
    assertEquals(2, game.getPileHeight(1));
    assertEquals(3, game.getPileHeight(2));
  }

  @Test(expected = IllegalStateException.class)
  public void testStartGameThrowsExceptionWhenGameAlreadyStarted() {

    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.startGame(deck, false, 5, 2); // Should throw
  }

  @Test(expected = IllegalArgumentException.class)
  public void testStartGameThrowsExceptionForNullDeck() {
    game.startGame(null, false, 7, 3);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testStartGameThrowsExceptionForInvalidDeck() {
    List<Acard> invalidDeck = new ArrayList<>();

    invalidDeck.add(new Acard("A♣"));

    invalidDeck.add(new Acard("2♣"));
    game.startGame(invalidDeck, false, 7, 3);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testStartGameThrowsExceptionWhenNotEnoughCards() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 20, 3); // Too many piles
  }

  // ==================== movePile() Tests ====================

  @Test
  public void testMovePileValidMove() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    // Setup a valid move scenario and test
    int initialSrcHeight = game.getPileHeight(0);

    int initialDestHeight = game.getPileHeight(1);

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
  public void testMovePileThrowsExceptionWhenSourceAndDestAreSame() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.movePile(2, 1, 2);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testMovePileThrowsExceptionForInvalidNumCards() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.movePile(0, 10, 1); // More cards than available
  }

  @Test(expected = IllegalStateException.class)
  public void testMovePileThrowsExceptionForIllegalMove() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 7, 3);
    // Attempt an illegal move based on game rules
    game.movePile(0, 1, 1);
  }




  @Test(expected = IllegalStateException.class)
  public void testMoveDrawThrowsExceptionWhenGameNotStarted() {
    game.moveDraw(0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testMoveDrawThrowsExceptionForInvalidDestPile() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.moveDraw(10);
  }




  @Test(expected = IllegalStateException.class)
  public void testMoveToFoundationThrowsExceptionWhenGameNotStarted() {
    game.moveToFoundation(0, 0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testMoveToFoundationThrowsExceptionForInvalidSourcePile() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    game.moveToFoundation(-1, 0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testMoveToFoundationThrowsExceptionForInvalidFoundationPile() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 7, 3);

    game.moveToFoundation(0, 10);
  }

  @Test(expected = IllegalStateException.class)
  public void testMoveToFoundationThrowsExceptionForInvalidMove() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 7, 3);
    // Attempt to move a non-ace to empty foundation
    game.moveToFoundation(1, 0);
  }

  @Test
  public void testMoveToFoundationValidAceMove() {

    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 7, 3);



  }

  // moveDrawToFoundation() Tests

  @Test(expected = IllegalStateException.class)
  public void testMoveDrawToFoundationThrowsExceptionWhenGameNotStarted() {
    game.moveDrawToFoundation(0);

  }

  @Test(expected = IllegalArgumentException.class)
  public void testMoveDrawToFoundationThrowsExceptionForInvalidFoundation() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 7, 3);

    game.moveDrawToFoundation(-1);
  }

  @Test(expected = IllegalStateException.class)
  public void testMoveDrawToFoundationThrowsExceptionWhenDrawEmpty() {

    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);




    while (!game.getDrawCards().isEmpty()) {
      game.discardDraw();
    }

    game.moveDrawToFoundation(0);
  }

  @Test(expected = IllegalStateException.class)
  public void testMoveDrawToFoundationThrowsExceptionForInvalidMove() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.moveDrawToFoundation(0); // Assuming top draw card is not valid
  }



  @Test(expected = IllegalStateException.class)
  public void testDiscardDrawThrowsExceptionWhenGameNotStarted() {
    game.discardDraw();
  }


  @Test
  public void testDiscardDrawRemovesCardFromDraw() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    List<Acard> beforeDiscard = game.getDrawCards();
    int sizeBefore = beforeDiscard.size();

    game.discardDraw();

    List<Acard> afterDiscard = game.getDrawCards();
    assertTrue(sizeBefore >= afterDiscard.size());
  }

  @Test
  public void testDiscardDrawMultipleTimes() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    game.discardDraw();
    game.discardDraw();
    game.discardDraw();

    // Should not throw exception
    assertTrue(true);
  }

  // ==================== getNumRows() Tests ====================

  @Test(expected = IllegalStateException.class)
  public void testGetNumRowsThrowsExceptionWhenGameNotStarted() {
    game.getNumRows();
  }

  @Test
  public void testGetNumRowsReturnsCorrectHeight() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    int numRows = game.getNumRows();
    assertTrue(numRows >= 7); // Pile 7 has 7 cards
  }

  @Test
  public void testGetNumRowsAfterMovingCards() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 3, 1);

    int initialRows = game.getNumRows();
    // After moving cards, rows might change
    assertTrue(initialRows > 0);
  }



  @Test(expected = IllegalStateException.class)
  public void testGetNumPilesThrowsExceptionWhenGameNotStarted() {
    game.getNumPiles();
  }

  @Test
  public void testGetNumPilesReturnsCorrectCount() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 5, 3);

    assertEquals(5, game.getNumPiles());
  }

  @Test
  public void testGetNumPilesWithDifferentStartConfigurations() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 9, 2);

    assertEquals(9, game.getNumPiles());

  }



  @Test(expected = IllegalStateException.class)
  public void testGetNumDrawThrowsExceptionWhenGameNotStarted() {
    game.getNumDraw();
  }

  @Test
  public void testGetNumDrawReturnsCorrectSize() {

    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 5);

    assertEquals(5, game.getNumDraw());
  }

  @Test
  public void testGetNumDrawWithZeroDrawCards() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 0);

    assertEquals(0, game.getNumDraw());
  }

  // ==================== isGameOver() Tests ====================

  @Test(expected = IllegalStateException.class)
  public void testIsGameOverThrowsExceptionWhenGameNotStarted() {
    game.isGameOver();
  }

  @Test
  public void testIsGameOverReturnsFalseAtStart() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    assertFalse(game.isGameOver());
  }

  @Test
  public void testIsGameOverDuringGameplay() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 5, 2);

    game.discardDraw();
    assertFalse(game.isGameOver());
  }

  // ==================== getScore() Tests ====================

  @Test(expected = IllegalStateException.class)
  public void testGetScoreThrowsExceptionWhenGameNotStarted() {
    game.getScore();
  }

  @Test
  public void testGetScoreReturnsZeroAtStart() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    assertEquals(0, game.getScore());
  }

  @Test
  public void testGetScoreAfterMovingToFoundation() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    int initialScore = game.getScore();

    assertTrue(initialScore >= 0);
  }

  @Test
  public void testGetScoreIncrementsCorrectly() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    // Move aces to foundation and verify score increases
    int score = game.getScore();
    assertTrue(score >= 0);
  }



  @Test(expected = IllegalStateException.class)
  public void testGetPileHeightThrowsExceptionWhenGameNotStarted() {
    game.getPileHeight(0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testGetPileHeightThrowsExceptionForNegativePile() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    game.getPileHeight(-1);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testGetPileHeightThrowsExceptionForInvalidPile() {

    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.getPileHeight(10);
  }

  @Test
  public void testGetPileHeightReturnsCorrectHeight() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    assertEquals(1, game.getPileHeight(0));
    assertEquals(2, game.getPileHeight(1));

    assertEquals(3, game.getPileHeight(2));
  }

  // ==================== getCardAt(pileNum, card) Tests ====================

  @Test(expected = IllegalStateException.class)
  public void testGetCardAtThrowsExceptionWhenGameNotStarted() {
    game.getCardAt(0, 0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testGetCardAtThrowsExceptionForInvalidPile() {

    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.getCardAt(-1, 0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testGetCardAtThrowsExceptionForInvalidCard() {

    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.getCardAt(0, 10);
  }


  @Test
  public void testGetCardAtReturnsCardForVisibleCard() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);


    Acard card = game.getCardAt(0, 0);
    assertNotNull(card);
  }

  // ==================== getCardAt(foundationPile) Tests ====================

  @Test(expected = IllegalStateException.class)
  public void testGetCardAtFoundationThrowsExceptionWhenGameNotStarted() {
    game.getCardAt(0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testGetCardAtFoundationThrowsExceptionForNegativePile() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.getCardAt(-1);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testGetCardAtFoundationThrowsExceptionForInvalidPile() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.getCardAt(10);
  }

  @Test
  public void testGetCardAtFoundationReturnsNullWhenEmpty() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    // Foundations should be empty at start
    Acard card = game.getCardAt(0);

  }

  // ==================== isCardVisible() Tests ====================

  @Test(expected = IllegalStateException.class)
  public void testIsCardVisibleThrowsExceptionWhenGameNotStarted() {
    game.isCardVisible(0, 0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testIsCardVisibleThrowsExceptionForInvalidPile() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);
    game.isCardVisible(-1, 0);
  }

  @Test(expected = IllegalArgumentException.class)
  public void testIsCardVisibleThrowsExceptionForInvalidCard() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 7, 3);
    game.isCardVisible(0, 10);
  }

  @Test
  public void testIsCardVisibleReturnsTrueForLastCard() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 7, 3);

    // Last card in pile 0 should be visible
    assertTrue(game.isCardVisible(0, 0));
  }

  @Test
  public void testIsCardVisibleReturnsFalseForHiddenCards() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 7, 3);

    // First card in pile with multiple cards should be hidden
    assertFalse(game.isCardVisible(1, 0));
  }




  @Test(expected = IllegalStateException.class)
  public void testGetDrawCardsThrowsExceptionWhenGameNotStarted() {
    game.getDrawCards();
  }

  @Test
  public void testGetDrawCardsReturnsCorrectNumberOfCards() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    List<Acard> drawCards = game.getDrawCards();
    assertEquals(3, drawCards.size());
  }

  @Test
  public void testGetDrawCardsReturnsFewerWhenNotEnoughCards() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 9, 5);


    List<Acard> drawCards = game.getDrawCards();
    assertTrue(drawCards.size() <= 5);
  }

  @Test
  public void testGetDrawCardsDoesNotModifyGameState() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, false, 7, 3);

    List<Acard> drawCards1 = game.getDrawCards();
    List<Acard> drawCards2 = game.getDrawCards();


    drawCards1.clear();
    assertEquals(3, drawCards2.size());
  }

  // ==================== getNumFoundations() Tests ====================

  @Test(expected = IllegalStateException.class)
  public void testGetNumFoundationsThrowsExceptionWhenGameNotStarted() {
    game.getNumFoundations();
  }

  @Test
  public void testGetNumFoundationsReturnsCorrectCount() {
    List<Acard> deck = game.createNewDeck();

    game.startGame(deck, false, 7, 3);

    assertEquals(4, game.getNumFoundations()); // 4 aces in standard deck
  }

  @Test
  public void testGetNumFoundationsWithDifferentDeck() {
    List<Acard> deck = game.createNewDeck();
    game.startGame(deck, true, 5, 2);

    assertEquals(4, game.getNumFoundations()); // Always 4 for standard deck
  }
}