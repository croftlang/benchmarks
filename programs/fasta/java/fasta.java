/*
 * The Computer Language Benchmarks Game
 * https://salsa.debian.org/benchmarksgame-team/benchmarksgame/
 *
 * modified by Mehmet D. AKIN
 * modified by Rikard Mustajärvi
 *
 * croftlang/benchmarks: the chances and the random numbers are doubles,
 * each random number is last / IM, and a letter is picked by counting the
 * cumulative chances at or below it, as the C #5 program does; the
 * repeated sequence is copied a line at a time from ALU with its first line
 * added to the end. The original used floats, multiplied by 1.0f / IM,
 * stopped at the first chance above the number, and copied ALU a letter at
 * a time.
 */

import java.io.IOException;
import java.io.OutputStream;

class fasta {
   static final int IM = 139968;
   static final int IA = 3877;
   static final int IC = 29573;

   static final int LINE_LENGTH = 60;
   static final int BUFFER_SIZE = (LINE_LENGTH + 1)*1024; // add 1 for '\n'

    // Weighted selection from alphabet
    public static String ALU =
              "GGCCGGGCGCGGTGGCTCACGCCTGTAATCCCAGCACTTTGG"
            + "GAGGCCGAGGCGGGCGGATCACCTGAGGTCAGGAGTTCGAGA"
            + "CCAGCCTGGCCAACATGGTGAAACCCCGTCTCTACTAAAAAT"
            + "ACAAAAATTAGCCGGGCGTGGTGGCGCGCGCCTGTAATCCCA"
            + "GCTACTCGGGAGGCTGAGGCAGGAGAATCGCTTGAACCCGGG"
            + "AGGCGGAGGTTGCAGTGAGCCGAGATCGCGCCACTGCACTCC"
            + "AGCCTGGGCGACAGAGCGAGACTCCGTCTCAAAAA";

    private static final FloatProbFreq IUB = new FloatProbFreq(
          new byte[]{
                'a',  'c',  'g',  't',
                'B',  'D',  'H',  'K',
                'M',  'N',  'R',  'S',
                'V',  'W',  'Y'},
          new double[]{
                0.27, 0.12, 0.12, 0.27,
                0.02, 0.02, 0.02, 0.02,
                0.02, 0.02, 0.02, 0.02,
                0.02, 0.02, 0.02,
                }
          );

    private static final FloatProbFreq HOMO_SAPIENS = new FloatProbFreq(
          new byte[]{
                'a',
                'c',
                'g',
                't'},
          new double[]{
                0.3029549426680d,
                0.1979883004921d,
                0.1975473066391d,
                0.3015094502008d}
          );

   static final void makeRandomFasta(String id, String desc,
         FloatProbFreq fpf, int nChars, OutputStream writer)
         throws IOException
   {
      final int LINE_LENGTH = fasta.LINE_LENGTH;
      final int BUFFER_SIZE = fasta.BUFFER_SIZE;
      byte[] buffer = new byte[BUFFER_SIZE];

      if (buffer.length % (LINE_LENGTH + 1) != 0) {
         throw new IllegalStateException(
            "buffer size must be a multiple of " +
            "line length (including line break)");
      }

      String descStr = ">" + id + " " + desc + '\n';
      writer.write(descStr.getBytes());

      int bufferIndex = 0;
      while (nChars > 0) {
         int chunkSize;
         if (nChars >= LINE_LENGTH) {
            chunkSize = LINE_LENGTH;
         } else {
            chunkSize = nChars;
         }

         if (bufferIndex == BUFFER_SIZE) {
            writer.write(buffer, 0, bufferIndex);
            bufferIndex = 0;
         }

         bufferIndex = fpf
            .selectRandomIntoBuffer(buffer, bufferIndex, chunkSize);
         buffer[bufferIndex++] = '\n';

         nChars -= chunkSize;
      }

      writer.write(buffer, 0, bufferIndex);
   }

    static final void makeRepeatFasta(
          String id, String desc, String alu,
          int nChars, OutputStream writer) throws IOException
    {
       final byte[] aluBytes = alu.getBytes();
       final int aluLength = aluBytes.length;
       final byte[] extended = new byte[aluLength + LINE_LENGTH];
       System.arraycopy(aluBytes, 0, extended, 0, aluLength);
       System.arraycopy(aluBytes, 0, extended, aluLength, LINE_LENGTH);
       int aluIndex = 0;

       final int LINE_LENGTH = fasta.LINE_LENGTH;
       final int BUFFER_SIZE = fasta.BUFFER_SIZE;
       byte[] buffer = new byte[BUFFER_SIZE];

       if (buffer.length % (LINE_LENGTH + 1) != 0) {
          throw new IllegalStateException(
                "buffer size must be a multiple " +
                "of line length (including line break)");
       }

        String descStr = ">" + id + " " + desc + '\n';
        writer.write(descStr.getBytes());

        int bufferIndex = 0;
        while (nChars > 0) {
           final int chunkSize;
           if (nChars >= LINE_LENGTH) {
              chunkSize = LINE_LENGTH;
         } else {
            chunkSize = nChars;
         }

           if (bufferIndex == BUFFER_SIZE) {
                writer.write(buffer, 0, bufferIndex);
                bufferIndex = 0;
           }

           System.arraycopy(extended, aluIndex, buffer, bufferIndex, chunkSize);
           bufferIndex += chunkSize;
           aluIndex += chunkSize;
           if (aluIndex >= aluLength) {
              aluIndex -= aluLength;
           }
           buffer[bufferIndex++] = '\n';

           nChars -= chunkSize;
        }

       writer.write(buffer, 0, bufferIndex);
    }

    public static void main(String[] args) throws IOException
    {
        int n = 1000;
//        int n = 25000000;
        if (args.length > 0) {
         n = Integer.parseInt(args[0]);
      }

        OutputStream out = System.out;
        makeRepeatFasta("ONE", "Homo sapiens alu", ALU, n * 2, out);
        makeRandomFasta("TWO", "IUB ambiguity codes", IUB, n * 3, out);
        makeRandomFasta("THREE", "Homo sapiens frequency", HOMO_SAPIENS, n * 5, out);
        out.close();
    }

    public static final class FloatProbFreq {
       static int last = 42;
       final byte[] chars;
       final double[] probs;

       public FloatProbFreq(byte[] chars, double[] probs) {
          this.chars = chars;
          this.probs = new double[probs.length];
          for (int i = 0; i < probs.length; i++) {
             this.probs[i] = probs[i];
          }
          makeCumulative();
       }

       private final void makeCumulative() {
            double cp = 0.0;
            for (int i = 0; i < probs.length; i++) {
                cp += probs[i];
                probs[i] = cp;
            }
        }

       public final int selectRandomIntoBuffer(
             byte[] buffer, int bufferIndex, final int nRandom) {
          final byte[] chars = this.chars;
          final double[] probs = this.probs;
          final int len = probs.length;

          for (int rIndex = 0; rIndex < nRandom; rIndex++) {
             final double r = random(1.0);
             int count = 0;
             for (int i = 0; i < len; i++) {
                if (probs[i] <= r) {
                   count++;
                }
             }
             buffer[bufferIndex++] = chars[count];
          }

            return bufferIndex;
       }

        // pseudo-random number generator
        public static final double random(final double max) {
            last = (last * IA + IC) % IM;
            return max * last / IM;
        }
    }
}
