public final class Hand
{
    private static final int INITIAL_CAPACITY = 8;
    private Card[] cards = new Card[INITIAL_CAPACITY];
    private int size = 0;

    public void add (Card card)
    {
        if (card == null)
        {
            throw new IllegalArgumentException("Card must not be null");
        }

        if (size == cards.length)
        {
            Card[] bigger = new Card[cards.length * 2];
            System.arraycopy(cards, 0, bigger, 0, size);
            cards = bigger;
        }

        cards[size++] = card;
    }

    public int size()
    {
        return size;
    }

    public Card get(int index)
    {
        if (index < 0 || index >= size)
        {
            throw new IndexOutOfBoundsException("Index " + index + ", size " + size);
        }

        return cards[index];
    }

    public int countAces()
    {
        int aces = 0;
        for (int i = 0; i < size; i++)
        {
            if (cards[i].isAce())
            {
                aces++;
            }
        }

        return aces;
    }

    public int totalAcesHigh()
    {
        int total = 0;

        for (int i = 0; i < size; i++)
        {
            total += cards[i].getValue();
        }

        return total;
    }

    public int bestTotal(int target)
    {
        int aces = countAces();
        int nonAceTotal = totalAcesHigh() - 11 * aces;
        int bestTotal = 0;
        int bestDiff = Integer.MAX_VALUE;

        for (int high = aces; high >= 0; high--)
        {
            int total = nonAceTotal + 11 * high + (aces - high);
            int diff = Math.abs(total - target);

            if (diff < bestDiff || (diff == bestDiff && total < bestTotal))
            {
                bestDiff = diff;
                bestTotal = total;
            }
        }

        return bestTotal;
    }

    @Override
    public String toString()
    {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < size; i++)
        {
            if (i > 0)
            {
                sb.append(" ");
            }

            sb.append(cards[i]);
        }

        return sb.toString();
    }
}
