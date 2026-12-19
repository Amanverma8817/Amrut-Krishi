package com.example.demowq.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String category;
    private String breed;
    private Integer price;
    private Integer mrp;
    private String location;
    private Integer age;
    private Double milkPerDay;
    private String feed;
    private String vaccination;
    private String calf;

    @Column(length = 1000)
    private String description;

    private String imageUrl;

    private boolean sold = false;

    private String sellerName;
    private String sellerPhone;

    public Integer getDiscount() {
        if (mrp != null && price != null && mrp > price) {
            return mrp - price;
        }
        return null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }
    public Integer getMrp() { return mrp; }
    public void setMrp(Integer mrp) { this.mrp = mrp; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public Double getMilkPerDay() { return milkPerDay; }
    public void setMilkPerDay(Double milkPerDay) { this.milkPerDay = milkPerDay; }
    public String getFeed() { return feed; }
    public void setFeed(String feed) { this.feed = feed; }
    public String getVaccination() { return vaccination; }
    public void setVaccination(String vaccination) { this.vaccination = vaccination; }
    public String getCalf() { return calf; }
    public void setCalf(String calf) { this.calf = calf; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public boolean isSold() { return sold; }
    public void setSold(boolean sold) { this.sold = sold; }
    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    public String getSellerPhone() { return sellerPhone; }
    public void setSellerPhone(String sellerPhone) { this.sellerPhone = sellerPhone; }
}