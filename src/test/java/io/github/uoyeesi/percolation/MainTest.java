package io.github.uoyeesi.percolation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class MainTest {

    private final ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

    private int run(String... args) {
        return Main.run(args, new PrintStream(outBytes, true, StandardCharsets.UTF_8), new PrintStream(errBytes, true, StandardCharsets.UTF_8));
    }

    private String out() {
        return outBytes.toString(StandardCharsets.UTF_8);
    }

    private String err() {
        return errBytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void it_prints_the_estimate() {
        int code = run("20", "30", "--seed", "1");

        assertEquals(0, code);
        assertTrue(out().startsWith("20 by 20 grid, 30 trials, seed 1"), out());
        assertTrue(out().contains("mean                    = 0."), out());
        assertTrue(out().contains("95% confidence interval = [0."), out());
        assertEquals("", err());
    }

    @Test
    void the_same_seed_prints_the_same_numbers() {
        run("20", "30", "--seed", "1");
        String first = out().lines().filter(line -> line.startsWith("mean")).findFirst().orElseThrow();
        outBytes.reset();

        run("--seed", "1", "20", "30");

        assertTrue(out().contains(first), out());
    }

    @Test
    void compare_runs_both_versions_and_finds_them_in_agreement() {
        int code = run("12", "10", "--seed", "3", "--compare");

        assertEquals(0, code);
        assertTrue(out().contains("plain array version"), out());
        assertTrue(out().contains("Both versions found the same threshold in every trial."), out());
    }

    @Test
    void a_mistake_in_the_arguments_is_explained() {
        assertEquals(2, run("twenty"));
        assertTrue(err().contains("That is not a whole number: \"twenty\""), err());
        assertTrue(err().contains("Usage:"), err());

        errBytes.reset();
        assertEquals(2, run("10", "1"));
        assertTrue(err().startsWith("trials must be at least 2."), err());

        errBytes.reset();
        assertEquals(2, run("10", "5", "--seed"));
        assertTrue(err().startsWith("--seed needs a number after it."), err());

        errBytes.reset();
        assertEquals(2, run("10", "5", "6"));
        assertTrue(err().startsWith("Unexpected argument: 6"), err());
    }

    @Test
    void help_prints_the_usage() {
        assertEquals(0, run("--help"));
        assertTrue(out().startsWith("Usage:"), out());
    }
}
