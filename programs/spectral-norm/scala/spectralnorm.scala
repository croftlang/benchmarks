// croftlang/benchmarks: Scala 3 translation of the Benchmarks Game Java
// program spectralnorm.java (spectral-norm).
//
// Original Java program:
//   The Computer Language Benchmarks Game
//   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
//   contributed by Java novice Jarkko Miettinen
//   modified ~3 lines of the original C#-version
//   by Isaac Gouy
//
// croftlang/benchmarks: each sum of a row is kept in a local variable and
// stored once, and each term divides by A's denominator, as the Go #1
// program (contributed by chaishushan) does. The original multiplied by
// 1.0 / denominator and added to Av(i) in place.

import java.text.{DecimalFormat, NumberFormat}

object spectralnorm:
  private val formatter: NumberFormat = DecimalFormat("#.000000000")

  def main(args: Array[String]): Unit =
    val n = if args.length > 0 then Integer.parseInt(args(0)) else 100

    println(formatter.format(spectralnorm().approximate(n)))

final class spectralnorm:
  def approximate(n: Int): Double =
    // create unit vector
    val u = new Array[Double](n)
    var i = 0
    while i < n do
      u(i) = 1
      i += 1

    // 20 steps of the power method
    val v = new Array[Double](n)
    i = 0
    while i < n do
      v(i) = 0
      i += 1

    i = 0
    while i < 10 do
      multiplyAtAv(n, u, v)
      multiplyAtAv(n, v, u)
      i += 1

    // B=AtA         A multiplied by A transposed
    // v.Bv /(v.v)   eigenvalue of v
    var vBv = 0.0
    var vv = 0.0
    i = 0
    while i < n do
      vBv += u(i) * v(i)
      vv += v(i) * v(i)
      i += 1

    Math.sqrt(vBv / vv)

  /* return element i,j of infinite matrix A */
  private def A(i: Int, j: Int): Double =
    (i + j) * (i + j + 1) / 2 + i + 1

  /* multiply vector v by matrix A */
  private def multiplyAv(n: Int, v: Array[Double], Av: Array[Double]): Unit =
    var i = 0
    while i < n do
      var sum = 0.0
      var j = 0
      while j < n do
        sum += v(j) / A(i, j)
        j += 1
      Av(i) = sum
      i += 1

  /* multiply vector v by matrix A transposed */
  private def multiplyAtv(n: Int, v: Array[Double], Atv: Array[Double]): Unit =
    var i = 0
    while i < n do
      var sum = 0.0
      var j = 0
      while j < n do
        sum += v(j) / A(j, i)
        j += 1
      Atv(i) = sum
      i += 1

  /* multiply vector v by matrix A and then by matrix A transposed */
  private def multiplyAtAv(n: Int, v: Array[Double], AtAv: Array[Double]): Unit =
    val u = new Array[Double](n)
    multiplyAv(n, v, u)
    multiplyAtv(n, u, AtAv)
