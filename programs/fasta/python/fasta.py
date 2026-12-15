# The Computer Language Benchmarks Game
# https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
#
# modified by Ian Osgood
# modified again by Heinrich Acker
# modified by Justin Peel
# Modified by Christopher Sean Forgeron
#
# croftlang/benchmarks: follows the C #5 program a line at a time: a letter
# is picked by counting the cumulative chances at or below the random
# number, the seed is an int, and the repeated sequence is copied a line at
# a time from ALU with its first line added to the end. The original found
# the letter with bisect, kept the seed as a float, and took each line of
# the repeat from three copies of ALU.

import sys

alu = (
   'GGCCGGGCGCGGTGGCTCACGCCTGTAATCCCAGCACTTTGG'
   'GAGGCCGAGGCGGGCGGATCACCTGAGGTCAGGAGTTCGAGA'
   'CCAGCCTGGCCAACATGGTGAAACCCCGTCTCTACTAAAAAT'
   'ACAAAAATTAGCCGGGCGTGGTGGCGCGCGCCTGTAATCCCA'
   'GCTACTCGGGAGGCTGAGGCAGGAGAATCGCTTGAACCCGGG'
   'AGGCGGAGGTTGCAGTGAGCCGAGATCGCGCCACTGCACTCC'
   'AGCCTGGGCGACAGAGCGAGACTCCGTCTCAAAAA')

iub = list(zip('acgtBDHKMNRSVWY', [0.27, 0.12, 0.12, 0.27] + [0.02] * 11))

homosapiens = [
    ('a', 0.3029549426680),
    ('c', 0.1979883004921),
    ('g', 0.1975473066391),
    ('t', 0.3015094502008),
]


def make_cumulative(table):
    P = []
    C = []
    prob = 0.
    for char, p in table:
        prob += p
        P += [prob]
        C += [ord(char)]
    return (P, C)


def repeat_fasta(src, n):
    width = 60
    nprint = sys.stdout.buffer.write

    len_of_src = len(src)
    # CSF - It's faster to work with a bytearray than a string
    s = bytearray(src + src[:width], encoding='utf8')

    pos = 0
    while n > 0:
        length = min(n, width)
        nprint(s[pos:pos + length] + b'\n')
        pos += length
        if pos >= len_of_src:
            pos -= len_of_src
        n -= length


def random_fasta(table, n, seed):
    width = 60

    # CSF - nprint allows us to print a bytearray directly to stdout, avoiding
    # some conversion steps along the way, including a call to join
    nprint = sys.stdout.buffer.write
    line = bytearray(width + 1)    # Width of 60 + 1 for the \n char

    probs, chars = make_cumulative(table)

    # pRNG Vars
    im = 139968

    while n > 0:
        length = min(n, width)
        for i in range(length):
            seed = (seed * 3877 + 29573) % im
            r = seed / im
            count = 0
            for p in probs:
                if p <= r:
                    count += 1
            line[i] = chars[count]

        line[length] = 10   # End of Line
        nprint(line[:length + 1])
        n -= length

    return seed

def main():
    n = int(sys.argv[1])
    nprint = sys.stdout.buffer.write
    nprint(b'>ONE Homo sapiens alu\n')
    repeat_fasta(alu, n * 2)

    # We need to keep track of the state of 'seed' so we pass it in, and return
    # it back so our output can pass the diff test
    nprint(b'>TWO IUB ambiguity codes\n')
    seed=random_fasta(iub, n * 3, seed=42)

    nprint(b'>THREE Homo sapiens frequency\n')
    random_fasta(homosapiens, n * 5, seed)

if __name__ == "__main__":
    main()
