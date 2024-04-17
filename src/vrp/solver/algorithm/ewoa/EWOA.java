package vrp.solver.algorithm.ewoa;

import vrp.solver.algorithm.f_xj;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class EWOA {


    //    private OptFunction optFunction;
    f_xj optFunction;
    private double lb, ub;
    private int searchAgentsNo;
    private int problemSize, maxIter;
    private double[][] positions;

//    private double[][] poolPositions;
//
//    private double poolKappa; // size of pool


    private double[] fitnesses; // mang chua cac fitness cua cac search agents


    private boolean minimize; // chon True neu bai toan la tim MIN
    private double[] convergenceCurve;
    private double[] xBest; // mang chua vi tri tot nhat
    private double scoreBest; // gia tri cua vi tri tot nhat (gia tri tot nhat)

    private double[][] xWorst; // mang chua cac giai phap worst

    Pool pool;

    double pRate;

    //-----------------------------
    double[][] Result;
    double[][] arrRandomBestVal; // mang chua vi tri toi uu sau tung vong lap
    double[] worstArr;
    double infinity = 10E+50;

    private Random rand = new Random();

    private int[][] P_rnd; // Chứa rnd1 và rnd2 từ hàm randIndex


    //----------------------------

    public EWOA(f_xj optFunction, int searchAgentsNo, double lb, double ub, int dim, int maxIter, boolean minimize) {
        this.optFunction = optFunction;
        this.searchAgentsNo = searchAgentsNo;
        this.lb = lb;
        this.ub = ub;
        this.problemSize = dim;
        this.maxIter = maxIter;
        this.positions = new double[searchAgentsNo][dim];
        this.fitnesses = new double[searchAgentsNo];
        this.convergenceCurve = new double[maxIter];
        this.minimize = minimize;
        this.scoreBest = minimize ? Double.MAX_VALUE : -Double.MAX_VALUE;
        xBest = new double[dim];

        //-------------Start adding -------------
        arrRandomBestVal = new double[maxIter][dim];
        //-------------End adding ---------------

        // Xác định P_rate và Pool
        this.pRate = 20;
        this.pool = new Pool((int) (1.5 * searchAgentsNo), problemSize);




        initPopulation();
    }


    private void adjustPositions(int agentIndex) {
        for (int j = 0; j < problemSize; j++) {
            if (positions[agentIndex][j] < lb) {
                positions[agentIndex][j] = lb;
            }
            if (positions[agentIndex][j] > ub) {
                positions[agentIndex][j] = ub;
            }
        }
    }


    private void initPopulation() {
        Random rand = new Random();
        this.positions = new double[searchAgentsNo][problemSize];
        for (int i = 0; i < searchAgentsNo; i++) {
            for (int j = 0; j < problemSize; j++) {
                positions[i][j] = lb + rand.nextDouble() * (ub - lb);
            }
        }

        for (int i = 0; i < searchAgentsNo; i++) {
            // Return back the search agents that go beyond the boundaries of the search space
            adjustPositions(i);

            // Calculate objective function for each search agent & store to "fitnesses"
            fitnesses[i] = optFunction.func(positions[i]);

        }
        // Sắp xếp chỉ số dựa trên giá trị fitness để tìm ra best và worst positions
        Integer[] indices = IntStream.range(0, searchAgentsNo).boxed()
                .sorted(Comparator.comparingDouble(i -> fitnesses[i]))
                .toArray(Integer[]::new);

        // Set best position for leader
        xBest = Arrays.copyOf(positions[indices[0]], problemSize);
        scoreBest = fitnesses[indices[0]];

//        // Xác định P_rate và Pool
//        double pRate = 20;
//        Pool pool = new Pool((int) (1.5 * searchAgentsNo), problemSize);


        // Xác định các giải pháp tệ nhất
        int Idx0 = (int) (searchAgentsNo - (pool.kappa * 0.3) + 1);
        xWorst = new double[searchAgentsNo - Idx0][problemSize];
        for (int i = Idx0, j = 0; i < searchAgentsNo; i++, j++) {
            xWorst[j] = Arrays.copyOf(positions[indices[i]], problemSize);
        }

        // Thuc thi co che Pooling
        pool.poolingMechanism(xWorst, xBest);

    }


    private void calcFitness() {
        for (int i = 0; i < searchAgentsNo; i++) {
            // Return back the search agents that go beyond the boundaries of the search space
            adjustPositions(i);

            // Calculate objective function for each search agent & store to "fitnesses"
            fitnesses[i] = optFunction.func(positions[i]);

            // Update the leader
//            if (minimize && fitness < optimalScore || !minimize && fitness > optimalScore) {
//                optimalScore = fitness;
//                System.arraycopy(positions[i], 0, optimalPos, 0, dim);
//            }
        }


    }


    private void updatePosition(double a, double a2) {
        Random rand = new Random();
        for (int i = 1; i < searchAgentsNo; i++) {
            double r1 = rand.nextDouble();
            double r2 = rand.nextDouble();
            double A = 2.0 * a * r1 - a;                            // Eq. (2.3) in the paper
            double C = 2.0 * r2;                                    // Eq. (2.4) in the paper
            double b = 1.0;                                         // parameters in Eq. (2.5)
            double l = (a2 - 1.0) * rand.nextDouble() + 1.0;        // parameters in Eq. (2.5)
            double p = rand.nextDouble();                           // p in Eq. (2.6)

            for (int j = 0; j < problemSize; j++) {
                if (p < 0.5) {
                    if (Math.abs(A) < 1) {
                        double D_Leader = Math.abs(C * xBest[j] - positions[i][j]);  // Eq. (2.1)
                        positions[i][j] = xBest[j] - A * D_Leader;      // Eq. (2.2)
                    } else {
                        int randWhaleIdx = rand.nextInt(searchAgentsNo);
                        double[] randomPos = positions[randWhaleIdx];
                        double D_X_rand = Math.abs(C * randomPos[j] - positions[i][j]); // Eq. (2.7)
                        positions[i][j] = randomPos[j] - A * D_X_rand;  // Eq. (2.8)
                    }
                } else {
                    double distance2Leader = Math.abs(xBest[j] - positions[i][j]);
                    // Eq. (2.5)
                    positions[i][j] = distance2Leader * Math.exp(b * l) * Math.cos(2.0 * Math.PI * l) + xBest[j];
                }
            }
        }
    }

    public double[] execute() {
        for (int iter = 1; iter <= maxIter; iter++) {

            convergenceCurve[iter - 1] = scoreBest; // Luu gia tri toi uu hien tai

            //-------------Start Adding --------------------
            // In ra gia tri toi uu sau moi lan lap
            System.out.println("Iteration " + (iter) + ": Best Score = " + scoreBest);
            // Sao chep vi tri toi uu vao mang
            System.arraycopy(xBest, 0, arrRandomBestVal[iter - 1], 0, problemSize);

            //-------------End Adding ----------------------


            // a2 giảm dần từ -1 đến -2 qua mỗi vòng lặp
            double a2 = -1 + (double) iter * ((double) (-1) / maxIter);

            // Tao mang pPortion co kich thuoc pRate, chua cac chi so cua ca voi ngau nhien trong khoang [0; searchAgentNo -1 ]
            int[] pPortion = new Random().ints(0, searchAgentsNo).distinct().limit((long) pRate).toArray();

            double[][] popPool = pool.position;


            RandIndex randIndexGenerator = new RandIndex();

            P_rnd = randIndexGenerator.randIndex(popPool.length, searchAgentsNo);

            int[] P_rnd1 = P_rnd[0];
            int[] P_rnd2 = P_rnd[1];


            // Tạo mảng p chứa các xác suất ngẫu nhiên cho mỗi tác nhân
            double[] p = new double[searchAgentsNo];
            for (int i = 0; i < searchAgentsNo; i++) {
                p[i] = rand.nextDouble();
            }

            // Sử dụng phân phối Cauchy để tạo mảng A có searchAgentNo giá trị thuộc (0;1]
            double[] A = new double[searchAgentsNo];
            for (int i = 0; i < searchAgentsNo; i++) {
                A[i] = 0.5 + 0.1 * Math.tan(Math.PI * (rand.nextDouble() - 0.5));
                // Điều chỉnh giá trị của A nếu nó <= 0
                while (A[i] <= 0) {
                    A[i] = 0.5 + 0.1 * Math.tan(Math.PI * (rand.nextDouble() - 0.5));
                }
                // Đảm bảo rằng A không vượt quá 1
                A[i] = Math.min(A[i], 1);
            }

            ///////////////////////////////////////////
            //////////////update position /////////////

            double[][] X = new double[searchAgentsNo][problemSize];  // Mảng để lưu trữ các vị trí mới
            // update cho ca voi (ngoai tru pRate ca voi)
            for (int i = 0; i < searchAgentsNo; i++) {

                if (!contains(pPortion, i)) { // neu i khong nam trong pPortion
                    double C = 2.0 * rand.nextDouble();
                    int b = 1;


                    for (int j = 0; j < problemSize; j++) {
                        double l = (a2 - 1) * rand.nextDouble() + 1;

                        if (p[i] < 0.5) {
                            if (A[i] < 0.5) { // Enriched encircling prey search strategy
                                int randLeaderIndex = rand.nextInt(popPool.length);
                                double P_rnd3 = popPool[randLeaderIndex][j];
                                double D_prim = Math.abs(C * xBest[j] - P_rnd3);  // Eq. (17)
                                X[i][j] = xBest[j] - A[i] * D_prim;   // Eq. (16)


                            } else { // Preferential selecting search strategy
                                X[i][j] = positions[i][j] + A[i] * (C * popPool[P_rnd1[i]][j] - popPool[P_rnd2[i]][j]);  //Eq. (15)


                            }
                        } else { // p(i) >= 0.5  Spiral bubble-net attacking
                            double D_prim = Math.abs(xBest[j] - positions[i][j]); // Eq. (10)
                            X[i][j] = D_prim * Math.exp(b * l) * Math.cos(2 * Math.PI * l) + xBest[j];  //Eq. (9)

                        }

                    }


                }
            }

            // Migrating search strategy (cho pRate ca voi)
            double bestMax = Arrays.stream(xBest).max().getAsDouble();
            double bestMin = Arrays.stream(xBest).min().getAsDouble();

            double[][] X_rnd = new double[pPortion.length][problemSize];
            double[][] X_brnd = new double[pPortion.length][problemSize];

            for (int i = 0; i < pPortion.length; i++) {
                for (int j = 0; j < problemSize; j++) {
                    X_rnd[i][j] = lb + (ub - lb) * rand.nextDouble();  // Eq.(13) Random positions within bounds
                    X_brnd[i][j] = bestMin + (bestMax - bestMin) * rand.nextDouble();  // Eq.(14) Random positions based on the best
                    X[pPortion[i]][j] = X_rnd[i][j] - X_brnd[i][j];  // Eq.(12) Apply migrating strategy
                }
            }

            // Computing the fitness of whales
            double[] Fit = new double[searchAgentsNo];
            for (int i = 0; i < searchAgentsNo; i++) {
                boundConstraint(X[i], positions[i], lb, ub);  // Áp dụng ràng buộc biên
                Fit[i] = optFunction.func(X[i]);  // Tính fitness tại vị trí mới

                if (Fit[i] < scoreBest) {
                    scoreBest = Fit[i];
                    xBest = Arrays.copyOf(X[i], X[i].length);  // Cập nhật vị trí tốt nhất

                }
            }

            // Tìm các cá voi có giá trị fitness cũ lớn hơn fitness mới (không được cải thiện, bai toan MIN)
            List<Integer> notImprovedIndices = new ArrayList<>();
            // Find indices where the new fitness is less than the old fitness
            for (int i = 0; i < searchAgentsNo; i++) {
                if (fitnesses[i] > Fit[i]) {
                    notImprovedIndices.add(i);

                }
            }
            xWorst = new double[notImprovedIndices.size()][problemSize];
            int idx = 0;
            for (Integer ind : notImprovedIndices) {
                xWorst[idx] = Arrays.copyOf(positions[ind], problemSize);
                fitnesses[ind] = Fit[ind];  // Update fitness to the better one
                System.arraycopy(X[ind], 0, positions[ind], 0, problemSize);  // Update position
                idx++;
            }

            pool.poolingMechanism(xWorst, xBest);


        }
//        calcFitness(); // Tinh toan do thich nghi 1 lan cuoi sau khi hoan thanh vong lap
        return xBest;
    }


    // Hàm kiểm tra một giá trị có nằm trong mảng hay không
    private static boolean contains(int[] array, int value) {
        for (int i : array) {
            if (i == value) {
                return true;
            }
        }
        return false;
    }

    // Phương thức áp dụng ràng buộc biên
    public static void boundConstraint(double[] X, double[] Positions, double lb, double ub) {
        for (int j = 0; j < X.length; j++) {
            if (X[j] < lb) {
                X[j] = (Positions[j] + lb) / 2.0;
            } else if (X[j] > ub) {
                X[j] = (Positions[j] + ub) / 2.0;
            }
        }
    }

    private static double calculateFitness(double[] position) {
        // Cần định nghĩa cụ thể cho hàm này tùy thuộc vào bài toán
        return Arrays.stream(position).map(x -> x * x).sum();  // Ví dụ: tổng bình phương các phần tử
    }



    public double[] getConvergenceCurve() {
        return convergenceCurve;
    }

    public double[] getLeaderPos() {
        return xBest;
    }

    public double getOptimalScore() {
        return scoreBest;
    }


    //---------Start adding-----------
    public double[][] getArrayRandomResult() {
        return arrRandomBestVal;
    }
    //---------End adding-----------

}
