package com.example.vetau.model;

import com.google.type.DateTime;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;
import java.util.Locale;

public class Trips {

    private String id; // THÊM TRƯỜNG ID TẠI ĐÂY

    private String startStation;
    private String endStation;
    private String train;
    private String date;
    private String time;
    private double price;
    private String createdAt;


    private boolean isFull;
    private boolean isRun;
    private int seats;
    private int remainSeats;

    public Trips() {
        // Constructor mặc định, bạn có thể thiết lập giá trị mặc định cho ID nếu cần
        this.id = ""; // Hoặc null, tùy cách bạn muốn xử lý ID ban đầu
    }

    // Cập nhật constructor để bao gồm 'id'
    public Trips(String id, String startStation, String endStation, String train, String date, String time, double price) {
        this.id = id; // Khởi tạo ID tại đây
        this.startStation = startStation;
        this.endStation = endStation;
        this.train = train;
        this.date = date;
        this.time = time;
        this.price = price;
        this.isFull = false;
        this.isRun = false;
        this.seats = 50;
        this.remainSeats = 50;
    }

    // Nếu bạn có một constructor khác không có ID, bạn cần cập nhật nó để gán ID
    // hoặc tạo một ID mặc định/ngẫu nhiên. Ví dụ:
    public Trips(String startStation, String endStation, String train, String date, String time, double price) {
        // Có thể tạo ID ngẫu nhiên nếu không được cung cấp từ nguồn dữ liệu
        // hoặc để null và gán sau. Tốt nhất nên có ID duy nhất từ nguồn dữ liệu.
        this.id = java.util.UUID.randomUUID().toString(); // Ví dụ tạo ID ngẫu nhiên
        this.startStation = startStation;
        this.endStation = endStation;
        this.train = train;
        this.date = date;
        this.time = time;
        this.price = price;
        this.createdAt = String.valueOf(LocalDate.now());
        this.isFull = false;
        this.isRun = false;
        this.seats = 50;
        this.remainSeats = 50;
    }


    // THÊM CÁC GETTER VÀ SETTER CHO ID TẠI ĐÂY
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    // Các phương thức getter/setter còn lại của bạn giữ nguyên
    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public int getRemainSeats() {
        return remainSeats;
    }

    public void setRemainSeats(int remainSeats) {
        this.remainSeats = remainSeats;
    }

    public boolean isFull() {
        return isFull;
    }

    public void setFull(boolean full) {
        isFull = full;
    }

    public boolean isRun() {
        return isRun;
    }

    public void setRun(boolean run) {
        isRun = run;
    }

    public String getStartStation() {
        return startStation;
    }

    public void setStartStation(String startStation) {
        this.startStation = startStation;
    }

    public String getEndStation() {
        return endStation;
    }

    public void setEndStation(String endStation) {
        this.endStation = endStation;
    }

    public String getTrain() {
        return train;
    }

    public void setTrain(String train) {
        this.train = train;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Trips{" +
                "id='" + id + '\'' +
                ", startStation='" + startStation + '\'' +
                ", endStation='" + endStation + '\'' +
                ", train='" + train + '\'' +
                ", date='" + date + '\'' +
                ", time='" + time + '\'' +
                ", price=" + price +
                ", createdAt='" + createdAt + '\'' +
                ", isFull=" + isFull +
                ", isRun=" + isRun +
                ", seats=" + seats +
                ", remainSeats=" + remainSeats +
                '}';
    }
}

