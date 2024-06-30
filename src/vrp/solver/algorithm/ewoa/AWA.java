package vrp.solver.algorithm.ewoa;

import vrp.solver.algorithm.ewoa.Pool;
import vrp.solver.algorithm.ewoa.RandIndex;
import vrp.solver.algorithm.f_xj;

import java.util.*;
import java.util.stream.IntStream;

public class AWA {
    //    private OptFunction optFunction;
    f_xj optFunction;
    private double lb, ub;
    private int searchAgentsNo;
    private int problemSize, maxIter;
    private double[][] positions;
    private double[] fitness; // array contain search agent's fitness
    private boolean minimize; // Select Min or Max problem
    private double[] convergenceCurve;
    private double[] xBest; // best position
    private double scoreBest; // best value (computing from the best solution)
    private double[][] xWorst; // Array contain many worst solutions (agents / whales)
    Pool pool;
    double pRate;
    double[][] Result;
    double[][] arrRandomBestVal; // Array contain the best positions after each iteration
    double[] worstArr;
    double infinity = 10E+50;
    private Random rand = new Random();
    private int[][] P_rnd; // Contains rnd1 & rnd2



    public AWA(f_xj optFunction, int searchAgentsNo, double lb, double ub, int dim, int maxIter, boolean minimize) {
        this.optFunction = optFunction;
        this.searchAgentsNo = searchAgentsNo;
        this.lb = lb;
        this.ub = ub;
        this.problemSize = dim;
        this.maxIter = maxIter;
        this.positions = new double[searchAgentsNo][dim];
        this.fitness = new double[searchAgentsNo];
        this.convergenceCurve = new double[maxIter];
        this.minimize = minimize;
        this.scoreBest = minimize ? Double.MAX_VALUE : -Double.MAX_VALUE;
        xBest = new double[dim];
        arrRandomBestVal = new double[maxIter][dim];

        // P_rate & Pool
        this.pRate = 0.2 * searchAgentsNo; // 20% of search agents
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

            // Calculate objective function for each search agent & store to "fitness"
            fitness[i] = optFunction.func(positions[i]);

        }
        // Sắp xếp chỉ số dựa trên giá trị fitness để tìm ra best và worst positions
        Integer[] indices = IntStream.range(0, searchAgentsNo).boxed()
                .sorted(Comparator.comparingDouble(i -> fitness[i]))
                .toArray(Integer[]::new);

        // Set best position for leader
        xBest = Arrays.copyOf(positions[indices[0]], problemSize);
        scoreBest = fitness[indices[0]];

        // Find the worst solutions
        int Idx0 = (int) (searchAgentsNo - (pool.kappa * 0.3) + 1);
        xWorst = new double[searchAgentsNo - Idx0][problemSize];
        for (int i = Idx0, j = 0; i < searchAgentsNo; i++, j++) {
            xWorst[j] = Arrays.copyOf(positions[indices[i]], problemSize);
        }

        // Thuc thi co che Pooling
        pool.poolingMechanism(xWorst, xBest);

    }

    public double[] solution() {
        for (int iter = 1; iter <= maxIter; iter++) {

            //-----------------------------------------------------------------------------------
            convergenceCurve[iter - 1] = scoreBest; // Luu gia tri toi uu hien tai
            // In ra gia tri toi uu sau moi lan lap
            System.out.println("Iteration " + (iter));
            System.out.println("Best Score = " + scoreBest);
            // Sao chep vi tri toi uu vao mang arrRandomBestVal
            System.arraycopy(xBest, 0, arrRandomBestVal[iter - 1], 0, problemSize);
            //------------------------------------------------------------------------------------


            // a2 linear decrease from -1 to -2 each iteration
            double a2 = -1 + (double) iter * ((double) (-1) / maxIter);

            // Tao mang pPortion co kich thuoc pRate, chua cac chi so cua ca voi ngau nhien trong khoang [0; searchAgentNo -1 ]
            int[] pPortion = new Random().ints(0, searchAgentsNo).distinct().limit((long) pRate).toArray();
            double[][] popPool = pool.position;

            // P_rnd1 & P_rnd2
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


            //---------- update position (*Except pRate whales)-----------------

            double[][] X = new double[searchAgentsNo][problemSize];  // Array for storing new positions
            for (int i = 0; i < searchAgentsNo; i++) {
                if (!contains(pPortion, i)) { // if "i" is not in pPortion
                    double C = 2.0 * rand.nextDouble();
                    int b = 1;
                    for (int j = 0; j < problemSize; j++) {
                        double l = (a2 - 1) * rand.nextDouble() + 1;
                        if (p[i] < 0.5) {
                            if (A[i] < 0.5) {
                                // Enriched encircling prey search strategy
                                int randLeaderIndex = rand.nextInt(popPool.length);
                                double P_rnd3 = popPool[randLeaderIndex][j];
                                double D_prim = Math.abs(C * xBest[j] - P_rnd3);  // Eq. (17)
                                X[i][j] = xBest[j] - A[i] * D_prim;   // Eq. (16)

                            } else {
                                // Preferential selecting search strategy
                                X[i][j] = positions[i][j] + A[i] * (C * popPool[P_rnd1[i]][j] - popPool[P_rnd2[i]][j]);  //Eq. (15)
                            }

                        } else { // p(i) >= 0.5
                            // Spiral bubble-net attacking
                            double D_prim = Math.abs(xBest[j] - positions[i][j]); // Eq. (10)
                            X[i][j] = D_prim * Math.exp(b * l) * Math.cos(2 * Math.PI * l) + xBest[j];  //Eq. (9)
                        }
                    }
                }


            }

            //---------- Migrating search strategy (* for pRate whales)-----------------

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

            //-------------- OBL and MCS ------------------------
            double[][] X_OBL = new double[searchAgentsNo][problemSize];
            double[][] X_MCS = new double[searchAgentsNo][problemSize];
            for (int i = 0; i < searchAgentsNo; i++) {

                for (int j = 0; j < problemSize; j++) {
                    if (X[i][j] > ub) {
                        X[i][j] = ub;
                    }
                    if (X[i][j] < lb) {
                        X[i][j] = lb;
                    }
                }

                // OBL
                for (int j = 0; j < problemSize; j++) {
                    X_OBL[i][j] = (1.0 - (double) iter * (1.0 - 0.1) / (double) maxIter) * (lb + ub - X[i][j]);
                }

                // MCS
                for (int j = 0; j < problemSize; j++) {
                    X_MCS[i][j] = X[i][j];
                    double random = Math.random();
                    if (random < 0.1){
                        X_MCS[i][j] = lb + (ub - lb)*Math.random();
                    }
                }
            }


            //-------------- Computing the fitness of whales ------------------------
            double[] Fit = new double[searchAgentsNo];
            double[] Fit_OBL = new double[searchAgentsNo];
            double[] Fit_MCS = new double[searchAgentsNo];

            for (int i = 0; i < searchAgentsNo; i++) {
                boundConstraint(X[i], positions[i], lb, ub);
                Fit[i] = optFunction.func(X[i]);
                Fit_OBL[i] = optFunction.func(X_OBL[i]);
                Fit_MCS[i] = optFunction.func(X_MCS[i]);


                if (Fit[i] < scoreBest) {
                    scoreBest = Fit[i];
                    xBest = Arrays.copyOf(X[i], X[i].length);
                }

                if (Fit_OBL[i] < scoreBest ) {
                    scoreBest = Fit_OBL[i];
                    xBest = Arrays.copyOf(X_OBL[i], X_OBL[i].length);
                }

                if (Fit_MCS[i] < scoreBest) {
                    scoreBest = Fit_MCS[i];
                    xBest = Arrays.copyOf(X_MCS[i], X_MCS[i].length);
                }
            }


            //--------------- Find X_Worst (agents) ----------------------------------
            // Find indices where the new fitness is less than the old fitness
            List<Integer> notImprovedIndices = new ArrayList<>();
            for (int i = 0; i < searchAgentsNo; i++) {
                if (fitness[i] > Fit[i]) {
                    notImprovedIndices.add(i);
                }
            }
            xWorst = new double[notImprovedIndices.size()][problemSize];

            //--------------- Update fitness & Update X_Worst -------------------------
            int idx = 0;
            for (Integer ind : notImprovedIndices) {
                xWorst[idx] = Arrays.copyOf(positions[ind], problemSize);
                fitness[ind] = Fit[ind];  // Update fitness to the better one
                System.arraycopy(X[ind], 0, positions[ind], 0, problemSize);  // Update position
                idx++;
            }

            pool.poolingMechanism(xWorst, xBest);

        }

        return xBest;
    }

    public double[] excecute() {
        return solution();
    }

    


    // Function to check whether a value is in the array or not
    private static boolean contains(int[] array, int value) {
        for (int i : array) {
            if (i == value) {
                return true;
            }
        }
        return false;
    }

    // Function for applying boundary constraints
    public static void boundConstraint(double[] X, double[] Positions, double lb, double ub) {
        for (int j = 0; j < X.length; j++) {
            if (X[j] < lb) {
                X[j] = (Positions[j] + lb) / 2.0;
            } else if (X[j] > ub) {
                X[j] = (Positions[j] + ub) / 2.0;
            }
        }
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

    public double[][] getArrayRandomResult() {
        return arrRandomBestVal;
    }
}
