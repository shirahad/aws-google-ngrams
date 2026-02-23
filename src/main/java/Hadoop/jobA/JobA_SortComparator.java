package Hadoop.jobA;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.WritableComparable;
import org.apache.hadoop.io.WritableComparator;

public class JobA_SortComparator extends WritableComparator {

    protected JobA_SortComparator() {
        super(Text.class, true);
    }

    @Override
    public int compare(WritableComparable a, WritableComparable b) {

        String[] A = a.toString().split("\t");
        String[] B = b.toString().split("\t");

        // Key formats:
        // DECADE\t*
        // DECADE\tW\t*
        // DECADE\tW

        // 1) Compare by DECADE
        int c = A[0].compareTo(B[0]);
        if (c != 0) return c;

        // -----------------------------
        // 2) Handle the global '*' first
        // -----------------------------
        boolean aIsGlobalStar = (A.length == 2 && A[1].equals("*"));
        boolean bIsGlobalStar = (B.length == 2 && B[1].equals("*"));

        if (aIsGlobalStar && !bIsGlobalStar) return -1;
        if (!aIsGlobalStar && bIsGlobalStar) return 1;
        if (aIsGlobalStar) return 0;

        // -----------------------------
        // 3) Extract the word part
        // -----------------------------
        String aWord = A[1];  // works for both W* and W
        String bWord = B[1];

        // Order by word lexicographically
        c = aWord.compareTo(bWord);
        if (c != 0) return c;

        // -----------------------------
        // 4) Same word: enforce W* before W
        // -----------------------------
        boolean aIsWordStar = (A.length == 3 && A[2].equals("*"));
        boolean bIsWordStar = (B.length == 3 && B[2].equals("*"));

        if (aIsWordStar && !bIsWordStar) return -1;
        if (!aIsWordStar && bIsWordStar) return 1;

        return 0;
    }
}


