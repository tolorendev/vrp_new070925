package vrp.solver.algorithm.ewoa;

import java.util.*;

public class Pool {
    double[][] position;
    int kappa; // Maximum pool size

    public Pool(int kappa, int problemSize) {
        this.kappa = kappa;
        this.position = new double[0][problemSize]; // Initially, no solution in the pool
    }

    public void poolingMechanism(double[][] xWorst, double[] xBest) {
        int problemSize = xBest.length;
        Random rand = new Random();

        double bestMax = Double.MIN_VALUE;
        double bestMin = Double.MAX_VALUE;
        for (double v : xBest) {
            if (v > bestMax) bestMax = v;
            if (v < bestMin) bestMin = v;
        }

        double[][] xBrnd = new double[xWorst.length][problemSize];
        int[][] b = new int[xWorst.length][problemSize];
        for (int i = 0; i < xWorst.length; i++) {
            for (int j = 0; j < problemSize; j++) {
                b[i][j] = rand.nextInt(2); // sinh so ngau nhien "0" hoac "1" (exclusive "2")
                xBrnd[i][j] = rand.nextDouble() * (bestMax - bestMin) + bestMin; // eq.(14)
            }
        }

        double[][] p = new double[xWorst.length][problemSize];
        for (int i = 0; i < xWorst.length; i++) {
            for (int j = 0; j < problemSize; j++) {
                p[i][j] = b[i][j] * xBrnd[i][j] + (1 - b[i][j]) * xWorst[i][j]; // eq.(11)
            }
        }


        // remove duplicates in matrix 'p'
        p = removeDuplicates(p);


        // Update the pool
        int poolCurrentSize = position.length;


        int freeSpace = Math.abs(kappa - poolCurrentSize);

        if (freeSpace != 0) {
            if (p.length <= freeSpace) { //  p <= free space
                // Gộp P vào position và loại bỏ trùng lặp
                double[][] combined = Arrays.copyOf(position, position.length + p.length); // tao ban sao cua position nhung kich thuoc lon hon
                System.arraycopy(p, 0, combined, position.length, p.length); // sao chep mang p vao combined
                position = removeDuplicates(combined);
            } else { // p > freeSpace

                // not enough space to add all of p
                double[][] newPosition = new double[kappa][];
                System.arraycopy(position, 0, newPosition, 0, position.length);
                System.arraycopy(p, 0, newPosition, position.length, freeSpace);
                position = newPosition; // Update the position with the new combined array

                // Replace random elements in the pool with the remaining elements of P
                for (int i = freeSpace; i < p.length; i++) {
                    int replaceIndex = rand.nextInt(position.length);
                    position[replaceIndex] = p[i];
                }
            }
        } else { // freeSpace = 0
            // No free space, replace random positions in the pool with P
            for (int i = 0; i < p.length; i++) {
                int replaceIndex = rand.nextInt(position.length);
                position[replaceIndex] = p[i];
            }

        }

        position = removeDuplicates(position);

    }

    //    private double[][] removeDuplicates(double[][] array2) {
//        Set<String> seen = new HashSet<>();
//        double[][] unique = Arrays.stream(array2)
//                .filter(row -> seen.add(Arrays.toString(row)))
//                .toArray(double[][]::new);
//        return unique;
//    }
    private double[][] removeDuplicates(double[][] array) {
        Map<Integer, double[]> uniqueMap = new LinkedHashMap<>(); // Duy trì thứ tự thêm vào
        for (double[] row : array) {
            uniqueMap.computeIfAbsent(Arrays.hashCode(row), k -> row);
        }

        // Thêm bước kiểm tra bằng giá trị thực sự để giải quyết vấn đề va chạm hash
        return uniqueMap.values().stream()
                .distinct() // Sử dụng equals và hashCode của mảng
                .toArray(double[][]::new);
    }


//    public static void main(String[] args) {
//        // Example usage
//        Pool pool = new Pool(150, 10); // For example, kappa=150, problemSize=10
////        double[][] xWorst = { /* Initialize with your data */ };
////        double[] xBest = { /* Initialize with your data */ };
////
////        pool.poolingMechanism(xWorst, xBest);
//
//
////        double[][] x = {{1,2,3}, {1,2,3}, {4.34349,5,6}, {3,7,2}};
////       x = pool.removeDuplicates(x);
////
////       System.out.println(Arrays.deepToString(x));
//
//    }


}
