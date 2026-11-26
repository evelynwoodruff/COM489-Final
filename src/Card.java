public class Card
{
    public enum Suit
    {
        SPADES("\u2660"), HEARTS("\u2665"), DIAMONDS("\u2666"), CLUBS("\u2663");

        public final String symbol;

        Suit(String symbol)
        {
            this.symbol = symbol;
        }

        public String getSymbol()
        {
            return symbol;
        }
    }

    public enum Rank
    {
        TWO("2", 2), THREE("3", 3), FOUR("4", 4), FIVE("5", 5), SIX("6", 6),
        SEVEN("7", 7), EIGHT("8", 8), NINE("9", 9), TEN("10", 10),
        JACK("J", 10), QUEEN("Q", 10), KING("K", 10),
        ACE("A", 11); // Ace is 11 by default; Hand decides whether it drops to 1

        private final String label;
        private final int value;

        Rank(String label, int value)
        {
            this.label = label;
            this.value = value;
        }

        public String getLabel()
        {
            return label;
        }

        public int getValue()
        {
            return value;
        }
    }

    private final Rank rank;
    private final Suit suit;

    public Card (Rank rank, Suit suit)
    {
        if (rank == null || suit == null)
        {
            throw new IllegalArgumentException("Rank and Suit cannot be null");
        }

        this.rank = rank;
        this.suit = suit;
    }

    public Rank getRank()
    {
        return rank;
    }

    public int getValue()
    {
        return rank.getValue(); // Face value, with Ace counted as 11
    }

    public boolean isAce()
    {
        return rank == Rank.ACE;
    }

    @Override
    public String toString()
    {
        return rank.getLabel() + suit.getSymbol();
    }
}
