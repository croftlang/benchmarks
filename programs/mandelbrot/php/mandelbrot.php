<?php
/* The Computer Language Benchmarks Game
   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
   contributed by Thomas GODART (based on Greg Buchholz's C program) 
   modified by anon

   croftlang/benchmarks: works out eight points at a time, as the Rust #1
   program does: the eight points of a byte start at z = c and take each
   step together, a bit is set for each point whose |z|^2 passes 4, and the
   byte stops after 50 steps or once all eight have escaped. The width has
   to be a multiple of 8. The original worked out one point at a time.
*/

ob_implicit_flush(1);
ob_start(NULL, 4096);


$h = ($argc == 2) ? ((int)$argv[1]) : 600;
$w = $h;

printf ("P4\n%d %d\n", $w, $h);

$yfac = 2.0 / $h;
$xfac = 2.0 / $w;

$Cr = array_fill(0, 8, 0.0);
$Zr = $Cr;
$Zi = $Cr;

for ($y = 0 ; $y < $h ; ++$y)
{
   $row = '';

   $Ci = $y * $yfac - 1.0;

   for ($x = 0 ; $x < $w ; $x += 8)
   {
      for ($k = 0 ; $k < 8 ; ++$k)
      {
         $Cr[$k] = ($x + $k) * $xfac - 1.5;
         $Zr[$k] = $Cr[$k];
         $Zi[$k] = $Ci;
      }

      $escaped = 0;
      for ($i = 0 ; $i < 50 && $escaped !== 0xff ; ++$i)
      {
         for ($k = 0 ; $k < 8 ; ++$k)
         {
            $Tr = $Zr[$k] * $Zr[$k];
            $Ti = $Zi[$k] * $Zi[$k];
            if ($Tr + $Ti > 4.0) $escaped |= 0x80 >> $k;
            $Zi[$k] = 2.0 * $Zr[$k] * $Zi[$k] + $Ci;
            $Zr[$k] = $Tr - $Ti + $Cr[$k];
         }
      }

      $row .= chr(~$escaped & 0xff);
   }
   echo $row;
}

