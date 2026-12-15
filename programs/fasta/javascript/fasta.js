/* The Computer Language Benchmarks Game
   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/

   Naive transliteration from Drake Diedrich's C program
   contributed by Isaac Gouy 

   croftlang/benchmarks: follows the C #5 program a line at a time: a
   letter is picked by counting the cumulative chances at or below the
   random number, the repeated sequence is copied a line at a time from ALU
   with its first line added to the end, and the lines go into a 64 KB
   buffer that's written when full. The original took away each chance in
   turn until the number went below 0, built each line as a string a
   letter at a time, and wrote each line with process.stdout.write.
*/

const fs = require('fs')

const IM = 139968
const IA = 3877
const IC = 29573
const SEED = 42

let seed = SEED
function fastaRand(max) {
   seed = (seed * IA + IC) % IM
   return max * seed / IM
}

const ALU =
  "GGCCGGGCGCGGTGGCTCACGCCTGTAATCCCAGCACTTTGG" +
  "GAGGCCGAGGCGGGCGGATCACCTGAGGTCAGGAGTTCGAGA" +
  "CCAGCCTGGCCAACATGGTGAAACCCCGTCTCTACTAAAAAT" +
  "ACAAAAATTAGCCGGGCGTGGTGGCGCGCGCCTGTAATCCCA" +
  "GCTACTCGGGAGGCTGAGGCAGGAGAATCGCTTGAACCCGGG" +
  "AGGCGGAGGTTGCAGTGAGCCGAGATCGCGCCACTGCACTCC" +
  "AGCCTGGGCGACAGAGCGAGACTCCGTCTCAAAAA" 

const iub = "acgtBDHKMNRSVWY"
const iubP = [
   0.27, 0.12, 0.12, 0.27, 
   0.02, 0.02, 0.02, 0.02, 0.02, 0.02, 0.02, 0.02, 0.02, 0.02, 0.02 
]

const homosapiens = "acgt"
const  homosapiensP = [
   0.3029549426680,
   0.1979883004921,
   0.1975473066391,
   0.3015094502008
]  

const LINELEN = 60

/* output buffer, written when full */
const out = Buffer.alloc(65536)
let used = 0
function write(bytes, length) {
   if (used + length > out.length) {
      fs.writeSync(1, out, 0, used)
      used = 0
   }
   bytes.copy(out, used, 0, length)
   used += length
}
function flush() {
   fs.writeSync(1, out, 0, used)
   used = 0
}
function writeText(text) {
   const bytes = Buffer.from(text)
   write(bytes, bytes.length)
}

function repeatFasta(seq, n) {
   const len = seq.length
   const extended = Buffer.from(seq + seq.slice(0, LINELEN))
   const line = Buffer.alloc(LINELEN + 1)
   let pos = 0
   while (n > 0) {
      const length = n < LINELEN ? n : LINELEN
      extended.copy(line, 0, pos, pos + length)
      line[length] = 10
      write(line, length + 1)
      pos += length
      if (pos >= len) pos -= len
      n -= length
   }
}

function randomFasta(seq, probability, n) {
   const len = seq.length
   const letters = Buffer.from(seq)
   const cumulative = new Float64Array(len)
   let sum = 0
   for (let j = 0; j < len; j++) {
      sum += probability[j]
      cumulative[j] = sum
   }
   const line = Buffer.alloc(LINELEN + 1)
   while (n > 0) {
      const length = n < LINELEN ? n : LINELEN
      for (let i = 0; i < length; i++) {
         const r = fastaRand(1.0)
         let count = 0
         for (let j = 0; j < len; j++) {
            if (cumulative[j] <= r) count++
         }
         line[i] = letters[count]
      }
      line[length] = 10
      write(line, length + 1)
      n -= length
   }
}

function main(n) {
   writeText(">ONE Homo sapiens alu\n")    
   repeatFasta(ALU, n*2)
   
   writeText(">TWO IUB ambiguity codes\n")     
   randomFasta(iub, iubP, n*3)   
   
   writeText(">THREE Homo sapiens frequency\n")     
   randomFasta(homosapiens, homosapiensP, n*5)     
   flush()
}            

main(+process.argv[2] || 1000)
