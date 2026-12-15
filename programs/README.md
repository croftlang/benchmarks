# Programs

Each folder holds one problem's programs, one folder per language. Apart from
Croft's, they come from the [Benchmarks Game](https://benchmarksgame-team.pages.debian.net/benchmarksgame/)
(Revised BSD licence, see `LICENSE-BENCHMARKS-GAME`), unchanged unless the
table below says otherwise.

## How the programs were picked

The Benchmarks Game's fastest programs mostly use every core, and some use
hand-written vector instructions. Croft programs run on one core, so for each
problem and language we took the fastest program that keeps one core busy
(its measured CPU time is about the same as its elapsed time) and doesn't use
vector intrinsics. Where the Benchmarks Game has no such program, we took a
single-threaded one from elsewhere, or made the smallest change that runs the
same work on one thread. Every change is marked with a
`croftlang/benchmarks` comment in the source.

The Benchmarks Game has no Scala programs any more, so the Scala programs are
our own translations of the Java ones, with the same algorithm, data
structures and output.

| Problem | Language | Source | Changes |
|---|---|---|---|
| fannkuch-redux | C | Benchmarks Game C gcc #3 | |
| fannkuch-redux | C++ | Benchmarks Game C++ g++ #3 | |
| fannkuch-redux | Rust | Benchmarks Game Rust #2 | Its four chunks run one after another instead of on four threads. |
| fannkuch-redux | Go | Benchmarks Game Go #8 | |
| fannkuch-redux | Java | Benchmarks Game Java #3 | |
| fannkuch-redux | Scala | Our translation of Java #3 | |
| fannkuch-redux | Ada | Benchmarks Game Ada 2012 GNAT #3 | `Multitasking_Desired`, the program's own switch, is set to `False`. |
| fannkuch-redux | JavaScript | Benchmarks Game Node.js #8 | |
| fannkuch-redux | Python | Benchmarks Game Python 3 #6 | |
| fannkuch-redux | PHP | Benchmarks Game PHP #2 | |
| fasta | C | Benchmarks Game C gcc #5 | |
| fasta | C++ | Benchmarks Game C++ g++ #2 | |
| fasta | Rust | Benchmarks Game Rust #3 | |
| fasta | Go | Benchmarks Game Go #1 | |
| fasta | Java | Benchmarks Game Java #4 | |
| fasta | Scala | Our translation of Java #4 | |
| fasta | Ada | Benchmarks Game Ada 2012 GNAT #5 | Opens `/dev/stdout` with `Create` instead of `Open`, which macOS refuses unless the output is a pipe. |
| fasta | JavaScript | Benchmarks Game Node.js #8 | |
| fasta | Python | Benchmarks Game Python 3 #3 | |
| fasta | PHP | Benchmarks Game PHP #3 | |
| mandelbrot | C | Benchmarks Game C gcc #8 | |
| mandelbrot | C++ | Benchmarks Game C++ g++ #5 | |
| mandelbrot | Rust | Benchmarks Game Rust #1 | Its 20 blocks of rows run one after another instead of on 20 threads. |
| mandelbrot | Go | Benchmarks Game Go #8 | |
| mandelbrot | Java | Benchmarks Game Java #1 | |
| mandelbrot | Scala | Our translation of Java #1 | |
| mandelbrot | Ada | Benchmarks Game Ada 2012 GNAT #2 | |
| mandelbrot | JavaScript | Benchmarks Game Node.js #2 | |
| mandelbrot | Python | Benchmarks Game Python 3 #3 | |
| mandelbrot | PHP | Benchmarks Game PHP #1 | |
| nbody | C | Benchmarks Game C gcc #6 | |
| nbody | C++ | Benchmarks Game C++ g++ #9 | |
| nbody | Rust | Benchmarks Game Rust #3 | |
| nbody | Go | Benchmarks Game Go #3 | |
| nbody | Java | Benchmarks Game Java #4 | |
| nbody | Scala | Our translation of Java #4 | |
| nbody | Ada | Benchmarks Game Ada 2012 GNAT #3 | |
| nbody | JavaScript | Benchmarks Game Node.js #6 | |
| nbody | Python | Benchmarks Game Python 3 #1 | |
| nbody | PHP | Benchmarks Game PHP #3 | |
| spectral-norm | C | Benchmarks Game C gcc #8 | |
| spectral-norm | C++ | Benchmarks Game C++ g++ #1 | |
| spectral-norm | Rust | hanabi1224's [Programming Language Benchmarks](https://github.com/hanabi1224/Programming-Language-Benchmarks) `2.rs` (MIT licence, see `LICENSE-PROGRAMMING-LANGUAGE-BENCHMARKS`) | Taken whole, since every Benchmarks Game Rust program for it uses several threads. |
| spectral-norm | Go | Benchmarks Game Go #1 | |
| spectral-norm | Java | Benchmarks Game Java #1 | |
| spectral-norm | Scala | Our translation of Java #1 | |
| spectral-norm | Ada | Benchmarks Game Ada 2012 GNAT #1 | |
| spectral-norm | JavaScript | Benchmarks Game Node.js #1 | |
| spectral-norm | Python | Benchmarks Game Python 3 #6 | |
| spectral-norm | PHP | Benchmarks Game PHP #2 | |

## Croft

Croft's programs are written for this suite, in the `croft` folder of each
problem. They follow the same algorithm as the others and print the same
output. They're timed as `croft run` builds them, with every runtime check
on.

fasta picks each letter by counting the cumulative chances below the random
number, as the C and C++ programs do. The Rust and Go programs stop at the
first chance above it instead.

They need `croft` 0.9.0 or newer, for `sqrt`, `to_float`, format codes,
exponent literals, `List.set` and `Console.write_bytes`.
