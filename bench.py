#!/usr/bin/env python3
"""Builds, checks and times the benchmark programs.

    python3 bench.py check              build every program and check its output
    python3 bench.py run                check, then time every program
    python3 bench.py run --rounds 3     fewer rounds, for a quick look
    python3 bench.py run --problem nbody --language c,rust

Results go to results/<date>-<machine>.json and results/<date>-<machine>.md.
A problem that reads its input on stdin, such as k-nucleotide, gets it from
inputs/, which bench.py fills from another problem's C program when a file
is missing (see problems.toml).
Machine-specific setup, such as extra folders for PATH, goes in local.toml
(see local.example.toml), which git ignores.
"""

import argparse
import datetime
import hashlib
import json
import os
import platform
import random
import shlex
import statistics
import subprocess
import sys
import time

if sys.version_info < (3, 11):
    sys.exit("bench.py needs Python 3.11 or later, for tomllib")

import tomllib  # noqa: E402
from pathlib import Path

ROOT = Path(__file__).resolve().parent
BUILD = ROOT / "build"
INPUTS = ROOT / "inputs"
RESULTS = ROOT / "results"
BASELINE = "c"


def load(name):
    with open(ROOT / name, "rb") as file:
        return tomllib.load(file)


def set_up_environment():
    local = ROOT / "local.toml"
    if not local.exists():
        return

    with open(local, "rb") as file:
        settings = tomllib.load(file)

    folders = [os.path.expanduser(folder) for folder in settings.get("path", [])]
    os.environ["PATH"] = os.pathsep.join(folders + [os.environ["PATH"]])

    for key, value in settings.get("environment", {}).items():
        os.environ[key] = os.path.expanduser(value)


class Program:
    """One problem's program in one language."""

    def __init__(self, problem, settings, language, toolchain):
        self.problem = problem
        self.settings = settings
        self.language = language
        self.toolchain = toolchain
        self.folder = ROOT / "programs" / problem / toolchain.get("folder", language)
        self.source = self.folder / toolchain["file"].format(file=settings["file"])
        self.build_folder = BUILD / problem / language
        self.executable = settings["file"]

    @property
    def label(self):
        return f"{self.problem}/{self.language}"

    def exists(self):
        return self.source.exists()

    def input_file(self, size):
        """The file fed to the program on stdin at a size, or None.

        A problem with `input = "fasta"` in problems.toml reads fasta's output
        at the same size, kept in inputs/ (see make_inputs).
        """
        generator = self.settings.get("input")
        if generator is None:
            return None

        return INPUTS / f"{generator}-{size}.txt"

    def stdin(self, size):
        """An open file to give the program as stdin at a size."""
        path = self.input_file(size)
        if path is None:
            return open(os.devnull, "rb")

        return open(path, "rb")

    def fill(self, template, size=""):
        return template.format(
            src=shlex.quote(str(self.source)),
            dir=shlex.quote(str(self.folder)),
            check=self.settings["check"],
            name=self.source.stem,
            out=self.executable,
            n=size,
        )

    def build(self):
        self.build_folder.mkdir(parents=True, exist_ok=True)
        template = self.toolchain.get("build")
        if template is None:
            return

        command = self.fill(template)
        with self.stdin(self.settings["check"]) as stdin:
            done = subprocess.run(
                command, shell=True, cwd=self.build_folder, stdin=stdin,
                capture_output=True, text=True,
            )
        if done.returncode != 0:
            raise BuildFailed(f"{self.label}: `{command}` failed\n{done.stdout}{done.stderr}")

    def command(self, size):
        return self.fill(self.toolchain["run"], size)

    def output(self, size):
        with self.stdin(size) as stdin:
            done = subprocess.run(
                self.command(size), shell=True, cwd=self.build_folder, stdin=stdin,
                capture_output=True,
            )
        if done.returncode != 0:
            raise RunFailed(f"{self.label} {size}: exit code {done.returncode}\n{done.stderr.decode()}")

        return done.stdout

    def output_digest(self, size):
        """The SHA-256 of the output at a size, which can be hundreds of megabytes.

        The output goes to a file. Node.js writes to a pipe asynchronously on
        macOS and runs out of memory holding fasta's output.
        """
        saved = self.build_folder / "output"
        with open(saved, "wb") as file, self.stdin(size) as stdin:
            done = subprocess.run(
                self.command(size), shell=True, cwd=self.build_folder,
                stdin=stdin, stdout=file, stderr=subprocess.PIPE,
            )

        if done.returncode != 0:
            raise RunFailed(f"{self.label} {size}: exit code {done.returncode}\n{done.stderr.decode()}")

        hashed = hashlib.sha256()
        with open(saved, "rb") as file:
            for chunk in iter(lambda: file.read(1 << 20), b""):
                hashed.update(chunk)

        saved.unlink()
        return hashed.hexdigest()

    def built_size(self):
        """Bytes in what the build left behind, or the source for interpreted languages."""
        if self.toolchain.get("build") is None:
            return self.source.stat().st_size

        candidates = [self.executable + ".jar", self.executable]
        if "binary" in self.toolchain:
            candidates = [self.fill(self.toolchain["binary"])]

        for candidate in candidates:
            path = self.build_folder / candidate
            if path.exists():
                return path.stat().st_size

        classes = list(self.build_folder.glob("*.class"))
        return sum(path.stat().st_size for path in classes) or None

    def time(self, size):
        """One timed run: wall seconds, CPU seconds and peak memory in bytes."""
        arguments = ["/bin/sh", "-c", "exec " + self.command(size)]
        with open(os.devnull, "wb") as nowhere, self.stdin(size) as stdin:
            started = time.perf_counter()
            process = subprocess.Popen(arguments, cwd=self.build_folder, stdin=stdin, stdout=nowhere)
            _, status, usage = os.wait4(process.pid, 0)
            elapsed = time.perf_counter() - started

        process.returncode = os.waitstatus_to_exitcode(status)
        if process.returncode != 0:
            raise RunFailed(f"{self.label} {size}: exit code {process.returncode}")

        # macOS gives ru_maxrss in bytes, Linux in kilobytes.
        memory = usage.ru_maxrss if sys.platform == "darwin" else usage.ru_maxrss * 1024
        return {
            "elapsed": elapsed,
            "cpu": usage.ru_utime + usage.ru_stime,
            "memory": memory,
        }


class BuildFailed(Exception):
    pass


class RunFailed(Exception):
    pass


def programs(problems, languages, wanted_problems, wanted_languages):
    found = []
    for problem, settings in problems.items():
        if wanted_problems and problem not in wanted_problems:
            continue

        for language, toolchain in languages.items():
            if wanted_languages and language not in wanted_languages:
                continue

            program = Program(problem, settings, language, toolchain)
            if program.exists():
                found.append(program)

    return found


def make_inputs(selected, problems, languages):
    """Writes any missing input files, from the C program of the problem named.

    k-nucleotide reads fasta's output, so its inputs are fasta-<size>.txt,
    written by the C fasta program at the check size and the timed size. They
    can be hundreds of megabytes, so git ignores inputs/.
    """
    needed = set()
    for program in selected:
        settings = problems[program.problem]
        if "input" in settings:
            for size in (settings["check"], settings["size"]):
                needed.add((settings["input"], size, program.input_file(size)))

    for generator, size, path in sorted(needed, key=lambda item: (item[0], item[1])):
        if path.exists():
            continue

        maker = Program(generator, problems[generator], BASELINE, languages[BASELINE])
        print(f"make  {path.relative_to(ROOT)} with {maker.label}")
        maker.build()
        INPUTS.mkdir(exist_ok=True)
        partial = path.with_suffix(".tmp")
        with open(partial, "wb") as file, open(os.devnull, "rb") as nothing:
            done = subprocess.run(
                maker.command(size), shell=True, cwd=maker.build_folder,
                stdin=nothing, stdout=file, stderr=subprocess.PIPE,
            )
        if done.returncode != 0:
            partial.unlink()
            raise RunFailed(f"{maker.label} {size}: exit code {done.returncode}\n{done.stderr.decode()}")

        partial.rename(path)


def check(selected, problems):
    """Builds every program and checks its output. Gives back the ones that pass."""
    passed = []
    reference = {}

    for program in sorted(selected, key=lambda p: (p.problem, p.language != BASELINE)):
        settings = problems[program.problem]
        try:
            program.build()
            expected = (ROOT / "expected" / program.problem / f"{settings['check']}.out").read_bytes()
            if program.output(settings["check"]) != expected:
                print(f"FAIL  {program.label}: output at {settings['check']} differs from expected")
                continue

            timed = program.output_digest(settings["size"])
            if program.language == BASELINE:
                reference[program.problem] = timed

            if program.problem in reference and timed != reference[program.problem]:
                print(f"FAIL  {program.label}: output at {settings['size']} differs from {BASELINE}'s")
                continue

            if program.problem not in reference:
                print(f"note  {program.label}: no {BASELINE} program to compare the timed size with")

            print(f"ok    {program.label}")
            passed.append(program)
        except (BuildFailed, RunFailed) as failure:
            print(f"FAIL  {failure}")

    return passed


def versions(selected, languages):
    found = {}
    for language in sorted({program.language for program in selected}):
        command = languages[language]["version"]
        done = subprocess.run(command, shell=True, capture_output=True, text=True)
        text = (done.stdout or done.stderr).strip().splitlines()
        found[language] = text[0] if text else "unknown"

    return found


def machine():
    name = platform.node().split(".")[0]
    details = {"name": name, "system": platform.platform(), "python": platform.python_version()}
    if sys.platform == "darwin":
        brand = subprocess.run(
            ["sysctl", "-n", "machdep.cpu.brand_string"], capture_output=True, text=True
        )
        details["cpu"] = brand.stdout.strip()

    return details


def summarise(runs):
    elapsed = [run["elapsed"] for run in runs]
    return {
        "median": statistics.median(elapsed),
        "min": min(elapsed),
        "max": max(elapsed),
        "cpu": statistics.median(run["cpu"] for run in runs),
        "memory": max(run["memory"] for run in runs),
        "runs": runs,
    }


def table(results, languages):
    """A Markdown table per problem, fastest first, with times relative to C."""
    lines = []
    for problem in sorted({result["problem"] for result in results}):
        rows = [result for result in results if result["problem"] == problem]
        rows.sort(key=lambda result: result["median"])
        baseline = next((row["median"] for row in rows if row["language"] == BASELINE), None)

        lines.append(f"### {problem} ({rows[0]['size']})\n")
        lines.append("| Language | Seconds | × C | CPU seconds | Memory (MB) | Built (KB) |")
        lines.append("|---|--:|--:|--:|--:|--:|")
        for row in rows:
            ratio = f"{row['median'] / baseline:.2f}" if baseline else ""
            built = f"{row['built'] / 1024:,.0f}" if row["built"] else ""
            lines.append(
                f"| {languages[row['language']]['name']} | {row['median']:.3f} | {ratio} "
                f"| {row['cpu']:.3f} | {row['memory'] / 1e6:,.1f} | {built} |"
            )

        lines.append("")

    return "\n".join(lines)


def run(selected, problems, languages, rounds):
    """Times every program `rounds` times, in a new random order each round."""
    for program in selected:
        program.output(problems[program.problem]["check"])

    timings = {program.label: [] for program in selected}
    for round_number in range(1, rounds + 1):
        order = list(selected)
        random.shuffle(order)
        for program in order:
            size = problems[program.problem]["size"]
            timing = program.time(size)
            timings[program.label].append(timing)
            print(f"round {round_number}/{rounds}  {program.label:32} {timing['elapsed']:8.3f}s")

    results = []
    for program in selected:
        summary = summarise(timings[program.label])
        summary.update(
            problem=program.problem,
            language=program.language,
            size=problems[program.problem]["size"],
            built=program.built_size(),
        )
        results.append(summary)

    return results


def save(results, languages, selected, rounds):
    RESULTS.mkdir(exist_ok=True)
    details = machine()
    stamp = datetime.datetime.now().strftime("%Y-%m-%d-%H%M")
    stem = RESULTS / f"{stamp}-{details['name']}"

    report = {
        "date": datetime.datetime.now().isoformat(timespec="seconds"),
        "machine": details,
        "rounds": rounds,
        "versions": versions(selected, languages),
        "results": results,
    }
    stem.with_suffix(".json").write_text(json.dumps(report, indent=2) + "\n")

    header = [
        f"# Results, {report['date']}\n",
        f"{details.get('cpu', '')} {details['system']}. Median of {rounds} runs.\n",
        "| Language | Version |",
        "|---|---|",
    ]
    header += [f"| {languages[key]['name']} | {value} |" for key, value in report["versions"].items()]
    stem.with_suffix(".md").write_text("\n".join(header) + "\n\n" + table(results, languages))
    print(f"\nwrote {stem.with_suffix('.md').relative_to(ROOT)}")
    print(table(results, languages))


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("action", choices=["check", "run"])
    parser.add_argument("--problem", help="comma-separated problems")
    parser.add_argument("--language", help="comma-separated languages")
    parser.add_argument("--rounds", type=int, default=5, help="timed runs of each program")
    options = parser.parse_args()
    sys.stdout.reconfigure(line_buffering=True)  # pyright: ignore[reportAttributeAccessIssue]

    set_up_environment()
    problems = load("problems.toml")
    languages = load("languages.toml")
    wanted_problems = set(options.problem.split(",")) if options.problem else set()
    wanted_languages = set(options.language.split(",")) if options.language else set()
    if wanted_languages:
        wanted_languages.add(BASELINE)

    selected = programs(problems, languages, wanted_problems, wanted_languages)
    make_inputs(selected, problems, languages)
    passed = check(selected, problems)
    print(f"\n{len(passed)} of {len(selected)} programs passed")
    if options.action == "check" or not passed:
        return 0 if len(passed) == len(selected) else 1

    results = run(passed, problems, languages, options.rounds)
    save(results, languages, passed, options.rounds)
    return 0


if __name__ == "__main__":
    sys.exit(main())
