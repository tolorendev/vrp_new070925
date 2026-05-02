package vrp.solver.main;

import vrp.solver.model.Customer;
import vrp.solver.model.CustomerSchedule;
import vrp.solver.model.Vehicle;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

public class VRP {
    public double infinity = 100000;
    public List<Customer> customers = new ArrayList<>();
    public List<Vehicle> vehicles = new ArrayList<>();
    List<CustomerSchedule> customerSchedules;
    public int N;  //number of customer
    public int V;  //number of vehicle
    public double c[][];

    public double RES = 0;
    public double[] x_rand; // se tro thanh ban sao cua ma tran giai phap / soi x[]
    boolean chiadeuxe;

    // Constructor function
    public VRP(String customerFileName) {
        readData("Data/"+customerFileName+".txt");
        x_rand = new double[N];
        //print_matrix(c, N+1);
//        System.out.println("So khach hang: "+N);
//        for (Customer customer: customers){
//            System.out.println("Name: "+customer.getName() + " - Demand: "+customer.getDemand());
//        }
//        System.out.println();
//        System.out.println("So xe: "+V);
//        for (Vehicle vehicle: vehicles){
//            System.out.println("Name: "+vehicle.getName() + " - Capacity: "+vehicle.getCapacity());
//        }
    }

    // Constructor function
    public VRP(String customerFileName, String chiadeuxe) {
        this.chiadeuxe = chiadeuxe.equals("YES");
        readData("Data/"+customerFileName+".txt");

        x_rand = new double[N];
        //print_matrix(c, N+1);
//        System.out.println("So khach hang: "+N);
//        for (Customer customer: customers){
//            System.out.println("Name: "+customer.getName() + " - Demand: "+customer.getDemand());
//        }
//        System.out.println();
//        System.out.println("So xe: "+V);
//        for (Vehicle vehicle: vehicles){
//            System.out.println("Name: "+vehicle.getName() + " - Capacity: "+vehicle.getCapacity());
//        }
    }

    // Thuc thi thuat toan voi giai phap x (soi x)
    public double Execute(double x[]) {
        // tao mang tran x_rand la copy cua x
        for (int i=0; i<x.length; i++){
            x_rand[i] = x[i];
        }
        ExecuteAlgorithm(); // ham thuc thi
        return RES;
    }

    // in ra tuyen duong di giua cac diem
    public void printRoute(){
        System.out.println("Result: "+ RES);
        System.out.println("Rout is: ");
        for (int k=0; k<V; k++){
            System.out.print("0->");
            for (int i = 0; i < N; i++){
                if (customerSchedules.get(i).vehicleName.equals(vehicles.get(k).name)){
                    System.out.print(customerSchedules.get(i).customerName+"->");
                }
            }
            System.out.print("0");
            System.out.println();
        }
    }

    // Ham thuc thi giai phap ... ham muc tieu...
    public void ExecuteAlgorithm(){
        //Thực hiện khởi tạo quần thể  thuật toán thông qua x_rand[]
        // Tao mang customerSchedules ('name' , 'value' = the hien thu tu uu tien giao hang, so nho giao hang truoc...)
        customerSchedules = new ArrayList<CustomerSchedule>();
        for(int i = 0; i < customers.size(); i++){
            CustomerSchedule customerSchedule = new CustomerSchedule(); // 1 khach hang co 1 customerSchedule
            customerSchedule.customerName = customers.get(i).name;
            customerSchedule.customerValue = (int) (x_rand[i]*10000);
            customerSchedules.add(customerSchedule);
        }

        // Dựa và giá trị value của dãy Random/Của Thuật toán sắp sếp lại thứ tự các khách hàng (tang dan)
        // Sap xep lich trinh giao hang
        customerSchedules.sort(Comparator.comparingDouble(o -> o.customerValue));

        //-----------------------
        //  Phan phoi hang hoa

        RES = infinity;
        double sum = 0;

        int k = 0;
        int i = 0;
        // Vong lap qua V vehicles
        while (k < V){
            Vehicle vehicle = vehicles.get(k);
            boolean ok = false; // kiem tra xem có the giao hang cho khach hang hay ko
            int count = 0; // dem so khach da duoc giao cua moi xe

            // vong lap qua N customers
            while (i < N &&
                    vehicle.capacity-getCustomerByName(customerSchedules.get(i).customerName).getDemand() >= 0){
                ok = true;
                // Giao hang, cap nhat suc chua xe
                Customer customer = getCustomerByName(customerSchedules.get(i).customerName); // tim khach hang tuong ung
                vehicle.capacity = vehicle.capacity - customer.demand; // cap nhat lai suc chua cua xe sau khi giao hang cho 1 customer
                customerSchedules.get(i).vehicleName = vehicle.name; // luu ten xe vao customerSchedule object

                // Tinh va cap nhat sum (quang duong)
                if (count == 0){
                    sum = sum + c[0][customer.position]; // khoang cach tu diem xuat phat den khach hang hien tai
                } else {
                    Customer customerBefore = getCustomerByName(customerSchedules.get(i-1).customerName);
                    sum = sum + c[customer.position][customerBefore.position]; // khoang cach tu khach hang truoc den khach hang hien tai
                }
                //System.out.println("gia tri kkkkkkk: "+k);
                //System.out.println("gia tri iiiiiii: "+i);
                count++; // tang so khach duoc giao
                i++;    // chuan bi giao qua khach hang tiep theo

                // Kiem tra dieu kien chia deu xe
                if (chiadeuxe){
                    if (count == N/V){  //chia deu cac xe (khach hang N/so xe V)
                        break;
                    }
                }
            }

            // xe giao hang xong thi ve diem xuat phat => cong them quang duong vao sum
            if (ok) {
                Customer customer = getCustomerByName(customerSchedules.get(i-1).customerName);
                sum = sum + c[0][customer.position];

            } else {
                RES = infinity;
                //System.out.println("Gia tri 1 ressssssss: "+RES);

                return; // thoat ra khoi ham ExecuteAlgorithm()
            }
            k++;
        }

        if (k == V && i == N){//xe chở hêt hàng, hêt khach hàng

            RES = sum;
        } else {

            RES = infinity;
        }
        //System.out.println("Gia tri ressssssss: "+RES);
    }


    // Doc file data dau vao => ghi vao cac bien "customers" , "vehicles'
    public void readData(String fileName) {
        try {
            File f = new File(fileName);
            Scanner scan = new Scanner(f);
            scan.useLocale(Locale.US);
            N = scan.nextInt();  // doc so luong khach hang - dong dau tien 1rst
            c = new double[N+1][N+1];    // mang chua : distance between customers

            // Doc thong tin khach hang ('name' 'deman' 'position')
            for (int i=1; i<=N; i++){
                int demand = scan.nextInt();
                customers.add(new Customer("Customer "+i, demand, i));
            }

            // Doc bang khoang cach giua cac khach hang => luu mang c[][]
            for (int i=0; i<=N; i++){
                for (int j=0; j<=N; j++){
                    c[i][j] = scan.nextDouble();
                    if (c[i][j] == -1.0){
                        c[i][j] = infinity;
                    }
                }
            }

            // Doc so luong xe
            V = scan.nextInt();

            // Doc suc chua cua xe ('name' 'capacity', )
            for (int i=1; i<=V; i++){
                int capacity = scan.nextInt();
                vehicles.add(new Vehicle("Vehicle "+(char)+(97+i-1), capacity));
            }
        } catch (Exception e){
            System.out.println("Error when read data: "+e.getMessage());
        }


    }

    public void print_matrix(int a[][], int length){
        for (int i=0; i<length; i++){
            for (int j=0; j<length; j++) System.out.print(a[i][j] + "\t\t");
            System.out.println();
        }
    }

    public Customer getCustomerByName(String name){
        return customers.stream()
                .filter(customer -> customer.name.equals(name))
                .findFirst()
                .orElse(null);
    }
}

