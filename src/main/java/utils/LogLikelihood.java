package utils;

public class LogLikelihood {

    /**
     * Computes the log-likelihood ratio between two words.
     *
     * @param c1  occurrences of w1
     * @param c2  occurrences of w2
     * @param c12 co-occurrences of w1 w2
     * @param N   total number of tokens
     * @return log-likelihood ratio (LLR)
     */
    public static double computeLLR(long c1, long c2, long c12, long N) {
        // Basic sanity checks
        if (c1 <= 0 || c2 <= 0 || N <= 0 || c12 < 0 || c12 > c1 || c12 > c2) {
            throw new IllegalArgumentException("Invalid frequency arguments.");
        }

        double p  = (double) c2 / (double) N;
        double p1 = (double) c12 / (double) c1;
        double p2 = (double) (c2 - c12) / (double) (N - c1);

        double term1 = logL(c12,       c1,       p);
        double term2 = logL(c2 - c12,  N - c1,   p);
        double term3 = logL(c12,       c1,       p1);
        double term4 = logL(c2 - c12,  N - c1,   p2);

        return term1 + term2 - term3 - term4;
    }

    /**
     * Computes log L(k, n, x) = log( x^k * (1-x)^(n-k) )
     *                          = k log(x) + (n-k) log(1-x)
     */
    private static double logL(long k, long n, double x) {
        if (x == 0.0 || x == 1.0) {
            // Avoid log(0)
            if (k == 0 || k == n) return 0.0;
            return Double.NEGATIVE_INFINITY;
        }
        return k * Math.log(x) + (n - k) * Math.log(1.0 - x);
    }
}
