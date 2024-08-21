package vrp.Draw;

import vrp.solver.algorithm.sca.HSCA;
import vrp.solver.algorithm.sca.SCA;

import vrp.solver.algorithm.pso.PSO;
import vrp.solver.algorithm.alo.ALO;
import vrp.solver.algorithm.ewoa.EWOA;
import vrp.solver.algorithm.gwo.GWO;
import vrp.solver.algorithm.woa.WOA;
import vrp.solver.algorithm.da.DA;
import vrp.solver.main.fVRP;
import vrp.solver.main.VRP;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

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

        List<Runnable> algorithms = Arrays.asList(
                () -> runAlgorithm("HSCA", times),
                () -> runAlgorithm("SCA", times),
                () -> runAlgorithm("PSO", times),
                () -> runAlgorithm("ALO", times),
                () -> runAlgorithm("GWO", times),
                () -> runAlgorithm("WOA", times),
                () -> runAlgorithm("DA", times),
                () -> runAlgorithm("EWOA", times)
        );

        try {
            for (Runnable algorithm : algorithms) {
                algorithm.run();
                // Lưu kết quả sau mỗi thuật toán
                String fileName = consoleOutput.substring(0, consoleOutput.indexOf("\n")).replace(" ", "_") + "_results.xlsx";
                ExcelUtils_new.saveConsoleOutputToExcel(consoleOutput, fileName);
                consoleOutput.setLength(0); // Clear output buffer for the next algorithm
            }
        } finally {
            System.out.flush();  // Đảm bảo tất cả dữ liệu được đẩy ra console
            System.setOut(originalOut);  // Trả lại System.out về trạng thái ban đầu
        }
    }

    public static void runAlgorithm(String algorithmName, int times) {
        try {
            System.out.println("Running " + algorithmName + "...");
            switch (algorithmName) {
                case "HSCA":
                    HSCA(times);
                    break;
                case "SCA":
                    SCA(times);
                    break;
                case "PSO":
                    PSO(times);
                    break;
                case "ALO":
                    ALO(times);
                    break;
                case "GWO":
                    GWO(times);
                    break;
                case "WOA":
                    WOA(times);
                    break;
                case "DA":
                    DA(times);
                    break;
                case "EWOA":
                    EWOA(times);
                    break;
                default:
                    throw new IllegalArgumentException("Unknown algorithm: " + algorithmName);
            }
            System.out.println(algorithmName + " completed.");
        } catch (Exception e) {
            System.err.println("Error running " + algorithmName + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Các phương thức HSCA, SCA, PSO, ALO, GWO, WOA, DA, EWOA sẽ giống như bạn đã triển khai trước đây.
}
