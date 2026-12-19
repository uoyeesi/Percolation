package io.github.uoyeesi.percolation;

/** The plain array version, held to the rules in {@link PercolationContract}. */
class ArrayPercolationTest extends PercolationContract {

    @Override
    PercolationSystem make(int n) {
        return new ArrayPercolation(n);
    }
}
