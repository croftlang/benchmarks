/* The Computer Language Benchmarks Game
   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/

   Naive transliteration from Rex Kerr's Scala program
   contributed by Isaac Gouy 

   croftlang/benchmarks: follows the Java #3 program (contributed by Oleg
   Mazurov) run as one sequence: its nextPermutation steps through all n!
   permutations in order, and its countFlips counts a permutation's flips,
   copying it only when p[p[0]] isn't 0 and stopping one flip early, when
   the next flip would bring 0 to the front. The original rotated with
   counts of its own and reversed until 0 was in front.
*/

package main

import (
    "flag"
    "fmt"
    "strconv"    
)

func fannkuch(n int) (int, int) {
   p := make([]int, n)
   pp := make([]int, n)
   count := make([]int, n)
   for i := 0; i < n; i++ { p[i] = i }
   total := 1
   for i := 2; i <= n; i++ { total *= i }

   maxflips, checksum := 0, 0
   for index := 0; ; {
      first := p[0]
      if first != 0 {
         flips := 1
         if p[first] != 0 {
            copy(pp, p)
            for {
               flips++
               for lo, hi := 1, first-1; lo < hi; lo, hi = lo+1, hi-1 {
                  pp[lo], pp[hi] = pp[hi], pp[lo]
               }
               t := pp[first]
               pp[first] = first
               first = t
               if pp[first] == 0 { break }
            }
         }
         if flips > maxflips { maxflips = flips }
         if index%2 == 0 { checksum += flips } else { checksum -= flips }
      }

      index++
      if index == total { break }

      first = p[1]
      p[1] = p[0]
      p[0] = first
      i := 1
      count[i]++
      for count[i] > i {
         count[i] = 0
         i++
         next := p[1]
         p[0] = next
         for j := 1; j < i; j++ { p[j] = p[j+1] }
         p[i] = first
         first = next
         count[i]++
      }
   }
   return checksum, maxflips
}

func main() {
   flag.Parse()
   n := 7   
   if flag.NArg() > 0 { n,_ = strconv.Atoi(flag.Arg(0)) }   

   checksum, maxflips := fannkuch(n)
   fmt.Printf("%d\nPfannkuchen(%d) = %d\n", checksum, n, maxflips)    
}
