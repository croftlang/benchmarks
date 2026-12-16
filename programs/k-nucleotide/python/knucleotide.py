# The Computer Language Benchmarks Game
# https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
#
# submitted by Joerg Baumann
#
# croftlang/benchmarks: one process, where a Pool counted parts of the
# sequence in parallel; every run of each length counted in turn into its own
# defaultdict, keyed by an integer moved on a letter at a time, where one pass
# counted every length together, and runs of one and two letters were counted
# with translate and count; letters coded A 0, C 1, T 2 and G 3, as
# (letter >> 1) & 3 gives, where they were G 0, T 1, C 2 and A 3; ties sorted
# by key, where they were sorted by letters.

from sys import stdin
from collections import defaultdict
from itertools import islice

def count_frequencies(sequence, frame):
    frequences = defaultdict(int)
    mask = (1 << (2 * frame)) - 1
    bits = 0
    for byte in islice(sequence, 0, frame - 1):
        bits = bits * 4 + byte
    for byte in islice(sequence, frame - 1, None):
        bits = (bits * 4 + byte) & mask
        frequences[bits] += 1
    return frequences

def read_sequence(file, header, translation) :
    for line in file:
        if line[0] == ord('>'):
            if line[1:len(header)+1] == header:
                break

    sequence = bytearray()
    for line in file:
        if line[0] == ord('>'):
            break
        sequence += line

    return sequence.translate(translation, b'\n\r\t ')

def bits_to_str(bits, frame):
    letters = []
    for _ in range(frame):
        letters.append('ACTG'[bits & 3])
        bits >>= 2
    return ''.join(reversed(letters))

def main():
    translation = bytes.maketrans(b'ACTGactg',
        b'\x00\x01\x02\x03\x00\x01\x02\x03')
    def str_to_bits(text):
        buffer = text.encode('latin1').translate(translation)
        bits = 0
        for k in range(len(buffer)):
            bits = bits * 4 + buffer[k]
        return bits

    sequence = read_sequence(stdin.buffer, b'THREE', translation)
    lines = []

    for frame in 1, 2:
        frequences = count_frequencies(sequence, frame)
        n = len(sequence) - frame + 1
        for bits, frequency in sorted(frequences.items(), key=lambda v: (-v[1], v[0])):
            lines.append("{0} {1:.3f}\n".format(bits_to_str(bits, frame), frequency * 100. / n))
        lines.append("\n")

    for k_nucleotide in 'GGT', 'GGTA', 'GGTATT', 'GGTATTTTAATT', 'GGTATTTTAATTTATAGT':
        frequences = count_frequencies(sequence, len(k_nucleotide))
        lines.append("{1}\t{0}\n".format(k_nucleotide, frequences.get(str_to_bits(k_nucleotide), 0)))

    print(''.join(lines), end='')

if __name__=='__main__' :
    main()
