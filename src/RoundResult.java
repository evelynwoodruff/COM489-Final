public final class RoundResult
{
    public final int target;
    public final Player first;
    public final Player second;
    public final int firstGuess;
    public final int secondGuess;
    public final Hand firstHand;
    public final Hand secondHand;
    public final int firstTotal;
    public final int secondTotal;
    public final int firstScore;
    public final int secondScore;

    public RoundResult(int target, Player first, Player second,
                       int firstGuess, int secondGuess,
                       Hand firstHand, Hand secondHand,
                       int firstTotal, int secondTotal,
                       int firstScore, int secondScore) {
        this.target = target;
        this.first = first;
        this.second = second;
        this.firstGuess = firstGuess;
        this.secondGuess = secondGuess;
        this.firstHand = firstHand;
        this.secondHand = secondHand;
        this.firstTotal = firstTotal;
        this.secondTotal = secondTotal;
        this.firstScore = firstScore;
        this.secondScore = secondScore;
    }

    public Player winner()
    {
        if (firstScore < secondScore)
        {
            return first;
        }

        if (secondScore < firstScore)
        {
            return second;
        }

        return null; // Returns null for a tie
    }

    public boolean bothUndershot()
    {
        return firstTotal < target && secondTotal < target;
    }

    public boolean bothOvershot()
    {
        return firstTotal > target && secondTotal > target;
    }
}
