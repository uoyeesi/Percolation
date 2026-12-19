package io.github.uoyeesi.percolation;

import java.util.ArrayDeque;

/**
 * The plain version: it keeps only which sites are open, and answers every
 * question by searching the grid from the top row.
 *
 * <p>That makes it easy to check by eye, and slow: each answer looks at every
 * open site once, so a trial on an n-by-n grid takes time in proportion to n to
 * the fourth power. It is here as a reference the union-find version is tested
 * against, and to show what union-find saves.
 */
public final class ArrayPercolation extends Grid {

    public ArrayPercolation(int n) {
        super(n);
    }

    @Override
    protected void opened(int row, int col) {
        // Nothing to keep up to date: every question searches afresh.
    }

    @Override
    public boolean isFull(int row, int col) {
        return fullSites()[index(row, col)];
    }

    @Override
    public boolean percolates() {
        boolean[] full = fullSites();
        for (int col = 0; col < n; col++) {
            if (full[(n - 1) * n + col]) {
                return true;
            }
        }
        return false;
    }

    // Every site water can reach: a breadth-first search from the open sites of the top row.
    private boolean[] fullSites() {
        boolean[] full = new boolean[n * n];
        ArrayDeque<Integer> waiting = new ArrayDeque<>();
        for (int col = 0; col < n; col++) {
            if (open[col]) {
                full[col] = true;
                waiting.add(col);
            }
        }
        while (!waiting.isEmpty()) {
            int site = waiting.poll();
            int row = site / n;
            int col = site % n;
            visit(row - 1, col, full, waiting);
            visit(row + 1, col, full, waiting);
            visit(row, col - 1, full, waiting);
            visit(row, col + 1, full, waiting);
        }
        return full;
    }

    private void visit(int row, int col, boolean[] full, ArrayDeque<Integer> waiting) {
        if (row < 0 || row >= n || col < 0 || col >= n) {
            return;
        }
        int site = row * n + col;
        if (open[site] && !full[site]) {
            full[site] = true;
            waiting.add(site);
        }
    }
}
