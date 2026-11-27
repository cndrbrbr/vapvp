package io.github.cndrbrbr.vapvp.lobby;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class LobbyLogicTest {

    @Test
    void voteMajorityAndTieToShorter() {
        VoteTally v = new VoteTally(List.of(30, 60, 120, 180), 60);
        assertEquals(60, v.result());
        UUID a = UUID.randomUUID(), b = UUID.randomUUID(), c = UUID.randomUUID();
        v.vote(a, 120);
        v.vote(b, 30);
        assertEquals(30, v.result());
        v.vote(c, 120);
        assertEquals(120, v.result());
        assertFalse(v.vote(a, 45));
        v.remove(c);
        assertEquals(30, v.result());
    }

    @Test
    void countdownRules() {
        AutoStartPolicy p = new AutoStartPolicy(4, 30, 180, 30);
        assertEquals(AutoStartPolicy.NONE, p.next(AutoStartPolicy.NONE, 3, 0));
        assertEquals(180, p.next(AutoStartPolicy.NONE, 4, 0));
        assertEquals(100, p.next(100, 5, 1));
        assertEquals(30, p.next(100, 5, 5));   // alle bereit
        assertEquals(30, p.next(100, 30, 0));  // voll
        assertEquals(12, p.next(12, 30, 0));   // nie verlängern
        assertEquals(AutoStartPolicy.NONE, p.next(50, 3, 3));
    }

    @Test
    void pairingKeepsPairsAndFillsRandomly() {
        List<String> players = List.of("a", "b", "c", "d", "e");
        var res = TeamPairing.pair(players, List.of(List.of("b", "d")), 30, new Random(3));
        assertTrue(res.teams().contains(List.of("b", "d")));
        assertEquals(3, res.teams().size());
        assertEquals(1, res.teams().stream().filter(t -> t.size() == 1).count());
        assertTrue(res.overflow().isEmpty());
        var all = new HashSet<String>();
        res.teams().forEach(all::addAll);
        assertEquals(new HashSet<>(players), all);
    }

    @Test
    void pairingRespectsMax() {
        List<String> players = new ArrayList<>();
        for (int i = 0; i < 33; i++) players.add("p" + i);
        // Paar aus p28 und p29 passt genau noch (28 + 2 = 30), p30.. sind zu viel
        var res = TeamPairing.pair(players, List.of(List.of("p29", "p28")), 30, new Random(1));
        assertEquals(15, res.teams().size());
        assertEquals(List.of("p30", "p31", "p32"), res.overflow());
        // Paar, das nicht mehr ganz passt, wird komplett Zuschauer
        var res2 = TeamPairing.pair(players, List.of(List.of("p29", "p30")), 30, new Random(1));
        assertTrue(res2.overflow().containsAll(List.of("p29", "p30")));
        assertEquals(30, res2.teams().stream().mapToInt(List::size).sum());
    }

    @Test
    void twoPlayersPlayOneVsOne() {
        var res = TeamPairing.pair(List.of("a", "b"), List.of(), 30, new Random(1));
        assertEquals(List.of(List.of("a"), List.of("b")), res.teams().stream().sorted((x, y) -> x.getFirst().compareTo(y.getFirst())).toList());
        // auch wenn sie ein Team gebildet haben
        var res2 = TeamPairing.pair(List.of("a", "b"), List.of(List.of("a", "b")), 30, new Random(1));
        assertEquals(2, res2.teams().size());
        assertTrue(res2.teams().stream().allMatch(t -> t.size() == 1));
    }

    @Test
    void threePlayersPairPlusSolo() {
        var res = TeamPairing.pair(List.of("a", "b", "c"), List.of(), 30, new Random(1));
        assertEquals(2, res.teams().size());
        assertEquals(3, res.teams().stream().mapToInt(List::size).sum());
    }

    @Test
    void countdownStartsWithTwo() {
        AutoStartPolicy p = new AutoStartPolicy(2, 30, 180, 30);
        assertEquals(AutoStartPolicy.NONE, p.next(AutoStartPolicy.NONE, 1, 0));
        assertEquals(180, p.next(AutoStartPolicy.NONE, 2, 0));
        assertEquals(30, p.next(180, 2, 2));
    }

    @Test
    void invalidPairsIgnored() {
        var res = TeamPairing.pair(List.of("a", "b", "c", "d"), List.of(List.of("a", "x"), List.of("a", "a")), 30, new Random(1));
        assertEquals(2, res.teams().size());
        assertTrue(res.teams().stream().allMatch(t -> t.size() == 2));
    }
}
