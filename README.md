# Percolation

[![Build and test](https://github.com/uoyeesi/Percolation/actions/workflows/ci.yml/badge.svg)](https://github.com/uoyeesi/Percolation/actions/workflows/ci.yml)

Pour water on the top of a grid of blocked sites and open them one at a time, at random. How many have to open before the water gets through to the bottom? This program finds out by running the experiment many times, in Java.

There is an interactive version on my website, where you can watch the grid fill: [Percolation](https://uoyeesi.github.io/projects/montecarlo/index.html).

## What it does

An n-by-n grid of sites starts with every site blocked. An open site is **full** when a chain of open neighbours, up, down, left or right, connects it to the top row. The system **percolates** when a full site reaches the bottom row.

One trial opens sites in a random order and stops the moment the system percolates. The fraction of sites open at that moment is one estimate of the **percolation threshold**. Many trials give a mean and a 95% confidence interval. For a large square grid, the answer settles near 0.5927.

```
> java -jar target/percolation.jar 200 100 --seed 2026
200 by 200 grid, 100 trials, seed 2026

mean                    = 0.593597
standard deviation      = 0.009121
95% confidence interval = [0.591809, 0.595384]

union-find version         0.452 s
```

## Run it

You need Java 21 or newer and Maven. On Windows, both install from the command line; open a new terminal afterwards so they are found:

```
winget install EclipseAdoptium.Temurin.21.JDK
winget install Apache.Maven
```

Then, from this folder:

```
mvn verify
java -jar target/percolation.jar 200 100
```

`mvn verify` compiles the code, runs the tests and builds `target/percolation.jar`. The program takes these arguments, all optional:

| Argument | What it does |
| --- | --- |
| `n` | Rows and columns of the grid. Default 200. |
| `trials` | How many grids to fill. Default 100, and at least 2. |
| `--seed S` | Where the random order starts. The same seed always gives the same numbers. |
| `--compare` | Also runs the plain array version on the same trials, and compares the times. |

## Two versions of the grid

`PercolationSystem` is the interface, and there are two ways to answer its questions.

**`ArrayPercolation`** keeps only which sites are open. To answer "is this site full?" or "does it percolate?", it searches the grid from the top row, every time. It is easy to check by reading it, and slow.

**`UnionFindPercolation`** joins each newly opened site to its open neighbours with weighted quick-union, so each question is answered in close to constant time.

They always give the same answers: the tests check that after every single open, on 240 random grids. And `--compare` shows what the faster one saves. With 10 trials at each size, on the computer these were run on:

| Grid | Union-find | Plain array | How much faster |
| --- | --- | --- | --- |
| 50 by 50 | 0.04 s | 0.13 s | 3 times |
| 100 by 100 | 0.06 s | 0.54 s | 9 times |
| 200 by 200 | 0.10 s | 2.94 s | 29 times |

Each doubling of the grid makes the plain version four to five times slower, and the gap keeps widening as the grid grows.

## Decisions worth pointing out

- **Two extra sites make percolation a single check.** One sits above the top row, joined to every open site in it, and one below the bottom row. The system percolates exactly when those two are connected.
- **A second union-find prevents backwash.** Once the system percolates, every open site touching the bottom row is connected to the top through the bottom site, even one no water could reach. So a second union-find, without the bottom site, decides which sites are full. A test draws exactly that case.
- **Weighted quick-union with path halving.** The smaller tree is always hung under the larger one, and each lookup points every other element at its grandparent. A chain of a million joins stays shallow, and a test checks that too.
- **The plain version is the reference.** It is kept, not thrown away, because it is simple enough to trust. The fast version is tested against it.
- **The randomness is seeded.** The same seed gives the same samples, whichever version runs them, so results can be repeated and the two versions compared trial by trial.
- **Rows and columns are numbered from 0**, as in the rest of Java, with row 0 at the top.
- **Mistakes in the arguments are explained,** with the exit code 2 and the usage, instead of a stack trace.

## Tests

```
mvn test
```

| Tests | What they check |
| --- | --- |
| `UnionFindTest` | Joining sets, counting them, and refusing elements that do not exist. |
| `PercolationContract` | The rules every grid must follow: what is open, full and percolating, backwash, and sites off the grid. It runs twice, once for each version, through `ArrayPercolationTest` and `UnionFindPercolationTest`. |
| `AgreementTest` | The two versions open the same random sites, and must agree about every site after every open, on grids from 1 by 1 to 12 by 12. |
| `PercolationStatsTest` | The estimate lands near 0.5927, the same seed repeats, both versions find the same thresholds, and the confidence interval narrows with more trials. |
| `MainTest` | What the program prints, and how it explains a mistake. |

The build treats every compiler warning as an error. The same build runs on every push, in GitHub Actions.

## How it is put together

| File | What it is for |
| --- | --- |
| `UnionFind.java` | Weighted quick-union with path halving. |
| `PercolationSystem.java` | The questions a grid answers. |
| `Grid.java` | What both versions share: the size, which sites are open, and the checks on a row and column. |
| `ArrayPercolation.java` | The plain version, which searches from the top. |
| `UnionFindPercolation.java` | The fast version, with the two extra sites and the guard against backwash. |
| `PercolationStats.java` | The trials, and the mean, spread and confidence interval. |
| `Main.java` | The command line. |

## Limits

- The grid is square. A rectangle would need a second size, and the threshold for it differs.
- Neighbours are up, down, left and right only. Diagonal connections would give a different problem, with a different threshold.
- The confidence interval assumes the samples are roughly normal, which holds well for 30 or more trials. With fewer, read it as a rough guide.
- The plain version gets slow quickly. Keep `--compare` to grids of a few hundred rows or fewer.

## Licence

MIT. See [LICENSE](LICENSE).
