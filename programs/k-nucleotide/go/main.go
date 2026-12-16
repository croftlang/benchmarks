/* The Computer Language Benchmarks Game
 * https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
 *
 * contributed by Mark van Weert
 * based on Go#6 C++#2
 *
 * croftlang/benchmarks: one goroutine, counting every run in one map, where
 * a goroutine for each CPU counted every NumCPU-th run into a map of its own
 * and the maps were added together; every key a uint64 and every count a
 * uint32 in the map, added to with counts[key]++, where keys were uint32 up
 * to 16 letters and counts were pointers; ties sorted by key from the
 * smallest up, and shares in float64, where they were float32; the output
 * through a bufio.Writer.
 */

package main

import (
    "bufio"
    "fmt"
    "io"
    "os"
    "sort"
    "strings"
)

var toNum = strings.NewReplacer("A", string(rune(0)), "C", string(rune(1)), "T", string(rune(2)), "G", string(rune(3)), )
var toChar = []byte{'A', 'C', 'T', 'G'}

func main() {
    dna := input()

    out := bufio.NewWriter(os.Stdout)
    defer out.Flush()
    fmt.Fprintln(out, WriteFrequencies(dna, 1))
    fmt.Fprintln(out, WriteFrequencies(dna, 2))
    fmt.Fprintln(out, WriteCount(dna, "GGT"))
    fmt.Fprintln(out, WriteCount(dna, "GGTA"))
    fmt.Fprintln(out, WriteCount(dna, "GGTATT"))
    fmt.Fprintln(out, WriteCount(dna, "GGTATTTTAATT"))
    fmt.Fprintln(out, WriteCount(dna, "GGTATTTTAATTTATAGT"))
}

// input returns the transformed data
func input() []byte {
    data := readStdin()

    // A = 0, C = 1, T = 2, G = 3
    for idx := range data {
        data[idx] = data[idx] >> 1 & 3
    }
    return data
}

// readStdin returns the data marked with >THREE from stdin
func readStdin() []byte {
    // Create a reader for stdin
    reader := bufio.NewReaderSize(os.Stdin, 1<<20)
    var lineCount int
    for {
        // Keep reading until we encounter the start marker >THREE
        line, err := reader.ReadSlice('\n')
        if err != nil {
            panic(err)
        }

        if len(line) == 0 {
            continue
        }

        lineCount++

        if line[0] == '>' && strings.HasPrefix(string(line), ">THREE") {
            data := make([]byte, 0, lineCount*61)
            for {
                // Read from the three section
                line, err := reader.ReadSlice('\n')
                if err != nil && err != io.EOF {
                    panic(err)
                } else if err == io.EOF || len(line) == 0 || line[0] == '>' {
                    // End of input reached (croftlang/benchmarks: or the
                    // next sequence, as the others stop)
                    return data
                }
                // Append the read data to the data slice
                data = append(data, line[:len(line)-1]...)
            }
        }
    }
}

// WriteFrequencies returns the frequencies of the nucleotides with the given length
func WriteFrequencies(data []byte, size int) string {
    // Get counts
    counts := count(data, size)

    // Store the map keys and values in a struct to sort them
    type kv struct {
        Key   uint64
        Value uint32
    }
    var sortedCounts []kv
    for k, v := range counts {
        sortedCounts = append(sortedCounts, kv{k, v})
    }

    sort.Slice(sortedCounts, func(i, j int) bool {
        if sortedCounts[i].Value != sortedCounts[j].Value {
            return sortedCounts[i].Value > sortedCounts[j].Value
        }
        return sortedCounts[i].Key < sortedCounts[j].Key
    })

    sum := float64(len(data) - size + 1)
    var result string
    for _, count := range sortedCounts {
        result += fmt.Sprintf("%v %.3f\n", decompress(count.Key, size), 100.0*float64(count.Value)/sum)
    }

    return result
}

// WriteCount returns the number of given nucleotides in the data
func WriteCount(data []byte, nucleotide string) string {
    size := len(nucleotide)
    counts := count(data, size)
    key := compress([]byte(toNum.Replace(nucleotide)))
    return fmt.Sprintf("%v\t%v", counts[key], nucleotide)
}

// count gives how many times each run of size letters is in data.
func count(data []byte, size int) map[uint64]uint32 {
    counts := make(map[uint64]uint32)
    var key uint64
    mask := uint64(1)<<uint(2*size) - 1

    // Init key
    for i := 0; i < size-1; i++ {
        key = key<<2 | uint64(data[i])
    }

    for idx := size - 1; idx < len(data); idx++ {
        // Update the key with 1 byte, masking out excess information
        key = (key<<2 | uint64(data[idx])) & mask
        counts[key]++
    }

    return counts
}

func compress(sequence []byte) uint64 {
    var num uint64
    for _, char := range sequence {
        num = num<<2 | uint64(char)
    }
    return num
}

func decompress(num uint64, length int) string {
    var sequence = make([]byte, length)
    for i := 0; i < length; i++ {
        sequence[length-i-1] = toChar[byte(num&3)]
        num = num >> 2
    }
    return string(sequence)
}
