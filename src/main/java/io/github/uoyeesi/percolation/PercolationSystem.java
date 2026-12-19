package io.github.uoyeesi.percolation;

/**
 * An n-by-n grid of sites, each blocked or open. Rows and columns are numbered
 * from 0, with row 0 at the top.
 *
 * <p>An open site is <em>full</em> when a chain of open neighbours, up, down, left
 * or right, connects it to an open site in the top row. The system
 * <em>percolates</em> when a full site reaches the bottom row.
 *
 * <p>Every site starts blocked, and sites are only ever opened, never closed.
 */
public interface PercolationSystem {

    /** The number of rows, which is also the number of columns. */
    int size();

    /** Opens a site. Opening a site that is already open changes nothing. */
    void open(int row, int col);

    /** True when the site is open. */
    boolean isOpen(int row, int col);

    /** True when the site is open and connected to the top row through open sites. */
    boolean isFull(int row, int col);

    /** How many sites are open. */
    int numberOfOpenSites();

    /** True when a full site reaches the bottom row. */
    boolean percolates();
}
