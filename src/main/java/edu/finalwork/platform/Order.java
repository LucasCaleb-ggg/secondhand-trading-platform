package edu.finalwork.platform;

public class Order {
    private Integer id = 0;
    private Integer GoodSoldId = 0;
    private Integer buyerId = 0;

    public Integer getBuyerId() {
        return buyerId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setBuyerId(Integer buyerId) {
        this.buyerId = buyerId;
    }

    public Integer getGoodSoldId() {
        return GoodSoldId;
    }

    public void setGoodSoldId(Integer goodSoldId) {this.GoodSoldId = goodSoldId;}
}
