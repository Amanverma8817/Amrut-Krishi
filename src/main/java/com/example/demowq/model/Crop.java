package com.example.demowq.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Crop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String season;       // खरीफ / रबी / जायद
    private String sowingTime;   // बुवाई का समय
    private String harvestTime;  // कटाई का समय
    private String soil;         // मिट्टी
    private String water;        // पानी / सिंचाई
    private String seedRate;     // बीज की मात्रा
    private String yieldInfo;    // उपज

    @Column(length = 3000)
    private String tips;         // देखभाल की सलाह

    private String imageUrl;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }
    public String getSowingTime() { return sowingTime; }
    public void setSowingTime(String sowingTime) { this.sowingTime = sowingTime; }
    public String getHarvestTime() { return harvestTime; }
    public void setHarvestTime(String harvestTime) { this.harvestTime = harvestTime; }
    public String getSoil() { return soil; }
    public void setSoil(String soil) { this.soil = soil; }
    public String getWater() { return water; }
    public void setWater(String water) { this.water = water; }
    public String getSeedRate() { return seedRate; }
    public void setSeedRate(String seedRate) { this.seedRate = seedRate; }
    public String getYieldInfo() { return yieldInfo; }
    public void setYieldInfo(String yieldInfo) { this.yieldInfo = yieldInfo; }
    public String getTips() { return tips; }
    public void setTips(String tips) { this.tips = tips; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}