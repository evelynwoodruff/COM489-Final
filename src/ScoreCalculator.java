public final class ScoreCalculator
{
    private ScoreCalculator()
    {
        // Static utility class
    }

    public static int score (int total, int target, RuleConfig config)
    {
        if (total == target)
        {
            return config.perfectHitBonus;
        }

        if (total < target)
        {
            return target - total;
        }

        return config.overshootMultiplier * (total - target);
    }
}
