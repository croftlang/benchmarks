// croftlang/benchmarks: Scala 3 translation of the Benchmarks Game Java
// program fasta.java (fasta).
//
// Original Java program:
//   The Computer Language Benchmarks Game
//   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
//   modified by Mehmet D. AKIN
//   modified by Rikard Mustajärvi

import java.io.OutputStream

object fasta:
  val IM = 139968
  val IA = 3877
  val IC = 29573

  val LINE_LENGTH = 60
  val BUFFER_SIZE = (LINE_LENGTH + 1) * 1024 // add 1 for '\n'

  // Weighted selection from alphabet
  val ALU: String =
    "GGCCGGGCGCGGTGGCTCACGCCTGTAATCCCAGCACTTTGG" +
    "GAGGCCGAGGCGGGCGGATCACCTGAGGTCAGGAGTTCGAGA" +
    "CCAGCCTGGCCAACATGGTGAAACCCCGTCTCTACTAAAAAT" +
    "ACAAAAATTAGCCGGGCGTGGTGGCGCGCGCCTGTAATCCCA" +
    "GCTACTCGGGAGGCTGAGGCAGGAGAATCGCTTGAACCCGGG" +
    "AGGCGGAGGTTGCAGTGAGCCGAGATCGCGCCACTGCACTCC" +
    "AGCCTGGGCGACAGAGCGAGACTCCGTCTCAAAAA"

  private val IUB = FloatProbFreq(
    "acgtBDHKMNRSVWY".getBytes,
    Array(
      0.27, 0.12, 0.12, 0.27,
      0.02, 0.02, 0.02, 0.02,
      0.02, 0.02, 0.02, 0.02,
      0.02, 0.02, 0.02))

  private val HOMO_SAPIENS = FloatProbFreq(
    "acgt".getBytes,
    Array(
      0.3029549426680,
      0.1979883004921,
      0.1975473066391,
      0.3015094502008))

  def makeRandomFasta(id: String, desc: String, fpf: FloatProbFreq,
                      nChars0: Int, writer: OutputStream): Unit =
    var nChars = nChars0
    val buffer = new Array[Byte](BUFFER_SIZE)

    if buffer.length % (LINE_LENGTH + 1) != 0 then
      throw IllegalStateException(
        "buffer size must be a multiple of line length (including line break)")

    val descStr = ">" + id + " " + desc + '\n'
    writer.write(descStr.getBytes)

    var bufferIndex = 0
    while nChars > 0 do
      val chunkSize = if nChars >= LINE_LENGTH then LINE_LENGTH else nChars

      if bufferIndex == BUFFER_SIZE then
        writer.write(buffer, 0, bufferIndex)
        bufferIndex = 0

      bufferIndex = fpf.selectRandomIntoBuffer(buffer, bufferIndex, chunkSize)
      buffer(bufferIndex) = '\n'
      bufferIndex += 1

      nChars -= chunkSize

    writer.write(buffer, 0, bufferIndex)

  def makeRepeatFasta(id: String, desc: String, alu: String,
                      nChars0: Int, writer: OutputStream): Unit =
    var nChars = nChars0
    val aluBytes = alu.getBytes
    var aluIndex = 0

    val buffer = new Array[Byte](BUFFER_SIZE)

    if buffer.length % (LINE_LENGTH + 1) != 0 then
      throw IllegalStateException(
        "buffer size must be a multiple of line length (including line break)")

    val descStr = ">" + id + " " + desc + '\n'
    writer.write(descStr.getBytes)

    var bufferIndex = 0
    while nChars > 0 do
      val chunkSize = if nChars >= LINE_LENGTH then LINE_LENGTH else nChars

      if bufferIndex == BUFFER_SIZE then
        writer.write(buffer, 0, bufferIndex)
        bufferIndex = 0

      var i = 0
      while i < chunkSize do
        if aluIndex == aluBytes.length then aluIndex = 0
        buffer(bufferIndex) = aluBytes(aluIndex)
        bufferIndex += 1
        aluIndex += 1
        i += 1
      buffer(bufferIndex) = '\n'
      bufferIndex += 1

      nChars -= chunkSize

    writer.write(buffer, 0, bufferIndex)

  def main(args: Array[String]): Unit =
    val n = if args.length > 0 then Integer.parseInt(args(0)) else 1000

    val out: OutputStream = System.out
    makeRepeatFasta("ONE", "Homo sapiens alu", ALU, n * 2, out)
    makeRandomFasta("TWO", "IUB ambiguity codes", IUB, n * 3, out)
    makeRandomFasta("THREE", "Homo sapiens frequency", HOMO_SAPIENS, n * 5, out)
    out.close()

final class FloatProbFreq(val chars: Array[Byte], probs0: Array[Double]):
  val probs: Array[Float] = new Array[Float](probs0.length)

  locally:
    var i = 0
    while i < probs0.length do
      probs(i) = probs0(i).toFloat
      i += 1
    makeCumulative()

  private def makeCumulative(): Unit =
    var cp = 0.0
    var i = 0
    while i < probs.length do
      cp += probs(i)
      probs(i) = cp.toFloat
      i += 1

  def selectRandomIntoBuffer(buffer: Array[Byte], bufferIndex0: Int, nRandom: Int): Int =
    val chars = this.chars
    val probs = this.probs
    val len = probs.length
    var bufferIndex = bufferIndex0

    var rIndex = 0
    while rIndex < nRandom do
      val r = FloatProbFreq.random(1.0f)
      var i = 0
      var found = false
      while !found && i < len do
        if r < probs(i) then
          buffer(bufferIndex) = chars(i)
          bufferIndex += 1
          found = true
        i += 1

      if !found then
        buffer(bufferIndex) = chars(len - 1)
        bufferIndex += 1
      rIndex += 1

    bufferIndex

object FloatProbFreq:
  private var last = 42

  // pseudo-random number generator
  def random(max: Float): Float =
    val oneOverIM = 1.0f / fasta.IM
    last = (last * fasta.IA + fasta.IC) % fasta.IM
    max * last * oneOverIM
