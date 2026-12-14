# Contributing

## Adding a program

A program goes in `programs/<problem>/<language>/`, named as
[languages.toml](languages.toml) says. Before it's timed, it has to print
exactly `expected/<problem>/<check>.out` at the problem's `check` size, and
the same output as the C program at its timed `size`. `python3 bench.py check`
tests both.

Keep it comparable with the others:

- Use the algorithm the Benchmarks Game asks for.
- Keep it to one thread, and leave out hand-written vector instructions.
- Take programs from the Benchmarks Game where one fits, and change as little
  as you can. Mark each change with a `croftlang/benchmarks` comment, and add
  a row for it to [programs/README.md](programs/README.md).

## Adding a language

Add a section to `languages.toml` with its file name, its version command and
the commands that build and run a program. Use the flags the Benchmarks Game
uses for that language where it has them.

## Timing

Time on an idle machine that's plugged in. On a Mac, open `bench.command` from
Finder, or run `open bench.command`, so the run gets normal priority; a run
started at low priority can land on the efficiency cores. Commit results from
full runs only, and say what the machine was.
