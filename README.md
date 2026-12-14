# Croft benchmarks

How fast is [Croft](https://croftlang.com) next to other languages? This
repository times Croft programs, with their runtime checks on and off,
against C, C++, Rust, Go, Java, Scala, Ada, JavaScript, Python and PHP on
problems from the
[Benchmarks Game](https://benchmarksgame-team.pages.debian.net/benchmarksgame/).

Every language solves the same problem with the same algorithm on one core,
and every program has to print exactly the expected output before it's timed.
[programs/README.md](programs/README.md) says where each program comes from
and what, if anything, was changed.

## Problems

| Problem | What it exercises | Timed size |
|---|---|---|
| fannkuch-redux | Small integer arrays, permutations | 11 |
| fasta | Generating and writing text | 25,000,000 |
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

Each program is timed in rounds, in a new random order each round, and the
results give the median. They're written to `results/`, as JSON and as
Markdown tables with each time relative to C's, along with CPU time, peak
memory and the size of what the build produced.

## Licence

The suite is dual-licensed under Apache 2.0 and MIT, like Croft (see
[COPYRIGHT](COPYRIGHT)). Programs from the Benchmarks Game keep its Revised
BSD licence ([LICENSE-BENCHMARKS-GAME](LICENSE-BENCHMARKS-GAME)), and the one
from Programming Language Benchmarks keeps its MIT licence
([LICENSE-PROGRAMMING-LANGUAGE-BENCHMARKS](LICENSE-PROGRAMMING-LANGUAGE-BENCHMARKS)).
