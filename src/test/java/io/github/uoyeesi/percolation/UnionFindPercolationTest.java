package io.github.uoyeesi.percolation;

/** The union-find version, held to the rules in {@link PercolationContract}. */
class UnionFindPercolationTest extends PercolationContract {

    @Override
    PercolationSystem make(int n) {
        return new UnionFindPercolation(n);
    }
}
