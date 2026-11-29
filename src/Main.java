import java.util.Random;

public class Main
{
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args)
    {
       System.out.println("Running tests (" + RuleConfig.forVariant('B') + ")");

       testRuleConfig();
       testCard();
       testScoreCalculator();
       testHandAceOptimisation();
       testHandStorage();
       testDeck();
       testPlayer();
       testRoundResult();
       testRound();

       System.out.println();
       System.out.println("Passed: " + passed);
       System.out.println("Failed: " + failed);

       if (failed > 0)
       {
           System.exit(1);
       }
    }

    // Helper methods

    private static void check(String name, boolean condition)
    {
        if (condition)
        {
            passed++;
        }

        else
        {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    private static void checkEquals(String name, int expected, int actual)
    {
        if (expected == actual)
        {
            passed++;
        }

        else
        {
            failed++;
            System.out.println("FAIL: " + name + " (expected " + expected + ", got " + actual + ")");
        }
    }

    public static void checkThrows(String name, Class <? extends Throwable> expected, Runnable action)
    {
        try
        {
            action.run();
            failed++;
            System.out.println("FAIL: " + name + " (no exception thrown)");
        }

        catch (Throwable t)
        {
            if (expected.isInstance(t))
            {
                passed++;
            }

            else
            {
                failed++;
                System.out.println("FAIL: " + name + " (threw " + t.getClass().getSimpleName() + ")");
            }
        }
    }

    private static Hand hand(Card.Rank ... ranks)
    {
        Hand h = new Hand();

        for (Card.Rank rank : ranks)
        {
            h.add(new Card (rank, Card.Suit.SPADES));
        }
        return h;
    }

    public static class RecordingStrategy implements GuessStrategy
    {
        private final int guess;
        int lastOpponentGuess = -999;
        int lastCardsAvailable = -999;

        RecordingStrategy(int guess)
        {
            this.guess = guess;
        }

        @Override
        public int chooseGuess(String playerName, int target, int cardsAvailable, int opponentGuess)
        {
            lastOpponentGuess = opponentGuess;
            lastCardsAvailable = cardsAvailable;
            return guess;
        }
    }

    // Tests

    private static void testRuleConfig()
    {
        RuleConfig b = RuleConfig.forVariant('B');
        checkEquals("B rounds", 4, b.rounds);
        checkEquals("B initial target", 42, b.initialTarget);
        checkEquals("B overshoot multiplier", 2, b.overshootMultiplier);
        checkEquals("B perfect bonus", -6, b.perfectHitBonus);
        checkEquals("B undershoot shift", 5, b.undershootShift);
        checkEquals("B overshoot shift", -5, b.overshootShift);
        checkEquals("B sim min", 3, b.simFirstMinCards);
        checkEquals("B sim max", 7, b.simFirstMaxCards);
        checkEquals("B sim offset", 1, b.simSecondOffset);

        checkEquals("A initial target", 38, RuleConfig.forVariant('A').initialTarget);
        checkEquals("lowercase variant letter", 42, RuleConfig.forVariant('b').initialTarget);
        checkEquals("assigned is B", 'B', RuleConfig.assigned().variant);
        checkThrows("unknown variant", IllegalArgumentException.class,
                () -> RuleConfig.forVariant('E'));
    }

    private static void testCard()
    {
        checkEquals("Ace value", 11, new Card(Card.Rank.ACE, Card.Suit.HEARTS).getValue());
        checkEquals("King value", 10, new Card(Card.Rank.KING, Card.Suit.CLUBS).getValue());
        checkEquals("Jack value", 10, new Card(Card.Rank.JACK, Card.Suit.CLUBS).getValue());
        checkEquals("Seven value", 7, new Card(Card.Rank.SEVEN, Card.Suit.DIAMONDS).getValue());
        checkEquals("Ten value", 10, new Card(Card.Rank.TEN, Card.Suit.DIAMONDS).getValue());
        check("isAce true", new Card(Card.Rank.ACE, Card.Suit.SPADES).isAce());
        check("isAce false", !new Card(Card.Rank.TWO, Card.Suit.SPADES).isAce());
        checkThrows("null rank rejected", IllegalArgumentException.class,
                () -> new Card(null, Card.Suit.SPADES));
    }

    private static void testScoreCalculator()
    {
        RuleConfig b = RuleConfig.forVariant('B');   // target 42, x2, -6
        checkEquals("undershoot by 3", 3, ScoreCalculator.score(39, 42, b));
        checkEquals("undershoot by 42", 42, ScoreCalculator.score(0, 42, b));
        checkEquals("overshoot by 1", 2, ScoreCalculator.score(43, 42, b));
        checkEquals("overshoot by 2", 4, ScoreCalculator.score(44, 42, b));
        checkEquals("overshoot by 8", 16, ScoreCalculator.score(50, 42, b));
        checkEquals("perfect hit", -6, ScoreCalculator.score(42, 42, b));

        // Same totals under Variant A (x3, -4) to confirm config is really used
        RuleConfig a = RuleConfig.forVariant('A');
        checkEquals("A overshoot by 1 (spec example)", 3, ScoreCalculator.score(39, 38, a));
        checkEquals("A perfect hit", -4, ScoreCalculator.score(38, 38, a));
    }

    private static void testHandAceOptimisation()
    {
        int target = 42;

        // Ace stays 11: 10+K+9+A = 40 (2 away) vs 30 (12 away)
        checkEquals("ace stays 11 (undershoot)", 40,
                hand(Card.Rank.TEN, Card.Rank.KING, Card.Rank.NINE, Card.Rank.ACE).bestTotal(target));

        // Ace stays 11 even though it overshoots: 46 (4 away) vs 36 (6 away)
        checkEquals("ace stays 11 (overshoot closer)", 46,
                hand(Card.Rank.KING, Card.Rank.KING, Card.Rank.KING, Card.Rank.FIVE, Card.Rank.ACE).bestTotal(target));

        // Ace drops to 1: 50 (8 away) vs 40 (2 away)
        checkEquals("ace reduces to 1", 40,
                hand(Card.Rank.KING, Card.Rank.KING, Card.Rank.KING, Card.Rank.NINE, Card.Rank.ACE).bestTotal(target));

        // Tie in distance: 47 (5 over) vs 37 (5 under) -> keep the lower total
        checkEquals("tie goes to lower total", 37,
                hand(Card.Rank.KING, Card.Rank.KING, Card.Rank.KING, Card.Rank.SIX, Card.Rank.ACE).bestTotal(target));

        // Two aces: 30 + 11 + 1 = 42 is a perfect hit
        checkEquals("two aces perfect hit", 42,
                hand(Card.Rank.TEN, Card.Rank.JACK, Card.Rank.QUEEN, Card.Rank.ACE, Card.Rank.ACE).bestTotal(target));

        // Only aces: A+A = 22 is closest to 42 (vs 12 or 2)
        checkEquals("only two aces", 22, hand(Card.Rank.ACE, Card.Rank.ACE).bestTotal(target));

        // Four aces: 44 (all high) vs 34 vs 24...; 34 is 8 away, 44 is 2 away -> 44
        checkEquals("four aces", 44,
                hand(Card.Rank.ACE, Card.Rank.ACE, Card.Rank.ACE, Card.Rank.ACE).bestTotal(target));

        // No aces: total unchanged
        checkEquals("no aces", 15, hand(Card.Rank.KING, Card.Rank.FIVE).bestTotal(target));

        // Ace optimisation depends on the target passed in
        Hand h = hand(Card.Rank.KING, Card.Rank.NINE, Card.Rank.ACE);   // 30 high, 20 low
        checkEquals("target 42 keeps ace high", 30, h.bestTotal(42));
        checkEquals("target 22 reduces ace", 20, h.bestTotal(22));

        checkEquals("countAces", 2, hand(Card.Rank.ACE, Card.Rank.TWO, Card.Rank.ACE).countAces());
        checkEquals("totalAcesHigh", 24, hand(Card.Rank.ACE, Card.Rank.TWO, Card.Rank.ACE).totalAcesHigh());
    }

    private static void testHandStorage()
    {
        Hand h = new Hand();
        checkEquals("empty hand size", 0, h.size());
        for (int i = 0; i < 20; i++)
        {
            h.add(new Card(Card.Rank.TWO, Card.Suit.CLUBS));   // forces the array to grow
        }
        checkEquals("size after growth", 20, h.size());
        checkEquals("total after growth", 40, h.totalAcesHigh());
        check("get last card", h.get(19) != null);
        checkThrows("get out of range", IndexOutOfBoundsException.class, () -> h.get(20));
        checkThrows("get negative", IndexOutOfBoundsException.class, () -> h.get(-1));
        checkThrows("add null", IllegalArgumentException.class, () -> new Hand().add(null));
    }

    private static void testDeck()
    {
        Deck deck = new Deck(new Random(1));
        checkEquals("new deck remaining", 52, deck.remaining());

        String[] drawn = new String[52];
        int aces = 0;
        int tens = 0;
        for (int i = 0; i < 52; i++)
        {
            Card c = deck.draw();
            drawn[i] = c.toString();
            if (c.isAce())
            {
                aces++;
            }
            if (c.getValue() == 10)
            {
                tens++;
            }
        }
        checkEquals("remaining after 52 draws", 0, deck.remaining());
        checkEquals("aces in deck", 4, aces);
        checkEquals("ten-value cards in deck", 16, tens);

        boolean allDistinct = true;
        for (int i = 0; i < 52; i++)
        {
            for (int j = i + 1; j < 52; j++)
            {
                if (drawn[i].equals(drawn[j]))
                {
                    allDistinct = false;
                }
            }
        }
        check("all 52 cards distinct", allDistinct);
        checkThrows("draw from empty deck", IllegalStateException.class, () -> deck.draw());

        deck.restockAndShuffle();
        checkEquals("remaining after restock", 52, deck.remaining());

        // Same seed -> same order
        Deck d1 = new Deck(new Random(42));
        Deck d2 = new Deck(new Random(42));
        boolean same = true;
        for (int i = 0; i < 10; i++)
        {
            if (!d1.draw().toString().equals(d2.draw().toString()))
            {
                same = false;
            }
        }
        check("same seed gives same order", same);

        // Different seeds should (almost certainly) differ in the first 10 cards
        Deck d3 = new Deck(new Random(43));
        Deck d4 = new Deck(new Random(44));
        boolean differs = false;
        for (int i = 0; i < 10; i++)
        {
            if (!d3.draw().toString().equals(d4.draw().toString()))
            {
                differs = true;
            }
        }
        check("different seeds give different order", differs);

        checkThrows("null random rejected", IllegalArgumentException.class, () -> new Deck(null));
    }

    private static void testPlayer()
    {
        Player p = new Player("  Jo44 ", new ScriptedGuessStrategy(3));
        check("name trimmed", p.getName().equals("Jo44"));
        checkEquals("initial score", 0, p.getTotalScore());
        p.addScore(5);
        p.addScore(-6);
        checkEquals("score accumulates (negatives allowed)", -1, p.getTotalScore());
        p.resetScore();
        checkEquals("score reset", 0, p.getTotalScore());
        checkEquals("guess delegated to strategy", 3, p.chooseGuess(42, 52, GuessStrategy.NO_OPPONENT_GUESS));

        checkThrows("empty name rejected", IllegalArgumentException.class,
                () -> new Player("   ", new ScriptedGuessStrategy(1)));
        checkThrows("null strategy rejected", IllegalArgumentException.class,
                () -> new Player("Sam", null));
    }

    private static void testRoundResult()
    {
        Player p1 = new Player("Jo", new ScriptedGuessStrategy(1));
        Player p2 = new Player("Sam", new ScriptedGuessStrategy(1));

        // totals/scores are supplied directly; hands are not used by these methods
        RoundResult under = new RoundResult(42, p1, p2, 3, 3, null, null, 30, 35, 12, 7);
        check("both undershot", under.bothUndershot());
        check("both undershot is not both overshot", !under.bothOvershot());
        check("winner is lower score", under.winner() == p2);

        RoundResult over = new RoundResult(42, p1, p2, 3, 3, null, null, 50, 45, 16, 6);
        check("both overshot", over.bothOvershot());
        check("both overshot is not both undershot", !over.bothUndershot());
        check("winner when first lower", new RoundResult(42, p1, p2, 3, 3, null, null, 40, 50, 2, 16).winner() == p1);

        RoundResult split = new RoundResult(42, p1, p2, 3, 3, null, null, 30, 50, 12, 16);
        check("split: not both under", !split.bothUndershot());
        check("split: not both over", !split.bothOvershot());

        // A perfect hit counts as neither under nor over
        RoundResult perfectAndUnder = new RoundResult(42, p1, p2, 3, 3, null, null, 42, 30, -6, 12);
        check("perfect + under: not both under", !perfectAndUnder.bothUndershot());
        RoundResult perfectAndOver = new RoundResult(42, p1, p2, 3, 3, null, null, 42, 50, -6, 16);
        check("perfect + over: not both over", !perfectAndOver.bothOvershot());

        RoundResult tie = new RoundResult(42, p1, p2, 3, 3, null, null, 40, 44, 2, 4);
        check("not a tie", tie.winner() == p1);
        RoundResult realTie = new RoundResult(42, p1, p2, 3, 3, null, null, 40, 40, 2, 2);
        check("tie gives null winner", realTie.winner() == null);
    }

    private static void testRound()
    {
        RuleConfig config = RuleConfig.forVariant('B');
        int target = config.initialTarget;

        // Draw some cards first to prove the round restocks the deck itself
        Deck deck = new Deck(new Random(7));
        for (int i = 0; i < 10; i++)
        {
            deck.draw();
        }

        RecordingStrategy s1 = new RecordingStrategy(5);
        RecordingStrategy s2 = new RecordingStrategy(6);
        Player p1 = new Player("Jo", s1);
        Player p2 = new Player("Sam", s2);

        RoundResult r = new Round(config, deck).play(p1, p2, target);

        checkEquals("first hand size", 5, r.firstHand.size());
        checkEquals("second hand size", 6, r.secondHand.size());
        checkEquals("first guess recorded", 5, r.firstGuess);
        checkEquals("second guess recorded", 6, r.secondGuess);
        checkEquals("first player saw full deck", 52, s1.lastCardsAvailable);
        checkEquals("first player saw no opponent guess", GuessStrategy.NO_OPPONENT_GUESS, s1.lastOpponentGuess);
        checkEquals("second player saw first guess", 5, s2.lastOpponentGuess);
        checkEquals("second player saw reduced deck", 47, s2.lastCardsAvailable);
        checkEquals("deck remaining after round", 41, deck.remaining());
        checkEquals("first total is Ace-optimised", r.firstHand.bestTotal(target), r.firstTotal);
        checkEquals("second total is Ace-optimised", r.secondHand.bestTotal(target), r.secondTotal);
        checkEquals("first score matches calculator", ScoreCalculator.score(r.firstTotal, target, config), r.firstScore);
        checkEquals("second score matches calculator", ScoreCalculator.score(r.secondTotal, target, config), r.secondScore);
        check("round did not change player score", p1.getTotalScore() == 0 && p2.getTotalScore() == 0);

        // No card appears twice within a round
        boolean distinct = true;
        String[] seen = new String[11];
        int n = 0;
        for (int i = 0; i < r.firstHand.size(); i++)
        {
            seen[n++] = r.firstHand.get(i).toString();
        }
        for (int i = 0; i < r.secondHand.size(); i++)
        {
            seen[n++] = r.secondHand.get(i).toString();
        }
        for (int i = 0; i < n; i++)
        {
            for (int j = i + 1; j < n; j++)
            {
                if (seen[i].equals(seen[j]))
                {
                    distinct = false;
                }
            }
        }
        check("no duplicate cards in a round", distinct);

        // Same seed + same guesses -> identical round
        RoundResult a = new Round(config, new Deck(new Random(99)))
                .play(new Player("A", new ScriptedGuessStrategy(4)), new Player("B", new ScriptedGuessStrategy(5)), target);
        RoundResult b = new Round(config, new Deck(new Random(99)))
                .play(new Player("A", new ScriptedGuessStrategy(4)), new Player("B", new ScriptedGuessStrategy(5)), target);
        check("seeded round is repeatable", a.firstHand.toString().equals(b.firstHand.toString())
                && a.secondHand.toString().equals(b.secondHand.toString()));

        // Invalid guesses
        checkThrows("guess of 0", IllegalArgumentException.class, () ->
                new Round(config, new Deck(new Random(1))).play(
                        new Player("A", new ScriptedGuessStrategy(0)),
                        new Player("B", new ScriptedGuessStrategy(3)), target));
        checkThrows("guess of 53", IllegalArgumentException.class, () ->
                new Round(config, new Deck(new Random(1))).play(
                        new Player("A", new ScriptedGuessStrategy(53)),
                        new Player("B", new ScriptedGuessStrategy(3)), target));
        checkThrows("second guess exceeds remaining cards", IllegalArgumentException.class, () ->
                new Round(config, new Deck(new Random(1))).play(
                        new Player("A", new ScriptedGuessStrategy(50)),
                        new Player("B", new ScriptedGuessStrategy(3)), target));
        checkThrows("null config rejected", IllegalArgumentException.class,
                () -> new Round(null, new Deck()));
    }
}