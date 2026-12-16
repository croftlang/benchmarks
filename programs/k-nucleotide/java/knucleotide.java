/* The Computer Language Benchmarks Game
 https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
 
 contributed by James McIlree
 modified by Tagir Valeev

 croftlang/benchmarks: one thread, counting each length in turn, where an
 executor ran a task for each length and starting place; java.util.HashMap
 of Long keys to a Count object, whose count goes up where it is (as Java #4
 keeps a Value), where it was fastutil's Long2IntOpenHashMap and addTo; one
 key moved on a letter at a time, where each run's key was worked
 out from its letters; letters coded as (letter >> 1) & 3, so A 0, C 1, T 2
 and G 3, where a table gave A 0, C 1, G 2 and T 3; ties sorted by key, and
 shares in doubles, where they were floats.
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class knucleotide {
    static final char[] nucleotides = { 'A', 'C', 'T', 'G' };

    static class Count {
        int value = 1;
    }

    static class Result {
        HashMap<Long, Count> map = new HashMap<>();
        int keyLength;
    
        public Result(int keyLength) {
            this.keyLength = keyLength;
        }
    }

    static Result createFragmentMap(byte[] sequence, int fragmentLength) {
        Result res = new Result(fragmentLength);
        HashMap<Long, Count> map = res.map;
        long mask = (1L << (2 * fragmentLength)) - 1;
        long key = 0;
        for (int index = 0; index < fragmentLength - 1; index++) {
            key = (key << 2) | sequence[index];
        }
        for (int index = fragmentLength - 1; index < sequence.length; index++) {
            key = ((key << 2) | sequence[index]) & mask;
            Count count = map.get(key);
            if (count == null) {
                map.put(key, new Count());
            } else {
                count.value++;
            }
        }

        return res;
    }

    static String writeFrequencies(double totalCount, Result frequencies) {
        List<Map.Entry<Long, Count>> freq = new ArrayList<>(frequencies.map.entrySet());
        freq.sort((a, b) -> a.getValue().value != b.getValue().value
                ? Integer.compare(b.getValue().value, a.getValue().value)
                : Long.compare(a.getKey(), b.getKey()));
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Long, Count> entry : freq) {
            sb.append(String.format(Locale.ENGLISH, "%s %.3f\n",
                    keyToString(entry.getKey(), frequencies.keyLength),
                    entry.getValue().value * 100.0 / totalCount));
        }
        return sb.append('\n').toString();
    }

    static String writeCount(byte[] sequence, String nucleotideFragment) {
        byte[] key = toCodes(nucleotideFragment.getBytes(StandardCharsets.ISO_8859_1),
                nucleotideFragment.length());
        long k = getKey(key, 0, nucleotideFragment.length());
        Result f = createFragmentMap(sequence, nucleotideFragment.length());
        Count c = f.map.get(k);
        int count = c == null ? 0 : c.value;

        return count + "\t" + nucleotideFragment + '\n';
    }

    /**
     * Convert long key to the nucleotides string
     */
    static String keyToString(long key, int length) {
        char[] res = new char[length];
        for (int i = 0; i < length; i++) {
            res[length - i - 1] = nucleotides[(int) (key & 0x3)];
            key >>= 2;
        }
        return new String(res);
    }

    /**
     * Get the long key for given byte array of codes at given offset and length
     * (length must be less than 32)
     */
    static long getKey(byte[] arr, int offset, int length) {
        long key = 0;
        for (int i = offset; i < offset + length; i++) {
            key = key * 4 + arr[i];
        }
        return key;
    }

    /**
     * Convert given byte array (limiting to given length) containing acgtACGT
     * to codes (0 = A, 1 = C, 2 = T, 3 = G) and returns new array
     */
    static byte[] toCodes(byte[] sequence, int length) {
        byte[] result = new byte[length];
        for (int i = 0; i < length; i++) {
            result[i] = (byte) ((sequence[i] >> 1) & 3);
        }
        return result;
    }

    static byte[] read(InputStream is) throws IOException {
        String line;
        BufferedReader in = new BufferedReader(new InputStreamReader(is,
                StandardCharsets.ISO_8859_1));
        while ((line = in.readLine()) != null) {
            if (line.startsWith(">THREE"))
                break;
        }
    
        byte[] bytes = new byte[1048576];
        int position = 0;
        while ((line = in.readLine()) != null && line.charAt(0) != '>') {
            if (line.length() + position > bytes.length) {
                byte[] newBytes = new byte[bytes.length * 2];
                System.arraycopy(bytes, 0, newBytes, 0, position);
                bytes = newBytes;
            }
            for (int i = 0; i < line.length(); i++)
                bytes[position++] = (byte) line.charAt(i);
        }
    
        return toCodes(bytes, position);
    }

    public static void main(String[] args) throws Exception {
        byte[] sequence = read(System.in);

        StringBuilder sb = new StringBuilder();

        sb.append(writeFrequencies(sequence.length, createFragmentMap(sequence, 1)));
        sb.append(writeFrequencies(sequence.length - 1, createFragmentMap(sequence, 2)));

        String[] nucleotideFragments = { "GGT", "GGTA", "GGTATT", "GGTATTTTAATT",
                "GGTATTTTAATTTATAGT" };
        for (String nucleotideFragment : nucleotideFragments) {
            sb.append(writeCount(sequence, nucleotideFragment));
        }

        System.out.print(sb);
    }
}
