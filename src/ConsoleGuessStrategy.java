import java.io.PrintStream;
import java.util.Scanner;

public final class ConsoleGuessStrategy implements GuessStrategy
{
    private final Scanner in;
    private final PrintStream out;

    public ConsoleGuessStrategy(Scanner in, PrintStream out)
    {
        if (in == null || out == null)
        {
            throw new IllegalArgumentException("Scanner and PrintStream must not be null");
        }

        this.in = in;
        this.out = out;
    }

    @Override
    public int chooseGuess(String playerName, int target, int cardsAvailable, int opponentGuess)
    {
        if (opponentGuess != NO_OPPONENT_GUESS)
        {
            out.println(playerName + ", your opponent drew " + opponentGuess + (opponentGuess == 1 ? " card." : " cards."));
        }

        while (true)
        {
            out.print(playerName + " - target " + target + ", " + cardsAvailable + " cards left. How many cards di you want to draw?");
            int guess = parseWholeNumber(in.nextLine().trim());
            if (guess >= 1 && guess <= cardsAvailable)
            {
                return guess;
            }

            out.println("Please enter a whole number between 1 and " + cardsAvailable + ".");
        }
    }

    private static int parseWholeNumber(String text)
    {
        try
        {
            return Integer.parseInt(text);
        }
        catch (NumberFormatException e)
        {
            return 0;
        }
    }
}
