package klondike.model.hw02;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Represents a deck of cards which it stores as a List of ACards. Provides functionality for
 * preforming mutations and getting elements in a Deck.
 *
 */
public class Deck implements Pile {

  private final List<Character> suits = Arrays.asList('♣', '♠', '♢', '♡');

  private final List<Acard> contents;


  /** Constructor for building a deck of cards. Takes in a List of Acards and sets it content field
   * to it.
   *
   * @param deck - the List of Acards the constructor takes in.
   */
  public Deck(List<Acard> deck) {
    this.contents = new ArrayList<>(deck);
  }

  /**
   * A copy Constructor to clone this deck creating a separate instance that does not mutate
   * the original one.
   *
   * @param deck - the deck to clone.
   */
  Deck(Deck deck) {
    List<Acard> deckContents = new ArrayList<>();
    deckContents.addAll(deck.contents);
    this.contents = deckContents;
  }

  /**
   * Constructor to initialize an empty deck.
   */
  Deck() {
    this.contents = new ArrayList<>();
  }

  /**
   * Returns the contents of this deck as a string.
   */
  public String toString() {
    return contents.toString();
  }

  /**
   * Shuffles the contents of this deck. Uses Collections shuffle method.
   */
  public void shuffle() {
    Collections.shuffle(this.contents);
  }

  /**
   * Gets the card at given index in the deck.
   *
   * @param index of the requested card
   * @return the card at the given index
   * @throws IllegalArgumentException if index out of bounds
   */
  public Acard get(int index) {
    if (index < 0 || index >= this.contents.size()) {
      throw new IndexOutOfBoundsException("Index out of bounds");
    } else {
      return this.contents.get(index);
    }
  }


  /**
   * Gets the last card of this deck. Returns null if the contents are empty.
   */
  public Acard getLast() {
    if (!this.contents.isEmpty()) {
      return this.contents.getLast();
    } else {
      return null;
    }
  }

  /**
   * Returns the length of the contents of the deck.
   */
  public int length() {
    return this.contents.size();
  }

  /**
   * Filters the deck returning all the cards that match the suit. Returns a new instance of a Deck
   * with all the cards in the given suit.
   *
   * @param suit to find
   * @return all the cards of the given suit as a Deck
   */
  public Deck filterSuit(char suit) {

    List<Acard> filtered = new ArrayList<>();
    for (Acard card : contents) {
      if (card.getSuit() == suit) {
        filtered.add(card);
      }
    }
    return new Deck(filtered);
  }

  /**
   * Appends a given Deck's contents to the end of this Deck's contents.
   *
   * @param deck - The Deck to append
   */
  public void append(Deck deck) {
    this.contents.addAll(deck.contents);
  }

  /**
   * Adds a Basic card to the end of this deck's contents.
   *
   * @param card The Acard to add
   */
  public void add(Acard card) {
    this.contents.add(card);
  }

  /**
   * Gets the lowest card in this deck's contents of the given suit. Used for finding runs.
   *
   * @param suit the suit we are looking for, a char
   * @return the lowest card in the deck of the given suit, or null if there are none of the suit.
   */
  public Acard findLowestCard(char suit) {

    Deck deckOfSuit = this.filterSuit(suit);

    Acard lowestCard = null;

    Integer lowestCardValue = null;

    for (Acard card : deckOfSuit.contents) {
      if (lowestCard == null || card.getValue() < lowestCardValue) {
        lowestCardValue = card.getValue();
        lowestCard = card;
      }
    }

    return lowestCard;
  }

  /**
   * Returns true if this deck contains a card of the given suit.
   *
   * @param suit we are looking for
   * @return a boolean whether the card was found or not
   */
  public boolean containsCardOfSuit(char suit) {
    for (Acard c : this.contents) {
      if (c.getSuit() == suit) {
        return true;
      }
    }
    return false;
  }

  /**
   * Returns a run if there is one starting from the startCard. Mutates this Deck and removes
   * any element it adds to the run.
   *
   * @param startCard is the card index we start from
   *
   * @return an ordered run as a Deck
   */
  public Deck getRunFrom(Acard startCard, char suit) {
    List<Acard> run = new ArrayList<>();

    Integer val = startCard.getValue();

    run.add(startCard);
    this.contents.remove(startCard);

    for (int i = 1; i <= 13 - val; i++) {

      Acard nextCard = null;
      for (Acard card : this.contents) {
        if (card.getValue() == val + i && card.getSuit() == suit) {
          nextCard = card;
          break;
        }
      }
      if (nextCard != null) {
        run.add(nextCard);
        this.contents.remove(nextCard);
      }
    }
    return new Deck(run);
  }

  /**
   * Deals a number of cards and updates the deck by removing the cards we dealt.
   * Returns a new deck of the dealt cards.
   *
   * @param amount of cards to be dealt
   * @return a new Deck of cards that of length amount
   */
  public Deck deal(int amount) {
    Deck dealtCards = new Deck();
    for (int i = 1; i <= amount; i++) {
      dealtCards.contents.add(this.contents.getFirst());
      this.contents.removeFirst();
    }

    return dealtCards;
  }

  /**
   * Deals a number of cards from given index and updates the deck, removing the dealt cards.
   * Returns a new deck of the dealt cards
   *
   * @param index from which to start dealing the cards
   * @param numCards amount of cards to be dealt
   * @return a new Deck of cards of length numCards
   */
  public Deck dealFromIndex(int index, int numCards) {
    Deck dealtCards = new Deck();

    for (int i = 0; i < numCards; i++) {
      dealtCards.contents.add(this.contents.get(index + i));
    }

    for (int i = 0; i < numCards; i++) {
      this.contents.remove(index);
    }
    return dealtCards;
  }

  /**
   * Checks if this deck's content are empty.
   *
   * @return true if the contents are empty, otherwise false
   */
  public boolean isEmpty() {
    return this.contents.isEmpty();
  }

  /**
   * Removes the last element from this deck's contents. Mutates this deck.
   */
  public void removeLast() {
    this.contents.removeLast();
  }

  /**
   * Gets all the runs in this deck for each suit. Does not check for runs starting with Aces.
   * Just goes by the lowest card in each suit until this Deck is empty.
   *
   * @return a List of Decks, one for each run in the deck.
   */
  public List<Deck> getRuns() {
    Deck copy = new Deck(this);
    List<Deck> runs = new ArrayList<>();

    for (char suit : suits) {
      while (copy.containsCardOfSuit(suit)) {
        Acard lowestCard = copy.findLowestCard(suit);

        if (lowestCard != null && lowestCard.getValue() == 1) {
          runs.add(copy.getRunFrom(lowestCard, suit));
        } else {

          copy.contents.remove(lowestCard);
        }
      }
    }
    return runs;
  }

  /**
   * Returns the contents of this deck for iteration.
   *
   * @return a List of cards - the contents of this deck
   */
  public List<Acard> getContents() {
    return this.contents;
  }

  /**
   * Checks if the Deck is a valid run. Meaning it contains an unbroken run from an Ace to some
   * other card in the same suit.
   *
   * @return true if the run is valid and false otherwise
   */
  public boolean isValidRun() {
    if (this.contents.isEmpty()) {
      return false;
    }

    char suit = this.contents.getFirst().getSuit();

    if (this.contents.getFirst().getValue() != 1) {
      return false;
    }

    int expectedValue = 1;
    for (Acard card : this.contents) {
      if (card.getSuit() != suit || card.getValue() != expectedValue) {
        return false;
      }
      expectedValue++;
    }
    return true;
  }

  /**
   * Gets all the runs in this deck and checks to make sure each is valid and of the same length.
   * Determines if this is a valid Deck of playing cards for a BasicKlondike game.
   *
   * @return true if the deck is valid and false otherwise
   */
  public boolean isValidDeck() {
    if (this.contents.isEmpty()) {
      return false;
    }
    List<Deck> runs = this.getRuns();

    if (runs.isEmpty()) {
      return false;
    }

    int runLength = runs.getFirst().length();
    for (Deck deck : runs) {
      if (!deck.isValidDeck() || deck.length() != runLength) {
        return false;
      }
    }

    return true;
  }



}