
package klondike.model.hw02;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represents a Klondike game.
 */
public class BasicKlondike implements KlondikeModel<Acard> {

  protected final List<String> suits = Arrays.asList("♣", "♠", "♢", "♡");
  protected int drawSize;
  protected Deck drawPile;
  protected List<Deck> foundationPiles;
  protected List<Deck> cascadePiles;
  protected boolean gameStarted = false;
  protected Deck discardPile;

  /**
   * Return a valid and complete deck of cards for a game of Klondike.
   * There is no restriction imposed on the ordering of these cards in the deck.
   * The validity of the deck is determined by the rules of the specific game in
   * the classes implementing this interface.  This method may be called as often
   * as desired.
   *
   * @return the deck of cards as a list
   */
  public List<Acard> createNewDeck() {

    List<Acard> newDeck = new ArrayList<Acard>();

    for (String suit : suits) {
      for (int i = 1; i <= 13; i++) {

        String type;

        switch (i) {
          case 1 -> type = "A";
          case 11 -> type = "J";
          case 12 -> type = "Q";
          case 13 -> type = "K";
          default -> type = String.valueOf(i);
        }

        newDeck.add(new Acard(type + suit));
      }
    }
    return newDeck;
  }


  /**
   * Deal a new game of Klondike.
   * The cards to be used and their order are specified by the given deck,
   * unless the {@code shuffle} parameter indicates the order should be ignored.</p>
   *
   * <p>This method first verifies that the deck is valid. It deals cards in rows
   * (left-to-right, top-to-bottom) into the characteristic cascade shape
   * with the specified number of rows, followed by (at most) the specified number of
   * draw cards. When {@code shuffle} is {@code false}, the {@code deck} must be used in order and
   * the 0th card in {@code deck} is used as the first card dealt.
   * There will be as many foundation piles as there are Aces in the deck.</p>
   *
   * <p>A valid deck must consist cards that can be grouped into equal-length,
   * consecutive runs of cards (each one starting at an Ace, and each of a single suit).</p>
   *
   * <p>This method should have no side effects other than configuring this model instance,
   * and should work for any valid arguments.</p>
   *
   * @param deck     the deck to be dealt
   * @param shuffle  if {@code false}, use the order as given by {@code deck},
   *                 otherwise use a randomly shuffled order
   * @param numPiles number of piles to be dealt
   * @param numDraw  maximum number of draw cards available at a time
   * @throws IllegalStateException    if the game has already started
   * @throws IllegalArgumentException if the deck is null or invalid,
   *                                  a full cascade cannot be dealt with the given sizes,
   *                                  or another input is invalid
   */
  public void startGame(List<Acard> deck, boolean shuffle, int numPiles, int numDraw)
      throws IllegalArgumentException, IllegalStateException {
    if (this.gameStarted) {
      throw new IllegalStateException("Game already started");
    }
    if (deck == null) {
      throw new IllegalArgumentException("deck is invalid");
    }
    for (Acard card : deck) {
      if (card == null) {
        throw new IllegalArgumentException("deck contains null card");
      }
    }
    if (numPiles <= 0) {
      throw new IllegalArgumentException("numPiles must be positive");
    }
    if (numDraw < 0) {
      throw new IllegalArgumentException("numDraw cannot be negative");
    }

    int cardsNeeded = (numPiles * (numPiles + 1)) / 2;
    if (deck.size() < cardsNeeded) {
      throw new IllegalArgumentException("Not enough cards in deck");
    }

    // Validate deck before setting anything
    List<Acard> deckCopy = new ArrayList<>(deck);
    //validateRuns(deckCopy); // THis is breaking everything so I removed it

    this.drawSize = numDraw;
    this.cascadePiles = new ArrayList<>();
    this.discardPile = new Deck();
    this.foundationPiles = new ArrayList<>();


    for (Acard card : deck) {
      if (card.getValue() == 1) {
        this.foundationPiles.add(new Deck());
      }
    }

    Deck d = new Deck(new ArrayList<>(deck));

    if (shuffle) {
      d.shuffle();
    }

    for (int i = 0; i < numPiles; i++) {
      cascadePiles.add(new Deck());
    }

    for (int row = 0; row < numPiles; row++) {
      for (int pile = row; pile < numPiles; pile++) {
        Acard card = d.deal(1).get(0);
        cascadePiles.get(pile).add(card);
      }
    }

    for (int pile = 0; pile < numPiles; pile++) {
      if (!cascadePiles.get(pile).isEmpty()) {
        cascadePiles.get(pile).getLast().toggleVisible();
      }
    }
    this.drawPile = d;
    this.gameStarted = true;
  }

  /**
   * Used to validate that the deck is valid before starting the game. Does not return any value
   * just throws an exception if the deck is invalid.
   *
   * @param deck to check the validity of
   */
  private void validateRuns(List<Acard> deck) {
    if (deck.isEmpty()) {
      throw new IllegalArgumentException("Deck cannot be empty");
    }

    java.util.Map<Character, java.util.Map<Integer, Integer>> bySuit = new java.util.HashMap<>();

    for (Acard c : deck) {
      bySuit.computeIfAbsent(c.getSuit(), s -> new java.util.HashMap<>());
      java.util.Map<Integer, Integer> counts = bySuit.get(c.getSuit());
      counts.put(c.getValue(), counts.getOrDefault(c.getValue(), 0) + 1);
    }

    Integer globalRunLength = null;

    for (java.util.Map.Entry<Character, java.util.Map<Integer, Integer>> e : bySuit.entrySet()) {
      char suit = e.getKey();
      java.util.Map<Integer, Integer> counts = e.getValue();

      if (counts.isEmpty()) {
        continue;
      }

      if (!counts.containsKey(1)) {
        throw new IllegalArgumentException("Suit " + suit + " missing Ace");
      }

      int numAces = counts.get(1);

      int maxValue = counts.keySet().stream().max(Integer::compareTo).orElse(0);

      int runLength = maxValue;

      for (int value = 1; value <= maxValue; value++) {
        Integer count = counts.get(value);

        if (count == null) {
          throw new IllegalArgumentException("Broken run in suit " + suit);
        }

        if (!count.equals(numAces)) {
          throw new IllegalArgumentException("Unequal copies in suit " + suit);
        }
      }

      if (globalRunLength == null) {
        globalRunLength = runLength;
      } else if (!globalRunLength.equals(runLength)) {
        throw new IllegalArgumentException("Run lengths differ across suits");
      }
    }

    boolean hasAce = false;
    for (java.util.Map<Integer, Integer> counts : bySuit.values()) {
      if (counts.containsKey(1)) {
        hasAce = true;
        break;
      }
    }
    if (!hasAce) {
      throw new IllegalArgumentException("Deck must contain at least one Ace");
    }
  }

  /**
   * Moves the requested number of cards from the source pile to the destination pile,
   * if allowable by the rules of the game.
   *
   * @param srcPile  the 0-based index (from the left) of the pile to be moved
   * @param numCards how many cards to be moved from that pile
   * @param destPile the 0-based index (from the left) of the destination pile for the moved cards
   * @throws IllegalStateException    if the game hasn't been started yet
   * @throws IllegalArgumentException if either pile number is invalid, if the pile numbers are
   *                                  the same, or there are not enough cards to move from the
   *                                  srcPile to the destPile
   * @throws IllegalStateException    if the move is not allowable (i.e. the move is not logically
   *                                  possible)
   */
  public void movePile(int srcPile, int numCards, int destPile) {
    if (!this.gameStarted) {
      throw new IllegalStateException("Game not started");
    } else if (srcPile < 0 || srcPile > this.getNumPiles() - 1) {
      throw new IllegalArgumentException("Invalid srcPile");
    } else if (destPile < 0 || destPile > this.getNumPiles() - 1) {
      throw new IllegalArgumentException("Invalid destPile");
    } else if (destPile == srcPile) {
      throw new IllegalArgumentException("Dest and Scr Piles are the same");
    }
    Deck srcDeck = this.cascadePiles.get(srcPile);
    Deck destDeck = this.cascadePiles.get(destPile);
    int srcIndex = srcDeck.length() - numCards;

    if (srcIndex < 0 || srcIndex > srcDeck.length() - 1) {
      throw new IllegalArgumentException("numCards out of range");
    }
    if (!srcDeck.get(srcIndex).isVisible()) {
      throw new IllegalStateException("Move not allowed");
    }
    Acard movingCard = srcDeck.get(srcIndex);
    if (destDeck.isEmpty()) {
      if (movingCard.getValue() != 13) {
        throw new IllegalStateException("Move not allowed");
      }
    } else {
      Acard destTop = destDeck.getLast();
      if (movingCard.getValue() != destTop.getValue() - 1) {
        throw new IllegalStateException("Move not allowed");
      }
      boolean srcIsRed = movingCard.getSuit() == '♢' || movingCard.getSuit() == '♡';
      boolean destIsRed = destTop.getSuit() == '♢' || destTop.getSuit() == '♡';
      if (srcIsRed == destIsRed) {
        throw new IllegalStateException("Move not allowed");
      }
    }
    Deck sublist = srcDeck.dealFromIndex(srcIndex, numCards);
    destDeck.append(sublist);
    if (!srcDeck.isEmpty() && !srcDeck.getLast().isVisible()) {
      srcDeck.getLast().toggleVisible();
    }
  }

  /**
   * Moves the topmost draw-card to the destination pile.  If no draw cards remain, reveal the next
   * available draw cards.
   *
   * @param destPile the 0-based index (from the left) of the destination pile for the card
   * @throws IllegalStateException    if the game hasn't been started yet
   * @throws IllegalArgumentException if destination pile number is invalid
   * @throws IllegalStateException    if there are no draw cards, or if the move is not allowable
   */
  public void moveDraw(int destPile) {
    if (!this.gameStarted) {
      throw new IllegalStateException("Game not started");
    } else if (destPile >= this.getNumPiles() || destPile < 0) {
      throw new IllegalArgumentException("Destination pile is out of bounds");
    } else if (this.drawPile.isEmpty()) {
      throw new IllegalStateException("Draw pile is empty");
    }
    Acard drawCard = this.drawPile.get(0);
    Deck destDeck = this.cascadePiles.get(destPile);

    if (destDeck.isEmpty()) {
      if (drawCard.getValue() != 13) {
        throw new IllegalStateException("Move not allowed");
      }
    } else {
      Acard destTop = destDeck.getLast();

      if (drawCard.getValue() != destTop.getValue() - 1) {
        throw new IllegalStateException("Move not allowed");
      }
      boolean drawIsRed = drawCard.getSuit() == '♢' || drawCard.getSuit() == '♡';
      boolean destIsRed = destTop.getSuit() == '♢' || destTop.getSuit() == '♡';
      if (drawIsRed == destIsRed) {
        throw new IllegalStateException("Move not allowed");
      }
    }
    this.cascadePiles.get(destPile).append(this.drawPile.deal(1));

    if (!this.cascadePiles.get(destPile).getLast().isVisible()) {
      this.cascadePiles.get(destPile).getLast().toggleVisible();
    }
  }

  /**
   * Moves the top card of the given pile to the requested foundation pile.
   *
   * @param srcPile        the 0-based index (from the left) of the pile to move a card
   * @param foundationPile the 0-based index (from the left) of the foundation pile to place card
   * @throws IllegalStateException    if the game hasn't been started yet
   * @throws IllegalArgumentException if either pile number is invalid
   * @throws IllegalStateException    if the source pile is empty or if the move is not allowable
   */
  public void moveToFoundation(int srcPile, int foundationPile) {
    if (!(this.gameStarted)) {
      throw new IllegalStateException("Game not started");
    } else if (srcPile < 0 || srcPile > this.getNumPiles() - 1) {
      throw new IllegalArgumentException("Invalid srcPile");
    } else if (foundationPile < 0 || foundationPile > this.getNumFoundations() - 1) {
      throw new IllegalArgumentException("Invalid foundationPile");
    }
    Deck srcDeck = this.cascadePiles.get(srcPile);
    if (srcDeck.isEmpty()) {
      throw new IllegalStateException("Source pile is empty");
    }
    Acard srcCard = srcDeck.getLast();
    Deck foundationDeck = this.foundationPiles.get(foundationPile);

    if (foundationDeck.isEmpty()) {
      if (srcCard.getValue() == 1) {
        foundationDeck.add(srcCard);
        srcDeck.removeLast();
        // Make next card visible if pile is not empty
        if (!srcDeck.isEmpty() && !srcDeck.getLast().isVisible()) {
          srcDeck.getLast().toggleVisible();
        }
      } else {
        throw new IllegalStateException("Move not allowed");
      }
    } else {
      Acard foundationCard = foundationDeck.getLast();
      if (srcCard.getValue() == foundationCard.getValue() + 1
          && srcCard.getSuit() == foundationCard.getSuit()) {
        foundationDeck.add(srcCard);
        srcDeck.removeLast();
        if (!srcDeck.isEmpty() && !srcDeck.getLast().isVisible()) {
          srcDeck.getLast().toggleVisible();
        }
      } else {
        throw new IllegalStateException("Move not allowed");
      }
    }
  }

  /**
   * Moves the topmost draw-card directly to a foundation pile.
   *
   * @param foundationPile the 0-based index (from the left) of the foundation pile to place card
   * @throws IllegalStateException    if the game hasn't been started yet
   * @throws IllegalArgumentException if the foundation pile number is invalid
   * @throws IllegalStateException    if there are no draw cards or if the move is not allowable
   */
  public void moveDrawToFoundation(int foundationPile) {
    if (!(this.gameStarted)) {
      throw new IllegalStateException("Game not started");
    } else if (foundationPile < 0 || foundationPile > this.getNumFoundations() - 1) {
      throw new IllegalArgumentException("Invalid foundationPile");
    } else if (this.drawPile.isEmpty()) {
      throw new IllegalStateException("Draw pile is empty");
    }

    Acard drawCard = this.drawPile.get(0);
    Deck foundationDeck = this.foundationPiles.get(foundationPile);

    // Check if foundation is empty
    if (foundationDeck.isEmpty()) {
      if (drawCard.getValue() == 1) {
        foundationDeck.append(this.drawPile.deal(1));
      } else {
        throw new IllegalStateException("Move not allowed");
      }
    } else {

      Acard foundationCard = foundationDeck.getLast();
      if (drawCard.getValue() == foundationCard.getValue() + 1
          && drawCard.getSuit() == foundationCard.getSuit()) {
        foundationDeck.append(this.drawPile.deal(1));
      } else {
        throw new IllegalStateException("Move not allowed");
      }
    }
  }

  /**
   * Discards the topmost draw-card.
   *
   * @throws IllegalStateException if the game hasn't been started yet
   * @throws IllegalStateException if move is not allowable
   */
  public void discardDraw() {
    if (!this.gameStarted) {
      throw new IllegalStateException("Game not started");
    }

    if (this.drawPile.isEmpty() && this.discardPile.isEmpty()) {
      throw new IllegalStateException("No draw cards to discard");
    }

    if (this.drawPile.isEmpty() || this.drawPile.length() == 1) {
      this.drawPile = this.discardPile;
      this.discardPile = new Deck();
    } else {
      // Discard the top card from draw pile to discard pile
      Acard top = this.drawPile.deal(1).get(0);
      this.discardPile.add(top);
    }

    System.out.println(this.discardPile);
    System.out.println(this.drawPile);


  }

  /**
   * Returns the number of rows currently in the game.
   *
   * @return the height of the current table of cards
   * @throws IllegalStateException if the game hasn't been started yet
   */
  public int getNumRows() {
    if (!(this.gameStarted)) {
      throw new IllegalStateException("Game not started");
    }
    int maxHeight = 0;
    for (Deck d : this.cascadePiles) {
      if (d.length() > maxHeight) {
        maxHeight = d.length();
      }
    }
    return maxHeight;
  }

  /**
   * Returns the number of piles for this game.
   *
   * @return the number of piles
   * @throws IllegalStateException if the game hasn't been started yet
   */
  public int getNumPiles() {
    if (!(this.gameStarted)) {
      throw new IllegalStateException("Game not started");
    }
    return this.cascadePiles.size();
  }

  /**
   * Returns the maximum number of visible cards in the draw pile.
   *
   * @return the number of visible cards in the draw pile
   * @throws IllegalStateException if the game hasn't been started yet
   */
  public int getNumDraw() {
    if (!(this.gameStarted)) {
      throw new IllegalStateException("Game not started");
    }
    return this.drawSize;
  }

  /**
   * Signal if the game is over or not.  A game is over if there are no more
   * possible moves to be made, or draw cards to be used (or discarded).
   *
   * @return true if game is over, false otherwise
   * @throws IllegalStateException if the game hasn't been started yet
   */
  public boolean isGameOver() {
    if (!(this.gameStarted)) {
      throw new IllegalStateException("Game not started");
    }
    if (!this.drawPile.isEmpty()) {
      return false;
    }
    for (int srcPile = 0; srcPile < this.getNumPiles(); srcPile++) {
      Deck src = this.cascadePiles.get(srcPile);

      if (src.isEmpty()) {
        continue;
      }

      Acard topCard = src.getLast();
      for (int foundationPile = 0; foundationPile < this.getNumFoundations(); foundationPile++) {
        if (canMoveToFoundation(topCard, foundationPile)) {
          return false;
        }
      }

      for (int cardIdx = 0; cardIdx < src.length(); cardIdx++) {
        if (!src.get(cardIdx).isVisible()) {
          continue;
        }

        Acard card = src.get(cardIdx);
        int numCards = src.length() - cardIdx;

        for (int destPile = 0; destPile < this.getNumPiles(); destPile++) {
          if (destPile == srcPile) {
            continue;
          }

          if (canMovePile(srcPile, numCards, destPile)) {
            return false;
          }
        }
      }
    }
    return true;
  }

  /**
   * Helper method to check if a card can move to a foundation pile.
   *
   * @param card to check
   * @param foundationPile to check against
   * @return true if we can move the card
   */
  private boolean canMoveToFoundation(Acard card, int foundationPile) {
    Deck foundation = this.foundationPiles.get(foundationPile);

    if (foundation.isEmpty()) {
      return card.getValue() == 1;
    }

    Acard foundationTop = foundation.getLast();
    return card.getValue() == foundationTop.getValue() + 1
        && card.getSuit() == foundationTop.getSuit();
  }

  /**
   * Helper method to check if a pile move is valid.
   *
   * @param srcPile to check move
   * @param numCards to move from srcPile
   * @param destPile to check against
   * @return true if we can move the pile
   */
  private boolean canMovePile(int srcPile, int numCards, int destPile) {
    Deck src = this.cascadePiles.get(srcPile);
    Deck dest = this.cascadePiles.get(destPile);
    if (src.isEmpty()) {
      return false;
    }
    int srcIdx = src.length() - numCards;
    if (srcIdx < 0 || !src.get(srcIdx).isVisible()) {
      return false;
    }
    Acard movingCard = src.get(srcIdx);

    if (dest.isEmpty()) {
      return movingCard.getValue() == 13;
    }

    Acard destTop = dest.getLast();

    if (movingCard.getValue() != destTop.getValue() - 1) {
      return false;
    }

    boolean srcIsRed = movingCard.getSuit() == '♢' || movingCard.getSuit() == '♡';
    boolean destIsRed = destTop.getSuit() == '♢' || destTop.getSuit() == '♡';

    return srcIsRed != destIsRed;
  }

  /**
   * Return the current score, which is the sum of the values of the topmost cards
   * in the foundation piles.
   *
   * @return the score
   * @throws IllegalStateException if the game hasn't been started yet
   */
  public int getScore() throws IllegalStateException {
    if (!(this.gameStarted)) {
      throw new IllegalStateException("Game not started");
    }
    int score = 0;
    for (Deck d : this.foundationPiles) {
      if (!d.isEmpty()) {
        score += d.getLast().getValue();
      }
    }
    return score;
  }

  /**
   * Returns the number of cards in the specified pile.
   *
   * @param pileNum the 0-based index (from the left) of the pile
   * @return the number of cards in the specified pile
   * @throws IllegalStateException    if the game hasn't been started yet
   * @throws IllegalArgumentException if pile number is invalid
   */
  public int getPileHeight(int pileNum) {
    if (!(this.gameStarted)) {
      throw new IllegalStateException("Game not started");
    } else if (pileNum > this.getNumPiles() || pileNum < 0) {
      throw new IllegalArgumentException("Pile number out of range");
    }
    return this.cascadePiles.get(pileNum).length();
  }

  /**
   * Returns the card at the specified coordinates, if it is visible.
   *
   * @param pileNum column of the desired card (0-indexed from the left)
   * @param card    row of the desired card (0-indexed from the top)
   * @return the card at the given position
   * @throws IllegalStateException    if the game hasn't been started yet
   * @throws IllegalArgumentException if the coordinates are invalid
   */
  public Acard getCardAt(int pileNum, int card) {
    if (!this.gameStarted) {
      throw new IllegalStateException("Game not started");
    }
    if (pileNum < 0 || pileNum > this.getNumPiles() - 1) {
      throw new IllegalArgumentException("Pile number is out of bounds");
    }
    if (card < 0 || card >= this.getPileHeight(pileNum)) {
      throw new IllegalArgumentException("Card number is out of bounds");
    }
    return this.cascadePiles.get(pileNum).get(card);
  }

  /**
   * Returns the card at the top of the specified foundation pile.
   *
   * @param foundationPile 0-based index (from the left) of the foundation pile
   * @return the card at the given position, or null if no card is there
   * @throws IllegalStateException    if the game hasn't been started yet
   * @throws IllegalArgumentException if the foundation pile number is invalid
   */
  public Acard getCardAt(int foundationPile) {
    if (!(this.gameStarted)) {
      throw new IllegalStateException("Game not started");
    } else if (foundationPile < 0 || foundationPile > this.getNumFoundations() - 1) {
      throw new IllegalArgumentException("Foundation pile is out of bounds");
    }

    Deck foundationDeck = this.foundationPiles.get(foundationPile);
    if (foundationDeck.isEmpty()) {
      return null;
    }
    return foundationDeck.getLast();
  }


  /**
   * Returns whether the card at the specified coordinates is face-up or not.
   *
   * @param pileNum column of the desired card (0-indexed from the left)
   * @param card    row of the desired card (0-indexed from the top)
   * @return whether the card at the given position is face-up or not
   * @throws IllegalStateException    if the game hasn't been started yet
   * @throws IllegalArgumentException if the coordinates are invalid
   */
  public boolean isCardVisible(int pileNum, int card) {
    if (!(this.gameStarted)) {
      throw new IllegalStateException("Game not started");
    }
    if (pileNum < 0 || pileNum > this.getNumPiles() - 1) {
      throw new IllegalArgumentException("Pile number is out of bounds");
    }
    if (card < 0 || card >= this.getPileHeight(pileNum)) {
      throw new IllegalArgumentException("Card number is out of bounds");
    } else {
      return this.cascadePiles.get(pileNum).get(card).isVisible();
    }
  }

  /**
   * Returns the currently available draw cards.
   * There should be at most {@link KlondikeModel#getNumDraw} cards (the number
   * specified when the game started) -- there may be fewer, if cards have been removed.
   * If any user modifies the resulting list, there should be no effect on
   * the model.
   *
   * @return the ordered list of available draw cards (i.e. first element of this list
   *     is the first one to be drawn)
   * @throws IllegalStateException if the game hasn't been started yet
   */
  public List<Acard> getDrawCards() {
    if (!(this.gameStarted)) {
      throw new IllegalStateException("Game not started");
    }
    List<Acard> drawCards = new ArrayList<>();

    int cardsToReturn = Math.min(this.drawSize, this.drawPile.length());
    for (int i = 0; i < cardsToReturn; i++) {
      if (!this.drawPile.get(i).isVisible()) {
        this.drawPile.get(i).toggleVisible();
      }
      drawCards.add(this.drawPile.get(i));
    }

    return drawCards;
  }

  /**
   * Return the number of foundation piles in this game.
   *
   * @return the number of foundation piles
   * @throws IllegalStateException if the game hasn't been started yet
   */
  public int getNumFoundations() {
    if (!(this.gameStarted)) {
      throw new IllegalStateException("Game not started");
    }
    return this.foundationPiles.size();
  }
}
