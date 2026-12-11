package mk.diet;

import mk.diet.service.BmiCalculator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BmiCalculatorTest {

    @Test
    void computesBmi() {
        assertEquals(22.9, BmiCalculator.bmi(70.0, 175.0));
        assertNull(BmiCalculator.bmi(70.0, null));
    }

    @Test
    void categories() {
        assertEquals("Потхранетост", BmiCalculator.category(17.0));
        assertEquals("Нормална тежина", BmiCalculator.category(22.0));
        assertEquals("Прекумерна тежина", BmiCalculator.category(27.0));
        assertEquals("Дебелина", BmiCalculator.category(32.0));
    }
}
