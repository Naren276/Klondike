package klondike.view;

import java.io.IOException;
import java.util.Objects;
import klondike.model.hw02.Card;
import klondike.model.hw02.KlondikeModel;

/**
 * Class to handle textural view of the klondike model. Takes in BasicKlondike model and is able
 * to display the state of the klondike game as a String.
 */
public class KlondikeTextualView implements TextualView {
  private final KlondikeModel<?> model;
  private final Appendable out;

  /**
   * Constructor for our textural view.
   *
   * @param model klondike model to be used.
   */
  public KlondikeTextualView(KlondikeModel<?> model) {
    this.model = model;
    this.out = new StringBuilder();
  }

  /**
   * Secondary constructor for our textural view that allows us to pass in an Appendable object
   * as well as the model.
   *
   * @param model BasicKlondike model to be used
   * @param out An Appendable object to display our textural view of the model
   */
  public KlondikeTextualView(KlondikeModel<?> model, Appendable out) {
    this.model = Objects.requireNonNull(model);
    this.out = Objects.requireNonNull(out);
  }

  /**
   * Checks if the card is 2 chars long, if it is, adds a space to the front of it. Used to
   * draw the cascade piles. If card is null, returns "  ?"
   *
   * @param card to be processed
   * @return a string with a length of three
   */
  public String processCard(Card card) {
    if (card == null) {
      return "  ?";
    }
    String value = card.toString();
    if (value.length() != 3) {
      return " " + value;
    } else {
      return value;
    }
  }

  /**
   * Returns a String representing the cascade pile cards at the given row.
   *
   * @param row of the cascade piles to display
   * @return a String representing the row
   */
  public String buildRow(int row) {
    String rowBuilder = "";
    for (int i = 0; i < this.model.getNumPiles(); i++) {
      if (row == 0) {
        if (this.model.getPileHeight(i) == 0) {
          rowBuilder += "  X";
        } else {
          Card card;
          if (this.model.isCardVisible(i, row)) {
            card = this.model.getCardAt(i, row);
          } else {
            card = null;
          }
          rowBuilder += this.processCard(card);
        }
      } else if (this.model.getPileHeight(i) < row + 1) {
        rowBuilder += "   ";
      } else {
        Card card;
        if (this.model.isCardVisible(i, row)) {
          card = this.model.getCardAt(i, row);
        } else {
          card = null;
        }
        rowBuilder += this.processCard(card);
      }
    }
    return rowBuilder + "\n";
  }

  /**
   * Renders the klondike model as a String. Draws the draw pile than the foundation piles and
   * finally the cascade piles.
   */
  public String toString() {

    String drawLine = "Draw:";

    for (Card card : this.model.getDrawCards()) {
      drawLine += this.processCard(card) + ",";
    }

    if (!(this.model.getDrawCards().isEmpty())) {
      drawLine = drawLine.substring(0, drawLine.length() - 1);
    } else {
      drawLine += " ";
    }
    drawLine += "\nFoundation:";

    for (int i = 0; i < this.model.getNumFoundations(); i++) {
      Card card = this.model.getCardAt(i);
      if (card == null) {
        drawLine += " <none>,";
      } else {
        drawLine += this.processCard(card) + ",";
      }
    }
    drawLine = drawLine.substring(0, drawLine.length() - 1) + "\n";

    for (int row = 0; row < this.model.getNumRows(); row++) {
      drawLine += this.buildRow(row);
    }
    return drawLine;
  }

  /**
   * Renders a model in some manner (e.g. as text, or as graphics, etc.).
   *
   * @throws IOException if the rendering fails for some reason
   */
  public void render() throws IOException {
    out.append(this.toString());
  }
}
