package klondike.model.hw02;


import java.util.List;

/**
 * Interface to represent a pile of cards in a game of Klondike. Provides functionality for
 * preforming mutations and getting elements in a pile of cards. Contents of a pile are a
 * list of ACards.
 */
public interface Pile {

  /**
   * Returns the contents of this deck as a string.
   */
  String toString();

  /**
   * Shuffles the contents of this deck. Uses Collections shuffle method.
   */
  void shuffle();

  /**
   * Gets the card at given index in the deck.
   *
   * @param index of the requested card
   * @return the card at the given index
   * @throws IllegalArgumentException if index out of bounds
   */
  Acard get(int index);

  /**
   * Gets the last card of this deck. Returns null if the contents are empty.
   */
  Acard getLast();

  /**
   * Returns the length of the contents of this deck.
   */
  int length();


  /**
   * Filters the deck returning all the cards that match the suit. Returns a new instance of a Deck
   * with all the cards in the given suit.
   *
   * @param suit to find
   * @return all the cards of the given suit as a Deck
   */
  Deck filterSuit(char suit);

  /**
   * Appends a given Deck's contents to the end of this Deck's contents.
   *
   * @param deck - The Deck to append
   */
  void append(Deck deck);

  /**
   * Adds a Basic card to the end of this deck's contents.
   *
   * @param card The Acard to add
   */
  void add(Acard card);

  /**
   * Gets the lowest card in this deck's contents of the given suit. Used for finding runs.
   *
   * @param suit the suit we are looking for
   * @return the lowest card in the deck of the given suit, or null if there are none of the suit.
   */
  Acard findLowestCard(char suit);

  /**
   * Returns true if this deck contains a card of the given suit.
   *
   * @param suit we are looking for
   * @return a boolean whether the card was found or not
   */
  boolean containsCardOfSuit(char suit);

  /**
   * Returns a run if there is one starting from the startCard. Mutates this Deck and removes
   * any element it adds to the run.
   *
   * @param startCard is the card index we start from
   *
   * @return an ordered run as a Deck
   */
  Deck getRunFrom(Acard startCard, char suit);

  /**
   * Deals a number of cards and updates the deck by removing the cards we dealt.
   * Returns a new deck of the dealt cards.
   *
   * @param amount of cards to be dealt
   * @return a new Deck of cards that of length amount
   */
  Deck deal(int amount);

  /**
   * Deals a number of cards from given index and updates the deck, removing the dealt cards.
   * Returns a new deck of the dealt cards
   *
   * @param index from which to start dealing the cards
   * @param numCards amount of cards to be dealt
   * @return a new Deck of cards of length numCards
   */
  Deck dealFromIndex(int index, int numCards);

  /**
   * Checks if this deck's content are empty.
   *
   * @return true if the contents are empty, otherwise false
   */
  boolean isEmpty();

  /**
   * Removes the last element from this deck's contents. Mutates this deck.
   */
  void removeLast();

  /**
   * Gets all the runs in this deck for each suit. Does not check for runs starting with Aces.
   * Just goes by the lowest card in each suit until this Deck is empty.
   *
   * @return a List of Decks, one for each run in the deck.
   */
  List<Deck> getRuns();

  /**
   * Checks if the Deck is a valid run. Meaning it contains an unbroken run from an Ace to some
   * other card in the same suit.
   *
   * @return true if the run is valid and false otherwise
   */
  boolean isValidRun();

  /**
   * Gets all the runs in this deck and checks to make sure each is valid and of the same length.
   * Determines if this is a valid Deck of playing cards for a BasicKlondike game.
   *
   * @return true if the deck is valid and false otherwise
   */
  boolean isValidDeck();
}
