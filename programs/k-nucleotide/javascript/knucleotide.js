/* The Computer Language Benchmarks Game
   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/

   Based on Node js #2 implementation of Jesse Millikan, Matt Baker and Roman Pletnev
   Contributed by Dani Biro

   croftlang/benchmarks: one thread, counting each length in turn, where four
   worker threads shared the lengths out and coded the letters; each line's
   letters coded as (letter >> 1) & 3, so A 0, C 1, T 2 and G 3, into a
   Uint8Array that doubles as it fills, where a worker coded 128 KB blocks
   from a table; every run of the sequence counted, moving the key on before
   counting it, where the last runs weren't; shares sorted by count and then
   key; the output written once at the end.
*/

'use strict';

const rd = require('readline');

function RefNum (num) { this.num = num; }
RefNum.prototype.toString = function () { return this.num.toString(); };

function sliceToInt (seq, start, end) {
  let val = 0;
  for (let i = start; i < end; ++i) {
    val = (val * 4) + seq[i];
  }
  return val;
}

function bitwiseTrimLeft (value, length) {
  return (
    value - (Math.floor(value / Math.pow(2, length)) * Math.pow(2, length))
  );
}

const keyMap = ['A', 'C', 'T', 'G'];

function keyToString (value, length) {
  const str = new Array(length);
  for (let i = 0; i < length; ++i) {
    const key = bitwiseTrimLeft(value, 2);
    str[length - i - 1] = keyMap[key];
    value = Math.floor(value / 4);
  }
  return str.join('');
}

function frequency (seq, length) {
  const freq = new Map();
  const maskLength = length * 2 - 2;
  let key = sliceToInt(seq, 0, length - 1);

  for (let i = length - 1; i < seq.length; ++i) {
    key = bitwiseTrimLeft(key, maskLength) * 4 + seq[i];
    const cur = freq.get(key);
    if (cur === undefined) {
      freq.set(key, new RefNum(1));
    } else {
      cur.num++;
    }
  }
  return freq;
}

function sort (seq, length) {
  const f = frequency(seq, length);
  const keys = Array.from(f.keys());
  const n = seq.length - length + 1;
  const res = [];
  keys.sort((a, b) => (f.get(b).num - f.get(a).num) || (a - b));
  const len = keys.length;

  for (let i = 0; i < len; ++i) {
    const key = keys[i];
    res.push(`${keyToString(key, length)} ${(f.get(key).num * 100 / n).toFixed(3)}\n`);
  }

  res.push('\n');
  return res.join('');
}

function toTransformedBuffer (str) {
  const array = new Uint8Array(str.length);
  for (let i = 0; i < array.length; ++i) {
    array[i] = (str.charCodeAt(i) >> 1) & 3;
  }
  return array;
}

function find (seq, str) {
  const f = frequency(seq, str.length);
  const buffer = toTransformedBuffer(str);
  const found = f.get(sliceToInt(buffer, 0, str.length));
  return `${found ? found.num : 0}\t${str}\n`;
}

function main () {
  let reading = false;
  let seq = new Uint8Array(1 << 20);
  let length = 0;

  const lineHandler = function (line) {
    if (reading) {
      if (line[0] === '>') {
        reading = false;
        return;
      }
      if (length + line.length > seq.length) {
        const bigger = new Uint8Array(seq.length * 2);
        bigger.set(seq);
        seq = bigger;
      }
      for (let i = 0; i < line.length; ++i) {
        seq[length++] = (line.charCodeAt(i) >> 1) & 3;
      }
    } else if (line[0] === '>') {
      reading = line.slice(0, 6) === '>THREE';
    };
  };

  rd.createInterface({
    input: process.stdin,
    terminal: false
  })
    .on('line', lineHandler)
    .on('close', function () {
      seq = seq.subarray(0, length);
      const res = [];
      res.push(sort(seq, 1));
      res.push(sort(seq, 2));
      res.push(find(seq, 'GGT'));
      res.push(find(seq, 'GGTA'));
      res.push(find(seq, 'GGTATT'));
      res.push(find(seq, 'GGTATTTTAATT'));
      res.push(find(seq, 'GGTATTTTAATTTATAGT'));
      process.stdout.write(res.join(''));
    });
}

main();
