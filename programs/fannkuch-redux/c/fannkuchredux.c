/* The Computer Language Benchmarks Game
 * https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
 *
 * contributed by Ledrug Katz
 *
 * croftlang/benchmarks: follows the Java #3 program (contributed by Oleg
 * Mazurov) run as one sequence: its nextPermutation steps through all n!
 * permutations in order, and its countFlips counts a permutation's flips,
 * copying it only when p[p[0]] isn't 0 and stopping one flip early, when
 * the next flip would bring 0 to the front. The original used Tompkins-Paige
 * permutations and a flip loop of its own.
 */

#include <stdio.h>
#include <stdlib.h>

int main(int argc, char **v)
{
   int n, i, j, index, total, first, next, flips, lo, hi, t;
   int p[16], pp[16], count[16] = {0};
   int maxflips = 0, checksum = 0;

   if (argc < 2) {
      fprintf(stderr, "usage: %s number\n", v[0]);
      exit(1);
   }

   n = atoi(v[1]);
   if (n < 3 || n > 12) {
      fprintf(stderr, "range: must be 3 <= n <= 12\n");
      exit(1);
   }

   total = 1;
   for (i = 2; i <= n; i++) total *= i;
   for (i = 0; i < n; i++) p[i] = i;

   for (index = 0;;) {
      first = p[0];
      if (first != 0) {
         flips = 1;
         if (p[first] != 0) {
            for (i = 0; i < n; i++) pp[i] = p[i];
            do {
               ++flips;
               for (lo = 1, hi = first - 1; lo < hi; ++lo, --hi) {
                  t = pp[lo];
                  pp[lo] = pp[hi];
                  pp[hi] = t;
               }
               t = pp[first];
               pp[first] = first;
               first = t;
            } while (pp[first] != 0);
         }
         if (flips > maxflips) maxflips = flips;
         checksum += index % 2 == 0 ? flips : -flips;
      }

      if (++index == total) break;

      first = p[1];
      p[1] = p[0];
      p[0] = first;
      i = 1;
      while (++count[i] > i) {
         count[i++] = 0;
         next = p[0] = p[1];
         for (j = 1; j < i; ++j) p[j] = p[j + 1];
         p[i] = first;
         first = next;
      }
   }

   printf("%d\nPfannkuchen(%d) = %d\n", checksum, n, maxflips);

   return 0;
}
