package klondike.model.hw02;

import java.util.Arrays;
import java.util.List;

/** Class to represent a standard playing card.
 *  String id - The card type
 *  Integer value - Numerical value of the card
 */
public class Acard implements BasicCard {

  private final String id;
  private final Integer value;
  private final char suit;
  private boolean visible = false;
  private final List<Character> suits = Arrays.asList('♣', '♠', '♢', '♡');

  /** Constructor for Acard.
   *
   * @param id type of the card
   */
  public Acard(String id) {

    if (id == null) {
      throw new IllegalArgumentException("id cannot be null");
    }

    this.id = id;

    String val = id.substring(0, id.length() - 1);

    switch (val) {
      case "A" -> this.value = 1;
      case "J" -> this.value = 11;
      case "Q" -> this.value = 12;
      case "K" -> this.value = 13;
      default -> this.value = Integer.parseInt(val);
    }

    if (this.value < 1 || this.value > 13) {
      throw new IllegalArgumentException("Value must be between 1 and 13");
    }

    this.suit = this.id.charAt(this.id.length() - 1);

    if (!this.suits.contains(this.suit)) {
      throw new IllegalArgumentException("Suit is invalid");
    }
  }

  /**
   * Alternate constructor for Acard.
   *
   * @param value of the new card
   *
   * @param suit of the new card
   */
  public Acard(Integer value, char suit) {
    this.value = value;
    this.suit = suit;

    String val;

    switch (value) {
      case 1 -> val = "A";
      case 11 -> val = "J";
      case 12 -> val = "Q";
      case 13 -> val = "K";
      default -> val = Integer.toString(value);
    }

    this.id = val + this.suit;
  }

  /** Fetches String value of this card.
   *
   * @return this.id
   */
  public String toString() {
    return this.id;
  }

  /** Produces hash value for a card.
   *
   * @return the hash value
   */
  public int hashCode() {

    char suit = this.id.charAt(this.id.length() - 1);

    Integer suitHash;

    switch (suit) {
      case '♣' -> suitHash = 1;
      case '♢' -> suitHash = 2;
      case '♡' -> suitHash = 3;
      case '♠' -> suitHash = 4;
      default -> suitHash = 0;
    }

    return Long.hashCode(this.value + suitHash);
  }


  /** Checks for equality with a second Card.
   *
   * @param card the reference object with which to compare.
   *
   * @return boolean, if they equal: true
   */
  public boolean equals(Object card) {

    if (this == card) {
      return true;
    }

    if (!(card instanceof Card other)) {
      return false;
    }

    return this.hashCode() == other.hashCode();
  }

  public char getSuit() {
    return this.suit;
  }

  public Integer getValue() {
    return this.value;
  }

  /**
   * Toggles the visibility of this card.
   */
  public void toggleVisible() {
    this.visible = !this.visible;
  }

  /**
   * Checks the visibility of this card.
   */
  public boolean isVisible() {
    return this.visible;
  }

}
