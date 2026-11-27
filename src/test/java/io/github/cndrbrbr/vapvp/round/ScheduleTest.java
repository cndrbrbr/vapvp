package io.github.cndrbrbr.vapvp.round;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ScheduleTest {

    private final Scaling s = Scaling.defaults();

    /** Tabelle aus rules.md 6.3 (Werte in Sekunden). */
    @ParameterizedTest
    @CsvSource({
            // min, peace, shrink, revealStep, finale, borderFinal, sudden
            "30, 180, 360, 270, 1350, 1620, 1800",
            "60, 360, 720, 540, 2700, 3240, 3600",
            "120, 720, 1440, 1080, 5400, 6480, 7200",
            "180, 1080, 2160, 1620, 8100, 9720, 10800"})
    void matchesRulesTable(int min, int peace, int shrink, int revealStep, int finale, int borderFinal, int sudden) {
        Schedule sc = Schedule.of(min, 4, s);
        assertEquals(peace, sc.peaceEnd());
        assertEquals(shrink, sc.borderShrinkStart());
        assertEquals(finale, sc.finaleAt());
        assertEquals(borderFinal, sc.borderFinalAt());
        assertEquals(sudden, sc.suddenDeathAt());
        assertEquals(revealStep, sc.inactivityThreshold());
        assertEquals(min * 6, sc.offlineLimit());
        // Ortung bei 25 %, 40 %, 55 %, 70 %
        int t = min * 60;
        assertEquals(List.of(t / 4, t * 40 / 100, t * 55 / 100, t * 70 / 100), sc.reveals());
    }

    @Test
    void borderExamplesFromRules() {
        assertEquals(551, Schedule.of(60, 6, s).borderStartSize());   // √6 × 225
        assertEquals(1356, Schedule.of(180, 15, s).borderStartSize()); // √15 × 350
    }

    @Test
    void borderIsClamped() {
        assertEquals(212, Schedule.of(30, 2, s).borderStartSize()); // √2 × 150
        assertEquals(200, Schedule.of(30, 1, s).borderStartSize());
        assertEquals(1500, Schedule.of(180, 30, s).borderStartSize());
    }

    @Test
    void baseIsInterpolated() {
        assertEquals(187.5, s.baseFor(45), 1e-9);
        assertEquals(150, s.baseFor(10), 1e-9);
        assertEquals(350, s.baseFor(500), 1e-9);
    }
}
