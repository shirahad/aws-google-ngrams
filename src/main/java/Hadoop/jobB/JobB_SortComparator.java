package Hadoop.jobB;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.WritableComparable;
import org.apache.hadoop.io.WritableComparator;

public class JobB_SortComparator extends WritableComparator {

    protected JobB_SortComparator() {
        super(Text.class, true);
    }

    @Override
    public int compare(WritableComparable a, WritableComparable b) {

        String[] A = a.toString().split("\t");
        String[] B = b.toString().split("\t");

        // Key format:
        // DECADE\tTOKEN

        // 1) Sort by decade
        int c = A[0].compareTo(B[0]);
        if (c != 0) return c;

        // 2) Force "*" to be first
        boolean aIsStar = A[1].equals("*");
        boolean bIsStar = B[1].equals("*");

        if (aIsStar && !bIsStar) return -1;
        if (!aIsStar && bIsStar) return 1;

        // 3) Otherwise, sort by token
        return A[1].compareTo(B[1]);
    }
}

