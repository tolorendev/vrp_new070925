
package vrp.solver.algorithm.mfo;

import vrp.solver.algorithm.f_xj;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;

public class MFO {

    private f_xj optFunction;

    private double lb, ub;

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
    // Constructor
    // =========================
    public MFO(
            f_xj optFunction,
            int population,
            double lb,
            double ub,
            int dim,
            int maxIter,
            boolean minimize
    ) {

        this.optFunction = optFunction;

        this.population = population;

        this.lb = lb;

        this.ub = ub;

        this.dim = dim;

        this.maxIter = maxIter;

        this.minimize = minimize;

        mothPos = new double[population][dim];

        mothFitness = new double[population];

        bestFlames = new double[population][dim];

        bestFlameFitness = new double[population];

        convergenceCurve = new double[maxIter];

        bestFlamePos = new double[dim];

        arrRandomBestVal = new double[maxIter][dim];

        bestFlameScore =
                minimize ? Double.MAX_VALUE : -Double.MAX_VALUE;

        initPopulation();
    }

    // =========================
    // Initialize population
    // =========================
    private void initPopulation() {

        for (int i = 0; i < population; i++) {

            for (int j = 0; j < dim; j++) {

                mothPos[i][j] =
                        lb + rand.nextDouble() * (ub - lb);
            }
        }
    }

    // =========================
    // Boundary check
    // =========================
    private void adjustPosition(int i) {

        for (int j = 0; j < dim; j++) {

            if (mothPos[i][j] < lb) {
                mothPos[i][j] = lb;
            }

            if (mothPos[i][j] > ub) {
                mothPos[i][j] = ub;
            }
        }
    }

    // =========================
    // Fitness evaluation
    // =========================
    private void calculateFitness() {

        for (int i = 0; i < population; i++) {

            adjustPosition(i);

            mothFitness[i] =
                    optFunction.func(mothPos[i]);
        }
    }

    // =========================
    // Sort flames
    // =========================
    private void sortFlames() {

        Agent[] agents = new Agent[population];

        for (int i = 0; i < population; i++) {

            agents[i] =
                    new Agent(mothPos[i], mothFitness[i]);
        }

        Arrays.sort(
                agents,
                Comparator.comparingDouble(a -> a.fitness)
        );

        for (int i = 0; i < population; i++) {

            bestFlames[i] =
                    agents[i].position.clone();

            bestFlameFitness[i] =
                    agents[i].fitness;
        }

        bestFlameScore = bestFlameFitness[0];

        bestFlamePos = bestFlames[0].clone();
    }

    // =========================
    // Update moth positions
    // =========================
    private void updatePosition(int iteration) {

        // Eq. (3.14)
        int flameNo = (int) Math.round(
                population
                        - iteration
                        * ((population - 1.0) / maxIter)
        );

        // a decreases linearly from -1 to -2
        double a =
                -1.0
                        + iteration
                        * (-1.0 / maxIter);

        for (int i = 0; i < population; i++) {

            for (int j = 0; j < dim; j++) {

                double distanceToFlame;

                double b = 1.0;

                double t =
                        (a - 1.0)
                                * rand.nextDouble()
                                + 1.0;

                // =====================================
                // First flames
                // =====================================
                if (i <= flameNo - 1) {

                    distanceToFlame =
                            Math.abs(
                                    bestFlames[i][j]
                                            - mothPos[i][j]
                            );

                    mothPos[i][j] =
                            distanceToFlame
                                    * Math.exp(b * t)
                                    * Math.cos(t * 2.0 * Math.PI)
                                    + bestFlames[i][j];

                }

                // =====================================
                // Last flame
                // =====================================
                else {

                    distanceToFlame =
                            Math.abs(
                                    bestFlames[flameNo - 1][j]
                                            - mothPos[i][j]
                            );

                    mothPos[i][j] =
                            distanceToFlame
                                    * Math.exp(b * t)
                                    * Math.cos(t * 2.0 * Math.PI)
                                    + bestFlames[flameNo - 1][j];
                }
            }
        }
    }

    // =========================
    // Main execute
    // =========================
    public double[] execute() {

        for (int iter = 0; iter < maxIter; iter++) {

            calculateFitness();

            sortFlames();

            convergenceCurve[iter] =
                    bestFlameScore;

            // Save best solution
            System.arraycopy(
                    bestFlamePos,
                    0,
                    arrRandomBestVal[iter],
                    0,
                    dim
            );

            System.out.println(
                    "Iteration "
                            + (iter + 1)
                            + " Best Fitness = "
                            + bestFlameScore
            );

            updatePosition(iter + 1);
        }

        calculateFitness();

        sortFlames();

        return bestFlamePos;
    }

    // =========================
    // Getter
    // =========================
    public double[] getConvergenceCurve() {
        return convergenceCurve;
    }

    public double[] getBestFlamePos() {
        return bestFlamePos;
    }

    public double getBestFlameScore() {
        return bestFlameScore;
    }

    public double[][] getArrayRandomResult() {
        return arrRandomBestVal;
    }
}

