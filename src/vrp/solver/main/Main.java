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
        String algorithmName = "HSCA";
        String customerFileName = "8customer";
        String chiadeuxe = "NO";  // YES or NO
        int maxiter = 20;
        int numOfAgents = 100;

        // Chỉnh sửa "AlgorithmExecutor" sang "AlgorithmExecutors" (thêm "s")
        AlgorithmExecutors.executeAlgorithm(algorithmName, customerFileName, chiadeuxe, maxiter, numOfAgents);
    }
}
