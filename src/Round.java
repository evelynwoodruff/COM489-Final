public final class Round
{
    private final RuleConfig config;
    private final Deck deck;

    public Round(RuleConfig config, Deck deck)
    {
        if (config == null || deck == null)
        {
            throw new IllegalArgumentException("Config and deck must not be null");
        }

        this.config = config;
        this.deck = deck;
    }

    public RoundResult play(Player first, Player second, int target)
    {
        return play(first, second, target, null);
    }


    // @param listener
    public RoundResult play(Player first, Player second, int target, RoundListener listener)
    {
        deck.restockAndShuffle();

        int firstGuess = first.chooseGuess(target, deck.remaining(),
                GuessStrategy.NO_OPPONENT_GUESS);
        Hand firstHand = drawHand(firstGuess);
        int firstTotal = firstHand.bestTotal(target);
        int firstScore = ScoreCalculator.score(firstTotal, target, config);
        if (listener != null)
        {
            listener.onFirstPlayerDrew(first, firstHand, firstTotal, firstScore, target);
        }

        // The second player sees the first player's guess before choosing.
        int secondGuess = second.chooseGuess(target, deck.remaining(), firstGuess);
        Hand secondHand = drawHand(secondGuess);
        int secondTotal = secondHand.bestTotal(target);
        int secondScore = ScoreCalculator.score(secondTotal, target, config);

        return new RoundResult(target, first, second,
                firstGuess, secondGuess,
                firstHand, secondHand,
                firstTotal, secondTotal,
                firstScore, secondScore);
    }

    private Hand drawHand(int guess)
    {
        if (guess < 1 || guess > deck.remaining())
        {
            throw new IllegalArgumentException(
                    "Guess must be between 1 and " + deck.remaining() + " but was " + guess);
        }

        Hand hand = new Hand();
        for (int i = 0; i < guess; i++)
        {
            hand.add(deck.draw());
        }

        return hand;
    }
}
