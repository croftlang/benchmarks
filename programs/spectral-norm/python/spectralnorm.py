# The Computer Language Benchmarks Game
# https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
#
# Contributed by Sebastien Loisel
# Fixed by Isaac Gouy
# Sped up by Josh Goldfoot
# Dirtily sped up by Simon Descarpentries
# Used list comprehension by Vadim Zelenin
# 2to3
#
# croftlang/benchmarks: each row's sum is added up in a plain loop and each
# term divides by A's denominator, as the Go #1 program (contributed by
# chaishushan) does. The original built a list for each row and added it
# up with sum(), which since Python 3.12 adds floats with compensated
# summation, and multiplied by 1.0 / denominator.

from math      import sqrt
from sys       import argv


def eval_A(i, j):
    ij = i+j
    return ij * (ij + 1) // 2 + i + 1


def eval_A_times_u(u):
    local_eval_A = eval_A
    n = len(u)
    result = [0.0] * n

    for i in range(n):
        total = 0.0
        for j in range(n):
            total += u[j] / local_eval_A(i, j)
        result[i] = total
    return result


def eval_At_times_u(u):
    local_eval_A = eval_A
    n = len(u)
    result = [0.0] * n

    for i in range(n):
        total = 0.0
        for j in range(n):
            total += u[j] / local_eval_A(j, i)
        result[i] = total
    return result


def eval_AtA_times_u(u):
    return eval_At_times_u(eval_A_times_u(u))


def main():
    n = int(argv[1])
    u = [1.0] * n
    local_eval_AtA_times_u = eval_AtA_times_u

    for dummy in range(10):
        v = local_eval_AtA_times_u(u)
        u = local_eval_AtA_times_u(v)

    vBv = vv = 0

    for ue, ve in zip(u, v):
        vBv += ue * ve
        vv  += ve * ve

    print("%0.9f" % (sqrt(vBv/vv)))

main()
