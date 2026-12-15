// The Computer Language Benchmarks Game
// https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
//
// contributed by the Rust Project Developers
// contributed by TeXitoi
//
// croftlang/benchmarks: follows the Java #3 program (contributed by Oleg
// Mazurov) run as one sequence: its nextPermutation steps through all n!
// permutations in order, and its countFlips counts a permutation's flips,
// copying it only when p[p[0]] isn't 0 and stopping one flip early, when
// the next flip would bring 0 to the front. The original split the
// permutations into four chunks, each started from its index, and reversed
// slices until 1 was in front.

use std::cmp;

fn next_permutation(p: &mut [usize; 16], count: &mut [usize; 16]) {
    let mut first = p[1];
    p[1] = p[0];
    p[0] = first;
    let mut i = 1;
    count[i] += 1;
    while count[i] > i {
        count[i] = 0;
        i += 1;
        let next = p[1];
        p[0] = next;
        for j in 1..i {
            p[j] = p[j + 1];
        }
        p[i] = first;
        first = next;
        count[i] += 1;
    }
}

fn count_flips(p: &[usize; 16], pp: &mut [usize; 16]) -> i32 {
    let mut flips = 1;
    let mut first = p[0];
    if p[first] != 0 {
        *pp = *p;
        loop {
            flips += 1;
            let (mut lo, mut hi) = (1, first - 1);
            while lo < hi {
                pp.swap(lo, hi);
                lo += 1;
                hi -= 1;
            }
            let t = pp[first];
            pp[first] = first;
            first = t;
            if pp[first] == 0 {
                break;
            }
        }
    }
    flips
}

fn fannkuch(n: usize) -> (i32, i32) {
    let mut p = [0; 16];
    let mut pp = [0; 16];
    let mut count = [0; 16];
    for (i, place) in p.iter_mut().enumerate().take(n) {
        *place = i;
    }
    let total: usize = (1..=n).product();

    let mut checksum = 0;
    let mut maxflips = 0;
    let mut index = 0;
    loop {
        if p[0] != 0 {
            let flips = count_flips(&p, &mut pp);
            maxflips = cmp::max(maxflips, flips);
            checksum += if index % 2 == 0 { flips } else { -flips };
        }
        index += 1;
        if index == total {
            break;
        }
        next_permutation(&mut p, &mut count);
    }
    (checksum, maxflips)
}

fn main() {
    let n = std::env::args_os().nth(1)
        .and_then(|s| s.into_string().ok())
        .and_then(|n| n.parse().ok())
        .unwrap_or(7);

    let (checksum, maxflips) = fannkuch(n);
    println!("{}\nPfannkuchen({}) = {}", checksum, n, maxflips);
}
