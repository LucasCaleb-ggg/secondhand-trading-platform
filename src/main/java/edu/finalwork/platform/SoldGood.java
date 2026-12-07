package edu.finalwork.platform;

public class SoldGood extends Good{
    private User buyer;

    public User getBuyer() {
        return buyer;
    }
    public void setBuyer(User buyer) {
        this.buyer = buyer;
    }

    public SoldGood() {
        super();
    }


}
