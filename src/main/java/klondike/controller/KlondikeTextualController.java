package klondike.controller;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import klondike.model.hw02.Card;
import klondike.model.hw02.KlondikeModel;
import klondike.view.KlondikeTextualView;

/**
 * Implementation of a KlondikeController. Used to get user inputs and communicate them to the model
 * to play a game of klondike. Also used to display the game state using KlondikeTexturalView
 */
public class KlondikeTextualController implements KlondikeController {

  private final Readable in;
  private final Appendable out;

  /**
   * Method to initialize a game of Klondike using the model with the given parameters.
   *
   * @param model    the Klondike model we are using
   * @param deck     the deck of cards to be used
   * @param shuffle  boolean determining weather or not we want to shuffle the cards
   * @param numPiles the number of cascade piles we want
   * @param numDraw  the number of draw cards to be drawn on each draw
   */
  public <C extends Card> void playGame(
      KlondikeModel<C> model, List<C> deck, boolean shuffle, int numPiles, int numDraw) {
    if (model == null) {
      throw new IllegalArgumentException("model null");
    }
    try {
      model.startGame(deck, shuffle, numPiles, numDraw);
    } catch (Exception e) {
      throw new IllegalStateException("Cannot start game", e);
    }
    Scanner sc = new Scanner(in);
    boolean shouldPrintState = true;
    try {
      while (true) {
        if (shouldPrintState) {
          printState(model);
        }
        if (model.isGameOver()) {
          if (isGameWon(model)) {
            out.append("You win!\n");
          } else {
            out.append("Game over. Score: ").append(Integer.toString(model.getScore()))
                .append("\n");
          }
          return;
        }
        if (!sc.hasNext()) {
          throw new IllegalStateException("No more input");
        }
        String cmd = sc.next();
        if (cmd.equalsIgnoreCase("q")) {
          out.append("Game quit!\nState of game when quit:\n");
          printState(model);
          return;
        }
        try {
          executeCommand(model, sc, cmd);
          shouldPrintState = true;
        } catch (QuitException qe) {
          out.append("Game quit!\nState of game when quit:\n");
          printState(model);
          return;
        } catch (IllegalArgumentException | IllegalStateException e) {
          String msg = e.getMessage() == null ? "" : e.getMessage();
          out.append("Invalid move. Play again. ").append(msg).append("\n");
          shouldPrintState = false;
        }
      }
    } catch (IOException ioe) {
      throw new IllegalStateException("Output failed", ioe);
    }
  }

  /**
   * Prints the state of the Klondike game by appending to out and calling render.
   *
   * @param m the Klondike model to display
   * @throws IOException if operation fails
   */
  private void printState(KlondikeModel<?> m) throws IOException {
    new KlondikeTextualView(m, out).render();
    out.append("Score: ").append("" + m.getScore()).append("\n");
  }

  /**
   * Helper method for handling the user command. Makes the move on the model or throws
   * relevant errors.
   *
   * @param cmd the cmd we are executing
   * @param sc the Scanner instance
   * @param model the model we are using
   * @throws QuitException if the user quit
   * @throws IllegalArgumentException if the command is not valid
   */
  private <C extends Card> void executeCommand(KlondikeModel<C> model, Scanner sc, String cmd)
      throws QuitException {
    switch (cmd) {
      case "mpp" -> {
        int s = readIntOrQuit(sc) - 1;
        int c = readIntOrQuit(sc);
        int d = readIntOrQuit(sc) - 1;
        model.movePile(s, c, d);
      }
      case "md" -> {
        int d = readIntOrQuit(sc) - 1;
        model.moveDraw(d);
      }
      case "mpf" -> {
        int s = readIntOrQuit(sc) - 1;
        int f = readIntOrQuit(sc) - 1;
        model.moveToFoundation(s, f);
      }
      case "mdf" -> {
        int f = readIntOrQuit(sc) - 1;
        model.moveDrawToFoundation(f);
      }
      case "dd" -> model.discardDraw();
      default -> throw new IllegalArgumentException("Unknown command");
    }
  }

  /**
   * Determines if the game is one by the player. Returns True if it is
   *
   * @param model the Klondike game in question
   * @return True if the player has one the game, false otherwise
   */
  private <C extends Card> boolean isGameWon(KlondikeModel<C> model) {
    for (int i = 0; i < model.getNumPiles(); i++) {
      if (model.getPileHeight(i) > 0) {
        return false;
      }
    }
    return true;
  }

  /**
   * Reads input from the user using a Scanner, q quits the game and a int input is used to
   * determine moves. Any other input is not accepted.
   *
   * @param sc the Scanner to be used.
   * @return the numbers the user has entered.
   */
  private int readIntOrQuit(Scanner sc) throws QuitException {
    while (true) {
      if (!sc.hasNext()) {
        throw new IllegalStateException("No more input");
      }
      if (sc.hasNextInt()) {
        return sc.nextInt();
      }
      String t = sc.next();
      if (t.equalsIgnoreCase("q")) {
        throw new QuitException();
      }
    }
  }

  private static class QuitException extends Exception {
  }

  /**
   * Constructor for a klondike textural view controller.
   *
   * @param rd Readable instance for reading user input
   * @param ap Appendable instance for out putting game state
   */
  public KlondikeTextualController(Readable rd, Appendable ap) {
    if (rd == null ||  ap == null) {
      throw new IllegalArgumentException("rd or ap is null");
    }
    this.in = rd;
    this.out = ap;
  }
}
