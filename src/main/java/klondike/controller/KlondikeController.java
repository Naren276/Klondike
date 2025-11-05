package klondike.controller;

import java.io.IOException;
import java.util.List;
import klondike.model.hw02.Card;
import klondike.model.hw02.KlondikeModel;

/**
 * Represents a controller for a game of Klondike. Handles user moves by
 * executing them with the model, outputs the model view in some way
 */
public interface KlondikeController {

  /**
   * Method to initialize a game of Klondike using the model with the given parameters.
   *
   * @param model the Klondike model we are using
   * @param deck the deck of cards to be used
   * @param shuffle boolean determining weather or not we want to shuffle the cards
   * @param numPiles the number of cascade piles we want
   * @param numDraw the number of draw cards to be drawn on each draw
   */
  <C extends Card> void playGame(
      KlondikeModel<C> model, List<C> deck, boolean shuffle, int numPiles, int numDraw);



}
