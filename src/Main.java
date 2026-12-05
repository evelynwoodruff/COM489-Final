import java.util.Random;
import java.util.Scanner;

public class Main
{
    public static void main(String[] args)
    {
        RuleConfig config = RuleConfig.assigned();
        Scanner in = new Scanner(System.in);

        System.out.println("=== PAYLOAD PURSUIT === (Variant " + config.variant + ") ===");
        System.out.println(config.rounds + " rounds, starting target " + config.initialTarget + ". Lowest total score wins.");
        System.out.println();

        String name1 = readName(in, "Player 1 name: " , null);
        String name2 = readName(in, "Player 2 name: " , name1);
        Player p1 = new Player (name1, new ConsoleGuessStrategy(in, System.out));
        Player p2 = new Player (name2, new ConsoleGuessStrategy(in, System.out));

        Match match = new Match(config, new Deck(), new Random(), p1, p2);
        match.setRoundListener(Main::showFirstPlayerOutcome);

        while (!match.isFinished())
        {
            int oldTarget = match.getTarget();
            System.out.println();
            System.out.println("--- Round " + (match.getRoundsPlayed() + 1) + " of " + match.getTotalRounds() + " ---");
            System.out.println("Target: " + oldTarget);

            System.out.println(match.getNextFirstPlayer().getName() + " goes first.");

            RoundResult r = match.playNextRound();

            showOutcome(r.second, r.secondHand, r.secondTotal, r.secondScore, r.target);
            if (r.winner() == null)
            {
                System.out.println("Round result: tied");
            }

            else
            {
                System.out.println("Round winner: " + r.winner().getName());
            }

            System.out.println("Running totals: " + p1.getName() + " " + p1.getTotalScore()
                    + ", " + p2.getName() + " " + p2.getTotalScore());

            if (!match.isFinished() && match.getTarget() != oldTarget)
            {
                System.out.println("Target changes to " + match.getTarget() + " for the next round.");
            }
        }

        System.out.println();
        System.out.println("=== MATCH COMPLETE ===");
        System.out.println(p1.getName() + ": " + p1.getTotalScore());
        System.out.println(p2.getName() + ": " + p2.getTotalScore());
        if (match.isDraw())
        {
            System.out.println("The match is a draw.");
        }
        else
        {
            System.out.println(match.getWinner().getName() + " wins the match!");
        }
    }

    private static void showFirstPlayerOutcome(Player player, Hand hand, int total, int score, int target)
    {
        showOutcome(player, hand, total, score, target);
    }

    private static void showOutcome(Player player, Hand hand, int total, int score, int target)
    {
        System.out.println(player.getName() + " drew: " + hand);
        int acesHigh = hand.totalAcesHigh();

        if (total != acesHigh)
        {
            System.out.println(" Total " + acesHigh + " -> Ace optimized to " + total);
        }

        else
        {
            System.out.println(" Total " + total);
        }

        String description;

        if (total == target)
        {
            description = "perfect hit";
        }

        else if (total > target)
        {
            description = "overshot by " + (total - target);
        }

        else
        {
            description = "undershot by " + (target - total);
        }

        System.out.println(" Score " + score + " (" + description + ")");
    }

    private static String readName(Scanner in, String prompt, String other)
    {
        while (true)
        {
            System.out.print(prompt);
            String name = in.nextLine().trim();

            if (name.isEmpty())
            {
                System.out.println("Name cannot be empty.");
            }

            else if (other != null && name.equalsIgnoreCase(other))
            {
                System.out.println("That name is taken. Please chose a different one.");
            }

            else
            {
                return name;
            }
        }
    }
}