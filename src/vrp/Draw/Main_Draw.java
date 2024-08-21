package vrp.Draw;

import vrp.solver.algorithm.sca.HSCA;
import vrp.solver.main.VRP;
import vrp.solver.algorithm.pso.PSO;
import vrp.solver.main.fVRP;

import java.io.OutputStream;
import java.io.PrintStream;

public class Main_Draw {

    static int times = 1; // số lần chạy
    static int maxiter = 5; // Số lần lặp tối đa của mỗi lần chạy
    static int numOfAgents = 20; // Số lượng giải pháp
    static String customerFileName = "8customer"; // Tên file dữ liệu đầu vào

    public static void main(String[] args) throws Exception {
        StringBuilder consoleOutput = new StringBuilder();

        // Tạo DualPrintStream để ghi ra console và lưu vào StringBuilder đồng thời
        PrintStream originalOut = System.out;
        PrintStream capturingOut = new PrintStream(new OutputStream() {
            @Override
            public void write(int b) {
                consoleOutput.append((char) b);
            }
        });
        PrintStream dualOut = new DualPrintStream(capturingOut, originalOut);
        System.setOut(dualOut);

        try {
            // Chạy thuật toán HSCA
            HSCA(times);
            // In kết quả của HSCA
            ExcelUtils_new.saveConsoleOutputToExcel(consoleOutput, "HSCA_algorithm_results.xlsx");

            // Clear output buffer for SCA
            consoleOutput.setLength(0);

            // Chạy thuật toán SCA
            SCA(times);
            // In kết quả của SCA
            ExcelUtils_new.saveConsoleOutputToExcel(consoleOutput, "SCA_algorithm_results.xlsx");
        } finally {
            System.out.flush();  // Đảm bảo tất cả dữ liệu được đẩy ra console
            System.setOut(originalOut);  // Trả lại System.out về trạng thái ban đầu
        }
    }

    public static void HSCA(int times) throws Exception {
        double avg[] = new double[maxiter];
        double sum[] = new double[maxiter];
        double fitness_optimize[] = new double[times];
        for (int i = 0; i < times; i++) {

            long startTime = System.currentTimeMillis();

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


            long endTime = System.currentTimeMillis();
            long totalTime = endTime - startTime;
            System.out.println("Thoi gian chay: " + (totalTime / 1000.0) + " sec");

        }

        for (int j = 0; j < maxiter; j++) {
            avg[j] = sum[j] / (double) times;
            System.out.println("HSCA Avg Fitness at iteration " + (j + 1) + ": " + avg[j]);

        }

        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);

        }
    }

    public static void SCA(int times) throws Exception {
        double avg[] = new double[maxiter];
        double sum[] = new double[maxiter];
        double fitness_optimize[] = new double[times];
        for (int i = 0; i < times; i++) {
            System.out.println("Times: " + i);

            long startTime = System.currentTimeMillis();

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

            // IN ra time chay
            long endTime = System.currentTimeMillis();
            long totalTime = endTime - startTime;
            System.out.println("Thoi gian chay: " + (totalTime / 1000.0) + " sec");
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
}
