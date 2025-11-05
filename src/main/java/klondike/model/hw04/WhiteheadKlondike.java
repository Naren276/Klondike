package klondike.model.hw04;


import java.util.List;
import klondike.model.hw02.Acard;
import klondike.model.hw02.BasicKlondike;
import klondike.model.hw02.Deck;

/**
 * Represents a game of WhiteheadKlondike. An alternative version of basic Klondike where
 * cascade piles start with full visibility and all built runs must consist of the same suit.
 */
public class WhiteheadKlondike extends BasicKlondike {

  /**
   * Deal a new game of WhiteheadKlondike.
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
  @Override
  public void startGame(List<Acard> deck, boolean shuffle, int numPiles, int numDraw)
      throws IllegalArgumentException, IllegalStateException {
    super.startGame(deck, shuffle, numPiles, numDraw);

    for (Deck pile : this.cascadePiles) {
      for (int i = 0; i < pile.length(); i++) {
        Acard card = pile.get(i);
        if (!card.isVisible()) {
          card.toggleVisible();
        }
      }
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
   *                                  the same, the piles are not of a single suit
   *                                  or there are not enough cards to move from the srcPile to the
   *                                  destPile (i.e. the move is not physically possible)
   * @throws IllegalStateException    if the move is not allowable (i.e. the move is not logically
   *                                  possible)
   */
  @Override
  public void movePile(int srcPile, int numCards, int destPile)
      throws IllegalArgumentException, IllegalStateException {
    if (!this.gameStarted) {
      throw new IllegalStateException("Game not started");
    }
    if (srcPile < 0 || srcPile > this.getNumPiles() - 1) {
      throw new IllegalArgumentException("Invalid srcPile");
    }
    if (destPile < 0 || destPile > this.getNumPiles() - 1) {
      throw new IllegalArgumentException("Invalid destPile");
    }
    if (destPile == srcPile) {
      throw new IllegalArgumentException("Dest and Scr Piles are the same");
    }

    Deck srcDeck = this.cascadePiles.get(srcPile);

    int srcIndex = srcDeck.length() - numCards;

    if (srcIndex < 0 || srcIndex > srcDeck.length() - 1) {
      throw new IllegalArgumentException("numCards out of range");
    }

    // Check if cards being moved are all same suit
    char movingSuit = srcDeck.get(srcIndex).getSuit();
    for (int i = srcIndex; i < srcDeck.length(); i++) {
      if (srcDeck.get(i).getSuit() != movingSuit) {
        throw new IllegalStateException("Selected runs are not single suits");
      }
    }

    Acard movingCard = srcDeck.get(srcIndex);
    Deck destDeck = this.cascadePiles.get(destPile);

    if (destDeck.isEmpty()) {
      // Any card can move to empty pile
      Deck sublist = srcDeck.dealFromIndex(srcIndex, numCards);
      destDeck.append(sublist);
    } else {
      Acard destTop = destDeck.getLast();

      if (movingCard.getValue() != destTop.getValue() - 1) {
        throw new IllegalStateException("Move not allowed, not a run");
      }

      boolean srcIsRed = movingCard.getSuit() == '♢' || movingCard.getSuit() == '♡';
      boolean destIsRed = destTop.getSuit() == '♢' || destTop.getSuit() == '♡';
      // Must be same color
      if (!(srcIsRed && destIsRed)) {
        if (!(!srcIsRed && !destIsRed)) {
          throw new IllegalStateException("Move not allowed, colors are alternating");
        }
      }

      Deck sublist = srcDeck.dealFromIndex(srcIndex, numCards);
      for (Acard card : sublist.getContents()) {
        if (!card.isVisible()) {
          card.toggleVisible();
        }
      }
      destDeck.append(sublist);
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
  @Override
  public void moveDraw(int destPile) throws IllegalArgumentException, IllegalStateException {
    if (!this.gameStarted) {
      throw new IllegalStateException("Game not started");
    }
    if (destPile >= this.getNumPiles() || destPile < 0) {
      throw new IllegalArgumentException("Destination pile is out of bounds");
    }
    if (this.drawPile.isEmpty()) {
      throw new IllegalStateException("Draw pile is empty");
    }

    Acard drawCard = this.drawPile.get(0);
    Deck destDeck = this.cascadePiles.get(destPile);

    if (destDeck.isEmpty()) {
      // Any card can move to empty pile
      this.cascadePiles.get(destPile).append(this.drawPile.deal(1));
    } else {
      Acard destTop = destDeck.getLast();

      if (drawCard.getValue() != destTop.getValue() - 1) {
        throw new IllegalStateException("Move not allowed");
      }

      // Must be same suit
      if (drawCard.getSuit() != destTop.getSuit()) {
        throw new IllegalStateException("Move not allowed");
      }

      this.cascadePiles.get(destPile).append(this.drawPile.deal(1));
    }
  }

  @Override
  public boolean isGameOver() throws IllegalStateException {
    if (!this.gameStarted) {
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


    if (src.isEmpty()) {
      return false;
    }

    int srcIdx = src.length() - numCards;
    if (srcIdx < 0 || !src.get(srcIdx).isVisible()) {
      return false;
    }

    char movingSuit = src.get(srcIdx).getSuit();
    for (int i = srcIdx; i < src.length(); i++) {
      if (src.get(i).getSuit() != movingSuit) {
        return false;
      }
    }

    Acard movingCard = src.get(srcIdx);
    Deck dest = this.cascadePiles.get(destPile);

    if (dest.isEmpty()) {
      return true;
    }

    Acard destTop = dest.getLast();

    if (movingCard.getValue() != destTop.getValue() - 1) {
      return false;
    }

    return movingCard.getSuit() == destTop.getSuit();
  }
}
