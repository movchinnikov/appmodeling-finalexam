package com.hospital.gateway.web;

import com.hospital.gateway.remote.dto.AppointmentResponse;
import com.hospital.gateway.remote.dto.DoctorResponse;
import com.hospital.gateway.remote.dto.PatientResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Fills doctor/patient display names from lists already loaded for booking (covers clinical HTTP gaps). */
public final class AppointmentViewHelper {

    private AppointmentViewHelper() {}

    public static void enrichForPatientPortal(
            List<AppointmentResponse> appointments,
            List<DoctorResponse> doctors,
            PatientResponse me) {
        if (appointments == null || appointments.isEmpty()) {
            return;
        }
        Map<UUID, String> doctorNames = doctorNameById(doctors);
        String patientLabel = patientDisplay(me);
        for (AppointmentResponse a : appointments) {
            if (isBlank(a.getDoctorName())) {
                String n = doctorNames.get(a.getDoctorId());
                if (!isBlank(n)) {
                    a.setDoctorName(n);
                }
            }
            if (patientLabel != null) {
                a.setPatientName(patientLabel);
            }
        }
    }

    public static void enrichForDoctorPortal(
            List<AppointmentResponse> appointments,
            List<PatientResponse> patients,
            List<DoctorResponse> doctors) {
        if (appointments == null || appointments.isEmpty()) {
            return;
        }
        Map<UUID, String> patientNames = patientNameById(patients);
        Map<UUID, String> doctorNames = doctorNameById(doctors);
        for (AppointmentResponse a : appointments) {
            if (isBlank(a.getPatientName())) {
                String pn = patientNames.get(a.getPatientId());
                if (!isBlank(pn)) {
                    a.setPatientName(pn);
                }
            }
            if (isBlank(a.getDoctorName())) {
                String dn = doctorNames.get(a.getDoctorId());
                if (!isBlank(dn)) {
                    a.setDoctorName(dn);
                }
            }
        }
    }

    private static Map<UUID, String> doctorNameById(List<DoctorResponse> doctors) {
        if (doctors == null) {
            return Map.of();
        }
        Map<UUID, String> m = new HashMap<>();
        for (DoctorResponse d : doctors) {
            if (d.getId() != null && !isBlank(d.getName())) {
                m.put(d.getId(), d.getName());
            }
        }
        return m;
    }

    private static Map<UUID, String> patientNameById(List<PatientResponse> patients) {
        if (patients == null) {
            return Map.of();
        }
        Map<UUID, String> m = new HashMap<>();
        for (PatientResponse p : patients) {
            if (p.getId() == null) {
                continue;
            }
            String label = firstNonBlank(p.getName(), p.getEmail(), p.getUsername(), p.getMobile());
            if (!isBlank(label)) {
                m.put(p.getId(), label);
            }
        }
        return m;
    }

    private static String patientDisplay(PatientResponse me) {
        if (me == null) {
            return null;
        }
        return firstNonBlank(me.getName(), me.getEmail(), me.getUsername(), me.getMobile(), "Patient");
    }

    private static String firstNonBlank(String... parts) {
        for (String p : parts) {
            if (p != null && !p.isBlank()) {
                return p;
            }
        }
        return null;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
