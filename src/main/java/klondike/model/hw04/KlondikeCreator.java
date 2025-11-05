package klondike.model.hw04;

import klondike.model.hw02.Acard;
import klondike.model.hw02.BasicKlondike;
import klondike.model.hw02.KlondikeModel;

/**
 * Factory class for creating different types of Klondike games.
 */
public class KlondikeCreator {

  /**
   * Enum representing the different types of Klondike games available.
   */
  public enum GameType {
    BASIC,
    WHITEHEAD
  }

  /**
   * Creates and returns an instance of a Klondike game based on the specified type.
   *
   * @param type the type of Klondike game to create
   * @return a new instance of the appropriate KlondikeModel implementation
   * @throws IllegalArgumentException if the game type is null or not recognized
   */
  public static KlondikeModel<Acard> create(GameType type) {
    if (type == null) {
      throw new IllegalArgumentException("Game type cannot be null");
    }

    switch (type) {
      case BASIC:
        return new BasicKlondike();
      case WHITEHEAD:
        return new WhiteheadKlondike();
      default:
        throw new IllegalArgumentException("Unknown game type: " + type);
    }
  }
}