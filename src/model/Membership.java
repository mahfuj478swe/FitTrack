
package model;

public class Membership {

    private String planName;
    private int duration;
    private double price;

    public Membership(String planName, int duration, double price) {
        this.planName = planName;
        this.duration = duration;
        this.price = price;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
