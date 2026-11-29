public final class Player
{
    private final String name;
    private final GuessStrategy strategy;
    private int totalScore = 0;

    public Player(String name, GuessStrategy strategy)
    {
        if (name == null || name.trim().isEmpty())
        {
            throw new IllegalArgumentException("Player name must not be empty");
        }

        if (strategy == null)
        {
            throw new IllegalArgumentException("Strategy must not be nnull");
        }

        this.name = name;
        this.strategy = strategy;
    }

    public String getName()
    {
        return name;
    }

    public int getTotalScore()
    {
        return totalScore;
    }

    public void addScore(int points)
    {
        totalScore += points;
    }

    public void resetScore()
    {
        totalScore = 0;
    }

    public int chooseGuess(int target, int cardsAvailable, int opponentGuess)
    {
        return strategy.chooseGuess(name, target, cardsAvailable, opponentGuess);
    }

    @Override
    public String toString()
    {
        return name;
    }
}
