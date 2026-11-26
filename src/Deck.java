import java.util.Random;

public final class Deck
{
    private static final int DECK_SIZE = 52;

    private final Card[] cards = new Card[DECK_SIZE];
    private final Random random;
    private int nextIndex; // Position of the next card to deal

    public Deck()
    {
        this(new Random());
    }

    public Deck(Random random)
    {
        if (random == null)
        {
            throw new IllegalArgumentException("Random cannot be null");
        }

        this.random = random;
        int i = 0;
        for (Card.Suit suit : Card.Suit.values())
        {
            for (Card.Rank rank : Card.Rank.values())
            {
                cards[i++] = new Card(rank, suit);
            }
        }

        restockAndShuffle();
    }

    public void restockAndShuffle() // Returns all 52 cards to the deck and shuffles. Calls at the start of each round
    {
        for (int i = DECK_SIZE - 1; i > 0; i--)
        {
            int j = random.nextInt(i + 1);
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }

        nextIndex = 0;
    }

    public Card draw()
    {
        if (nextIndex >= DECK_SIZE)
        {
            throw new IllegalStateException("Deck is empty");
        }

        return cards[nextIndex++];
    }

    public int remaining()
    {
        return DECK_SIZE - nextIndex;
    }
}
