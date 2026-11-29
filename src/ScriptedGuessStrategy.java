public final class ScriptedGuessStrategy implements GuessStrategy
{
    private final int[] guesses;
    private int next = 0;

    public ScriptedGuessStrategy(int... guesses)
    {
        this.guesses = guesses;
    }

    @Override
    public int chooseGuess(String playerName, int target, int cardsAvailable, int opponentGuess)
    {
        if (next >= guesses.length)
        {
            throw new IllegalStateException("Scripted guesses exhausted");
        }

        return guesses[next++];
    }
}
