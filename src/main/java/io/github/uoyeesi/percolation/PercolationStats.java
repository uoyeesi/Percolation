package io.github.uoyeesi.percolation;

import java.util.Arrays;
import java.util.SplittableRandom;
import java.util.function.IntFunction;

/**
 * A Monte Carlo estimate of the percolation threshold: the fraction of sites
 * that must be open, at random, before a system percolates.
 *
 * <p>One trial opens the sites of an empty grid in a random order and stops the
 * moment the system percolates. The fraction open at that moment is one sample.
 * Many trials give a mean, and a 95% confidence interval around it.
 *
 * <p>The random order comes from a seed, so the same seed always gives the same
 * samples, whichever version of the grid is used.
 */
public final class PercolationStats {

    /** How many standard errors either side of the mean a 95% confidence interval spans. */
    private static final double Z_95 = 1.96;

    private final double[] thresholds;
    private final double mean;
    private final double stddev;

    /**
     * Runs {@code trials} trials on n-by-n grids made by {@code makeGrid}.
     * At least two trials are needed, because one sample has no spread.
     */
    public PercolationStats(int n, int trials, long seed, IntFunction<PercolationSystem> makeGrid) {
        if (n <= 0) {
            throw new IllegalArgumentException("A grid needs at least one row: " + n);
        }
        if (trials < 2) {
            throw new IllegalArgumentException("Run at least two trials, so the spread can be measured: " + trials);
        }
        SplittableRandom random = new SplittableRandom(seed);
        thresholds = new double[trials];
        for (int t = 0; t < trials; t++) {
            thresholds[t] = trial(makeGrid.apply(n), random);
        }
        mean = Arrays.stream(thresholds).average().orElseThrow();
        double squares = 0;
        for (double x : thresholds) {
            squares += (x - mean) * (x - mean);
        }
        stddev = Math.sqrt(squares / (trials - 1));
    }

    /** Runs the trials on the union-find version. */
    public PercolationStats(int n, int trials, long seed) {
        this(n, trials, seed, UnionFindPercolation::new);
    }

    /** One trial: opens sites in random order until the system percolates, and returns the fraction open. */
    static double trial(PercolationSystem grid, SplittableRandom random) {
        int n = grid.size();
        int[] order = shuffledSites(n * n, random);
        int opened = 0;
        while (!grid.percolates()) {
            int site = order[opened++];
            grid.open(site / n, site % n);
        }
        return (double) opened / (n * n);
    }

    // Every site once, in random order: the Fisher-Yates shuffle.
    private static int[] shuffledSites(int count, SplittableRandom random) {
        int[] sites = new int[count];
        for (int i = 0; i < count; i++) {
            sites[i] = i;
        }
        for (int i = count - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int swap = sites[i];
            sites[i] = sites[j];
            sites[j] = swap;
        }
        return sites;
    }

    /** The sample from each trial, in the order they ran. */
    public double[] thresholds() {
        return thresholds.clone();
    }

    /** The mean of the samples: the estimate of the threshold. */
    public double mean() {
        return mean;
    }

    /** The sample standard deviation. */
    public double stddev() {
        return stddev;
    }

    /** The low end of the 95% confidence interval. */
    public double confidenceLow() {
        return mean - halfWidth();
    }

    /** The high end of the 95% confidence interval. */
    public double confidenceHigh() {
        return mean + halfWidth();
    }

    private double halfWidth() {
        return Z_95 * stddev / Math.sqrt(thresholds.length);
    }
}
