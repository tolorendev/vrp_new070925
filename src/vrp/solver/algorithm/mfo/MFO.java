package vrp.solver.algorithm.mfo;

import vrp.solver.algorithm.f_xj;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;

public class MFO {

    private f_xj optFunction;

    private double[] lb, ub;

    private int population;

    private int dim, maxIter;

    private boolean minimize;

    private double[][] mothPos;

    private double[] mothFitness;

    private double[][] bestFlames;

    private double[] bestFlameFitness;

    private double[] convergenceCurve;

    private double[] bestFlamePos;

    private double bestFlameScore;

    private double[][] arrRandomBestVal;

    // ── Thêm mới: lưu trạng thái vòng lặp trước (giống Python) ──
    private double[][] previousPopulation;

    private double[] previousFitness;

    private Random rand = new Random();

    // =========================
    // Agent class for sorting
    // =========================
    static class Agent {

        double[] position;

        double fitness;

        Agent(double[] position, double fitness) {
            this.position = position.clone();
            this.fitness = fitness;
        }
    }

    // =========================
    // Constructor — lb/ub scalar
    // =========================
    public MFO(
            f_xj optFunction,
            int population,
            double lbScalar,
            double ubScalar,
            int dim,
            int maxIter,
            boolean minimize
    ) {
        this.optFunction = optFunction;
        this.population  = population;
        this.dim         = dim;
        this.maxIter     = maxIter;
        this.minimize    = minimize;

        // Giống Python: lb/ub là mảng per-dimension
        this.lb = new double[dim];
        this.ub = new double[dim];
        for (int j = 0; j < dim; j++) {
            this.lb[j] = lbScalar;
            this.ub[j] = ubScalar;
        }

        mothPos            = new double[population][dim];
        mothFitness        = new double[population];
        bestFlames         = new double[population][dim];
        bestFlameFitness   = new double[population];
        convergenceCurve   = new double[maxIter];
        bestFlamePos       = new double[dim];
        arrRandomBestVal   = new double[maxIter][dim];
        previousPopulation = new double[population][dim];
        previousFitness    = new double[population];

        bestFlameScore = minimize ? Double.MAX_VALUE : -Double.MAX_VALUE;

        initPopulation();
    }

    // =========================
    // Constructor — lb/ub array
    // =========================
    public MFO(
            f_xj optFunction,
            int population,
            double[] lb,
            double[] ub,
            int dim,
            int maxIter,
            boolean minimize
    ) {
        this.optFunction = optFunction;
        this.population  = population;
        this.dim         = dim;
        this.maxIter     = maxIter;
        this.minimize    = minimize;
        this.lb          = lb.clone();
        this.ub          = ub.clone();

        mothPos            = new double[population][dim];
        mothFitness        = new double[population];
        bestFlames         = new double[population][dim];
        bestFlameFitness   = new double[population];
        convergenceCurve   = new double[maxIter];
        bestFlamePos       = new double[dim];
        arrRandomBestVal   = new double[maxIter][dim];
        previousPopulation = new double[population][dim];
        previousFitness    = new double[population];

        bestFlameScore = minimize ? Double.MAX_VALUE : -Double.MAX_VALUE;

        initPopulation();
    }

    // =========================
    // Initialize population
    // =========================
    private void initPopulation() {
        for (int i = 0; i < population; i++) {
            for (int j = 0; j < dim; j++) {
                // Giống Python: uniform(0,1) * (ub-lb) + lb  per dimension
                mothPos[i][j] =
                        rand.nextDouble() * (ub[j] - lb[j]) + lb[j];
            }
        }
    }

    // =========================
    // Boundary check (per-dim)
    // =========================
    private void adjustPosition(int i) {
        for (int j = 0; j < dim; j++) {
            if (mothPos[i][j] < lb[j]) mothPos[i][j] = lb[j];
            if (mothPos[i][j] > ub[j]) mothPos[i][j] = ub[j];
        }
    }

    // =========================
    // Fitness evaluation
    // =========================
    private void calculateFitness() {
        for (int i = 0; i < population; i++) {
            adjustPosition(i);
            mothFitness[i] = optFunction.func(mothPos[i]);
        }
    }

    // =========================
    // Sort flames — FIXED
    // Giống Python:
    //   iter == 1 → chỉ sort population hiện tại
    //   iter  > 1 → gộp previousPopulation + bestFlames (2N),
    //               sort, lấy N tốt nhất
    // =========================
    private void sortFlames(int iteration) {

        Agent[] agents;

        if (iteration == 1) {
            // ── Lần đầu: chỉ dùng population hiện tại ──
            agents = new Agent[population];
            for (int i = 0; i < population; i++) {
                agents[i] = new Agent(mothPos[i], mothFitness[i]);
            }
        } else {
            // ── Các lần sau: gộp previousPopulation + bestFlames ──
            agents = new Agent[2 * population];
            for (int i = 0; i < population; i++) {
                agents[i]              = new Agent(previousPopulation[i], previousFitness[i]);
                agents[population + i] = new Agent(bestFlames[i],         bestFlameFitness[i]);
            }
        }

        // Sort tăng dần (minimize)
        Arrays.sort(agents, Comparator.comparingDouble(a -> a.fitness));

        // Lấy N tốt nhất
        for (int i = 0; i < population; i++) {
            bestFlames[i]       = agents[i].position.clone();
            bestFlameFitness[i] = agents[i].fitness;
        }

        bestFlameScore = bestFlameFitness[0];
        bestFlamePos   = bestFlames[0].clone();

        // ── Lưu lại population hiện tại cho vòng sau ──
        for (int i = 0; i < population; i++) {
            previousPopulation[i] = mothPos[i].clone();
            previousFitness[i]    = mothFitness[i];
        }
    }

    // =========================
    // Update moth positions
    // =========================
    private void updatePosition(int iteration) {

        // Eq. (3.14) — giảm số flame theo thời gian
        int flameNo = (int) Math.round(
                population - iteration * ((population - 1.0) / maxIter)
        );

        // a giảm tuyến tính từ -1 → -2
        double a = -1.0 + iteration * (-1.0 / maxIter);

        for (int i = 0; i < population; i++) {
            for (int j = 0; j < dim; j++) {

                double b = 1.0;
                double t = (a - 1.0) * rand.nextDouble() + 1.0;
                double distanceToFlame;

                if (i <= flameNo) {
                    // Eq. (3.12) — bay quanh flame riêng của moth i
                    distanceToFlame = Math.abs(
                            bestFlames[i][j] - mothPos[i][j]
                    );
                    mothPos[i][j] =
                            distanceToFlame
                                    * Math.exp(b * t)
                                    * Math.cos(t * 2.0 * Math.PI)
                                    + bestFlames[i][j];
                } else {
                    // bay quanh flame cuối (flameNo)
                    distanceToFlame = Math.abs(
                            bestFlames[flameNo][j] - mothPos[i][j]
                    );
                    mothPos[i][j] =
                            distanceToFlame
                                    * Math.exp(b * t)
                                    * Math.cos(t * 2.0 * Math.PI)
                                    + bestFlames[flameNo][j];
                }
            }
        }
    }

    // =========================
    // Main execute
    // =========================
    public double[] execute() {

        int iteration = 1;

        while (iteration < maxIter) {

            // 1. Tính fitness
            calculateFitness();

            // 2. Cập nhật flames (có tích lũy như Python)
            sortFlames(iteration);

            // 3. Lưu convergence
            convergenceCurve[iteration] = bestFlameScore;

            System.arraycopy(
                    bestFlamePos, 0,
                    arrRandomBestVal[iteration], 0,
                    dim
            );

            System.out.println(
                    "At iteration " + iteration
                            + " the best fitness is " + bestFlameScore
            );

            // 4. Cập nhật vị trí moth
            updatePosition(iteration);

            iteration++;
        }

        // Evaluate lần cuối
        calculateFitness();
        sortFlames(maxIter);

        return bestFlamePos;
    }

    // =========================
    // Getters
    // =========================
    public double[] getConvergenceCurve()  { return convergenceCurve; }
    public double[] getBestFlamePos()      { return bestFlamePos; }
    public double   getBestFlameScore()    { return bestFlameScore; }
    public double[][] getArrayRandomResult() { return arrRandomBestVal; }
}