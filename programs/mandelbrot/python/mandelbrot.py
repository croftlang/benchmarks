# The Computer Language Benchmarks Game
# https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
#
# contributed by Tupteq
# 2to3 - fixed by Daniele Varrazzo, fixed by Isaac Gouy
#
# croftlang/benchmarks: works out eight points at a time, as the Rust #1
# program does: the eight points of a byte start at z = c and take each
# step together, a bit is set for each point whose |z|^2 passes 4, and the
# byte stops after 50 steps or once all eight have escaped. The width has
# to be a multiple of 8. The original worked out one point at a time with
# complex numbers, and checked abs(z) >= 2.

import sys

def main():
    cout = sys.stdout.buffer.write
    size = int(sys.argv[1])
    xr_iter = range(50)
    xr_eight = range(8)

    cout(("P4\n%d %d\n" % (size, size)).encode('ascii'))

    cr = [0.0] * 8
    zr = [0.0] * 8
    zi = [0.0] * 8
    for y in range(size):
        ci = 2.0 * y / size - 1.0
        row = bytearray()
        for x in range(0, size, 8):
            for k in xr_eight:
                cr[k] = 2.0 * (x + k) / size - 1.5
                zr[k] = cr[k]
                zi[k] = ci

            escaped = 0
            for i in xr_iter:
                for k in xr_eight:
                    tr = zr[k] * zr[k]
                    ti = zi[k] * zi[k]
                    if tr + ti > 4.0:
                        escaped |= 0x80 >> k
                    zi[k] = 2.0 * zr[k] * zi[k] + ci
                    zr[k] = tr - ti + cr[k]
                if escaped == 0xff:
                    break

            row.append(~escaped & 0xff)
        cout(row)

main()
