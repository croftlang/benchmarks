# Croft benchmarks

How fast is [Croft](https://croftlang.com) next to other languages? This
repository times Croft programs, built as `croft run` builds them, against C, C++, Rust, Go, Java, Scala, Ada, JavaScript, Python and PHP on
problems from the
[Benchmarks Game](https://benchmarksgame-team.pages.debian.net/benchmarksgame/).

The aim is a fair race: every language does the same work, written the same
way, and builds it as its compiler would for a release.
[programs/README.md](programs/README.md) gives each problem's reference
shape, says where each program comes from and lists every change made to it.

## The rules

1. **One algorithm and one shape per problem.** Each problem has a reference
   program, the fastest approach that every language can write plainly with
   ordinary arrays and loops. Every language follows it: the same data
   layout, the same batching (mandelbrot's eight points at a time), the same
   precomputation, the same early exits and the same way of picking (fasta
   counts). Where it wasn't clear which shape is fastest, we timed a few
   languages both ways and took the one that's faster for most.
2. **Changed as little as possible.** Programs come from the Benchmarks Game
   where one fits. Where one differs from the reference, it's changed to
   follow it, idiomatically for its language, keeping its authors' credits
   and a `croftlang/benchmarks` comment saying what changed.
3. **The same output, byte for byte.** Every program has to print exactly the
   expected output at the check size, and exactly what the C program prints at
   the timed size, before it's timed.
4. **Output written the same way.** Every program writes through a buffer,
   its language's buffered writer or one of its own, never a write or a
   flush for each line.
5. **Each compiler's top standard optimisation for a release build**, for
   the machine it runs on where the compiler can, with each language's
   usual runtime checks left as they are (see below).
6. **One thread, and no hand-written vector code.** No threads, no
   intrinsics, no `unsafe` tricks. A compiler that turns a plain loop into
   vector instructions by itself is fine.

## Builds and runtime checks

| Language | Build | Runtime checks in the timed program |
|---|---|---|
| C | `clang -O3 -march=native` | None |
| C++ | `clang++ -O3 -march=native -std=c++17` | None |
| Rust | `rustc -C opt-level=3 -C target-cpu=native -C codegen-units=1` | Bounds checks on; integer overflow checks off, as in any release build |
| Go | `go build`, which always optimises and has no `-O` switch | Bounds checks on |
| Ada | `gnatmake -O3 -march=native -gnatn2` | GNAT's defaults: range, index and overflow checks on (no `-gnatp`) |
| Croft | `croft run` with `optimise = "speed"`: C at `-O3` for the machine's default CPU | Every check on: constraints, `Range` and `Length` limits, arithmetic overflow |
| Java, Scala | `javac` and the Scala CLI, run on HotSpot with its default JIT | Always on: bounds and null checks |
| JavaScript | Node with its default JIT | Always on |
| Python | CPython 3 (`python3 -OO`) | Always on |
| PHP | PHP 8 with the opcache tracing JIT | Always on |

C and C++ are the only languages that run without runtime checks.

## Problems

| Problem | What it exercises | Timed size |
|---|---|---|
| fannkuch-redux | Small integer arrays, permutations | 11 |
| fasta | Generating and writing text | 25,000,000 |
| k-nucleotide | Reading text, hash maps, memory | fasta's output at 25,000,000 (254 MB) on stdin |
| mandelbrot | Floating point, bits, binary output | 4,000 |
| nbody | Floating point, records | 20,000,000 |
| spectral-norm | Floating point, loops over arrays | 4,000 |

## Running it

You'll need Python 3.11 or later and the toolchains in
[languages.toml](languages.toml). Copy `local.example.toml` to `local.toml` and
point it at any toolchain that isn't on your `PATH`.

```sh
python3 bench.py check                     # build everything and check its output
./bench.command                            # check, then time every program
./bench.command --rounds 3                 # a quicker look
./bench.command --problem nbody --language rust,go
```

On a Mac, start the timed run by opening `bench.command` from Finder or with
`open bench.command`, so it runs at normal priority on the performance cores.

k-nucleotide reads fasta's output on stdin. bench.py writes it with the C
fasta program into `inputs/` the first time it's needed (254 MB at the timed
size; git ignores the folder), and feeds each program the file for the size
it's checking or timing, from disk.

Each program is timed in rounds, in a new random order each round, and the
results give the median. They're written to `results/`, as JSON and as
Markdown tables with each time relative to C's, along with CPU time, peak
memory and the size of what the build produced.

## Licence

The suite is dual-licensed under Apache 2.0 and MIT, like Croft (see
[COPYRIGHT](COPYRIGHT)). Programs from the Benchmarks Game keep its Revised
BSD licence ([LICENSE-BENCHMARKS-GAME](LICENSE-BENCHMARKS-GAME)), and the one
from Programming Language Benchmarks keeps its MIT licence
([LICENSE-PROGRAMMING-LANGUAGE-BENCHMARKS](LICENSE-PROGRAMMING-LANGUAGE-BENCHMARKS)). The C
k-nucleotide program's `khash.h`, from Attractive Chaos's klib, keeps the MIT
licence in its header.
