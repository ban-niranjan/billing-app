class Customer {
    int id;
    String name;
    int age;

    Customer(int id, String name, int age) {
    this.id = id;
    this.name = name;
    this.age = age;
    }
}
public class cust {
    public static void main(String[] args) {
        Customer customer1 = new Customer(1, "John Doe", 30);
        Customer customer2 = new Customer(2, "Jane Smith", 25);

        System.out.println("Customer 1: ID=" + customer1.id + ", Name=" + customer1.name + ", Age=" + customer1.age);
        System.out.println("Customer 2: ID=" + customer2.id + ", Name=" + customer2.name + ", Age=" + customer2.age);
    }
}