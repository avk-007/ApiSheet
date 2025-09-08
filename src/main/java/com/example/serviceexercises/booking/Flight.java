package com.example.serviceexercises.booking;

import jakarta.persistence.*;

@Entity
@Table(name = "flights")
public class Flight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String flightNumber;
    private int totalSeats;
    private int reservedSeats;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String f) {
        this.flightNumber = f;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int s) {
        this.totalSeats = s;
    }

    public int getReservedSeats() {
        return reservedSeats;
    }

    public void setReservedSeats(int r) {
        this.reservedSeats = r;
    }

    public boolean hasAvailableSeats() {
        return reservedSeats < totalSeats;
    }

    public void reserveSeat() {
        this.reservedSeats++;
    }

    public void releaseSeat() {
        this.reservedSeats--;
        if (this.reservedSeats < 0) this.reservedSeats = 0;
    }
}