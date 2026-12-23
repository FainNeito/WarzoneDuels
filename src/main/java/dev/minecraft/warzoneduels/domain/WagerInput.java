package dev.minecraft.warzoneduels.domain;

import java.util.OptionalDouble;

/** Reads a wager typed in chat. */
public final class WagerInput {
    private WagerInput() {
    }

    /** Returns the amount limited to zero through the maximum, or empty when the text is not a finite number. */
    public static OptionalDouble parse(String text, double maximum) {
        double amount;
        try {
            amount = Double.parseDouble(text.trim());
        } catch (NumberFormatException ex) {
            return OptionalDouble.empty();
        }
        return Double.isFinite(amount) ? OptionalDouble.of(Math.max(0D, Math.min(maximum, amount))) : OptionalDouble.empty();
    }
}
