<?php
/* 
   The Computer Language Benchmarks Game
   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/

   contributed by Damien Bonvillain
   fixed by Isaac Gouy
   improved by Levi Cameron

   croftlang/benchmarks: one process, doing the jobs in turn, where it forked
   a process for each and gathered their output through a message queue; the
   letters coded as (letter >> 1) & 3, so A 0, C 1, T 2 and G 3, with strtr,
   and each run keyed by an integer moved on a letter at a time, where the
   key was the run's letters cut out with substr; counts sorted by count and
   then key, where it sorted the shares alone; the shares and counts written
   from the counts at the end; the output buffered for the whole run.
*/

ob_start();

$sequence = read_sequence('THREE');

fclose(STDIN);

write_freq($sequence, 1);
write_freq($sequence, 2);
write_count($sequence, 'GGT');
write_count($sequence, 'GGTA');
write_count($sequence, 'GGTATT');
write_count($sequence, 'GGTATTTTAATT');
write_count($sequence, 'GGTATTTTAATTTATAGT');

ob_end_flush();


/* functions definitions follow */
function read_sequence($id) {
   $id = '>' . $id;
   $ln_id = strlen($id);
   $fd = STDIN;

   // reach sequence three
   do {
      $line = stream_get_line($fd, 250, "\n");
	  // if EOF then we couldn't find the sequence
	  if (feof($fd)) exit(-1);
   } while (strncmp($line, $id, $ln_id) !== 0);

   ob_start();	// for repeated string concatenations, output buffering is fastest
   // next, read the content of the sequence
   while (!feof($fd)) {
      $line = stream_get_line($fd, 250, "\n");
      if (!isset($line[0])) continue;
      $c = $line[0];
      if ($c === ';') continue;
      if ($c === '>') break;
      // append the uppercase sequence fragment,
      // must get rid of the CR/LF or whatever if present
      echo $line;
   }
   // croftlang/benchmarks: the letters' codes, where it gave the letters in
   // upper case
   return strtr(ob_get_clean(), 'ACTGactg', "\x00\x01\x02\x03\x00\x01\x02\x03");
}

function key_to_letters($key, $key_length) {
   $letters = '';
   for ($i = 0; $i < $key_length; $i++) {
      $letters = 'ACTG'[$key & 3] . $letters;
      $key >>= 2;
   }
   return $letters;
}

function write_freq($sequence, $key_length) {
   $map = generate_frequencies($sequence, $key_length);
   $keys = array_keys($map);
   usort($keys, function ($a, $b) use ($map) {
      return ($map[$b] <=> $map[$a]) ?: ($a <=> $b);
   });
   $total = strlen($sequence) - $key_length + 1;
   foreach($keys as $key) {
      printf ("%s %.3f\n", key_to_letters($key, $key_length), $map[$key] * 100 / $total);
   }
   echo "\n";
}

function write_count($sequence, $letters) {
   $key_length = strlen($letters);
   $map = generate_frequencies($sequence, $key_length);
   $key = 0;
   for ($i = 0; $i < $key_length; $i++) {
      $key = ($key << 2) | ((ord($letters[$i]) >> 1) & 3);
   }
   if (isset($map[$key])) $value = $map[$key];
   else $value = 0;
   printf ("%d\t%s\n", $value, $letters);
}

/**
 * Returns a map (key, count)
 */
function generate_frequencies($sequence, $key_length) {
   $result = array();
   $length = strlen($sequence);
   $mask = (1 << (2 * $key_length)) - 1;
   $key = 0;
   for ($i = 0; $i < $key_length - 1; $i++) {
      $key = ($key << 2) | ord($sequence[$i]);
   }
   for ($i = $key_length - 1; $i < $length; $i++) {
      $key = (($key << 2) | ord($sequence[$i])) & $mask;
      $x = &$result[$key];
      $x++;
   }
   return $result;
}
