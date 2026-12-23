package dev.minecraft.warzoneduels.domain;

import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WagerInputTest {
    @Test void acceptsAmountsWithinTheLimit() {
        assertEquals(OptionalDouble.of(250.5), WagerInput.parse(" 250.5 ", 1000));
        assertEquals(OptionalDouble.of(1000), WagerInput.parse("5000", 1000));
        assertEquals(OptionalDouble.of(0), WagerInput.parse("-5", 1000));
    }

    @Test void refusesAnythingThatIsNotAFiniteNumber() {
        for (String text : new String[] {"NaN", "Infinity", "-Infinity", "ten", "", "1e999"}) {
            assertEquals(OptionalDouble.empty(), WagerInput.parse(text, 1000), text);
        }
    }
}
