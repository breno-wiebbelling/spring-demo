package com.example.healthdata.health;

import java.util.Map;

public class HealthRecordMapper {

    public static HealthRecord fromMap(Map<String, String> row) {
        HealthRecord r = new HealthRecord();
        r.setPersonId(row.get("Person_ID"));
        r.setAge(parseInt(row.get("Age")));
        r.setGender(row.get("Gender"));
        r.setHeightCm(parseDouble(row.get("Height_cm")));
        r.setWeightKg(parseDouble(row.get("Weight_kg")));
        r.setBmi(parseDouble(row.get("BMI")));
        r.setCountry(row.get("Country"));
        r.setOccupation(row.get("Occupation"));
        r.setMaritalStatus(row.get("Marital_Status"));
        r.setWakeUpTime(row.get("Wake_Up_Time"));
        r.setSleepTime(row.get("Sleep_Time"));
        r.setSleepDurationHours(parseDouble(row.get("Sleep_Duration_Hours")));
        r.setSleepQualityScore(parseDouble(row.get("Sleep_Quality_Score")));
        r.setNumberOfNightAwakenings(parseInt(row.get("Number_of_Night_Awakenings")));
        r.setWeekendSleepDifferenceHours(parseDouble(row.get("Weekend_Sleep_Difference_Hours")));
        r.setNapFrequencyPerWeek(parseInt(row.get("Nap_Frequency_Per_Week")));
        r.setScreenTimeBeforeBedHours(parseDouble(row.get("Screen_Time_Before_Bed_Hours")));
        r.setExerciseFrequencyPerWeek(parseInt(row.get("Exercise_Frequency_Per_Week")));
        r.setExerciseDurationMinutes(parseInt(row.get("Exercise_Duration_Minutes")));
        r.setExerciseType(row.get("Exercise_Type"));
        r.setDailySteps(parseInt(row.get("Daily_Steps")));
        r.setMorningWorkout(parseYesNo(row.get("Morning_Workout")));
        r.setWorkoutIntensity(row.get("Workout_Intensity"));
        r.setGymMember(parseYesNo(row.get("Gym_Member")));
        r.setDailyCalorieIntake(parseInt(row.get("Daily_Calorie_Intake")));
        r.setWaterIntakeLiters(parseDouble(row.get("Water_Intake_Liters")));
        r.setFruitIntakePerDay(parseInt(row.get("Fruit_Intake_Per_Day")));
        r.setVegetableIntakePerDay(parseInt(row.get("Vegetable_Intake_Per_Day")));
        r.setProteinIntakeGrams(parseDouble(row.get("Protein_Intake_Grams")));
        r.setSugaryDrinksPerWeek(parseInt(row.get("Sugary_Drinks_Per_Week")));
        r.setFastFoodMealsPerWeek(parseInt(row.get("Fast_Food_Meals_Per_Week")));
        r.setBreakfastRegularityScore(parseDouble(row.get("Breakfast_Regularity_Score")));
        r.setSmokingStatus(row.get("Smoking_Status"));
        r.setAlcoholConsumption(row.get("Alcohol_Consumption"));
        r.setStressLevel(parseDouble(row.get("Stress_Level")));
        r.setWorkingHoursPerDay(parseDouble(row.get("Working_Hours_Per_Day")));
        r.setSittingHoursPerDay(parseDouble(row.get("Sitting_Hours_Per_Day")));
        r.setOutdoorTimeHours(parseDouble(row.get("Outdoor_Time_Hours")));
        r.setSocialInteractionScore(parseDouble(row.get("Social_Interaction_Score")));
        r.setMeditationPractice(parseYesNo(row.get("Meditation_Practice")));
        r.setRestingHeartRate(parseInt(row.get("Resting_Heart_Rate")));
        r.setSystolicBp(parseInt(row.get("Systolic_BP")));
        r.setDiastolicBp(parseInt(row.get("Diastolic_BP")));
        r.setCholesterolLevel(parseDouble(row.get("Cholesterol_Level")));
        r.setBloodSugarLevel(parseDouble(row.get("Blood_Sugar_Level")));
        r.setEnergyLevelScore(parseDouble(row.get("Energy_Level_Score")));
        r.setFatigueLevelScore(parseDouble(row.get("Fatigue_Level_Score")));
        r.setImmuneHealthScore(parseDouble(row.get("Immune_Health_Score")));
        r.setMoodScore(parseDouble(row.get("Mood_Score")));
        r.setAnxietyScore(parseDouble(row.get("Anxiety_Score")));
        r.setDepressionRiskScore(parseDouble(row.get("Depression_Risk_Score")));
        r.setProductivityScore(parseDouble(row.get("Productivity_Score")));
        r.setFocusConcentrationScore(parseDouble(row.get("Focus_Concentration_Score")));
        r.setLifeSatisfactionScore(parseDouble(row.get("Life_Satisfaction_Score")));
        r.setObesityRisk(row.get("Obesity_Risk"));
        r.setHypertensionRisk(row.get("Hypertension_Risk"));
        r.setDiabetesRisk(row.get("Diabetes_Risk"));
        r.setCardiovascularRisk(row.get("Cardiovascular_Risk"));
        r.setSleepDisorderRisk(row.get("Sleep_Disorder_Risk"));
        r.setHealthScore(parseDouble(row.get("Health_Score")));
        r.setFitnessLevel(row.get("Fitness_Level"));
        r.setHealthyAgingScore(parseDouble(row.get("Healthy_Aging_Score")));
        r.setWellnessCategory(row.get("Wellness_Category"));
        r.setEarlyWaker(parseYesNo(row.get("Early_Waker")));
        return r;
    }

    public static Double parseDouble(String val) {
        if (val == null || val.isBlank()) return null;
        try { return Double.parseDouble(val.trim()); } catch (NumberFormatException e) { return null; }
    }

    public static Integer parseInt(String val) {
        if (val == null || val.isBlank()) return null;
        try { return Integer.parseInt(val.trim()); } catch (NumberFormatException e) { return null; }
    }

    public static Boolean parseYesNo(String val) {
        if (val == null || val.isBlank()) return null;
        return "Yes".equalsIgnoreCase(val.trim());
    }
}
