package com.parkit.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "bookings")
public class Booking implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String spotId;
    private String spotTitle;
    private String spotAddress;
    private long entryTime;
    private long exitTime;
    private int totalPrice;
    private String status; // "active", "completed", "cancelled"

    public Booking() {}

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getSpotId() { return spotId; }
    public void setSpotId(String spotId) { this.spotId = spotId; }
    public String getSpotTitle() { return spotTitle; }
    public void setSpotTitle(String spotTitle) { this.spotTitle = spotTitle; }
    public String getSpotAddress() { return spotAddress; }
    public void setSpotAddress(String spotAddress) { this.spotAddress = spotAddress; }
    public long getEntryTime() { return entryTime; }
    public void setEntryTime(long entryTime) { this.entryTime = entryTime; }
    public long getExitTime() { return exitTime; }
    public void setExitTime(long exitTime) { this.exitTime = exitTime; }
    public int getTotalPrice() { return totalPrice; }
    public void setTotalPrice(int totalPrice) { this.totalPrice = totalPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
