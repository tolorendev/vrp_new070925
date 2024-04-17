package vrp.solver.algorithm.ewoa;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class RandIndex {

    private final Random rand = new Random();
    // Điều chỉnh hàm để sinh ra số ngẫu nhiên từ 0 đến NP1 - 1
    public int[] generateRandomArray(int NP1, int searchAgentsNo) {
        int[] result = new int[searchAgentsNo];
        for (int i = 0; i < searchAgentsNo; i++) {
            result[i] = rand.nextInt(NP1);
        }
        return result;
    }

    // Hàm này sinh ra hai mảng rnd1 và rnd2 với giá trị có thể trùng nhau
    public int[][] randIndex(int NP1, int searchAgentsNo) {
        int[] rnd1 = generateRandomArray(NP1, searchAgentsNo);
        int[] rnd2 = generateRandomArray(NP1, searchAgentsNo);

        return new int[][]{rnd1, rnd2};
    }

//    // Điều chỉnh hàm để sinh ra số ngẫu nhiên từ 0
//    public int[] generateUniqueRandomArray(int NP1, int searchAgentsNo, Set<Integer> exclude) {
//        Set<Integer> uniqueNumbers = new HashSet<>(exclude);
//        int[] result = new int[searchAgentsNo];
//        int count = 0;
//        while (count < searchAgentsNo) {
//            // Điều chỉnh ở đây để sinh số từ 0 đến NP1 - 1
//            int number = rand.nextInt(NP1);
//            if (uniqueNumbers.add(number)) {
//                result[count++] = number;
//            }
//        }
//        return result;
//    }
//
//    // Hàm này không cần thay đổi logic, chỉ cần loại bỏ việc thêm exclude từ 1 đến searchAgentsNo
//    public int[][] randIndex(int NP1, int searchAgentsNo) {
//        // Loại bỏ việc tạo danh sách loại trừ với giá trị từ 1 đến searchAgentsNo
//        Set<Integer> exclude = new HashSet<>();
//
//        int[] rnd1 = generateUniqueRandomArray(NP1, searchAgentsNo, exclude);
//
//        Set<Integer> newExclude = new HashSet<>();
//        for (int i : rnd1) {
//            newExclude.add(i);
//        }
//
//        int[] rnd2 = generateUniqueRandomArray(NP1, searchAgentsNo, newExclude);
//
//        return new int[][]{rnd1, rnd2};
//    }

    public static void main(String[] args) {
        RandIndex randIndex = new RandIndex();
        int NP1 = 44; // Ví dụ giá trị NP1
        int searchAgentsNo = 100; // Ví dụ số lượng tác nhân tìm kiếm
        int[][] result = randIndex.randIndex(NP1, searchAgentsNo);

        // In kết quả, nhớ rằng giờ đây giá trị bắt đầu từ 0
        System.out.println("rnd1:");
        for (int num : result[0]) {
            System.out.print(num + " ");
        }
        System.out.println("\nrnd2:");
        for (int num : result[1]) {
            System.out.print(num + " ");
        }
    }
}
