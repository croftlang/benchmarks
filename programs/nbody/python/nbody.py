# The Computer Language Benchmarks Game
# https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
#
# originally by Kevin Carson
# modified by Tupteq, Fredrik Johansson, and Daniel Nanz
# modified by Maciej Fijalkowski
# 2to3
#
# croftlang/benchmarks: follows the C program (contributed by Christoph
# Bauer): a list of five bodies, each a list of position, velocity and
# mass, with each step going through the pairs by index, working out
# mag = dt / (d2 * sqrt(d2)) and changing both bodies' velocities, then
# moving every body; energy adds each body's kinetic energy, then takes
# off its pairs' potential energy. The original went through a list of
# pairs made beforehand, worked out d2 ** -1.5, and added up the potential
# energy before the kinetic.

import sys
from math import sqrt

PI = 3.14159265358979323
SOLAR_MASS = 4 * PI * PI
DAYS_PER_YEAR = 365.24

X, Y, Z, VX, VY, VZ, MASS = range(7)

BODIES = [
    # sun
    [0.0, 0.0, 0.0, 0.0, 0.0, 0.0, SOLAR_MASS],

    # jupiter
    [4.84143144246472090e+00,
     -1.16032004402742839e+00,
     -1.03622044471123109e-01,
     1.66007664274403694e-03 * DAYS_PER_YEAR,
     7.69901118419740425e-03 * DAYS_PER_YEAR,
     -6.90460016972063023e-05 * DAYS_PER_YEAR,
     9.54791938424326609e-04 * SOLAR_MASS],

    # saturn
    [8.34336671824457987e+00,
     4.12479856412430479e+00,
     -4.03523417114321381e-01,
     -2.76742510726862411e-03 * DAYS_PER_YEAR,
     4.99852801234917238e-03 * DAYS_PER_YEAR,
     2.30417297573763929e-05 * DAYS_PER_YEAR,
     2.85885980666130812e-04 * SOLAR_MASS],

    # uranus
    [1.28943695621391310e+01,
     -1.51111514016986312e+01,
     -2.23307578892655734e-01,
     2.96460137564761618e-03 * DAYS_PER_YEAR,
     2.37847173959480950e-03 * DAYS_PER_YEAR,
     -2.96589568540237556e-05 * DAYS_PER_YEAR,
     4.36624404335156298e-05 * SOLAR_MASS],

    # neptune
    [1.53796971148509165e+01,
     -2.59193146099879641e+01,
     1.79258772950371181e-01,
     2.68067772490389322e-03 * DAYS_PER_YEAR,
     1.62824170038242295e-03 * DAYS_PER_YEAR,
     -9.51592254519715870e-05 * DAYS_PER_YEAR,
     5.15138902046611451e-05 * SOLAR_MASS],
]

N = len(BODIES)


def advance(dt, n, bodies=BODIES):

    for step in range(n):
        for i in range(N):
            b1 = bodies[i]
            for j in range(i + 1, N):
                b2 = bodies[j]
                dx = b1[X] - b2[X]
                dy = b1[Y] - b2[Y]
                dz = b1[Z] - b2[Z]
                d2 = dx * dx + dy * dy + dz * dz
                mag = dt / (d2 * sqrt(d2))
                b1[VX] -= dx * b2[MASS] * mag
                b1[VY] -= dy * b2[MASS] * mag
                b1[VZ] -= dz * b2[MASS] * mag
                b2[VX] += dx * b1[MASS] * mag
                b2[VY] += dy * b1[MASS] * mag
                b2[VZ] += dz * b1[MASS] * mag
        for b in bodies:
            b[X] += dt * b[VX]
            b[Y] += dt * b[VY]
            b[Z] += dt * b[VZ]


def report_energy(bodies=BODIES):

    e = 0.0
    for i in range(N):
        b1 = bodies[i]
        e += 0.5 * b1[MASS] * (b1[VX] * b1[VX] + b1[VY] * b1[VY] + b1[VZ] * b1[VZ])
        for j in range(i + 1, N):
            b2 = bodies[j]
            dx = b1[X] - b2[X]
            dy = b1[Y] - b2[Y]
            dz = b1[Z] - b2[Z]
            e -= (b1[MASS] * b2[MASS]) / sqrt(dx * dx + dy * dy + dz * dz)
    print("%.9f" % e)

def offset_momentum(bodies=BODIES):

    px = py = pz = 0.0
    for b in bodies:
        px += b[VX] * b[MASS]
        py += b[VY] * b[MASS]
        pz += b[VZ] * b[MASS]
    bodies[0][VX] = -px / SOLAR_MASS
    bodies[0][VY] = -py / SOLAR_MASS
    bodies[0][VZ] = -pz / SOLAR_MASS

def main(n):
    offset_momentum()
    report_energy()
    advance(0.01, n)
    report_energy()

if __name__ == '__main__':
    main(int(sys.argv[1]))
