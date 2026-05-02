package vrp.Draw;

import vrp.solver.algorithm.ewoa.AWA;
import vrp.solver.algorithm.sca.HSCA;
import vrp.solver.algorithm.sca.SCA;

import vrp.solver.algorithm.pso.PSO;
import vrp.solver.algorithm.alo.ALO;
import vrp.solver.algorithm.ewoa.EWOA;
import vrp.solver.algorithm.gwo.GWO;
import vrp.solver.algorithm.woa.WOA;
import vrp.solver.algorithm.da.DA;
import vrp.solver.algorithm.mfo.MFO;
import vrp.solver.main.fVRP;
import vrp.solver.main.VRP;

import java.io.File;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

public class Main_Draw {



    static int times = 1; // số lần chạy
    static int maxiter = 20; // Số lần lặp tối đa của mỗi lần chạy
    static int numOfAgents = 50; // Số lượng giải pháp
//    static String customerFileName = "200_cluster0_36customer"; // Tên file dữ liệu đầu vào
    static String customerFileName = "20customer_nhatrang"; // Tên file dữ liệu đầu vào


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
//                () -> runAlgorithm("HSCA", times, consoleOutput),
//                () -> runAlgorithm("GWO", times, consoleOutput),
//                () -> runAlgorithm("WOA", times, consoleOutput),
//                () -> runAlgorithm("DA", times, consoleOutput),
//                () -> runAlgorithm("EWOA", times, consoleOutput),
//                () -> runAlgorithm("AWA", times, consoleOutput)
//                () -> runAlgorithm("PSO", times, consoleOutput),
//                () -> runAlgorithm("ALO", times, consoleOutput)
//               () -> runAlgorithm("GWO", times, consoleOutput),
        () -> runAlgorithm("MFO", times, consoleOutput)
        );

        try {
            for (Runnable algorithm : algorithms) {
                algorithm.run();

// Tạo tên tệp an toàn và duy nhất cho mỗi thuật toán dựa trên tên thuật toán và thời gian hiện tại
                String algorithmName = consoleOutput.substring(0, Math.min(consoleOutput.indexOf("\n"), 50)).replaceAll("[^a-zA-Z0-9_-]", "_");

                if (algorithmName.isEmpty()) {
                    algorithmName = "algorithm"; // Dự phòng nếu không tạo được tên từ consoleOutput
                }
                String fileName = algorithmName + "_" + System.currentTimeMillis() + "_results.xlsx";

                // Tạo đường dẫn đầy đủ đến thư mục data_output và tên file
                String outputDirectory = "data_output";
                File directory = new File(outputDirectory);
                if (!directory.exists()) {
                    directory.mkdirs(); // Tạo thư mục nếu chưa tồn tại
                }
                String fullPath = outputDirectory + File.separator + fileName;

                // Lưu kết quả vào tệp Excel với đường dẫn đầy đủ
                ExcelUtils_new.saveConsoleOutputToExcel(consoleOutput, fullPath);

                // Clear output buffer cho thuật toán tiếp theo
                consoleOutput.setLength(0);

            }
        } catch (Exception e) {
            System.err.println("Error during the execution: " + e.getMessage());
            e.printStackTrace();
        } finally {
            System.out.flush();  // Đảm bảo tất cả dữ liệu được đẩy ra console
            System.setOut(originalOut);  // Trả lại System.out về trạng thái ban đầu
        }
    }

    public static void runAlgorithm(String algorithmName, int times, StringBuilder consoleOutput) {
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
                case "AWA":
                    AWA(times);
                    break;
                case "MFO":
                    MFO(times);
                    break;
                default:
                    throw new IllegalArgumentException("Unknown algorithm: " + algorithmName);
            }
            System.out.println(algorithmName + " completed.");
        } catch (Exception e) {
            System.err.println("Error running " + algorithmName + ": " + e.getMessage());
            e.printStackTrace();
        } finally {
            consoleOutput.append(algorithmName).append(" completed.").append(System.lineSeparator());
        }
    }

    // Các phương thức HSCA, SCA, PSO, ALO, GWO, WOA, DA, EWOA, AWA giống như bạn đã triển khai trước đây.
    public static void SCA(int times) throws Exception {
        double avg[] = new double[maxiter];
        double sum[] = new double[maxiter];
        double fitness_optimize[] = new double[times];
        for (int i = 0; i < times; i++) {
            System.out.println("Times: " + i);

            long startTime = System.currentTimeMillis();

            fVRP fVRP = new fVRP(customerFileName);
            SCA result = new SCA(fVRP, fVRP.Lower, fVRP.Upper, maxiter, numOfAgents);

            result.execute();
            double position[][] = result.getArrayRandomResult();
            for (int j = 0; j < maxiter; j++) {
                sum[j] = sum[j] + fVRP.func(position[j]);
            }
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);
            VRP vrp = new VRP(customerFileName);
            vrp.Execute(position[maxiter - 1]);
            vrp.printRoute();



            // IN ra time chay
            long endTime = System.currentTimeMillis();
            long totalTime = endTime - startTime;
            System.out.println("Thoi gian chay: " + (totalTime / 1000.0) + " sec");
        }



        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);
        }
    }

    // HSCA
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

            // IN ra time chay
            long endTime = System.currentTimeMillis();
            long totalTime = endTime - startTime;
            System.out.println("Thoi gian chay: " + (totalTime / 1000.0) + " sec");
        }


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
            long startTime = System.currentTimeMillis();

            fVRP fVRP = new fVRP(customerFileName);
            DA result = new DA(fVRP, fVRP.Lower, fVRP.Upper, maxiter, numOfAgents);
            result.execute();
            double position[][] = result.getArrayRandomResult();
            for (int j = 0; j < maxiter; j++) {
                sum[j] = sum[j] + fVRP.func(position[j]);
            }
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);
            VRP vrp = new VRP(customerFileName);
            vrp.Execute(position[maxiter - 1]);
            vrp.printRoute();


            // IN ra time chay
            long endTime = System.currentTimeMillis();
            long totalTime = endTime - startTime;
            System.out.println("Thoi gian chay: " + (totalTime / 1000.0) + " sec");
        }


        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);
        }
    }


    public static void GWO(int times) throws Exception {
        double fitness_optimize[] = new double[times];      // cac gia tri toi uu cua moi lan chay
        for (int i = 0; i < times; i++) {
            System.out.println("Times: " + i);
            long startTime = System.currentTimeMillis();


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

            // IN ra time chay
            long endTime = System.currentTimeMillis();
            long totalTime = endTime - startTime;
            System.out.println("Thoi gian chay: " + (totalTime / 1000.0) + " sec");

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
            long startTime = System.currentTimeMillis();

            System.out.println("Times: " + i);

            // Lay ham muc tieu va data vao
            fVRP fVRP = new fVRP(customerFileName); // tao object chua ham muc tieu

            // Chay thuat toan WOA
            int dim = fVRP.Lower.length;
            WOA result = new WOA(fVRP, numOfAgents, fVRP.Lower[0], fVRP.Upper[0], dim, maxiter, true);
            result.execute();


            // Lay ve mang chua cac giai phap tot nhat cua moi lan lap
            double position[][] = result.getArrayRandomResult();
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);


            // In ra route
            VRP vrp = new VRP(customerFileName);
            vrp.Execute(position[maxiter - 1]); // thuc thi
            vrp.printRoute();   // in ra route cuoi cung moi lan chay

            // IN ra time chay
            long endTime = System.currentTimeMillis();
            long totalTime = endTime - startTime;
            System.out.println("Thoi gian chay: " + (totalTime / 1000.0) + " sec");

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

            long startTime = System.currentTimeMillis();

            // Lay ham muc tieu va data vao
            fVRP fVRP = new fVRP(customerFileName); // tao object chua ham muc tieu

            // Chay thuat toan EWOA
            int dim = fVRP.Lower.length;
            EWOA result = new EWOA(fVRP, numOfAgents, fVRP.Lower[0], fVRP.Upper[0], dim, maxiter, true);
            result.execute();


            // Lay ve mang chua cac giai phap tot nhat cua moi lan lap
            double position[][] = result.getArrayRandomResult();
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);


            // In ra route
            VRP vrp = new VRP(customerFileName);
            vrp.Execute(position[maxiter - 1]); // thuc thi
            vrp.printRoute();   // in ra route cuoi cung moi lan chay

            // IN ra time chay
            long endTime = System.currentTimeMillis();
            long totalTime = endTime - startTime;
            System.out.println("Thoi gian chay: " + (totalTime / 1000.0) + " sec");

        }


        // * In ra gia tri  cua tung lan chay (times)
        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);
        }
    }


    //  *** AWA *******
    public static void AWA(int times) throws Exception {
        double fitness_optimize[] = new double[times];      // cac gia tri toi uu cua moi lan chay
        for (int i = 0; i < times; i++) {
            long startTime = System.currentTimeMillis();


            System.out.println("Times: " + i);

            // Lay ham muc tieu va data vao
            fVRP fVRP = new fVRP(customerFileName); // tao object chua ham muc tieu

            // Chay thuat toan EWOA
            int dim = fVRP.Lower.length;
            AWA result = new AWA(fVRP, numOfAgents, fVRP.Lower[0], fVRP.Upper[0], dim, maxiter, true);
            result.excecute();


            // Lay ve mang chua cac giai phap tot nhat cua moi lan lap
            double position[][] = result.getArrayRandomResult();
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);


            // In ra route
            VRP vrp = new VRP(customerFileName);
            vrp.Execute(position[maxiter - 1]); // thuc thi
            vrp.printRoute();   // in ra route cuoi cung moi lan chay


            // IN ra time chay
            long endTime = System.currentTimeMillis();
            long totalTime = endTime - startTime;
            System.out.println("Thoi gian chay: " + (totalTime / 1000.0) + " sec");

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
            long startTime = System.currentTimeMillis();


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

            // IN ra time chay
            long endTime = System.currentTimeMillis();
            long totalTime = endTime - startTime;
            System.out.println("Thoi gian chay: " + (totalTime / 1000.0) + " sec");
        }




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
            long startTime = System.currentTimeMillis();

            fVRP fVRP = new fVRP(customerFileName);
            ALO result = new ALO(fVRP, fVRP.Lower, fVRP.Upper, maxiter, numOfAgents);
            result.execute();
            double position[][] = result.getArrayRandomResult();
            for (int j = 0; j < maxiter; j++) {
                sum[j] = sum[j] + fVRP.func(position[j]);
            }
            fitness_optimize[i] = fVRP.func(result.getArrayRandomResult()[maxiter - 1]);
            VRP vrp = new VRP(customerFileName);
            vrp.Execute(position[maxiter - 1]);
            vrp.printRoute();

            // IN ra time chay
            long endTime = System.currentTimeMillis();
            long totalTime = endTime - startTime;
            System.out.println("Thoi gian chay: " + (totalTime / 1000.0) + " sec");
        }




        System.out.println("Optimize fitness in each time:");
        for (int i = 0; i < times; i++) {
            System.out.println(fitness_optimize[i]);
        }
    }

    public static void MFO(int times) throws Exception {

        double fitness_optimize[] = new double[times];

        for (int i = 0; i < times; i++) {

            System.out.println("Times: " + i);

            long startTime = System.currentTimeMillis();

            // Load VRP
            fVRP fVRP = new fVRP(customerFileName);

            int dim = fVRP.Lower.length;

            // Run MFO
            MFO result = new MFO(
                    fVRP,
                    numOfAgents,
                    fVRP.Lower[0],
                    fVRP.Upper[0],
                    dim,
                    maxiter,
                    true
            );

            result.execute();

            // Best positions
            double position[][] =
                    result.getArrayRandomResult();

            fitness_optimize[i] =
                    fVRP.func(
                            position[maxiter - 1]
                    );

            // Print route
            VRP vrp = new VRP(customerFileName);

            vrp.Execute(position[maxiter - 1]);

            vrp.printRoute();

            // Time
            long endTime =
                    System.currentTimeMillis();

            long totalTime =
                    endTime - startTime;

            System.out.println(
                    "Thoi gian chay: "
                            + (totalTime / 1000.0)
                            + " sec"
            );
        }

        System.out.println(
                "Optimize fitness in each time:"
        );

        for (int i = 0; i < times; i++) {

            System.out.println(
                    fitness_optimize[i]
            );
        }
    }
}
