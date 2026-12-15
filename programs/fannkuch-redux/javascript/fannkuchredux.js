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

function fannkuch(n) {
   const p = [], pp = [], count = []
   for (let i = 0; i < n; i++) { p[i] = i; pp[i] = 0; count[i] = 0 }
   let total = 1
   for (let i = 2; i <= n; i++) total *= i

   let maxflips = 0, checksum = 0
   for (let index = 0; ; ) {
      let first = p[0]
      if (first != 0) {
         let flips = 1
         if (p[first] != 0) {
            for (let i = 0; i < n; i++) pp[i] = p[i]
            do {
               ++flips
               for (let lo = 1, hi = first - 1; lo < hi; ++lo, --hi) {
                  const t = pp[lo]; pp[lo] = pp[hi]; pp[hi] = t
               }
               const t = pp[first]
               pp[first] = first
               first = t
            } while (pp[first] != 0)
         }
         if (flips > maxflips) maxflips = flips
         checksum += index % 2 == 0 ? flips : -flips
      }

      if (++index == total) break

      first = p[1]
      p[1] = p[0]
      p[0] = first
      let i = 1
      while (++count[i] > i) {
         count[i++] = 0
         const next = p[0] = p[1]
         for (let j = 1; j < i; ++j) p[j] = p[j + 1]
         p[i] = first
         first = next
      }
   }
   console.log(checksum)
   return maxflips
}
   
let n = (+process.argv.length > 2) 
   ? +process.argv[2] 
   : 7
       
console.log(`Pfannkuchen(${n}) = ${fannkuch(n)}`)
