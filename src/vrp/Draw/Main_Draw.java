package vrp.Draw;

import vrp.solver.algorithm.alo.ALO;
import vrp.solver.algorithm.ewoa.EWOA;
import vrp.solver.algorithm.ewoa.HEWOA;
import vrp.solver.algorithm.woa.OptFunction;
import vrp.solver.algorithm.woa.WOA;
import vrp.solver.algorithm.da.DA;
import vrp.solver.algorithm.gwo.GWO;
import vrp.solver.algorithm.sca.HSCA;
import vrp.solver.main.VRP;
import vrp.solver.algorithm.pso.PSO;
import vrp.solver.algorithm.sca.SCA_update;
import vrp.solver.main.fVRP;

public class Main_Draw {

    static int times = 2; //so lan chay
    static int maxiter = 900; // So lan lap toi da cua moi lan chay
    // MaxIt (E-WOA) = (10000*problem_size)/SearchAgents_no;   % Maximum number of iterations
    static int numOfAgents = 200; // So luong giai phap
    static String customerFileName = "18customer_vrp3004"; // Ten file data dau vao - toa do cac diem,...bla..bla

    public static void main(String[] args) throws Exception {
//        GWO(times);
//        WOA(times);
//        EWOA(times);
        HEWOA(times);
//        PSO(times);
//        DA(times);
//        ALO(times);
//        SCA(times);
//        PSO(times);
    }

    public static void SCA(int times) throws Exception {
        double avg[] = new double[maxiter];
        double sum[] = new double[maxiter];
        double fitness_optimize[] = new double[times];
        for (int i = 0; i < times; i++) {
            System.out.println("Times: " + i);
            fVRP fVRP = new fVRP(customerFileName);
            PSO result = new PSO(fVRP, fVRP.Lower, fVRP.Upper, maxiter, numOfAgents);
            result.execute();
            double position[][] = result.getArrayRandomResult();
            for (int j = 0; j < maxiter; j++) {
                sum[j] = sum[j] + fVRP.func(position[j]);
                System.out.println("Lan chay thu " + (j + 1) + ":");
                VRP vrp = new VRP(customerFileName);
                vrp.Execute(position[j]);
                vrp.printRoute();
            }
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);
        }

        for (int j = 0; j < maxiter; j++) {
            avg[j] = sum[j] / (double) times;
            System.out.println("SCA Avg Fitness at iteration " + (j + 1) + ": " + avg[j]);
        }

        ExcelUtils.fillAvgToExcel(maxiter, avg, 4);
        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);
        }
    }

    public static void HSCA(int times) throws Exception {
        double avg[] = new double[maxiter];
        double sum[] = new double[maxiter];
        double fitness_optimize[] = new double[times];
        for (int i = 0; i < times; i++) {
            System.out.println("Times: " + i);
            fVRP fVRP = new fVRP(customerFileName);
            HSCA result = new HSCA(fVRP, fVRP.Lower, fVRP.Upper, maxiter, numOfAgents);
            result.execute();
            double position[][] = result.getArrayRandomResult();
            for (int j = 0; j < maxiter; j++) {
                sum[j] = sum[j] + fVRP.func(position[j]);
            }
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);
            VRP vrp = new VRP(customerFileName);
            vrp.Execute(position[maxiter - 1]);
            vrp.printRoute();
        }

        for (int j = 0; j < maxiter; j++) {
            avg[j] = sum[j] / (double) times;
            System.out.println("HSCA Avg Fitness at iteration " + (j + 1) + ": " + avg[j]);
        }

        ExcelUtils.fillAvgToExcel(maxiter, avg, 22);
        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);
        }
    }

    public static void DA(int times) throws Exception {
        double avg[] = new double[maxiter];
        double sum[] = new double[maxiter];
        double fitness_optimize[] = new double[times];
        for (int i = 0; i < times; i++) {
            System.out.println("Times: " + i);
            fVRP fVRP = new fVRP(customerFileName);
            DA result = new DA(fVRP, fVRP.Lower, fVRP.Upper, maxiter, numOfAgents);
            result.execute();
            double position[][] = result.getArrayRandomResult();
            for (int j = 0; j < maxiter; j++) {
                sum[j] = sum[j] + fVRP.func(position[j]);
                System.out.println("Lan chay thu " + (j + 1) + ":");
                VRP vrp = new VRP(customerFileName);
                vrp.Execute(position[j]);
                vrp.printRoute();
            }
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);
        }

        for (int j = 0; j < maxiter; j++) {
            avg[j] = sum[j] / (double) times;
            System.out.println("DA Avg Fitness at iteration " + (j + 1) + ": " + avg[j]);
        }

        ExcelUtils.fillAvgToExcel(maxiter, avg, 16);
        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);
        }
    }


    public static void GWO(int times) throws Exception {
        double fitness_optimize[] = new double[times];      // cac gia tri toi uu cua moi lan chay
        for (int i = 0; i < times; i++) {
            System.out.println("Times: " + i);

            // Lay ham muc tieu va data vao
            fVRP fVRP = new fVRP(customerFileName); // tao object chua ham muc tieu
            // Chay thuat toan GWO
            GWO result = new GWO(fVRP, fVRP.Lower, fVRP.Upper, maxiter, numOfAgents);
            result.execute();


            // Lay ve mang chua cac giai phap tot nhat cua moi lan lap
            double position[][] = result.getArrayRandomResult();
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);


            // In ra route
            VRP vrp = new VRP(customerFileName);
            vrp.Execute(position[maxiter - 1]); // thuc thi
            vrp.printRoute();   // in ra route cuoi cung moi lan chay

        }



        // * In ra gia tri  cua tung lan chay (times)
        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);
        }
    }

//  *** WOA *******
    public static void WOA(int times) throws Exception {
        double fitness_optimize[] = new double[times];      // cac gia tri toi uu cua moi lan chay
        for (int i = 0; i < times; i++) {
            System.out.println("Times: " + i);

            // Lay ham muc tieu va data vao
            fVRP fVRP = new fVRP(customerFileName); // tao object chua ham muc tieu

            // Chay thuat toan WOA
            int dim = fVRP.Lower.length;
            WOA result = new WOA(fVRP,numOfAgents, fVRP.Lower[0], fVRP.Upper[0], dim,  maxiter, true);
            result.execute();


            // Lay ve mang chua cac giai phap tot nhat cua moi lan lap
            double position[][] = result.getArrayRandomResult();
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);


            // In ra route
            VRP vrp = new VRP(customerFileName);
            vrp.Execute(position[maxiter - 1]); // thuc thi
            vrp.printRoute();   // in ra route cuoi cung moi lan chay

        }



        // * In ra gia tri  cua tung lan chay (times)
        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);
        }
    }

//  *** EWOA *******
    public static void EWOA(int times) throws Exception {
        double fitness_optimize[] = new double[times];      // cac gia tri toi uu cua moi lan chay
        for (int i = 0; i < times; i++) {
            System.out.println("Times: " + i);

            // Lay ham muc tieu va data vao
            fVRP fVRP = new fVRP(customerFileName); // tao object chua ham muc tieu

            // Chay thuat toan EWOA
            int dim = fVRP.Lower.length;
            EWOA result = new EWOA(fVRP,numOfAgents, fVRP.Lower[0], fVRP.Upper[0], dim,  maxiter, true);
            result.execute();


            // Lay ve mang chua cac giai phap tot nhat cua moi lan lap
            double position[][] = result.getArrayRandomResult();
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);


            // In ra route
            VRP vrp = new VRP(customerFileName);
            vrp.Execute(position[maxiter - 1]); // thuc thi
            vrp.printRoute();   // in ra route cuoi cung moi lan chay

        }



        // * In ra gia tri  cua tung lan chay (times)
        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);
        }
    }

    //  *** EWOA *******
    public static void HEWOA(int times) throws Exception {
        double fitness_optimize[] = new double[times];      // cac gia tri toi uu cua moi lan chay
        for (int i = 0; i < times; i++) {
            System.out.println("Times: " + i);

            // Lay ham muc tieu va data vao
            fVRP fVRP = new fVRP(customerFileName); // tao object chua ham muc tieu

            // Chay thuat toan EWOA
            int dim = fVRP.Lower.length;
            HEWOA result = new HEWOA(fVRP,numOfAgents, fVRP.Lower[0], fVRP.Upper[0], dim,  maxiter, true);
            result.execute();


            // Lay ve mang chua cac giai phap tot nhat cua moi lan lap
            double position[][] = result.getArrayRandomResult();
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);


            // In ra route
            VRP vrp = new VRP(customerFileName);
            vrp.Execute(position[maxiter - 1]); // thuc thi
            vrp.printRoute();   // in ra route cuoi cung moi lan chay

        }



        // * In ra gia tri  cua tung lan chay (times)
        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);
        }
    }

    public static void PSO(int times) throws Exception {
        double avg[] = new double[maxiter];
        double sum[] = new double[maxiter];
        double fitness_optimize[] = new double[times];
        for (int i = 0; i < times; i++) {
            System.out.println("Times: " + i);
            fVRP fVRP = new fVRP(customerFileName);
            PSO result = new PSO(fVRP, fVRP.Lower, fVRP.Upper, maxiter, numOfAgents);
            result.execute();
            double position[][] = result.getArrayRandomResult();
            for (int j = 0; j < maxiter; j++) {
                sum[j] = sum[j] + fVRP.func(position[j]);
            }
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);
            VRP vrp = new VRP(customerFileName);
            vrp.Execute(position[maxiter - 1]);
            vrp.printRoute();
        }

        for (int j = 0; j < maxiter; j++) {
            avg[j] = sum[j] / (double) times;
            System.out.println("PSO Avg Fitness at iteration " + (j + 1) + ": " + avg[j]);
        }

        ExcelUtils.fillAvgToExcel(maxiter, avg, 4);
        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);
        }
    }

    public static void ALO(int times) throws Exception {
        double avg[] = new double[maxiter];
        double sum[] = new double[maxiter];
        double fitness_optimize[] = new double[times];
        for (int i = 0; i < times; i++) {
            System.out.println("Times: " + i);
            fVRP fVRP = new fVRP(customerFileName);
            ALO result = new ALO(fVRP, fVRP.Lower, fVRP.Upper, maxiter, numOfAgents);
            result.execute();
            double position[][] = result.getArrayRandomResult();
            for (int j = 0; j < maxiter; j++) {
                sum[j] = sum[j] + fVRP.func(position[j]);
                System.out.println("Lan chay thu " + (j + 1) + ":");
                VRP vrp = new VRP(customerFileName);
                vrp.Execute(position[j]);
                vrp.printRoute();
            }
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);
        }

        for (int j = 0; j < maxiter; j++) {
            avg[j] = sum[j] / (double) times;
            System.out.println("ALO Avg Fitness at iteration " + (j + 1) + ": " + avg[j]);
        }

        ExcelUtils.fillAvgToExcel(maxiter, avg, 34);
        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);
        }
    }
}
