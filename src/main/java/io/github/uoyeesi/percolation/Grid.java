package io.github.uoyeesi.percolation;

/** What both versions share: the size, which sites are open, and the checks on a row and column. */
abstract class Grid implements PercolationSystem {

    protected final int n;
    protected final boolean[] open;
    private int openCount;

    protected Grid(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("A grid needs at least one row: " + n);
        }
        this.n = n;
        this.open = new boolean[n * n];
    }

    @Override
    public final int size() {
        return n;
    }

    @Override
    public final void open(int row, int col) {
        int site = index(row, col);
        if (open[site]) {
            return;
        }
        open[site] = true;
        openCount++;
        opened(row, col);
    }

    /** Called once for each site, the first time it is opened. */
    protected abstract void opened(int row, int col);

    @Override
    public final boolean isOpen(int row, int col) {
        return open[index(row, col)];
    }

    @Override
    public final int numberOfOpenSites() {
        return openCount;
    }

    /** The site's place in a one-dimensional array, after checking that it is on the grid. */
    protected final int index(int row, int col) {
        if (row < 0 || row >= n || col < 0 || col >= n) {
            throw new IllegalArgumentException(
                "No site at row " + row + ", column " + col + ": rows and columns run from 0 to " + (n - 1) + ".");
        }
        return row * n + col;
    }
}
