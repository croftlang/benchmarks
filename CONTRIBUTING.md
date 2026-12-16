# Contributing

## Adding a program

A program goes in `programs/<problem>/<language>/`, named as
[languages.toml](languages.toml) says. Before it's timed, it has to print
exactly `expected/<problem>/<check>.out` at the problem's `check` size, and
the same output as the C program at its timed `size`. `python3 bench.py check`
tests both.

A program for a problem with an `input` in
[problems.toml](problems.toml), such as k-nucleotide, reads that input on
stdin: fasta's output at the same size, which bench.py writes into `inputs/`
with the C fasta program when it's missing. It's given the size as its
argument too, which it can ignore. To try one by hand:

```sh
python3 bench.py check --problem k-nucleotide --language c   # writes inputs/
build/k-nucleotide/c/knucleotide < inputs/fasta-1000.txt
```

Follow the suite's rules (see [README.md](README.md#the-rules)):

- Follow the problem's reference shape in
  [programs/README.md](programs/README.md): the same algorithm, data layout,
  batching, precomputation, early exits and way of picking as every other
  language, written plainly with ordinary arrays and loops.
- Keep it to one thread, with no hand-written vector instructions,
  intrinsics or `unsafe` tricks.
- Write the output through a buffer, the language's buffered writer or one of
  your own, not with a write or a flush for each line.
- Take a program from the Benchmarks Game where one fits, and change as
  little as you can to make it follow the reference. Keep its authors'
  credits, mark each change with a `croftlang/benchmarks` comment saying what
  changed, and add it to the program's row in
  [programs/README.md](programs/README.md).
- Write Croft programs as a Croft user would, with no tricks.

## Changing a reference shape

A shape is only worth changing if every language can write the new one
plainly and it's faster for most of them. Time a few languages both ways at
the timed size, alternating the runs, and put the numbers in
[programs/README.md](programs/README.md) with the change. Then change every
language's program, not just the ones it helps.

## Adding a problem that reads input

Give it `input = "<problem>"` in problems.toml, naming the problem whose
output it reads, which needs a C program. bench.py writes
`inputs/<problem>-<size>.txt` for the check size and the timed size from
that C program, feeds the file of the right size on stdin wherever it
builds, checks or times a program, and measures time and peak memory the
same way as for any other problem. Put the Benchmarks Game's expected output
for its check input in `expected/<problem>/<check>.out`.

## Adding a language

Add a section to `languages.toml` with its file name, its version command and
the commands that build and run a program. Build at the compiler's top
standard optimisation level for a release, for the machine it runs on where
the compiler can, and leave the language's usual runtime checks on. Add a row
for it to the builds table in [README.md](README.md#builds-and-runtime-checks).

## Timing

Time on an idle machine that's plugged in. On a Mac, open `bench.command` from
Finder, or run `open bench.command`, so the run gets normal priority; a run
started at low priority can land on the efficiency cores. Commit results from
full runs only, and say what the machine was.
