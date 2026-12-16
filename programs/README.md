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

### k-nucleotide

**Reference: the C program (Jeremy Zerfas), on one thread.** The program
reads fasta's output on stdin a line at a time, skips to sequence THREE and
keeps its letters as codes from 0 to 3, worked out once as each line is read:
`(letter >> 1) & 3`, which gives A 0, C 1, T 2 and G 3 for upper or lower
case. Then, for each length in the order they're printed (1, 2, 3, 4, 6, 12
and 18), it counts every run of that many letters in a new map from the
language's standard library, or khash for C, which has none: the key is a
64-bit integer, two bits a letter, moved on a letter at a time
(`key = (key << 2 | code) & mask`), and each run adds one to its key's
count. Runs of 1 and 2 letters are sorted by count, the most first, and then
by key, and printed with their share of all the runs (as a double, to three
places); the five given runs print their counts.

Its shape is the one the fast programs share (C, C++ #2, Rust #7, Go #7, Java
#1), without their threads. The C program is the reference because it's the
fastest that needs nothing but a map: C++ #2 needs GNU's `__gnu_pbds`, which
clang's libc++ doesn't have, and the Rust programs need crates (hashbrown,
FxHash, thread pools).

What each map is, and how it adds one, is left to the language, since the
problem is a test of its standard map:

- **The map's own hash.** Where a map has a hash of its own, the program
  uses it. Go, JavaScript, Python, PHP, Croft and Java (for a `Long` key)
  can't choose one, so the C program uses khash's own hash for 64-bit keys
  rather than its simpler `key ^ key >> 7` (4.4 to 4.6 s with that, 4.9 to
  5.2 s without), and Rust uses `HashMap`'s default SipHash. Ada's
  `Hashed_Maps` has none, so its hash is the key itself, as C++'s
  `std::hash` and Python's are.
- **One update for each run, where the map has one**: khash's `kh_put`, C++'s
  `operator[]`, Rust's `entry`, Go's `counts[key]++`, PHP's reference to the
  element, Ada's `Insert` giving a cursor, and Croft's `set` of a `get`, which
  croft 0.11 does with one lookup. Java's and Scala's `HashMap` can't change
  a boxed `Integer` where it is, so the count is a small mutable object kept
  in the map, as Java #4 does with its `Value` and Node.js #3 with its
  `RefNum`; JavaScript keeps Node.js #3's `RefNum`. Python's `defaultdict`
  adds with `counts[key] += 1`, a get and a set.
- **Growing, not presized.** Every map starts empty and grows as it fills,
  as the Benchmarks Game asks, except Croft's, whose room is fixed by its
  `Length` (see [Croft](#croft) below). The sequence grows too, doubling
  from 1 MB in C, Java, Scala, Ada and JavaScript, by the language's own growth in C++
  (`std::vector`), Rust (`Vec`) and Python (`bytearray`), in PHP's output
  buffer, and in Go from room for as many lines as it read before THREE.
  Peak memory (RSS) counts only the pages a program has touched, so an array
  copied as it doubles, or copied once more at the end (Java's, Python's and
  PHP's coded copy), shows in it, and room reserved but never written doesn't.

The choices measured, CPU seconds, on a busy Apple M1:

| Choice | Times |
|---|---|
| Integer keys against the run's letters as the key: Python, fasta 2,500,000 | 7.6 s against 11.0 s |
| Coding letters once as they're read against in each count: C | 4.88 s against 4.89 s |
| Java: a `Count` object in the map against `merge(key, 1, Integer::sum)` | 6.9 s against 15.6 s |
| Python, fasta 2,500,000: `defaultdict` `+= 1`, `get` and set, a list as the count | 7.7 s, 7.6 s, 10.8 s |

Two languages pay for their defaults, and ship them: Rust's SipHash took
7.0 s where an Fx-style hasher of its own took 1.8 s, and Ada's container
checks took 3.9 s at fasta 2,500,000 where `-gnatp` took 0.73 s. Neither
of those faster versions is what the suite times.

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
| k-nucleotide | C | Benchmarks Game C gcc #1 | One thread, without the OpenMP sections, counting in the order the results are printed; khash's own hash for 64-bit keys, where it had its own; letters coded as `(letter >> 1) & 3`, where a table of the lowest three bits gave A 0, C 1, G 2 and T 3; shares in doubles, where they were floats. `khash.h` (klib, MIT licence, in its header) comes with it, included as `"khash.h"`. |
| k-nucleotide | C++ | Benchmarks Game C++ g++ #2 | One thread, one key moved on through the whole sequence, where four threads each counted every fourth run into a table of their own; `std::unordered_map`, where it was `__gnu_pbds::cc_hash_table`; every key a `uint64_t`, where it was a `uint32_t` up to 16 letters; the shares sorted in a vector by count and then key, where a `std::map` keyed by count kept only one run of each count. |
| k-nucleotide | Rust | Benchmarks Game Rust #7 | One thread, where a tokio thread pool counted each length; the standard `HashMap` with its default hasher, where it was hashbrown's; every key a `u64`, where it took `u8` to `u64` by length; sorted with the standard library, ties by key from the smallest, where itertools sorted ties from the largest; shares as `f64` of the number of runs, where they were `f32` of the total; stops at the next sequence; output through a `BufWriter`. |
| k-nucleotide | Go | Benchmarks Game Go #7 | One goroutine counting every run into one map, where a goroutine for each CPU counted every NumCPU-th run into its own map and the maps were added together; `map[uint64]uint32` added to with `counts[key]++`, where keys were `uint32` up to 16 letters and counts were pointers; ties sorted by key, shares in `float64`, where they were `float32`; stops at the next sequence; output through a `bufio.Writer`. |
| k-nucleotide | Java | Benchmarks Game Java #1 | One thread, where an executor ran a task for each length and starting place; `java.util.HashMap` of `Long` to a `Count` object, where it was fastutil's `Long2IntOpenHashMap`; one key moved on a letter at a time, where each run's key was worked out from its letters; letters coded as `(letter >> 1) & 3`, where a table gave A 0, C 1, G 2 and T 3; ties sorted by key, shares in doubles, where they were floats. |
| k-nucleotide | Scala | Our translation of our Java program | |
| k-nucleotide | Ada | Benchmarks Game Ada 2012 GNAT #2 | Rewritten to the reference, keeping its authors: one thread, where a task for each length counted and a protected object put their output in order; `Ada.Text_IO.Get_Line`, coding each letter into an array that doubles as it fills, where its own `Line_IO` read the letters into an `Unbounded_String`; a 64-bit modular key in an `Ada.Containers.Hashed_Maps` map, where each run's letters were the key in a `GNAT.HTable` of a fixed size, with its own hash. |
| k-nucleotide | JavaScript | Benchmarks Game Node.js #3 | One thread, where four worker threads shared the lengths and coded the letters; each line coded as `(letter >> 1) & 3` into a `Uint8Array` that doubles as it fills, where workers coded 128 KB blocks; every run counted, moving the key on before counting it, where the last `length` runs of each length weren't counted; ties sorted by key; output written once. Its key arithmetic (`bitwiseTrimLeft`, since a run of 18 needs 36 bits) and `RefNum` counts are unchanged. |
| k-nucleotide | Python | Benchmarks Game Python 3 #3 | One process, where a `Pool` counted parts of the sequence; each length counted in turn into its own `defaultdict`, where one pass counted every length together and runs of 1 and 2 letters were counted with `translate` and `count`; codes A 0, C 1, T 2, G 3, where they were G 0, T 1, C 2, A 3; ties sorted by key. |
| k-nucleotide | PHP | Benchmarks Game PHP #4 | One process, doing the jobs in turn, where it forked a process for each and gathered their output through a message queue; letters coded with `strtr` and each run keyed by an integer moved on a letter at a time, where the key was the run's letters cut out with `substr`; sorted by count and then key; output buffered for the whole run. Needs `memory_limit=-1` (see languages.toml). |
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
| k-nucleotide | Written for the suite; see below. |
| mandelbrot | Rewritten to eight points at a time; was one point at a time. |
| nbody | None: it already worked through the pairs. |
| spectral-norm | Divides, where it multiplied by `1.0 / denominator`. |

Each `croft.toml` sets `optimise = "speed"` on its `desktop` target, so
croft builds the C at `-O3`, the level the C, C++ and Ada programs build at.

They need `croft` 0.10.0 or newer, for `optimise`, `sqrt`, `to_float`, format
codes, exponent literals, `List.set` and `Console.write_bytes`, and 0.11.0 for
k-nucleotide: a desktop `max_length` past 65,535, values over 64 KiB kept in
static storage, `read_line` through `fgets` and one lookup for each map
update.

Croft's k-nucleotide follows the reference with three differences, each
something croft 0.11 can't yet write the reference's way:

- **Two `Int`s for a key.** Croft's `Int` is 32 bits and it has no 64-bit
  integer, so a run is a record, `Run { high: Int, low: Int }`, with the last
  9 letters in `low` and any before them in `high`, where every other
  language keys a run by one 64-bit integer. The others aren't made to use two
  halves, which would slow them for nothing.
- **Letters coded as it counts.** The sequence is kept as letters in a
  `String` and each count works out `(letter >> 1) & 3` again, where the
  others code each letter once as it's read. Adding codes to a `Bytes` of
  125,000,000 a byte at a time copies it in croft 0.11, and coding a line
  into a small `Bytes` first took 5.8 s against 3.8 s for the `String`. In C,
  coding in each count cost nothing (4.89 s against 4.88 s).
- **Fixed room.** Its maps have room for 262,144 runs and its sequence for
  125,000,000 letters (a `Length` on each), where the others grow. The
  sequence's room is in static storage and only the letters read are
  touched. Each map keeps room for 262,144 keys and counts and a hash index
  of 2^19 slots, about 5 MB, and its index is written at random, so all of
  the index counts in its peak memory. fasta's random numbers
  repeat every 139,968 letters, so there are 138,127 different runs of 12
  letters and 139,882 of 18 at the timed size, and 2^18 leaves the hash index
  under half full.

Its ties are sorted by key with two stable `sort_by`s, by key and then by
count. It hashes a `Run` with croft's own hash for records.
