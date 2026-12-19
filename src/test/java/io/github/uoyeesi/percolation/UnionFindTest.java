package io.github.uoyeesi.percolation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UnionFindTest {

    @Test
    void every_element_starts_in_a_set_of_its_own() {
        UnionFind sets = new UnionFind(5);

        assertEquals(5, sets.count());
        for (int i = 0; i < 5; i++) {
            assertEquals(i, sets.find(i));
        }
        assertFalse(sets.connected(0, 1));
    }

    @Test
    void joining_two_elements_joins_their_sets() {
        UnionFind sets = new UnionFind(5);

        sets.union(0, 1);
        sets.union(3, 4);

        assertTrue(sets.connected(0, 1));
        assertTrue(sets.connected(4, 3));
        assertFalse(sets.connected(1, 3));
        assertEquals(3, sets.count());
    }

    @Test
    void connections_carry_through_a_chain() {
        UnionFind sets = new UnionFind(6);

        sets.union(0, 1);
        sets.union(1, 2);
        sets.union(4, 5);
        sets.union(2, 5);

        assertTrue(sets.connected(0, 4));
        assertFalse(sets.connected(0, 3));
        assertEquals(2, sets.count());
    }

    @Test
    void joining_elements_already_together_changes_nothing() {
        UnionFind sets = new UnionFind(3);
        sets.union(0, 1);

        sets.union(1, 0);
        sets.union(0, 0);

        assertEquals(2, sets.count());
    }

    @Test
    void a_long_chain_stays_shallow() {
        int n = 1_000_000;
        UnionFind sets = new UnionFind(n);

        for (int i = 1; i < n; i++) {
            sets.union(i - 1, i);
        }

        assertEquals(1, sets.count());
        assertTrue(sets.connected(0, n - 1));
    }

    @Test
    void an_element_that_does_not_exist_is_refused() {
        UnionFind sets = new UnionFind(3);

        assertThrows(IllegalArgumentException.class, () -> sets.find(3));
        assertThrows(IllegalArgumentException.class, () -> sets.find(-1));
        assertThrows(IllegalArgumentException.class, () -> sets.union(0, 7));
        assertThrows(IllegalArgumentException.class, () -> new UnionFind(-1));
    }
}
