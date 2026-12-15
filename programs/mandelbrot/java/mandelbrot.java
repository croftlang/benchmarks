/* The Computer Language Benchmarks Game
   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
   contributed by Stefan Krause
   slightly modified by Chad Whipkey
*/

import java.io.IOException;
import java.io.PrintStream;

class mandelbrot {

   public static void main(String[] args) throws Exception {
       new Mandelbrot(Integer.parseInt(args[0])).compute();
   }

   public static class Mandelbrot {
       private static final int BUFFER_SIZE = 8192;

       public Mandelbrot(int size) {
         this.size = size;
         fac = 2.0 / size;
         out = System.out;
         shift = size % 8 == 0 ? 0 : (8- size % 8);
      }
      final int size;
      final PrintStream out;
      final byte [] buf = new byte[BUFFER_SIZE];
      int bufLen = 0;
      final double fac;
      final int shift;

      public void compute() throws IOException
      {
         out.format("P4\n%d %d\n",size,size);
         for (int y = 0; y<size; y++)
            computeRow(y);
         out.write( buf, 0, bufLen);
         out.close();
      }

      // croftlang/benchmarks: works out eight points at a time, as the
      // Rust #1 program does: the eight points of a byte start at z = c and
      // take each step together, a bit is set for each point whose |z|^2
      // passes 4, and the byte stops after 50 steps or once all eight have
      // escaped. The width has to be a multiple of 8. The original worked
      // out one point at a time.
      private void computeRow(int y) throws IOException
      {
         final double Ci = (y*fac - 1.0);
         final byte[] bufLocal = buf;
         final double[] Cr = new double[8];
         final double[] Zr = new double[8];
         final double[] Zi = new double[8];
         for (int x = 0; x<size; x+=8) {
            for (int k = 0; k<8; k++) {
               Cr[k] = (x+k)*fac - 1.5;
               Zr[k] = Cr[k];
               Zi[k] = Ci;
            }
            int escaped = 0;
            for (int i = 0; i<50 && escaped != 0xff; i++) {
               for (int k = 0; k<8; k++) {
                  double ZrN = Zr[k] * Zr[k];
                  double ZiN = Zi[k] * Zi[k];
                  if (ZrN + ZiN > 4.0) escaped |= 0x80 >> k;
                  Zi[k] = 2.0 * Zr[k] * Zi[k] + Ci;
                  Zr[k] = ZrN - ZiN + Cr[k];
               }
            }
            bufLocal[bufLen++] = (byte) ~escaped;
            if ( bufLen == BUFFER_SIZE) {
                out.write(bufLocal, 0, BUFFER_SIZE);
                bufLen = 0;
            }
         }
      }
   }
}
