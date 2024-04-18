package vrp.solver.algorithm.ewoa;
import java.util.Random;


public class RandIndex {

    private Random rand = new Random();

    public int[][] randIndex(int NP1, int SearchAgents_no) {
        int[] rnd0 = new int[SearchAgents_no];
        for (int i = 0; i < SearchAgents_no; i++) {
            rnd0[i] = i; //  array rnd0 contain indices from 0 to SearchAgents_no - 1
        }

        int[] rnd1 = generateRandomArray(NP1, SearchAgents_no, rnd0);
        int[] rnd2 = generateRandomArray(NP1, SearchAgents_no, rnd0, rnd1);

        return new int[][]{rnd1, rnd2};
    }

    private int[] generateRandomArray(int NP1, int size, int[] avoidIndices) {
        int[] result = new int[size];
        for (int i = 0; i < size; i++) {
            int candidate;
            do {
                candidate = rand.nextInt(NP1);
            } while (candidate == avoidIndices[i]); // Make sure it does not overlap with the value in the corresponding position in avoidIndices
            result[i] = candidate;
        }
        return result;
    }

    private int[] generateRandomArray(int NP1, int size, int[] firstAvoid, int[] secondAvoid) {
        int[] result = new int[size];
        for (int i = 0; i < size; i++) {
            int candidate;
            do {
                candidate = rand.nextInt(NP1);
            } while (candidate == firstAvoid[i] || candidate == secondAvoid[i]); // Make sure it does not overlap with the value in the corresponding position in firstAvoid và secondAvoid
            result[i] = candidate;
        }

        return result;
    }



    // For testing
    public static void main(String[] args) {
        RandIndex generator = new RandIndex();
        int NP1 = 7;
        int SearchAgents_no = 10;

        int[][] randomIndices = generator.randIndex(NP1, SearchAgents_no);
        System.out.println("Random Indices for rnd1:");
        for (int index : randomIndices[0]) {
            System.out.print(index + " ");
        }
        System.out.println("\nRandom Indices for rnd2:");
        for (int index : randomIndices[1]) {
            System.out.print(index + " ");
        }
    }
}
