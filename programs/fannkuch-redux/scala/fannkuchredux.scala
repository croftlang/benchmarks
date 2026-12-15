// croftlang/benchmarks: Scala 3 translation of the Benchmarks Game Java
// program fannkuchredux.java (fannkuch-redux).
//
// Original Java program:
//   The Computer Language Benchmarks Game
//   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
//   Contributed by Oleg Mazurov, June 2010
//   configured for just one worker thread
//
// The Java program starts one worker thread that takes the chunks in order;
// this translation runs the chunks in a plain sequential loop.

final class Worker(n: Int, fact: Array[Int], chunkSz: Int,
                   maxFlips: Array[Int], chkSums: Array[Int]):
  private val p = new Array[Int](n)
  private val pp = new Array[Int](n)
  private val count = new Array[Int](n)

  private def firstPermutation(idx0: Int): Unit =
    var idx = idx0
    var i = 0
    while i < p.length do
      p(i) = i
      i += 1

    i = count.length - 1
    while i > 0 do
      val d = idx / fact(i)
      count(i) = d
      idx = idx % fact(i)

      System.arraycopy(p, 0, pp, 0, i + 1)
      var j = 0
      while j <= i do
        p(j) = if j + d <= i then pp(j + d) else pp(j + d - i - 1)
        j += 1
      i -= 1

  private def nextPermutation(): Boolean =
    var first = p(1)
    p(1) = p(0)
    p(0) = first

    var i = 1
    count(i) += 1
    while count(i) > i do
      count(i) = 0
      i += 1
      val next = p(1)
      p(0) = next
      var j = 1
      while j < i do
        p(j) = p(j + 1)
        j += 1
      p(i) = first
      first = next
      count(i) += 1
    true

  private def countFlips(): Int =
    var flips = 1
    var first = p(0)
    if p(first) != 0 then
      System.arraycopy(p, 0, pp, 0, pp.length)
      while
        flips += 1
        var lo = 1
        var hi = first - 1
        while lo < hi do
          val t = pp(lo)
          pp(lo) = pp(hi)
          pp(hi) = t
          lo += 1
          hi -= 1
        val t = pp(first)
        pp(first) = first
        first = t
        pp(first) != 0
      do ()
    flips

  def runTask(task: Int): Unit =
    val idxMin = task * chunkSz
    val idxMax = Math.min(fact(n), idxMin + chunkSz)

    firstPermutation(idxMin)

    var maxflips = 1
    var chksum = 0
    var i = idxMin
    var done = false
    while !done do
      if p(0) != 0 then
        val flips = countFlips()
        maxflips = Math.max(maxflips, flips)
        chksum += (if i % 2 == 0 then flips else -flips)

      i += 1
      if i == idxMax then done = true
      else nextPermutation()

    maxFlips(task) = maxflips
    chkSums(task) = chksum

object fannkuchredux:
  // croftlang/benchmarks: one chunk, so all n! permutations are one
  // sequence; the Java program has 150.
  private val NCHUNKS = 1

  private def printResult(n: Int, res: Int, chk: Int): Unit =
    println(s"$chk\nPfannkuchen($n) = $res")

  def main(args: Array[String]): Unit =
    val n = if args.length > 0 then Integer.parseInt(args(0)) else 12
    if n < 0 || n > 12 then // 13! won't fit into int
      printResult(n, -1, -1)
      return
    if n <= 1 then
      printResult(n, 0, 0)
      return

    val fact = new Array[Int](n + 1)
    fact(0) = 1
    var i = 1
    while i < fact.length do
      fact(i) = fact(i - 1) * i
      i += 1

    val chunkSz = (fact(n) + NCHUNKS - 1) / NCHUNKS
    val ntasks = (fact(n) + chunkSz - 1) / chunkSz
    val maxFlips = new Array[Int](ntasks)
    val chkSums = new Array[Int](ntasks)

    val worker = Worker(n, fact, chunkSz, maxFlips, chkSums)
    var task = 0
    while task < ntasks do
      worker.runTask(task)
      task += 1

    var res = 0
    for v <- maxFlips do res = Math.max(res, v)
    var chk = 0
    for v <- chkSums do chk += v

    printResult(n, res, chk)
