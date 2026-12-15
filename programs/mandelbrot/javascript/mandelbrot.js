/* The Computer Language Benchmarks Game
   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/

   Greg Buchholz's simple C #2 program buffered, by Isaac Gouy. 

   croftlang/benchmarks: works out eight points at a time, as the Rust #1
   program does: the eight points of a byte start at z = c and take each
   step together, a bit is set for each point whose |z|^2 passes 4, and the
   byte stops after 50 steps or once all eight have escaped. The width has
   to be a multiple of 8. The rows are kept and written at the end, rather
   than with a write for each row.
*/

const iter = 50, limit = 2.0;

const h = +process.argv[2] || 200, w = h;
const bytesPerRow = w >> 3;

const header = Buffer.from(`P4\n${w} ${h}\n`);
const image = Buffer.alloc(header.length + bytesPerRow * h);
header.copy(image);
let at = header.length;

const cr = new Float64Array(8), zr = new Float64Array(8), zi = new Float64Array(8);

for (let y = 0; y < h; ++y) {
  const ci = 2 * y / h - 1;

  for (let x = 0; x < w; x += 8) {
    for (let k = 0; k < 8; ++k) {
      cr[k] = 2 * (x + k) / w - 1.5;
      zr[k] = cr[k];
      zi[k] = ci;
    }

    let escaped = 0;
    for (let i = 0; i < iter && escaped !== 0xff; ++i) {
      for (let k = 0; k < 8; ++k) {
        const tr = zr[k] * zr[k];
        const ti = zi[k] * zi[k];
        if (tr + ti > limit * limit) escaped |= 0x80 >> k;
        zi[k] = 2 * zr[k] * zi[k] + ci;
        zr[k] = tr - ti + cr[k];
      }
    }

    image[at++] = ~escaped & 0xff;
  }
}

process.stdout.write(image);
