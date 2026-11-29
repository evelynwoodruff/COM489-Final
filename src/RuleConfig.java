public final class RuleConfig
{
    public static final char ASSIGNED_VARIANT = 'B'; // Variant assigned to my student ID

    public final char variant;
    public final int rounds;
    public final int initialTarget;
    public final int overshootMultiplier;
    public final int perfectHitBonus;
    public final int undershootShift;
    public final int overshootShift;
    public final int simFirstMinCards;
    public final int simFirstMaxCards;
    public final int simSecondOffset;

    private RuleConfig (char variant, int rounds, int initialTarget, int overshootMultiplier, int perfectHitBonus, int undershootShift, int overshootShift, int simFirstMinCards, int simFirstMaxCards, int simSecondOffset)
    {
        this.variant = variant;
        this.rounds = rounds;
        this.initialTarget = initialTarget;
        this.overshootMultiplier = overshootMultiplier;
        this.perfectHitBonus = perfectHitBonus;
        this.undershootShift = undershootShift;
        this.overshootShift = overshootShift;
        this.simFirstMinCards = simFirstMinCards;
        this.simFirstMaxCards = simFirstMaxCards;
        this.simSecondOffset = simSecondOffset;
    }

    public static RuleConfig assigned()
    {
        return forVariant(ASSIGNED_VARIANT);
    }

    public static RuleConfig forVariant(char variant)
    {
        switch (Character.toUpperCase(variant))
        {
            case 'A':
                return new RuleConfig('A', 5, 100, 2, 50, 10, 20, 1, 3, 5);
            case 'B':
                return new RuleConfig('B', 6, 120, 3, 60, 15, 25, 2, 4, 10);
            case 'C':
                return new RuleConfig('C', 7, 140, 4, 70, 20, 30, 3, 5, 15);
            default:
                throw new IllegalArgumentException("Unknown variant: " + variant);
        }
    }

    @Override
    public String toString()
    {
        return "Variant " + variant + " [rounds = " + rounds + ", target = " + initialTarget + ", penalty x" + overshootMultiplier + ", perfect " + perfectHitBonus + ", shifts " + undershootShift + "/" + overshootShift + "]";
    }
}
