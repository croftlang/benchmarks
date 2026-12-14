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

    private def computeRow(y: Int): Unit =
      var bits = 0

      val Ci = y * fac - 1.0
      val bufLocal = buf
      var x = 0
      while x < size do
        var Zr = 0.0
        var Zi = 0.0
        val Cr = x * fac - 1.5
        var i = 50
        var ZrN = 0.0
        var ZiN = 0.0
        while
          Zi = 2.0 * Zr * Zi + Ci
          Zr = ZrN - ZiN + Cr
          ZiN = Zi * Zi
          ZrN = Zr * Zr
          !(ZiN + ZrN > 4.0) && { i -= 1; i > 0 }
        do ()

        bits = bits << 1
        if i == 0 then bits += 1

        if x % 8 == 7 then
          bufLocal(bufLen) = bits.toByte
          bufLen += 1
          if bufLen == BUFFER_SIZE then
            out.write(bufLocal, 0, BUFFER_SIZE)
            bufLen = 0
          bits = 0
        x += 1

      if shift != 0 then
        bits = bits << shift
        bufLocal(bufLen) = bits.toByte
        bufLen += 1
        if bufLen == BUFFER_SIZE then
          out.write(bufLocal, 0, BUFFER_SIZE)
          bufLen = 0
