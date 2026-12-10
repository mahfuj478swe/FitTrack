
package model;

public class Trainer extends Person {

    private String specialization;
    private double salary;

    // Constructor
    public Trainer(String id, String name, int age, String phone,
                   String specialization, double salary) {

        super(id, name, age, phone);

        this.specialization = specialization;
        this.salary = salary;
    }

    // Getters and Setters
    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    // Method Overriding
    @Override
    public void displayInfo() {

        System.out.println("Trainer ID: " + getId());
        System.out.println("Name: " + getName());
        System.out.println("Age: " + getAge());
        System.out.println("Phone: " + getPhone());
        System.out.println("Specialization: " + specialization);
        System.out.println("Salary: " + salary);
    }
}
