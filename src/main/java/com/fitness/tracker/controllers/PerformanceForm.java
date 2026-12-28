package com.fitness.tracker.controllers;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class PerformanceForm {
    @NotNull(message = "Choose a training program.")
    private Long programId;

    @NotNull(message = "Enter a performance date.")
    @PastOrPresent(message = "Performance date cannot be in the future.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate performanceDate;

    @NotNull(message = "Enter a duration.")
    @Min(value = 1, message = "Duration must be at least 1 minute.")
    @Max(value = 600, message = "Duration cannot exceed 600 minutes.")
    private Integer durationPerformed;

    @DecimalMin(value = "0.0", message = "Distance cannot be negative.")
    private Double distanceKm;

    @Size(max = 500, message = "Notes must be 500 characters or fewer.")
    private String notes;

    public Long getProgramId() { return programId; }
    public void setProgramId(Long programId) { this.programId = programId; }
    public LocalDate getPerformanceDate() { return performanceDate; }
    public void setPerformanceDate(LocalDate performanceDate) { this.performanceDate = performanceDate; }
    public Integer getDurationPerformed() { return durationPerformed; }
    public void setDurationPerformed(Integer durationPerformed) { this.durationPerformed = durationPerformed; }
    public Double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(Double distanceKm) { this.distanceKm = distanceKm; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
