package io.github.cndrbrbr.vapvp.round;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class TiebreakTest {

    private final Random r = new Random(1);

    @Test
    void singleTeamWins() {
        assertEquals(new Tiebreak.Result(7, Tiebreak.Reason.LAST_TEAM),
                Tiebreak.decide(List.of(new TeamStanding(7, 1, 0, 3)), r));
    }

    @Test
    void moreAliveWins() {
        var res = Tiebreak.decide(List.of(new TeamStanding(1, 1, 9, 20), new TeamStanding(2, 2, 0, 1)), r);
        assertEquals(2, res.teamId());
        assertEquals(Tiebreak.Reason.ALIVE, res.reason());
    }

    @Test
    void thenKillsThenHealth() {
        assertEquals(Tiebreak.Reason.KILLS,
                Tiebreak.decide(List.of(new TeamStanding(1, 2, 1, 40), new TeamStanding(2, 2, 3, 2)), r).reason());
        var res = Tiebreak.decide(List.of(new TeamStanding(1, 2, 3, 10), new TeamStanding(2, 2, 3, 12)), r);
        assertEquals(2, res.teamId());
        assertEquals(Tiebreak.Reason.HEALTH, res.reason());
    }

    @Test
    void lotOnlyAmongTied() {
        for (int seed = 0; seed < 20; seed++) {
            var res = Tiebreak.decide(List.of(new TeamStanding(1, 2, 3, 10), new TeamStanding(2, 2, 3, 10),
                    new TeamStanding(3, 1, 9, 20)), new Random(seed));
            assertEquals(Tiebreak.Reason.LOT, res.reason());
            assertNotEquals(3, res.teamId());
        }
    }
}
