package com.example.orders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Telescoping constructors + setters. Allows invalid states.
 */
public class Order {
    private String id;
    private String customerEmail;
    private final List<OrderLine> lines;
    private Integer discountPercent; // 0..100 expected, but not enforced
    private boolean expedited;
    private String notes;

    private Order(Builder builder) {
        this.id = builder.id;
        this.customerEmail = builder.customerEmail;
        this.discountPercent = builder.discountPercent;
        this.expedited = builder.expedited;
        this.notes = builder.notes;
        this.lines = Collections.unmodifiableList(new ArrayList<>(builder.lines));
    }

    public String getId() { return id; }
    public String getCustomerEmail() { return customerEmail; }
    public List<OrderLine> getLines() {
        List<OrderLine> copy = new ArrayList<>();
        for (OrderLine line : lines) {
            copy.add(new OrderLine(line.getSku(), line.getQuantity(), line.getUnitPriceCents()));
        }
        return Collections.unmodifiableList(copy);
    } 
    public Integer getDiscountPercent() { return discountPercent; }
    public boolean isExpedited() { return expedited; }
    public String getNotes() { return notes; }

    public int totalBeforeDiscount() {
        int sum = 0;
        for (OrderLine l : lines) sum += l.getQuantity() * l.getUnitPriceCents();
        return sum;
    }

    public int totalAfterDiscount() {
        int base = totalBeforeDiscount();
        if (discountPercent == null) return base;
        return base - (base * discountPercent / 100);
    }

    public static class Builder {
        private final String id;
        private final String customerEmail;
        private final List<OrderLine> lines = new ArrayList<>();
        private Integer discountPercent;
        private boolean expedited;
        private String notes;

        public Builder(String id , String customerEmail, OrderLine firstLine ){
            if(!PricingRules.isValidEmail(customerEmail) || firstLine == null){
                throw new IllegalArgumentException("Invalid email or first line");
            }
            this.id = id;
            this.customerEmail = customerEmail;
            this.lines.add(firstLine);
        }

        public Builder AddLine(OrderLine line){
            this.lines.add(line);
            return this;
        }

        public Builder discountPercent(Integer discountPercent){ 
            if(PricingRules.isValidDiscount(discountPercent)){
                this.discountPercent = discountPercent;
            }
            return this;
        }

        public Builder expedited(boolean expedited) {
            this.expedited = expedited;
            return this;
        }

        public Builder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public Order build() {
            return new Order(this);
        }

    }
}
