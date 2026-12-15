<?php
/* The Computer Language Benchmarks Game
   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/

   contributed by Wing-Chung Leung
   modified by Isaac Gouy
   modified by anon

   croftlang/benchmarks: works out each random number as the letter is
   picked, and picks it by counting the cumulative chances at or below the
   number, as the C #5 program does, and copies the repeated sequence a
   line at a time from ALU with its first line added to the end. The
   original worked out a line's random numbers into an array first,
   stopped at the first chance above each, and copied each line of the
   repeat in one or two parts.
 */

ob_implicit_flush(1);
ob_start(NULL, 4096);

$last = 42;

/* Weighted selection from alphabet */

function makeCumulative(&$genelist) {
   $cumul = 0.0;
   foreach($genelist as $k=>&$v) {
      $cumul = $v += $cumul;
   }
}


/* Generate and write FASTA format */

function makeRandomFasta(&$genelist, $n) {
   $width = 60;
   $line = str_repeat('?', $width)."\n";
   $letters = array_keys($genelist);
   $probs = array_values($genelist);
   global $last;

   while ($n > 0) {
      $length = $n < $width ? $n : $width;
      for ($j = 0; $j < $length; ++$j) {
         $last = ($last * 3877 + 29573) % 139968;
         $r = 1.0 * $last / 139968;
         $count = 0;
         foreach($probs as $v) {
            if ($v <= $r) {
               ++$count;
            }
         }
         $line[$j] = $letters[$count];
      }
      if ($length === $width) {
         echo $line;
      } else {
         echo substr($line, 0, $length), "\n";
      }
      $n -= $length;
   }
}


function makeRepeatFasta($s, $n) {
   $sLength = strlen($s); $lineLength = 60;
   $extended = $s . substr($s, 0, $lineLength);
   $i = 0;
   while ($n > 0) {
      if ($n < $lineLength) $lineLength = $n;
      echo substr($extended, $i, $lineLength), "\n";
      $i += $lineLength;
      if ($i >= $sLength) $i -= $sLength;
      $n -= $lineLength;
   }
}


/* Main -- define alphabets, make 3 fragments */

$iub=array(
   'a' => 0.27,
   'c' => 0.12,
   'g' => 0.12,
   't' => 0.27,

   'B' => 0.02,
   'D' => 0.02,
   'H' => 0.02,
   'K' => 0.02,
   'M' => 0.02,
   'N' => 0.02,
   'R' => 0.02,
   'S' => 0.02,
   'V' => 0.02,
   'W' => 0.02,
   'Y' => 0.02
);

$homosapiens = array(
   'a' => 0.3029549426680,
   'c' => 0.1979883004921,
   'g' => 0.1975473066391,
   't' => 0.3015094502008
);

$alu =
   'GGCCGGGCGCGGTGGCTCACGCCTGTAATCCCAGCACTTTGG' .
   'GAGGCCGAGGCGGGCGGATCACCTGAGGTCAGGAGTTCGAGA' .
   'CCAGCCTGGCCAACATGGTGAAACCCCGTCTCTACTAAAAAT' .
   'ACAAAAATTAGCCGGGCGTGGTGGCGCGCGCCTGTAATCCCA' .
   'GCTACTCGGGAGGCTGAGGCAGGAGAATCGCTTGAACCCGGG' .
   'AGGCGGAGGTTGCAGTGAGCCGAGATCGCGCCACTGCACTCC' .
   'AGCCTGGGCGACAGAGCGAGACTCCGTCTCAAAAA';

$n = 1000;

if ($_SERVER['argc'] > 1) $n = $_SERVER['argv'][1];

makeCumulative($iub);
makeCumulative($homosapiens);

echo ">ONE Homo sapiens alu\n";
makeRepeatFasta($alu, $n*2);

echo ">TWO IUB ambiguity codes\n";
makeRandomFasta($iub, $n*3);

echo ">THREE Homo sapiens frequency\n";
makeRandomFasta($homosapiens, $n*5);

