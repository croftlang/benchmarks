#!/bin/sh
# Runs the benchmarks in a Terminal window. Opening this file from Finder, or
# with `open bench.command`, starts it at normal priority, so macOS keeps it on
# the performance cores. Programs started from some tools and editors run at
# low priority instead, where they can land on the efficiency cores and take
# two to ten times as long.
#
# Run from a shell, arguments go to `bench.py run`, as in
# `./bench.command --rounds 3`.

cd "$(dirname "$0")" || exit 1

python=python3
for candidate in /opt/homebrew/bin/python3 /usr/local/bin/python3; do
  if [ -x "$candidate" ]; then
    python=$candidate
    break
  fi
done

"$python" bench.py run "$@"
status=$?

printf '\nDone. Press Return to close this window.'
read -r _
exit $status
