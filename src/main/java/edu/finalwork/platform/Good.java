package edu.finalwork.platform;

public class Good {
    private Integer id;
    private String name;
    private String description;
    private String category;
    private double price;
    private int condition;
    private User seller;

    public Good() {
    }

    public Good(Good good) {
        this.id = good.getId();
        this.name = good.getName();
        this.description = good.getDescription();
        this.category = good.getCategory();
        this.price = good.getPrice();
        this.condition = good.getCondition();
        this.seller = good.getSeller();
    }

    public Integer getId() {
        return id ;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getCondition() {
        return condition;
    }

    public void setCondition(int condition) {
        this.condition = condition;
    }

    public User getSeller() {
        return seller;
    }

    public void setSeller(User seller) {
        this.seller = seller;
    }
}
