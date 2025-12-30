package com.example.vetau.model;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class Seat implements Parcelable {
    private String tripsId;
    private String seatId; // Ví dụ: "A1", "B2"
    private String userId;
    private int row;
    private int column;
    private int status; // 0: Available, 1: Selected, 2: Occupied

    // Các hằng số cho trạng thái ghế
    public static final int STATUS_AVAILABLE = 0;
    public static final int STATUS_SELECTED = 1;
    public static final int STATUS_OCCUPIED = 2;

    // Constructor chính
    public Seat(String tripsId, String seatId, String userId, int row, int column, int status) {
        this.tripsId = tripsId;
        this.seatId = seatId;
        this.userId = userId;
        this.row = row;
        this.column = column;
        this.status = status;
    }

    // Constructor cho Parcelable
    protected Seat(Parcel in) {
        tripsId = in.readString();
        seatId = in.readString();
        userId = in.readString();
        row = in.readInt();
        column = in.readInt();
        status = in.readInt();
    }

    public Seat() {
    }

    // Getter và Setter
    public String getTripsId() {
        return tripsId;
    }

    public void setTripsId(String tripsId) {
        this.tripsId = tripsId;

    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSeatId() {
        return seatId;
    }

    public void setSeatId(String seatId) {
        this.seatId = seatId;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getColumn() {
        return column;
    }

    public void setColumn(int column) {
        this.column = column;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    // Phương thức equals dựa trên tripsId và seatId để đảm bảo tính duy nhất
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Seat seat = (Seat) o;
        return tripsId.equals(seat.tripsId) && seatId.equals(seat.seatId);
    }

    @Override
    public int hashCode() {
        int result = tripsId.hashCode();
        result = 31 * result + seatId.hashCode();
        return result;
    }


    @Override
    public String toString() {
        return "Seat{" +
                "tripsId='" + tripsId + '\'' +
                ", seatId='" + seatId + '\'' +
                ", userId='" + userId + '\'' +
                ", row=" + row +
                ", column=" + column +
                ", status=" + status +
                '}';
    }

    // Parcelable implementation
    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(tripsId);
        dest.writeString(seatId);
        dest.writeString(userId);
        dest.writeInt(row);
        dest.writeInt(column);
        dest.writeInt(status);
    }

    public static final Creator<Seat> CREATOR = new Creator<Seat>() {
        @Override
        public Seat createFromParcel(Parcel in) {
            return new Seat(in);
        }

        @Override
        public Seat[] newArray(int size) {
            return new Seat[size];
        }
    };
}