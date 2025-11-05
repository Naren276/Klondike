package klondike.model.hw02;

import java.util.ArrayList;
import java.util.List;


/**
 * Mock implementation of KlondikeModel that logs all method calls.
 * Used to verify that the controller calls the model with correct arguments.
 */
public class MockKlondikeModel implements KlondikeModel<Acard> {

  private final StringBuilder log;
  private boolean gameOver = false;
  private boolean allPilesEmpty = false;
  private int numPiles = 3;
  private int score = 5;
  private boolean throwOnStart = false;
  private boolean throwOnMovePile = false;
  private boolean throwOnMoveDraw = false;

  /**
   * Creates a mock model that logs to the given StringBuilder.
   *
   * @param log StringBuilder to log method calls to
   */
  public MockKlondikeModel(StringBuilder log) {
    this.log = log;
  }

  public void setGameOver(boolean gameOver) {
    this.gameOver = gameOver;
  }

  public void setAllPilesEmpty(boolean empty) {
    this.allPilesEmpty = empty;
  }

  public void setScore(int score) {
    this.score = score;
  }

  public void setThrowOnStart(boolean shouldThrow) {
    this.throwOnStart = shouldThrow;
  }

  public void setThrowOnMovePile(boolean shouldThrow) {
    this.throwOnMovePile = shouldThrow;
  }

  public void setThrowOnMoveDraw(boolean shouldThrow) {
    this.throwOnMoveDraw = shouldThrow;
  }

  /**
   * Used to create a deck of 52 cards because the mock cannot do this with createNewDeck now.
   *
   * @return a Deck of standard playing cards
   */
  public List<Acard> getDeck() {
    List<Acard> deck = new ArrayList<>();
    for (int i = 0; i < 52; i++) {
      deck.add(new Acard(1, '♣'));
    }
    return deck;
  }

  @Override
  public List<Acard> createNewDeck() {
    log.append("createNewDeck\n");
    return getDeck();
  }

  @Override
  public void startGame(List<Acard> deck, boolean shuffle, int numPiles, int numDraw) {
    if (throwOnStart) {
      throw new IllegalArgumentException("Cannot start game");
    }
    log.append(String.format("startGame shuffle=%b numPiles=%d numDraw=%d\n",
        shuffle, numPiles, numDraw));
    this.numPiles = numPiles;
  }

  @Override
  public void movePile(int srcPile, int numCards, int destPile) {
    if (throwOnMovePile) {
      throw new IllegalStateException("Invalid move");
    }
    log.append(String.format("movePile src=%d numCards=%d dest=%d\n",
        srcPile, numCards, destPile));
  }

  @Override
  public void moveDraw(int destPile) {
    if (throwOnMoveDraw) {
      throw new IllegalStateException("Invalid move");
    }
    log.append(String.format("moveDraw dest=%d\n", destPile));
  }

  @Override
  public void moveToFoundation(int srcPile, int foundationPile) {
    log.append(String.format("moveToFoundation src=%d foundation=%d\n",
        srcPile, foundationPile));
  }

  @Override
  public void moveDrawToFoundation(int foundationPile) {
    log.append(String.format("moveDrawToFoundation foundation=%d\n", foundationPile));
  }

  @Override
  public void discardDraw() {
    log.append("discardDraw\n");
  }

  @Override
  public int getNumRows() {
    return numPiles;
  }

  @Override
  public int getNumPiles() {
    return numPiles;
  }

  @Override
  public int getNumDraw() {
    return 1;
  }

  @Override
  public boolean isGameOver() {
    return gameOver;
  }

  @Override
  public int getScore() {
    return score;
  }

  @Override
  public int getPileHeight(int pileNum) {
    return allPilesEmpty ? 0 : 1;
  }

  @Override
  public boolean isCardVisible(int pileNum, int card) {
    return true;
  }

  @Override
  public Acard getCardAt(int pileNum, int card) {
    return new Acard(5, '♣');
  }

  @Override
  public Acard getCardAt(int foundationPile) {
    return null;
  }

  @Override
  public List<Acard> getDrawCards() {
    List<Acard> draw = new ArrayList<>();
    draw.add(new Acard(7, '♠'));
    return draw;
  }

  @Override
  public int getNumFoundations() {
    return 4;
  }
}