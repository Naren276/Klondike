package klondike;

import java.io.InputStreamReader;
import java.util.List;
import klondike.controller.KlondikeController;
import klondike.controller.KlondikeTextualController;
import klondike.model.hw02.Acard;
import klondike.model.hw02.KlondikeModel;
import klondike.model.hw04.KlondikeCreator;





/**
 * Puppeteer class for initializing and running a game of Basic or Whitehead Klondike.
 */
public final class Klondike {
  /**
   * Main method, prompts user to choose a game type and sets up the controller.
   *
   * @param args the variant of klondike we want to play.
   */
  public static void main(String[] args) {
    if (args.length == 0) {
      throw new IllegalArgumentException("Game type must be specified as first argument");
    }

    KlondikeCreator.GameType gameType;
    String gameTypeArg = args[0].toLowerCase();

    switch (gameTypeArg) {
      case "basic":
        gameType = KlondikeCreator.GameType.BASIC;
        break;
      case "whitehead":
        gameType = KlondikeCreator.GameType.WHITEHEAD;
        break;
      default:
        throw new IllegalArgumentException(
            "Invalid game type: " + args[0] + ". Must be 'basic' or 'whitehead'");
    }

    int numPiles = 7;
    int numDraw = 3;

    if (args.length >= 2) {
      try {
        numPiles = Integer.parseInt(args[1]);
      } catch (NumberFormatException e) {
        // passes to model
      }
    }

    if (args.length >= 3) {
      try {
        numDraw = Integer.parseInt(args[2]);
      } catch (NumberFormatException e) {
        // passes to model
      }
    }

    KlondikeModel<Acard> model = KlondikeCreator.create(gameType);
    List<Acard> deck = model.createNewDeck();

    try {
      KlondikeController controller = new KlondikeTextualController(
          new InputStreamReader(System.in), System.out);
      controller.playGame(model, deck, false, numPiles, numDraw);
    } catch (Exception e) {

      System.err.println("Error: " + e.getMessage());
    }
  }
}