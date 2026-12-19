package io.github.uoyeesi.percolation;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PercolationStatsTest {

    @Test
    void the_estimate_lands_near_the_known_threshold() {
        // The threshold for a large square grid is about 0.5927.
        PercolationStats stats = new PercolationStats(100, 200, 42);

        assertEquals(0.5927, stats.mean(), 0.01);
        assertTrue(stats.confidenceLow() < stats.mean() && stats.mean() < stats.confidenceHigh());
        assertTrue(stats.confidenceLow() < 0.5927 + 0.01 && 0.5927 - 0.01 < stats.confidenceHigh());
    }

    @Test
    void every_sample_is_a_fraction_of_the_sites() {
        int n = 10;
        double[] samples = new PercolationStats(n, 50, 7).thresholds();

        assertEquals(50, samples.length);
        for (double sample : samples) {
            assertTrue(sample >= (double) n / (n * n), "at least one column must be open: " + sample);
            assertTrue(sample <= 1.0, "never more than every site: " + sample);
            assertEquals(0.0, sample * n * n - Math.round(sample * n * n), 1e-9);
        }
    }

    @Test
    void the_same_seed_gives_the_same_samples() {
        PercolationStats first = new PercolationStats(20, 30, 123);
        PercolationStats again = new PercolationStats(20, 30, 123);
        PercolationStats other = new PercolationStats(20, 30, 124);

        assertArrayEquals(first.thresholds(), again.thresholds(), 0.0);
        assertNotEquals(first.mean(), other.mean());
    }

    @Test
    void both_versions_find_the_same_threshold_in_every_trial() {
        PercolationStats fast = new PercolationStats(15, 40, 99, UnionFindPercolation::new);
        PercolationStats plain = new PercolationStats(15, 40, 99, ArrayPercolation::new);

        assertArrayEquals(plain.thresholds(), fast.thresholds(), 0.0);
    }

    @Test
    void more_trials_narrow_the_confidence_interval() {
        PercolationStats few = new PercolationStats(30, 20, 5);
        PercolationStats many = new PercolationStats(30, 500, 5);

        double fewWidth = few.confidenceHigh() - few.confidenceLow();
        double manyWidth = many.confidenceHigh() - many.confidenceLow();
        assertTrue(manyWidth < fewWidth, manyWidth + " should be narrower than " + fewWidth);
    }

    @Test
    void the_spread_is_the_sample_standard_deviation() {
        PercolationStats stats = new PercolationStats(8, 10, 3);
        double[] x = stats.thresholds();
        double mean = 0;
        for (double v : x) {
            mean += v / x.length;
        }
        double squares = 0;
        for (double v : x) {
            squares += (v - mean) * (v - mean);
        }

        assertEquals(mean, stats.mean(), 1e-12);
        assertEquals(Math.sqrt(squares / (x.length - 1)), stats.stddev(), 1e-12);
        assertEquals(stats.mean() - 1.96 * stats.stddev() / Math.sqrt(10), stats.confidenceLow(), 1e-12);
    }

    @Test
    void too_few_trials_or_no_grid_is_refused() {
        assertThrows(IllegalArgumentException.class, () -> new PercolationStats(10, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new PercolationStats(0, 10, 0));
    }

    @Test
    void the_samples_handed_out_cannot_change_the_results() {
        PercolationStats stats = new PercolationStats(10, 5, 1);
        double before = stats.thresholds()[0];

        stats.thresholds()[0] = -1;

        assertEquals(before, stats.thresholds()[0]);
    }
}
