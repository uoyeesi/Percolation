package io.github.uoyeesi.percolation;

/**
 * Weighted quick-union with path halving.
 *
 * <p>Each element points to a parent, and the root of a tree names its set.
 * Two ideas keep the trees shallow, so every operation is close to constant time:
 * the smaller tree is always hung under the larger one, and each lookup halves the
 * path it walks by pointing every other element at its grandparent.
 */
public final class UnionFind {

    private final int[] parent;
    private final int[] size;
    private int count;

    /** Makes {@code n} elements, numbered 0 to n - 1, each in a set of its own. */
    public UnionFind(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("The number of elements cannot be negative: " + n);
        }
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        count = n;
    }

    /** The number of separate sets. */
    public int count() {
        return count;
    }

    /** The element that names the set {@code p} belongs to. */
    public int find(int p) {
        check(p);
        while (p != parent[p]) {
            parent[p] = parent[parent[p]];
            p = parent[p];
        }
        return p;
    }

    /** True when {@code p} and {@code q} are in the same set. */
    public boolean connected(int p, int q) {
        return find(p) == find(q);
    }

    /** Joins the sets of {@code p} and {@code q}. Joining a set to itself changes nothing. */
    public void union(int p, int q) {
        int rootP = find(p);
        int rootQ = find(q);
        if (rootP == rootQ) {
            return;
        }
        if (size[rootP] < size[rootQ]) {
            parent[rootP] = rootQ;
            size[rootQ] += size[rootP];
        } else {
            parent[rootQ] = rootP;
            size[rootP] += size[rootQ];
        }
        count--;
    }

    private void check(int p) {
        if (p < 0 || p >= parent.length) {
            throw new IllegalArgumentException("No element " + p + ": elements run from 0 to " + (parent.length - 1) + ".");
        }
    }
}
