package com.example.healthdata.health;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "HEALTH_RECORD")
@Getter
@Setter
@NoArgsConstructor
public class HealthRecord {

    @Id
    private String personId;

    private Integer age;
    private String gender;
    private Double heightCm;
    private Double weightKg;
    private Double bmi;
    private String country;
    private String occupation;
    private String maritalStatus;
    private String wakeUpTime;
    private String sleepTime;
    private Double sleepDurationHours;
    private Double sleepQualityScore;
    private Integer numberOfNightAwakenings;
    private Double weekendSleepDifferenceHours;
    private Integer napFrequencyPerWeek;
    private Double screenTimeBeforeBedHours;
    private Integer exerciseFrequencyPerWeek;
    private Integer exerciseDurationMinutes;
    private String exerciseType;
    private Integer dailySteps;
    private Boolean morningWorkout;
    private String workoutIntensity;
    private Boolean gymMember;
    private Integer dailyCalorieIntake;
    private Double waterIntakeLiters;
    private Integer fruitIntakePerDay;
    private Integer vegetableIntakePerDay;
    private Double proteinIntakeGrams;
    private Integer sugaryDrinksPerWeek;
    private Integer fastFoodMealsPerWeek;
    private Double breakfastRegularityScore;
    private String smokingStatus;
    private String alcoholConsumption;
    private Double stressLevel;
    private Double workingHoursPerDay;
    private Double sittingHoursPerDay;
    private Double outdoorTimeHours;
    private Double socialInteractionScore;
    private Boolean meditationPractice;
    private Integer restingHeartRate;
    private Integer systolicBp;
    private Integer diastolicBp;
    private Double cholesterolLevel;
    private Double bloodSugarLevel;
    private Double energyLevelScore;
    private Double fatigueLevelScore;
    private Double immuneHealthScore;
    private Double moodScore;
    private Double anxietyScore;
    private Double depressionRiskScore;
    private Double productivityScore;
    private Double focusConcentrationScore;
    private Double lifeSatisfactionScore;
    private String obesityRisk;
    private String hypertensionRisk;
    private String diabetesRisk;
    private String cardiovascularRisk;
    private String sleepDisorderRisk;
    private Double healthScore;
    private String fitnessLevel;
    private Double healthyAgingScore;
    private String wellnessCategory;
    private Boolean earlyWaker;
}
