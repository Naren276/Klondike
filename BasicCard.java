package klondike.model.hw02;

/**
 * More advanced Interface for a classic card.
 */
public interface BasicCard extends Card {

  /**
   * Returns a cards value.
   */
  Integer getValue();

  /**
   * Returns a cards suit.
   */
  char getSuit();

  /**
   * Toggles the visibility of this card.
   */
  void toggleVisible();

  /**
   * Checks the visibility of this card.
   */
  boolean isVisible();


}
