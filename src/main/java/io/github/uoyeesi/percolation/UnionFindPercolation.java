package io.github.uoyeesi.percolation;

/**
 * The fast version: it joins each newly opened site to its open neighbours with
 * union-find, so every question is answered in close to constant time.
 *
 * <p>Two extra sites stand in for the edges of the grid: one above the top row,
 * joined to every open site in it, and one below the bottom row. The system
 * percolates exactly when those two are connected, which is a single check.
 *
 * <p>The bottom site has a side effect. Once the system percolates, every open
 * site touching the bottom row is connected to the top through it, even one that
 * no water could reach. That is called backwash. So a second union-find, without
 * the bottom site, decides which sites are full.
 */
public final class UnionFindPercolation extends Grid {

    private final int top;
    private final int bottom;
    private final UnionFind connections;   // with the bottom site: does it percolate?
    private final UnionFind fromTheTop;    // without it: which sites are full?

    public UnionFindPercolation(int n) {
        super(n);
        top = n * n;
        bottom = n * n + 1;
        connections = new UnionFind(n * n + 2);
        fromTheTop = new UnionFind(n * n + 1);
    }

    @Override
    protected void opened(int row, int col) {
        int site = row * n + col;
        if (row == 0) {
            join(site, top);
        }
        if (row == n - 1) {
            connections.union(site, bottom);
        }
        joinIfOpen(site, row - 1, col);
        joinIfOpen(site, row + 1, col);
        joinIfOpen(site, row, col - 1);
        joinIfOpen(site, row, col + 1);
    }

    @Override
    public boolean isFull(int row, int col) {
        int site = index(row, col);
        return open[site] && fromTheTop.connected(site, top);
    }

    @Override
    public boolean percolates() {
        return connections.connected(top, bottom);
    }

    private void joinIfOpen(int site, int row, int col) {
        if (row >= 0 && row < n && col >= 0 && col < n && open[row * n + col]) {
            join(site, row * n + col);
        }
    }

    private void join(int p, int q) {
        connections.union(p, q);
        fromTheTop.union(p, q);
    }
}
