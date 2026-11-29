public interface GuessStrategy
{
    int NO_OPPONENT_GUESS = -1;
    int chooseGuess(String playerName, int target, int cardsAvailble, int opponentGuess);
}
