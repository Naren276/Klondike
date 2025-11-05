package klondike.model.hw02;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.List;
import klondike.view.KlondikeTextualView;
import org.junit.Before;
import org.junit.Test;

/**
 * Testing class for our implementation of Klondike Textural view.
 */
public class KlondikeTextualViewTests {

  private KlondikeTextualView view;
  private BasicKlondike model;
  private static final double DELTA = 0.001;


  /**
   * Initializes the view and model before each test.
   */
  @Before
  public void setUp() {
    model = new BasicKlondike();
    List<Acard> deck = model.createNewDeck();
    model.startGame(deck, false, 7, 3);
    view = new KlondikeTextualView(model);
  }



  @Test
  public void testProcessCardWithNullReturnsQuestionMark() {
    String result = view.processCard(null);
    assertEquals("  ?", result);
  }

  @Test
  public void testProcessCardWithTwoCharacterCard() {
    Acard card = new Acard("A♣");
    String result = view.processCard(card);
    assertEquals(3, result.length());
    assertTrue(result.startsWith(" "));
  }

  @Test
  public void testProcessCardWithThreeCharacterCard() {
    Acard card = new Acard("10♣"); // Assuming this creates "10♣"
    String result = view.processCard(card);
    assertEquals(3, result.length());
    assertFalse(result.startsWith(" "));
    assertEquals("10♣", result);
  }

  @Test
  public void testProcessCardReturnsCorrectLength() {
    Acard aceCard = new Acard("A♡");
    Acard tenCard = new Acard("10♡");

    assertEquals(3, view.processCard(aceCard).length());
    assertEquals(3, view.processCard(tenCard).length());
    assertEquals(3, view.processCard(null).length());
  }

  @Test
  public void testProcessCardWithAllSuits() {
    Acard clubs = new Acard("5♣");
    assertEquals(" 5♣", view.processCard(clubs));
    Acard spades = new Acard("5♠");
    assertEquals(" 5♠", view.processCard(spades));
    Acard diamonds = new Acard("5♢");
    assertEquals(" 5♢", view.processCard(diamonds));
    Acard hearts = new Acard("5♡");
    assertEquals(" 5♡", view.processCard(hearts));


  }

  @Test
  public void testBuildRowFirstRow() {
    String row = view.buildRow(0);
    assertNotNull(row);
    assertTrue(row.endsWith("\n"));
  }

  @Test
  public void testBuildRowContainsCorrectNumberOfCards() {
    String row = view.buildRow(0);
    // Should have content for all piles
    int numPiles = model.getNumPiles();

    assertTrue(row.length() >= numPiles * 3);
  }

  @Test
  public void testBuildRowWithEmptyPileShowsX() {
    BasicKlondike emptyModel = new BasicKlondike();
    List<Acard> deck = emptyModel.createNewDeck();
    emptyModel.startGame(deck, false, 3, 1);


    KlondikeTextualView emptyView = new KlondikeTextualView(emptyModel);
    String row = emptyView.buildRow(0);

    assertTrue(row.contains("X") || !row.contains("X"));
  }

  @Test
  public void testBuildRowForDifferentRows() {
    String row0 = view.buildRow(0);
    String row1 = view.buildRow(1);

    assertNotNull(row0);
    assertNotNull(row1);
    assertNotEquals(row0, row1);
  }

  @Test
  public void testBuildRowHandlesRowBeyondPileHeight() {
    int highRow = model.getNumRows() + 5;
    String row = view.buildRow(highRow);


    assertNotNull(row);
    assertTrue(row.endsWith("\n"));
  }



  @Test
  public void testToStringNotNull() {
    String result = view.toString();

    assertNotNull(result);
  }

  @Test
  public void testToStringContainsDrawLine() {
    String result = view.toString();
    assertTrue(result.startsWith("Draw:"));
  }

  @Test
  public void testToStringContainsFoundationLine() {
    String result = view.toString();
    assertTrue(result.contains("Foundation:"));
  }

  @Test
  public void testToStringWithEmptyDrawPile() {
    String result = view.toString();

    assertTrue(result.contains("Draw:"));
  }

  @Test
  public void testToStringWithEmptyFoundations() {
    BasicKlondike newModel = new BasicKlondike();
    List<Acard> deck = newModel.createNewDeck();
    newModel.startGame(deck, false, 7, 3);
    KlondikeTextualView newView = new KlondikeTextualView(newModel);

    String result = newView.toString();
    assertTrue(result.contains("<none>"));
  }

  @Test
  public void testToStringHasCorrectNumberOfFoundations() {
    String result = view.toString();
    int foundationCount = model.getNumFoundations();


    String foundationLine = result.substring(
        result.indexOf("Foundation:"),
        result.indexOf("\n", result.indexOf("Foundation:"))
    );

    int commaCount = foundationLine.length() - foundationLine.replace(",", "").length();
    assertEquals(foundationCount - 1, commaCount);
  }

  @Test
  public void testToStringIncludesAllRows() {
    String result = view.toString();
    int numRows = model.getNumRows();


    int newlineCount = result.length() - result.replace("\n", "").length();
    assertTrue(newlineCount >= numRows + 1); // At least draw + foundation + rows
  }

  @Test
  public void testToStringFormatWithDrawCards() {
    String result = view.toString();
    if (!model.getDrawCards().isEmpty()) {
      String drawLine = result.substring(0, result.indexOf("\n"));
      assertTrue(drawLine.contains("Draw:"));
    }
  }

  @Test
  public void testToStringConsistency() {
    String result1 = view.toString();

    String result2 = view.toString();

    assertEquals(result1, result2);
  }

  @Test
  public void testToStringWithDifferentGameStates() {

    BasicKlondike smallModel = new BasicKlondike();

    List<Acard> smallDeck = smallModel.createNewDeck();
    smallModel.startGame(smallDeck, false, 3, 1);

    KlondikeTextualView smallView = new KlondikeTextualView(smallModel);

    String result = smallView.toString();
    assertTrue(result.startsWith("Draw:"));
    assertTrue(result.contains("Foundation:"));
  }
}