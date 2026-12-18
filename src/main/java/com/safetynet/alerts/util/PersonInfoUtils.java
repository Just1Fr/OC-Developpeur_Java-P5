package com.safetynet.alerts.util;

import com.safetynet.alerts.model.MedicalRecord;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

public final class PersonInfoUtils {
    public static Integer getAge(MedicalRecord medicalRecord) {
        return medicalRecord != null
                ? Period.between(medicalRecord.getBirthDate(), LocalDate.now()).getYears()
                : null;
    }

    public static List<String> getMedications(MedicalRecord medicalRecord) {
        return medicalRecord != null
                ? medicalRecord.getMedications()
                : null;
    }

    public static List<String> getAllergies(MedicalRecord medicalRecord) {
        return medicalRecord != null
                ? medicalRecord.getAllergies()
                : null;
    }
}
