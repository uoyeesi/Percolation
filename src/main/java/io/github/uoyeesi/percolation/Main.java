package io.github.uoyeesi.percolation;

import java.io.PrintStream;
import java.util.Locale;

/**
 * Runs the experiment from the command line.
 *
 * <pre>
 *   java -jar target/percolation.jar [n] [trials] [--seed S] [--compare]
 * </pre>
 *
 * With {@code --compare}, it runs the same trials on both versions and shows how
 * long each took. They always find the same thresholds.
 */
public final class Main {

    static final String USAGE = """
        Usage: java -jar percolation.jar [n] [trials] [--seed S] [--compare]

          n          rows and columns of the grid (default 200)
          trials     how many grids to fill (default 100, at least 2)
          --seed S   the starting point for the random order (default: a new one each run)
          --compare  also run the plain array version, and compare the times
        """;

    private Main() {
    }

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    /** Does the work of {@link #main}, and returns the exit code: 0 on success, 2 for a mistake in the arguments. */
    static int run(String[] args, PrintStream out, PrintStream err) {
        int n = 200;
        int trials = 100;
        long seed = System.nanoTime();
        boolean compare = false;
        int numbersSeen = 0;

        try {
            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                if (arg.equals("--compare")) {
                    compare = true;
                } else if (arg.equals("--seed")) {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("--seed needs a number after it.");
                    }
                    seed = Long.parseLong(args[++i]);
                } else if (arg.equals("--help") || arg.equals("-h")) {
                    out.print(USAGE);
                    return 0;
                } else if (numbersSeen == 0) {
                    n = Integer.parseInt(arg);
                    numbersSeen++;
                } else if (numbersSeen == 1) {
                    trials = Integer.parseInt(arg);
                    numbersSeen++;
                } else {
                    throw new IllegalArgumentException("Unexpected argument: " + arg);
                }
            }
            if (n <= 0) {
                throw new IllegalArgumentException("n must be at least 1.");
            }
            if (trials < 2) {
                throw new IllegalArgumentException("trials must be at least 2.");
            }
        } catch (NumberFormatException e) {
            err.println("That is not a whole number: " + e.getMessage().replaceFirst("^For input string: ", ""));
            err.print(USAGE);
            return 2;
        } catch (IllegalArgumentException e) {
            err.println(e.getMessage());
            err.print(USAGE);
            return 2;
        }

        out.printf(Locale.ROOT, "%d by %d grid, %d trials, seed %d%n", n, n, trials, seed);

        long started = System.nanoTime();
        PercolationStats stats = new PercolationStats(n, trials, seed, UnionFindPercolation::new);
        double unionFindSeconds = (System.nanoTime() - started) / 1e9;

        out.println();
        out.printf(Locale.ROOT, "mean                    = %.6f%n", stats.mean());
        out.printf(Locale.ROOT, "standard deviation      = %.6f%n", stats.stddev());
        out.printf(Locale.ROOT, "95%% confidence interval = [%.6f, %.6f]%n", stats.confidenceLow(), stats.confidenceHigh());
        out.println();
        out.printf(Locale.ROOT, "union-find version      %8.3f s%n", unionFindSeconds);

        if (compare) {
            started = System.nanoTime();
            PercolationStats plain = new PercolationStats(n, trials, seed, ArrayPercolation::new);
            double arraySeconds = (System.nanoTime() - started) / 1e9;
            out.printf(Locale.ROOT, "plain array version     %8.3f s%n", arraySeconds);
            boolean same = java.util.Arrays.equals(stats.thresholds(), plain.thresholds());
            out.println(same
                ? "Both versions found the same threshold in every trial."
                : "The two versions disagree. That is a bug: please report it.");
            if (!same) {
                return 1;
            }
        }
        return 0;
    }
}
