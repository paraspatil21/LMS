package backend.models;

public class Laptop {
    private int laptopId;
    private String laptopName;
    private double price;
    private String status; // "AVAILABLE" or "SOLD"

    public Laptop() {
    }

    public Laptop(int laptopId, String laptopName, double price, String status) {
        this.laptopId = laptopId;
        this.laptopName = laptopName;
        this.price = price;
        this.status = status;
    }

    public int getLaptopId() {
        return laptopId;
    }

    public void setLaptopId(int laptopId) {
        this.laptopId = laptopId;
    }

    public String getLaptopName() {
        return laptopName;
    }

    public void setLaptopName(String laptopName) {
        this.laptopName = laptopName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return laptopName;
    }
}
