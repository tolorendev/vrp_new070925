package vrp.solver.main;
import vrp.Draw.AlgorithmExecutor;

public class Main {

    public static void main(String[] args) throws Exception {
        /*

        #################################################
            - Valid algorithmName:
            HSCA
            SCA
            PSO
            DA
            ALO

        #################################################

            - Valid customerFileName:
            5customer
            8customer
            15customer
            25customer
            25customerM
            30customer
            30customerM

        #################################################

        */
        String algorithmName = "ALO";
        String customerFileName = "60customer";
        String chiadeuxe = "NO";  // YES or NO
        int maxiter = 10;
        int numOfAgents = 5;

        // Chỉnh sửa "AlgorithmExecutor" sang "AlgorithmExecutors" (thêm "s")
        AlgorithmExecutors.executeAlgorithm(algorithmName, customerFileName, chiadeuxe, maxiter, numOfAgents);
    }
}
