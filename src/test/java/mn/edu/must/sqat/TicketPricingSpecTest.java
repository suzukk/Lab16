package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Specification-based tests derived from test-design.md (EP + BVA). */
class TicketPricingSpecTest {

    private final TicketPricing pricing = new TicketPricing();

    /** T2-T13: valid age classes and their boundaries. */
    @ParameterizedTest
    @CsvSource({
        "0, 0", "3, 0", "5, 0",
        "6, 5000", "12, 5000", "17, 5000",
        "18, 10000", "40, 10000", "64, 10000",
        "65, 4000", "90, 4000", "120, 4000"
    })
    void basePriceAtClassesAndBoundaries(int age, int expected) {
        assertEquals(expected, pricing.basePrice(age));
    }

    /** T1, T14: invalid ages next to the boundaries. */
    @ParameterizedTest
    @ValueSource(ints = {-1, 121})
    void basePriceRejectsInvalidAge(int age) {
        assertThrows(IllegalArgumentException.class, () -> pricing.basePrice(age));
    }

    /** T15-T16: groupSize below 1 is invalid. */
    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void finalPriceRejectsInvalidGroupSize(int groupSize) {
        assertThrows(IllegalArgumentException.class,
            () -> pricing.finalPrice(30, false, groupSize));
    }

    /** T30-T31: invalid ages are rejected through finalPrice too. */
    @ParameterizedTest
    @ValueSource(ints = {-1, 121})
    void finalPriceRejectsInvalidAge(int age) {
        assertThrows(IllegalArgumentException.class,
            () -> pricing.finalPrice(age, false, 1));
    }

    /** T17-T29: weekend surcharge, group discount, and their combination. */
    @ParameterizedTest
    @CsvSource({
        "30, false, 1, 10000",
        "30, false, 9, 10000",
        "30, false, 10, 8500",
        "30, false, 25, 8500",
        "30, true, 1, 12000",
        "10, true, 1, 6000",
        "70, true, 1, 4800",
        "5, true, 1, 0",
        "30, true, 10, 10200",
        "10, true, 10, 5100",
        "70, true, 10, 4080",
        "6, false, 10, 4250",
        "65, false, 10, 3400"
    })
    void finalPriceWeekendAndGroupRules(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, pricing.finalPrice(age, weekend, groupSize));
    }
}
