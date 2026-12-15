/* The Computer Language Benchmarks Game
   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
 *
 * contributed by The Go Authors.
 * Based on mandelbrot.c contributed by Greg Buchholz
 *
 * croftlang/benchmarks: works out eight points at a time, as the Rust #1
 * program does: the eight points of a byte start at z = c and take each
 * step together, a bit is set for each point whose |z|^2 passes 4, and the
 * byte stops after 50 steps or once all eight have escaped. The width has
 * to be a multiple of 8.
*/

package main

import (
   "bufio"
   "flag"
   "fmt"
   "os"
   "strconv"
)

var n = 0

func main() {
   flag.Parse()
   if flag.NArg() > 0 { n,_ = strconv.Atoi( flag.Arg(0) ) }

   out := bufio.NewWriter(os.Stdout)
   defer out.Flush()

   w := n
   h := n
   const Iter = 50
   const Limit = 2.0

   fmt.Fprintf(out, "P4\n%d %d\n", w, h)

   var Cr, Zr, Zi [8]float64
   for y := 0; y < h; y++ {
      Ci := 2*float64(y)/float64(h) - 1.0
      for x := 0; x < w; x += 8 {
         for k := 0; k < 8; k++ {
            Cr[k] = 2*float64(x+k)/float64(w) - 1.5
            Zr[k] = Cr[k]
            Zi[k] = Ci
         }

         escaped := 0
         for i := 0; i < Iter && escaped != 0xff; i++ {
            for k := 0; k < 8; k++ {
               Tr := Zr[k] * Zr[k]
               Ti := Zi[k] * Zi[k]
               if Tr+Ti > Limit*Limit {
                  escaped |= 0x80 >> k
               }
               Zi[k] = 2*Zr[k]*Zi[k] + Ci
               Zr[k] = Tr - Ti + Cr[k]
            }
         }

         out.WriteByte(byte(^escaped))
      }
   }
}
