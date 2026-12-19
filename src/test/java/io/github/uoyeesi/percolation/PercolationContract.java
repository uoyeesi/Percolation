package io.github.uoyeesi.percolation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * The rules every version of the grid must follow. Each version has a test class
 * that extends this one and says how to make a grid, so both are held to exactly
 * the same rules.
 */
abstract class PercolationContract {

    abstract PercolationSystem make(int n);

    // Opens the sites marked with # in the picture, one string per row.
    PercolationSystem from(String... rows) {
        PercolationSystem grid = make(rows.length);
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows.length; col++) {
                if (rows[row].charAt(col) == '#') {
                    grid.open(row, col);
                }
            }
        }
        return grid;
    }

    @Test
    void a_new_grid_has_every_site_blocked() {
        PercolationSystem grid = make(4);

        assertEquals(4, grid.size());
        assertEquals(0, grid.numberOfOpenSites());
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                assertFalse(grid.isOpen(row, col));
                assertFalse(grid.isFull(row, col));
            }
        }
        assertFalse(grid.percolates());
    }

    @Test
    void opening_a_site_opens_it_once() {
        PercolationSystem grid = make(3);

        grid.open(1, 2);
        grid.open(1, 2);

        assertTrue(grid.isOpen(1, 2));
        assertFalse(grid.isOpen(2, 1));
        assertEquals(1, grid.numberOfOpenSites());
    }

    @Test
    void an_open_site_in_the_top_row_is_full() {
        PercolationSystem grid = from(
            "..#",
            "...",
            "...");

        assertTrue(grid.isFull(0, 2));
        assertFalse(grid.isFull(0, 1));
    }

    @Test
    void water_flows_down_and_sideways_but_not_diagonally() {
        PercolationSystem grid = from(
            "#...",
            "##..",
            ".#..",
            "..#.");

        assertTrue(grid.isFull(1, 0));
        assertTrue(grid.isFull(1, 1));
        assertTrue(grid.isFull(2, 1));
        assertFalse(grid.isFull(3, 2), "diagonal neighbours are not connected");
        assertFalse(grid.percolates());
    }

    @Test
    void water_can_wind_back_up_on_its_way_down() {
        PercolationSystem grid = from(
            "#.###",
            "#.#.#",
            "###.#",
            "....#",
            "....#");

        assertTrue(grid.isFull(1, 2), "reached by going down, across and back up");
        assertTrue(grid.percolates());
    }

    @Test
    void an_open_site_cut_off_from_the_top_is_not_full() {
        PercolationSystem grid = from(
            "...",
            ".#.",
            "...");

        assertTrue(grid.isOpen(1, 1));
        assertFalse(grid.isFull(1, 1));
    }

    @Test
    void the_system_percolates_when_a_full_site_reaches_the_bottom() {
        PercolationSystem grid = from(
            ".#.",
            ".#.",
            "...");
        assertFalse(grid.percolates());

        grid.open(2, 1);

        assertTrue(grid.percolates());
        assertTrue(grid.isFull(2, 1));
    }

    @Test
    void a_one_by_one_grid_percolates_once_its_site_is_open() {
        PercolationSystem grid = make(1);
        assertFalse(grid.percolates());

        grid.open(0, 0);

        assertTrue(grid.isFull(0, 0));
        assertTrue(grid.percolates());
    }

    @Test
    void a_site_touching_the_bottom_is_not_full_just_because_the_system_percolates() {
        // Backwash: the system percolates down the left column. The site at the
        // bottom right touches the bottom row too, but no water can reach it.
        PercolationSystem grid = from(
            "#..",
            "#..",
            "#.#");

        assertTrue(grid.percolates());
        assertTrue(grid.isOpen(2, 2));
        assertFalse(grid.isFull(2, 2));
    }

    @Test
    void every_open_site_is_counted() {
        PercolationSystem grid = from(
            "#.#",
            ".##",
            "#..");

        assertEquals(5, grid.numberOfOpenSites());
    }

    @Test
    void a_site_off_the_grid_is_refused() {
        PercolationSystem grid = make(3);

        assertThrows(IllegalArgumentException.class, () -> grid.open(3, 0));
        assertThrows(IllegalArgumentException.class, () -> grid.open(0, -1));
        assertThrows(IllegalArgumentException.class, () -> grid.isOpen(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> grid.isFull(0, 3));
    }

    @Test
    void a_grid_with_no_rows_is_refused() {
        assertThrows(IllegalArgumentException.class, () -> make(0));
        assertThrows(IllegalArgumentException.class, () -> make(-4));
    }
}
