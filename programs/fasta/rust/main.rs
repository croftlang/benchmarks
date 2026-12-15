// The Computer Language Benchmarks Game
// https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
//
// contributed by the Rust Project Developers
// contributed by TeXitoi
// contributed by Matt Brubeck
//
// croftlang/benchmarks: follows the C #5 program (contributed by Jeremy
// Zerfas) a line at a time: each random number is seed / IM as an f64, a
// letter is picked by counting the cumulative chances at or below it, and
// the repeated sequence is copied a line at a time from ALU with its first
// line added to the end. The original compared the seed with integer
// thresholds, stopping at the first one above it, cycled through ALU a
// letter at a time, and filled blocks of 1024 lines before writing them.

use std::env::args;
use std::io::{self, Write, BufWriter};

const LINE_LENGTH: usize = 60;
const IM: u32 = 139968;

/// Pseudo-random number generator
struct Rng(u32);

impl Rng {
    fn new() -> Self { Rng(42) }

    fn gen(&mut self, max: f64) -> f64 {
        self.0 = (self.0 * 3877 + 29573) % IM;
        max * self.0 as f64 / IM as f64
    }
}

/// From a probability distribution, generate a cumulative probability distribution.
fn cumulative_probabilities(ps: &[(char, f64)]) -> Vec<(f64, u8)> {
    ps.iter().scan(0., |sum, &(c, p)| {
        *sum += p;
        Some((*sum, c as u8))
    }).collect()
}

/// Output `n` letters of `alu` over and over in 60-column lines.
fn make_repeat<W: Write>(n: usize, alu: &[u8], w: &mut W) -> io::Result<()> {
    let mut extended = alu.to_vec();
    extended.extend_from_slice(&alu[..LINE_LENGTH]);
    let mut line = [0u8; LINE_LENGTH + 1];
    let mut pos = 0;
    let mut left = n;
    while left > 0 {
        let length = left.min(LINE_LENGTH);
        line[..length].copy_from_slice(&extended[pos..pos + length]);
        line[length] = b'\n';
        w.write_all(&line[..length + 1])?;
        pos += length;
        if pos >= alu.len() {
            pos -= alu.len();
        }
        left -= length;
    }
    Ok(())
}

/// Output `n` letters picked at random by weight in 60-column lines.
fn make_random<W: Write>(n: usize, probabilities: &[(f64, u8)], rng: &mut Rng, w: &mut W)
    -> io::Result<()>
{
    let mut line = [0u8; LINE_LENGTH + 1];
    let mut left = n;
    while left > 0 {
        let length = left.min(LINE_LENGTH);
        for place in line[..length].iter_mut() {
            let r = rng.gen(1.0);
            let count = probabilities.iter().filter(|&&(p, _)| p <= r).count();
            *place = probabilities[count].1;
        }
        line[length] = b'\n';
        w.write_all(&line[..length + 1])?;
        left -= length;
    }
    Ok(())
}

fn run(n: usize) -> io::Result<()> {
    let mut out = BufWriter::new(io::stdout());

    // Generate a DNA sequence by copying from the given sequence.

    const ALU: &'static [u8] =
        b"GGCCGGGCGCGGTGGCTCACGCCTGTAATCCCAGCACTTTGGGAGGCCGAGGCGGGCGGA\
          TCACCTGAGGTCAGGAGTTCGAGACCAGCCTGGCCAACATGGTGAAACCCCGTCTCTACT\
          AAAAATACAAAAATTAGCCGGGCGTGGTGGCGCGCGCCTGTAATCCCAGCTACTCGGGAG\
          GCTGAGGCAGGAGAATCGCTTGAACCCGGGAGGCGGAGGTTGCAGTGAGCCGAGATCGCG\
          CCACTGCACTCCAGCCTGGGCGACAGAGCGAGACTCCGTCTCAAAAA";

    writeln!(out, ">ONE Homo sapiens alu")?;
    make_repeat(n * 2, ALU, &mut out)?;

    // Generate DNA sequences by weighted random selection from two alphabets.

    let p0 = cumulative_probabilities(
        &[('a', 0.27), ('c', 0.12), ('g', 0.12), ('t', 0.27), ('B', 0.02),
          ('D', 0.02), ('H', 0.02), ('K', 0.02), ('M', 0.02), ('N', 0.02),
          ('R', 0.02), ('S', 0.02), ('V', 0.02), ('W', 0.02), ('Y', 0.02)]);

    let p1 = cumulative_probabilities(
        &[('a', 0.3029549426680), ('c', 0.1979883004921),
          ('g', 0.1975473066391), ('t', 0.3015094502008)]);

    let mut rng = Rng::new();

    writeln!(out, ">TWO IUB ambiguity codes")?;
    make_random(n * 3, &p0, &mut rng, &mut out)?;

    writeln!(out, ">THREE Homo sapiens frequency")?;
    make_random(n * 5, &p1, &mut rng, &mut out)?;

    out.flush()
}

fn main() {
    let n = args().nth(1).and_then(|s| s.parse().ok()).unwrap_or(1000);
    run(n).unwrap();
}
