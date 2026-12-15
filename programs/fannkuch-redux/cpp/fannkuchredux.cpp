/* The Computer Language Benchmarks Game
   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/

   contributed by Branimir Maksimovic

   croftlang/benchmarks: follows the Java #3 program (contributed by Oleg
   Mazurov) run as one sequence: its nextPermutation steps through all n!
   permutations in order, and its countFlips counts a permutation's flips,
   copying it only when p[p[0]] isn't 0 and stopping one flip early, when
   the next flip would bring 0 to the front. The original rotated with
   counts of its own and reversed with std::reverse until 1 was in front.
*/
#include <cstdlib>
#include <cstdio>
#include <algorithm>

typedef int int_t;

void next_permutation(int_t* p, int_t* count)
{
   int_t first = p[1];
   p[1] = p[0];
   p[0] = first;
   int i = 1;
   while (++count[i] > i)
   {
      count[i++] = 0;
      int_t next = p[0] = p[1];
      for (int j = 1; j < i; ++j) p[j] = p[j + 1];
      p[i] = first;
      first = next;
   }
}

int count_flips(const int_t* p, int_t* pp, int n)
{
   int flips = 1;
   int_t first = p[0];
   if (p[first] != 0)
   {
      std::copy(p, p + n, pp);
      do
      {
         ++flips;
         for (int lo = 1, hi = first - 1; lo < hi; ++lo, --hi)
            std::swap(pp[lo], pp[hi]);
         int_t t = pp[first];
         pp[first] = first;
         first = t;
      } while (pp[first] != 0);
   }
   return flips;
}

struct Result{
   int checksum;
   int maxflips;
};

Result fannkuch(int n)
{
   Result tmp = {0};
   int_t perm[16], tperm[16], cnt[16] = {0};
   int total = 1;
   for (int i = 2; i <= n; ++i) total *= i;
   for (int i = 0; i < n; ++i) perm[i] = i;

   for (int permcount = 0;;)
   {
      if (perm[0] != 0)
      {
         int flips = count_flips(perm, tperm, n);
         tmp.checksum += (permcount%2 == 0)?flips:-flips;
         tmp.maxflips = std::max(tmp.maxflips,flips);
      }
      if (++permcount == total) break;
      next_permutation(perm, cnt);
   }

   return tmp;
}

int main(int argc, char** argv)
{
   int n = 7;
   if(argc > 1)n = atoi(argv[1]);
   if(n < 3 || n > 12)
   {
      printf("n should be between [3 and 12]\n");
      return 0;
   }
   Result r = fannkuch(n);
   printf("%d\nPfannkuchen(%d) = %d\n",r.checksum,n,r.maxflips);
}
