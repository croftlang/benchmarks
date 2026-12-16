// The Computer Language Benchmarks Game
// https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
//
// contributed by Alexander
//
// croftlang/benchmarks: one thread, counting each length in turn, where it
// counted them in a tokio thread pool; the standard library's HashMap with
// its own hasher, where it used hashbrown's; every key a u64, where it took
// u8, u16, u32 or u64 by length; sorted with the standard library, not
// itertools, with ties by key from the smallest up, where it was the largest;
// shares as f64 of the count of runs, where they were f32 of the total; the
// output through a BufWriter.

use std::cmp::Ordering;
use std::collections::HashMap;
use std::io::{BufRead, BufWriter, Write};

type Map = HashMap<u64, u32>;

fn sh(a: u64, x: u8, m: u64) -> u64 {
    m & (a << 2) | (x as u64)
}

fn mask(len: usize) -> u64 {
    (1u64 << (2 * len)) - 1
}

fn match_key(k: u64) -> char {
    match k {
        0b00 => 'A',
        0b01 => 'C',
        0b10 => 'T',
        0b11 => 'G',
        _ => '_',
    }
}

fn print_stat<W: Write>(out: &mut W, h: Map, seq_len: usize, s_len: usize) {
    let total = (s_len + 1 - seq_len) as f64;

    let mut sorted: Vec<(u64, u32)> = h.into_iter().collect();
    sorted.sort_by(|&(a, x), &(b, y)| {
        let ord1 = Ord::cmp(&y, &x);
        if ord1 == Ordering::Equal {
            Ord::cmp(&a, &b)
        } else {
            ord1
        }
    });
    for (k, v) in sorted {
        if seq_len == 1 {
            writeln!(out, "{} {:.3}", match_key(k), 100.0 * v as f64 / total).unwrap();
        } else {
            writeln!(
                out,
                "{}{} {:.3}",
                match_key(k >> 2),
                match_key(0b11 & k),
                100.0 * v as f64 / total
            )
            .unwrap();
        };
    }
    writeln!(out).unwrap();
}

fn print<W: Write>(out: &mut W, h: Map, seq: &str) {
    let mask = mask(seq.len());
    let k = seq
        .as_bytes()
        .iter()
        .map(|x| 0b11u8 & x >> 1)
        .fold(0, |acc, x| sh(acc, x, mask));
    writeln!(out, "{}\t{}", h.get(&k).unwrap_or(&0), seq).unwrap();
}

fn freq(s_vec: &[u8], len: usize) -> Map {
    let mut h = Map::new();
    let mask = mask(len);
    let mut it = s_vec.iter();
    let mut a = it.by_ref().take(len - 1).fold(0, |acc, &x| sh(acc, x, mask));
    for &x in it {
        a = sh(a, x, mask);
        *h.entry(a).or_insert(0) += 1;
    }
    h
}

fn get_seq<R: std::io::BufRead>(mut r: R, key: &[u8]) -> Vec<u8> {
    let mut res = Vec::with_capacity(65536);
    let mut line = Vec::with_capacity(64);

    loop {
        match r.read_until(b'\n', &mut line) {
            Ok(b) if b > 0 => {
                if line.starts_with(key) {
                    break;
                }
            }
            _ => break,
        }
        line.clear();
    }

    loop {
        line.clear();
        match r.read_until(b'\n', &mut line) {
            // croftlang/benchmarks: stops at the next sequence, as the others do.
            Ok(b) if b > 0 && line[0] != b'>' => {
                res.extend(line[..line.len() - 1].iter().map(|&x| 0b11 & x >> 1))
            }
            _ => break,
        }
    }

    res
}

pub fn calc<R: BufRead>(r: R) {
    let s_vec = get_seq(r, b">THREE");
    let stdout = std::io::stdout();
    let mut out = BufWriter::new(stdout.lock());

    print_stat(&mut out, freq(&s_vec, 1), 1, s_vec.len());
    print_stat(&mut out, freq(&s_vec, 2), 2, s_vec.len());
    print(&mut out, freq(&s_vec, 3), "GGT");
    print(&mut out, freq(&s_vec, 4), "GGTA");
    print(&mut out, freq(&s_vec, 6), "GGTATT");
    print(&mut out, freq(&s_vec, 12), "GGTATTTTAATT");
    print(&mut out, freq(&s_vec, 18), "GGTATTTTAATTTATAGT");
}

fn main() {
    let stdin = std::io::stdin();
    calc(stdin.lock());
}
