// croftlang/benchmarks: Scala 3 translation of the Benchmarks Game Java
// program mandelbrot.java (mandelbrot).
//
// Original Java program:
//   The Computer Language Benchmarks Game
//   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
//   contributed by Stefan Krause
//   slightly modified by Chad Whipkey

import java.io.PrintStream

object mandelbrot:
  def main(args: Array[String]): Unit =
    Mandelbrot(Integer.parseInt(args(0))).compute()

  final class Mandelbrot(size: Int):
    private val BUFFER_SIZE = 8192

    private val out: PrintStream = System.out
    private val buf = new Array[Byte](BUFFER_SIZE)
    private var bufLen = 0
    private val fac = 2.0 / size
    private val shift = if size % 8 == 0 then 0 else 8 - size % 8

    def compute(): Unit =
      out.format("P4\n%d %d\n", size, size)
      var y = 0
      while y < size do
        computeRow(y)
        y += 1
      out.write(buf, 0, bufLen)
      out.close()

    // croftlang/benchmarks: works out eight points at a time, as the Rust #1
    // program does: the eight points of a byte start at z = c and take each
    // step together, a bit is set for each point whose |z|^2 passes 4, and
    // the byte stops after 50 steps or once all eight have escaped. The
    // width has to be a multiple of 8. The Java program works out one point
    // at a time.
    private def computeRow(y: Int): Unit =
      val Ci = y * fac - 1.0
      val bufLocal = buf
      val Cr = new Array[Double](8)
      val Zr = new Array[Double](8)
      val Zi = new Array[Double](8)
      var x = 0
      while x < size do
        var k = 0
        while k < 8 do
          Cr(k) = (x + k) * fac - 1.5
          Zr(k) = Cr(k)
          Zi(k) = Ci
          k += 1
        var escaped = 0
        var i = 0
        while i < 50 && escaped != 0xff do
          k = 0
          while k < 8 do
            val ZrN = Zr(k) * Zr(k)
            val ZiN = Zi(k) * Zi(k)
            if ZrN + ZiN > 4.0 then escaped |= 0x80 >> k
            Zi(k) = 2.0 * Zr(k) * Zi(k) + Ci
            Zr(k) = ZrN - ZiN + Cr(k)
            k += 1
          i += 1
        bufLocal(bufLen) = (~escaped).toByte
        bufLen += 1
        if bufLen == BUFFER_SIZE then
          out.write(bufLocal, 0, BUFFER_SIZE)
          bufLen = 0
        x += 8
