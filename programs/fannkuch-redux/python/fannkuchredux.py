# The Computer Language Benchmarks Game
# https://salsa.debian.org/benchmarksgame-team/benchmarksgame/

#    contributed by Isaac Gouy
#    converted to Java by Oleg Mazurov
#    converted to Python by Buck Golemon
#    modified by Justin Peel
#
# croftlang/benchmarks: follows the Java #3 program (contributed by Oleg
# Mazurov) run as one sequence: its nextPermutation steps through all n!
# permutations in order, and its countFlips counts a permutation's flips,
# copying it only when p[p[0]] isn't 0 and stopping one flip early, when
# the next flip would bring 0 to the front, swapping one pair at a time.
# The original permuted by swaps, as Mike Pall's Lua program does, and
# reversed with slices.

def fannkuch(n):
    maxFlipsCount = 0
    checksum = 0

    p = list(range(n))
    pp = [0] * n
    count = [0] * n
    total = 1
    for i in range(2, n + 1):
        total *= i

    index = 0
    while 1:
        first = p[0]
        if first:
            flipsCount = 1
            if p[first]:
                pp[:] = p
                while 1:
                    flipsCount += 1
                    lo = 1
                    hi = first - 1
                    while lo < hi:
                        pp[lo], pp[hi] = pp[hi], pp[lo]
                        lo += 1
                        hi -= 1
                    t = pp[first]
                    pp[first] = first
                    first = t
                    if not pp[first]:
                        break
            if maxFlipsCount < flipsCount:
                maxFlipsCount = flipsCount
            checksum += flipsCount if index % 2 == 0 else -flipsCount

        index += 1
        if index == total:
            print( checksum )
            return maxFlipsCount

        first = p[1]
        p[1] = p[0]
        p[0] = first
        i = 1
        count[i] += 1
        while count[i] > i:
            count[i] = 0
            i += 1
            p[0] = nxt = p[1]
            for j in range(1, i):
                p[j] = p[j + 1]
            p[i] = first
            first = nxt
            count[i] += 1

from sys import argv
n = int(argv[1])

print(( "Pfannkuchen(%i) = %i" % (n, fannkuch(n)) ))
