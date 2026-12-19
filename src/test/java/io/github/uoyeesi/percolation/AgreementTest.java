package io.github.uoyeesi.percolation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

/**
 * The plain version is simple enough to trust by reading it. The union-find
 * version is fast but easier to get subtly wrong. So both open the same sites in
 * the same random order, and after every single open they must agree about every
 * site in the grid.
 */
class AgreementTest {

    @Test
    void both_versions_agree_after_every_open_on_many_random_grids() {
        SplittableRandom random = new SplittableRandom(20261218);
        int checks = 0;
        for (int n = 1; n <= 12; n++) {
            for (int round = 0; round < 20; round++) {
                UnionFindPercolation fast = new UnionFindPercolation(n);
                ArrayPercolation plain = new ArrayPercolation(n);
                // Open every site in a random order, sometimes opening one twice.
                for (int step = 0; step < n * n + n; step++) {
                    int row = random.nextInt(n);
                    int col = random.nextInt(n);
                    fast.open(row, col);
                    plain.open(row, col);
                    String where = "n=" + n + ", round " + round + ", step " + step;
                    assertEquals(plain.percolates(), fast.percolates(), "percolates, " + where);
                    assertEquals(plain.numberOfOpenSites(), fast.numberOfOpenSites(), "open sites, " + where);
                    for (int r = 0; r < n; r++) {
                        for (int c = 0; c < n; c++) {
                            assertEquals(plain.isFull(r, c), fast.isFull(r, c), "full at " + r + "," + c + ", " + where);
                            checks++;
                        }
                    }
                }
            }
        }
        assertTrue(checks > 100_000, "enough comparisons to mean something: " + checks);
    }
}
