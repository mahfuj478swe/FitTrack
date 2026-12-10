
package model;

public class Member extends Person {

    private String membershipType;
    private String joinDate;
    private double fee;

    // Constructor
    public Member(String id, String name, int age, String phone,
                  String membershipType, String joinDate, double fee) {

        super(id, name, age, phone);

        this.membershipType = membershipType;
        this.joinDate = joinDate;
        this.fee = fee;
    }

    // Getters and Setters
    public String getMembershipType() {
        return membershipType;
    }

    public void setMembershipType(String membershipType) {
        this.membershipType = membershipType;
    }

    public String getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(String joinDate) {
        this.joinDate = joinDate;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    // Method Overriding
    @Override
    public void displayInfo() {

        System.out.println("Member ID: " + getId());
        System.out.println("Name: " + getName());
        System.out.println("Age: " + getAge());
        System.out.println("Phone: " + getPhone());
        System.out.println("Membership: " + membershipType);
        System.out.println("Join Date: " + joinDate);
        System.out.println("Fee: " + fee);
    }
}
