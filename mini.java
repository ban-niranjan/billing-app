
import java.util.Scanner;
import java.util.ArrayList;
import java.util.HashMap;

class Customer {
    int id;
    String name;
    int age;
    String address;

    Customer(int id, String name, int age, String address) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.address = address;
    }

    void display() {
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
        System.out.println("Address: " + address);
        System.out.println("--------------------");
    }
}

public class mini {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ArrayList<Customer> customerList = new ArrayList<>();

        System.out.print("Enter total customers: ");
        int total = sc.nextInt();
        sc.nextLine();

        for (int i = 0; i < total; i++) {

            System.out.println("\nCustomer " + (i + 1));

            System.out.print("Enter ID: ");
            int id = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter name: ");
            String name = sc.nextLine();

            System.out.print("Enter age: ");
            int age = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter address: ");
            String address = sc.nextLine();

            Customer c = new Customer(id, name, age, address);

            customerList.add(c);
        }

        HashMap<Integer, Customer> customerMap = new HashMap<>();
        // copying data from AL to Hashmap
        for (Customer c : customerList) {
            customerMap.put(c.id, c);
        }

        System.out.println("\n===== CUSTOMERS FROM ARRAYLIST =====");

        for (Customer c : customerList) {
            c.display();
        }
        // for (int i = 0; i < customerList.size(); i++) {
        // customerList.get(i).display();
        // }

        System.out.println("\n===== CUSTOMERS FROM HASHMAP =====");
        // Overwrites the previous entry with the same ID
        for (Integer id : customerMap.keySet()) {
            Customer c = customerMap.get(id);
            c.display();
        }

        // search for a specific customer
        System.out.print("\nEnter customer ID to search: ");
        int searchId = sc.nextInt();
        Customer c = customerMap.get(searchId);
        if (c != null) {
            System.out.println("\n===== SELECTED CUSTOMER =====");
            c.display();
        } else {
            System.out.println("Customer not found!");
        }
        sc.close();
    }
}
