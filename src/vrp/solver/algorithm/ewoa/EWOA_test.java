package vrp.solver.algorithm.ewoa;

import vrp.solver.algorithm.f_xj;

class f1 extends f_xj//Gold stein f(x)=3.0 @x=(0,-1) -2<x[i]<2 i=1,2
{
    public double func(double[] x) {
        double first = 0.0;
        double second = 0.0;
        first = (1.0 + (x[0] + x[1] + 1.0) * (x[0] + x[1] + 1.0) * (19.0 - 14.0 * x[0] + 3.0 * x[0] * x[0] - 14.0 * x[1] + 6.0 * x[0] * x[1] + 3.0 * x[1] * x[1]));
        second = 30.0 + (2.0 * x[0] - 3.0 * x[1]) * (2.0 * x[0] - 3.0 * x[1]) * (18.0 - 32.0 * x[0] + 12.0 * x[0] * x[0] + 48.0 * x[1] - 36.0 * x[0] * x[1] + 27 * x[1] * x[1]);
        return first * second;
    }
}

class f2 extends f_xj// Beale f(x)=0    @x=(3,0.5)   -4.5<x[i]<4.5, i = 1, 2.
{
   public double func(double[] x) {
        double first = 0.0;
        first = ((1.5 - x[0] + x[0] * x[1]) * (1.5 - x[0] + x[0] * x[1])) + ((2.25 - x[0] + x[0] * x[1] * x[1]) * (2.25 - x[0] + x[0] * x[1] * x[1])) + ((2.625 - x[0] + x[0] * x[1] * x[1] * x[1]) * (2.625 - x[0] + x[0] * x[1] * x[1] * x[1]));
        return first;
    }
}
public class EWOA_test {
    public static void main(String[] args){


//        double[] Lower = {-2.0, -2.0};// f1 gold stein
//        double[] Upper = {2.0, 2.0};

        double[] Lower={-4.5,-4.5};// f2 beale
        double[] Upper={4.5,4.5};

        int maxiter = 10000;
        int N = 20;

//        f1 ff = new f1();
        f2 ff = new f2();

        int dim = Upper.length;


        EWOA  result = new EWOA(ff, N, Lower[0], Upper[0], dim, maxiter, true);
        long startTime = System.currentTimeMillis();
       double[] xBest = result.execute();

       double optimalScore = result.getOptimalScore();
       System.out.println(optimalScore);

       for (int i = 0; i< xBest.length; i++){
           System.out.println("x["+i+"] = " + xBest[i] );
       }




        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        System.out.println((totalTime / 1000.0) + " sec");

    }
}
