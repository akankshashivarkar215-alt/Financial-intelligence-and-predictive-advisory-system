package com.fingenius.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Goal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private double target;
    private double saved;
    private int monthsLeft;

    public Goal() {}

    public Goal(String name, double target, int monthsLeft) {
        this.name = name;
        this.target = target;
        this.monthsLeft = monthsLeft;
        this.saved = 0;
    }

    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getTarget() { return target; }
    public void setTarget(double target) { this.target = target; }

    public double getSaved() { return saved; }
    public void setSaved(double saved) { this.saved = saved; }

    public int getMonthsLeft() { return monthsLeft; }
    public void setMonthsLeft(int monthsLeft) { this.monthsLeft = monthsLeft; }
}