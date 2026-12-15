/* The Computer Language Benchmarks Game
 * https://salsa.debian.org/benchmarksgame-team/benchmarksgame/

   contributed by Greg Buchholz

   croftlang/benchmarks: works out eight points at a time, as the Rust #1
   program does (contributed by Matt Watson and TeXitoi): the eight points
   of a byte start at z = c and take each step together, a bit is set for
   each point whose |z|^2 passes 4, and the byte stops after 50 steps or
   once all eight have escaped. The width has to be a multiple of 8.
*/

#include<stdio.h>
#include <stdlib.h>

int main (int argc, char **argv)
{
    int w, h, x, y, i, k;
    int iter = 50;
    double limit = 2.0;
    double Cr[8], Ci, Zr[8], Zi[8], Tr, Ti;
    int escaped;

    w = h = atoi(argv[1]);

    printf("P4\n%d %d\n",w,h);

    for(y=0;y<h;++y)
    {
        Ci = 2.0*y/h - 1.0;
        for(x=0;x<w;x+=8)
        {
            for(k=0;k<8;++k)
            {
                Cr[k] = 2.0*(x+k)/w - 1.5;
                Zr[k] = Cr[k];
                Zi[k] = Ci;
            }

            escaped = 0;
            for (i=0;i<iter && escaped != 0xff;++i)
            {
                for(k=0;k<8;++k)
                {
                    Tr = Zr[k] * Zr[k];
                    Ti = Zi[k] * Zi[k];
                    if(Tr+Ti > limit*limit) escaped |= 0x80 >> k;
                    Zi[k] = 2.0*Zr[k]*Zi[k] + Ci;
                    Zr[k] = Tr - Ti + Cr[k];
                }
            }

            putc(~escaped & 0xff,stdout);
        }
    }
    return 0;
}
