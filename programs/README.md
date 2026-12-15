# Programs

Each folder holds one problem's programs, one folder per language. Apart from
Croft's, they come from the [Benchmarks Game](https://benchmarksgame-team.pages.debian.net/benchmarksgame/)
(Revised BSD licence, see `LICENSE-BENCHMARKS-GAME`), changed as the table
below says.

## How the programs are kept the same

The Benchmarks Game lets each language use whatever approach is fastest for
it, so its programs for one problem differ in algorithm and shape: one works
on eight points at a time, another on one; one works out every pair's gap
into arrays first, another works through the pairs; one picks a letter by
counting, another by stopping at the first match. Those differences can
matter more than the language does. Here, each problem has one **reference
shape**, and every language's program follows it (the rules are in
[../README.md](../README.md#the-rules)).

The reference is the fastest approach that every language can write plainly,
with ordinary arrays and loops, no intrinsics, no `unsafe` tricks and no
threads, taken from an existing Benchmarks Game program. Where it wasn't clear
which shape is fastest, we timed a few languages both ways: CPU seconds at the
timed size, a few runs each, alternating. Those numbers are rough (a busy
Apple M1, not the suite's runs), but the gaps are much bigger than the noise.

Programs that didn't follow the reference were changed to follow it, as
little as possible and as their language would write it. Each keeps its
authors' credits, and a `croftlang/benchmarks` comment says what changed.

### fannkuch-redux

**Reference: the Java #3 program (Oleg Mazurov), as one sequence.** Its
`nextPermutation` steps through all n! permutations in order, swapping the
front two and rotating whenever a count passes its place. Its `countFlips`
copies a permutation only when `p[p[0]]` isn't 0 (otherwise it takes one
flip), and counts flips until the next one would bring 0 to the front,
swapping the items between the ends and putting the front item in its place.
With one thread there's nothing to share out, so the permutations aren't cut
into chunks.

The other shape in use reversed the whole front until 0 came to the top. In C,
with the same permutations, reversing took 2.2 to 2.4 s at n = 11, Mazurov's
flip counting 1.8 s, and his permutations as well 1.6 s. Python at n = 9 went
from 0.52 to 0.43 s, and JavaScript stayed the same (2.4 s both ways).

### fasta

**Reference: the C #5 program (Jeremy Zerfas), with doubles.** Each line of up
to 60 letters is filled in a line buffer and written with its line feed. A
random letter is picked by counting the cumulative chances at or below the
random number, which gives the same letter as stopping at the first chance
above it. The random number is `seed / IM` as a double and the cumulative
chances are doubles, as in the Go #1 program and the Benchmarks Game's
description. The repeated sequence is copied a line at a time from ALU with
its first 60 letters added to the end, as both C #5 and Go #1 do.

Counting against stopping at the first chance above the number, at the timed
size, CPU seconds:

| Language | Counting | First above |
|---|--:|--:|
| C | 0.97 | 2.8 |
| Java | 1.74 | 3.6 |
| Go | 3.9 | 3.5 |
| JavaScript | 4.9 | 3.9 |
| Python (n = 1,000,000) | 1.68 | 1.38 |

Clang compiles the count without branches, and going by its times so does
Java's JIT, so it's far faster there. Counting is the reference because it's
faster for most of the languages: C, C++, Rust and Croft (whose C clang
compiles) share clang's LLVM back end, and Scala shares Java's JIT. Go,
JavaScript, Python, PHP and Ada pay for it. Ada's program went from 2.6 to
4.3 s with GNAT's default checks on (2.2 s with `-gnatp`), and Python's from
26 to 41 s, since it no longer finds the letter with `bisect`.

The C program's floats, with the chances multiplied by IM so that the random
number needn't be divided, were a trick of its own, so it now uses doubles
like the rest.

### mandelbrot

**Reference: the Rust #1 program (Matt Watson, TeXitoi), eight points at a
time.** The eight points of a byte are held in arrays of eight, start at
z = c, and take each step together: every step sets the bit of each point
whose |z|² passes 4, and the byte stops after 50 steps or once all eight
have escaped. The width has to be a multiple of 8, as Rust #1 requires.

One point at a time, as most programs did, against eight at a time, at the
timed size, CPU seconds (one at a time from the last full run, eight at a time
from quick runs):

| Language | One at a time | Eight at a time |
|---|--:|--:|
| C | 0.89 | 0.27 |
| C++ | 0.31 (eight, skipping escaped points) | 0.26 |
| Ada | 0.89 | 0.38 |
| Croft | 0.90 | 0.31 |
| Java | 0.95 | 0.63 |
| Scala | 0.96 | 0.66 |
| JavaScript | 0.99 | 0.73 |
| Go | 0.88 | 0.88 |
| PHP | 6.8 | 9.2 |
| Python | 24 | 43 |

Clang turns the eight points' arithmetic into two-lane vector instructions by
itself (48 `.2d` instructions in the C program, 50 in Croft's). Eight at a
time is faster for seven languages, the same for Go, and slower for PHP and
Python, which pay for the steps that points already escaped still take.

### nbody

**Reference: the C program (Christoph Bauer), working through the pairs.**
One array of the five bodies, each a record of position, velocity and mass.
Each step works through the ten pairs one at a time, working out the gap,
`mag = dt / (d² × √d²)` and both bodies' new velocities, then moves every
body. The number of bodies is a constant.

The other shape in use, the Rust #3 program's, works out every pair's gap and
magnitude into arrays first. Pairs against arrays at the timed size, CPU
seconds:

| Language | Pairs | Arrays first |
|---|--:|--:|
| C | 0.57 | 0.57 |
| Croft (at `-O3`) | 0.54 | 0.87 |
| Go | 1.02 | 1.24 |
| Rust | 0.83 | 0.54 |

Arrays first only helps Rust, so the reference works through the pairs.
Rust's program went from 0.55 to 0.84 s with it, Go's (which also stops
adding body i's changes up in local variables) from 0.84 to 1.0 s, and
Python's from 71 to 86 s. The
C and C++ programs' functions are `static`, which lets clang inline `advance`
into the loop in `main`, where it can see there are five bodies; without
that, C took 1.17 s and C++ 1.1 s.

### spectral-norm

**Reference: the Go #1 program (chaishushan), dividing.** A(i, j) gives the
denominator `(i + j)(i + j + 1) / 2 + i + 1`, and each row's sum, kept in a
local variable and stored once, adds `u[j] / A(i, j)`. There are ten rounds
of multiplying by A and then by A's transpose, through a temporary vector.

Most programs multiplied by `1.0 / denominator` instead, and some added to the
result array in place. Dividing took 0.62 s in C against 0.83 s multiplying,
and about the same in Java (0.73 s and 0.71 s), so dividing is the reference.

## Where each program comes from and what changed

The Benchmarks Game has no Scala programs any more, so the Scala programs are
our own translations of the Java ones, with the same algorithm, data
structures and output.

| Problem | Language | Source | Changes |
|---|---|---|---|
| fannkuch-redux | C | Benchmarks Game C gcc #3 | Rewritten to the reference; was Tompkins-Paige permutations with a flip loop of its own. |
| fannkuch-redux | C++ | Benchmarks Game C++ g++ #3 | Rewritten to the reference, with `int` items; was its own rotations, `std::reverse` until 1 was in front, and `unsigned char` items. |
| fannkuch-redux | Rust | Benchmarks Game Rust #2 | Rewritten to the reference; was four chunks (on four threads in the original), each started from its index, reversing slices until 1 was in front. |
| fannkuch-redux | Go | Benchmarks Game Go #8 | Rewritten to the reference; was Rex Kerr's rotations, reversing until 0 was in front. |
| fannkuch-redux | Java | Benchmarks Game Java #3 | One chunk instead of 150, so its one worker thread goes through the permutations as one sequence. |
| fannkuch-redux | Scala | Our translation of Java #3 | One chunk instead of 150, as in Java. |
| fannkuch-redux | Ada | Benchmarks Game Ada 2012 GNAT #3 | `Multitasking_Desired` is `False` and `No_of_Tasks` is 1, both the program's own switches. `Count_of_Flips` copies only when `Perm(Perm(0))` isn't 0 and stops one flip early, as Java's does, with a plain swap loop; it always copied, counted every flip and swapped in a loop with an exit. |
| fannkuch-redux | JavaScript | Benchmarks Game Node.js #8 | Rewritten to the reference; was Rex Kerr's rotations, reversing until 0 was in front. |
| fannkuch-redux | Python | Benchmarks Game Python 3 #6 | Rewritten to the reference, swapping a pair at a time; was Mike Pall's permutations by swaps, reversing with slices. |
| fannkuch-redux | PHP | Benchmarks Game PHP #2 | Rewritten to the reference; was Mike Pall's permutations by swaps. |
| fasta | C | Benchmarks Game C gcc #5 | Doubles, with the random number `seed / IM`, where it had floats and the chances multiplied by IM. |
| fasta | C++ | Benchmarks Game C++ g++ #2 | Doubles, with the random number `last / IM`, where it had floats and multiplied by `1.0f / IM`; the repeat is copied a line at a time from the extended ALU, where it took a letter at a time. |
| fasta | Rust | Benchmarks Game Rust #3 | Rewritten to the reference, a line at a time; was integer thresholds checked until the first above the seed, ALU cycled a letter at a time, and blocks of 1024 lines. |
| fasta | Go | Benchmarks Game Go #1 | Counts the chances at or below the number, where it stopped at the first above. |
| fasta | Java | Benchmarks Game Java #4 | Doubles, the random number `last / IM`, counting, and the repeat copied a line at a time from the extended ALU; was floats, `* (1.0f / IM)`, the first chance above, and a letter at a time. |
| fasta | Scala | Our translation of Java #4 | As in Java. |
| fasta | Ada | Benchmarks Game Ada 2012 GNAT #5 | Counts over the set's own letters, where it stopped at the first chance above in a table of 15 for either set; divides by IM, where it multiplied by `1.0 / IM`. Opens `/dev/stdout` with `Create` instead of `Open`, which macOS refuses unless the output is a pipe. |
| fasta | JavaScript | Benchmarks Game Node.js #8 | Rewritten to the reference: counting, the repeat a line at a time from the extended ALU, and lines into a 64 KB buffer; was taking chances away until below 0, lines built as strings a letter at a time, and a `process.stdout.write` for each line. |
| fasta | Python | Benchmarks Game Python 3 #3 | Counts, where it used `bisect`; an `int` seed, where it was a float; the repeat a line at a time from the extended ALU, where it sliced three copies of ALU. |
| fasta | PHP | Benchmarks Game PHP #3 | Works out each random number as its letter is picked, and counts, where it worked out a line's numbers into an array first and stopped at the first chance above; the repeat a line at a time from the extended ALU, where it copied in one or two parts. |
| mandelbrot | C | Benchmarks Game C gcc #8 | Rewritten to eight points at a time; was one point at a time. |
| mandelbrot | C++ | Benchmarks Game C++ g++ #5 | Every point takes every step, where it skipped the points that had escaped. |
| mandelbrot | Rust | Benchmarks Game Rust #1 | One row after another, with each point's c worked out where it's used, through a `BufWriter`; was 20 blocks of rows (on 20 threads in the original) from x and y values worked out beforehand. |
| mandelbrot | Go | Benchmarks Game Go #8 | Rewritten to eight points at a time; was one point at a time. |
| mandelbrot | Java | Benchmarks Game Java #1 | Eight points at a time, where it worked out one at a time. |
| mandelbrot | Scala | Our translation of Java #1 | Eight points at a time, as in Java. |
| mandelbrot | Ada | Benchmarks Game Ada 2012 GNAT #2 | Eight points at a time, where it worked out one at a time. |
| mandelbrot | JavaScript | Benchmarks Game Node.js #2 | Eight points at a time, where it worked out one at a time; the image is written at the end, where it wrote a row at a time. |
| mandelbrot | Python | Benchmarks Game Python 3 #3 | Eight points at a time with floats, where it worked out one at a time with complex numbers and `abs(z) >= 2`; a row at a time to the buffered output, where it wrote a byte at a time. |
| mandelbrot | PHP | Benchmarks Game PHP #1 | Eight points at a time, where it worked out one at a time. |
| nbody | C | Benchmarks Game C gcc #6 | `advance`, `energy` and `offset_momentum` are `static`. |
| nbody | C++ | Benchmarks Game C++ g++ #9 | Plain loops, where it unrolled them with a `static_for` template; no padding in `Body`, which it aligned to 32 bytes; its functions are `static`. |
| nbody | Rust | Benchmarks Game Rust #3 | Rewritten to the reference; was every pair's gap and magnitude worked out into arrays first, with `Vec3D` operators. |
| nbody | Go | Benchmarks Game Go #3 | One array of bodies, changing both velocities in place; was positions and momenta in two arrays, with body i's velocity changes added up in local variables. |
| nbody | Java | Benchmarks Game Java #4 | |
| nbody | Scala | Our translation of Java #4 | |
| nbody | Ada | Benchmarks Game Ada 2012 GNAT #3 | One array of body records; was positions and velocities in two arrays by body and axis, and masses in a third. |
| nbody | JavaScript | Benchmarks Game Node.js #6 | Body i's velocity changes in place for each pair, where it added the changes up in local variables. |
| nbody | Python | Benchmarks Game Python 3 #1 | Pairs by index, `dt / (d2 * sqrt(d2))`, and each body's kinetic energy before its pairs' potential energy; was a list of pairs made beforehand, `d2 ** -1.5`, and all the potential energy before the kinetic. |
| nbody | PHP | Benchmarks Game PHP #3 | Pairs by index and `dt / (d2 * sqrt(d2))`; was a list of pairs of references made beforehand, and `0.01 / dist³`. |
| spectral-norm | C | Benchmarks Game C gcc #8 | Divides, with each row's sum in a local; was `1.0 / denominator` times the term, added to the result in place. |
| spectral-norm | C++ | Benchmarks Game C++ g++ #1 | Divides, with each row's sum in a local; was `1.0 / denominator` times the term, added in place, zeroing `u` between rounds. |
| spectral-norm | Rust | hanabi1224's [Programming Language Benchmarks](https://github.com/hanabi1224/Programming-Language-Benchmarks) `2.rs` (MIT licence, see `LICENSE-PROGRAMMING-LANGUAGE-BENCHMARKS`) | Taken whole, since every Benchmarks Game Rust program for it uses several threads. |
| spectral-norm | Go | Benchmarks Game Go #1 | |
| spectral-norm | Java | Benchmarks Game Java #1 | Divides, with each row's sum in a local; was `1.0 / denominator` times the term, added in place. |
| spectral-norm | Scala | Our translation of Java #1 | As in Java. |
| spectral-norm | Ada | Benchmarks Game Ada 2012 GNAT #1 | Divides, with each row's sum in a local; was `1.0 / denominator` times the term, added in place. |
| spectral-norm | JavaScript | Benchmarks Game Node.js #1 | Divides, where it multiplied by `1 / denominator`. |
| spectral-norm | Python | Benchmarks Game Python 3 #6 | Divides, adding up each row in a plain loop; was `1.0 / denominator` times the term, in a list added up by `sum()`, which since Python 3.12 adds floats with compensated summation. |
| spectral-norm | PHP | Benchmarks Game PHP #2 | Divides, where it multiplied by `1.0 / denominator`. |

## Croft

Croft's programs are written for this suite, in the `croft` folder of each
problem, the way a Croft user would write them. They follow each problem's
reference shape and print the same output. They're timed as `croft run`
builds them, with every runtime check on.

| Problem | Changes |
|---|---|
| fannkuch-redux | Rewritten to the reference; was its own rotations, reversing until 0 was at the top. |
| fasta | The chances and the random number are unscaled, `last / IM`, where the chances were multiplied by IM. It already counted, as the reference does. |
| mandelbrot | Rewritten to eight points at a time; was one point at a time. |
| nbody | None: it already worked through the pairs. |
| spectral-norm | Divides, where it multiplied by `1.0 / denominator`. |

**Pending: `optimise = "speed"`.** croft 0.9.1 builds its C at `-O2`. A
coming release adds `optimise = "speed"` to croft.toml, which builds at `-O3`,
the level the C, C++ and Ada programs build at, and Croft's programs will
build with it once it's released. croft 0.9.1 doesn't know the setting and
stops with ``error: unknown field `optimise` `` when it's there, so the
croft.toml files don't have it yet. It's the one change still to make.

They need `croft` 0.9.1 or newer, for `sqrt`, `to_float`, format codes,
exponent literals, `List.set` and `Console.write_bytes`.
