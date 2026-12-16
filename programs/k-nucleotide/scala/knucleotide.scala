// croftlang/benchmarks: Scala 3 translation of our Java program for
// k-nucleotide, the Benchmarks Game's Java program knucleotide.java changed
// to the reference (see programs/README.md).
//
// Original Java program:
//   The Computer Language Benchmarks Game
//   https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
//   contributed by James McIlree
//   modified by Tagir Valeev
//
// As in Java: one thread; a java.util.HashMap of Long keys to a Count whose
// count goes up where it is; one key moved on a letter at a time; letters
// coded as (letter >> 1) & 3, so A 0, C 1, T 2 and G 3; ties sorted by key,
// and shares in doubles.

import java.io.{BufferedReader, InputStream, InputStreamReader}
import java.nio.charset.StandardCharsets
import java.util.{ArrayList, HashMap, Locale, Map}

object knucleotide:
  val nucleotides: Array[Char] = Array('A', 'C', 'T', 'G')

  final class Count:
    var value: Int = 1

  final class Result(val keyLength: Int):
    val map = new HashMap[java.lang.Long, Count]()

  def createFragmentMap(sequence: Array[Byte], fragmentLength: Int): Result =
    val res = Result(fragmentLength)
    val map = res.map
    val mask = (1L << (2 * fragmentLength)) - 1
    var key = 0L
    var index = 0
    while index < fragmentLength - 1 do
      key = (key << 2) | sequence(index)
      index += 1
    while index < sequence.length do
      key = ((key << 2) | sequence(index)) & mask
      val count = map.get(key)
      if count == null then map.put(key, Count())
      else count.value += 1
      index += 1
    res

  def writeFrequencies(totalCount: Double, frequencies: Result): String =
    val freq = new ArrayList[Map.Entry[java.lang.Long, Count]](frequencies.map.entrySet())
    freq.sort((a, b) =>
      if a.getValue.value != b.getValue.value then Integer.compare(b.getValue.value, a.getValue.value)
      else java.lang.Long.compare(a.getKey, b.getKey))
    val sb = new StringBuilder
    freq.forEach { entry =>
      sb.append(String.format(Locale.ENGLISH, "%s %.3f\n",
        keyToString(entry.getKey, frequencies.keyLength),
        entry.getValue.value * 100.0 / totalCount))
    }
    sb.append('\n').toString

  def writeCount(sequence: Array[Byte], nucleotideFragment: String): String =
    val key = toCodes(nucleotideFragment.getBytes(StandardCharsets.ISO_8859_1),
      nucleotideFragment.length)
    val k = getKey(key, 0, nucleotideFragment.length)
    val f = createFragmentMap(sequence, nucleotideFragment.length)
    val c = f.map.get(k)
    val count = if c == null then 0 else c.value
    s"$count\t$nucleotideFragment\n"

  // Convert long key to the nucleotides string
  def keyToString(key0: Long, length: Int): String =
    var key = key0
    val res = new Array[Char](length)
    var i = 0
    while i < length do
      res(length - i - 1) = nucleotides((key & 0x3).toInt)
      key >>= 2
      i += 1
    new String(res)

  // Get the long key for given byte array of codes at given offset and length
  def getKey(arr: Array[Byte], offset: Int, length: Int): Long =
    var key = 0L
    var i = offset
    while i < offset + length do
      key = key * 4 + arr(i)
      i += 1
    key

  // Convert given byte array (limiting to given length) containing ACGT to
  // codes (0 = A, 1 = C, 2 = T, 3 = G) and returns new array
  def toCodes(sequence: Array[Byte], length: Int): Array[Byte] =
    val result = new Array[Byte](length)
    var i = 0
    while i < length do
      result(i) = ((sequence(i) >> 1) & 3).toByte
      i += 1
    result

  def read(is: InputStream): Array[Byte] =
    val in = new BufferedReader(new InputStreamReader(is, StandardCharsets.ISO_8859_1))
    var line = in.readLine()
    while line != null && !line.startsWith(">THREE") do
      line = in.readLine()

    var bytes = new Array[Byte](1048576)
    var position = 0
    line = in.readLine()
    while line != null && line.charAt(0) != '>' do
      if line.length + position > bytes.length then
        val newBytes = new Array[Byte](bytes.length * 2)
        System.arraycopy(bytes, 0, newBytes, 0, position)
        bytes = newBytes
      var i = 0
      while i < line.length do
        bytes(position) = line.charAt(i).toByte
        position += 1
        i += 1
      line = in.readLine()

    toCodes(bytes, position)

  def main(args: Array[String]): Unit =
    val sequence = read(System.in)

    val sb = new StringBuilder
    sb.append(writeFrequencies(sequence.length, createFragmentMap(sequence, 1)))
    sb.append(writeFrequencies(sequence.length - 1, createFragmentMap(sequence, 2)))

    for nucleotideFragment <- Array("GGT", "GGTA", "GGTATT", "GGTATTTTAATT", "GGTATTTTAATTTATAGT") do
      sb.append(writeCount(sequence, nucleotideFragment))

    System.out.print(sb)
