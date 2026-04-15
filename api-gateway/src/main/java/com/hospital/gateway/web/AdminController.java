package com.hospital.gateway.web;

import com.hospital.gateway.remote.ClinicalRemoteClient;
import com.hospital.gateway.remote.IamRemoteClient;
import com.hospital.gateway.remote.dto.DoctorRequest;
import com.hospital.gateway.remote.dto.UserRequest;
import com.hospital.gateway.remote.dto.UserResponse;
import com.hospital.gateway.security.CurrentUser;
import java.security.SecureRandom;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Slf4j
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private static final String PASSWORD_ALPHABET =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";

    private final ClinicalRemoteClient clinicalRemoteClient;
    private final IamRemoteClient iamRemoteClient;
    private final SecureRandom secureRandom = new SecureRandom();

    @GetMapping
    public String dashboard() {
        return "admin/dashboard";
    }

    @GetMapping("/doctors/new")
    public String newDoctorForm(Model model) {
        String token = CurrentUser.requireToken();
        model.addAttribute("hospitals", clinicalRemoteClient.hospitals(token));
        return "admin/doctor-new";
    }

    @PostMapping("/doctors")
    public String createDoctor(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam UUID hospitalId,
            @RequestParam String mobile,
            @RequestParam String specialization,
            @RequestParam(required = false) String description,
            Model model) {
        String adminToken = CurrentUser.requireToken();
        String password = randomPassword(14);
        try {
            UserRequest userRequest = new UserRequest();
            userRequest.setName(name);
            userRequest.setEmail(email);
            userRequest.setPassword(password);
            userRequest.setRoleId(2L);
            UserResponse created = iamRemoteClient.createUser(userRequest, adminToken);

            DoctorRequest doctorRequest = new DoctorRequest();
            doctorRequest.setHospitalId(hospitalId);
            doctorRequest.setIamUserId(created.getId());
            doctorRequest.setName(name);
            doctorRequest.setMobile(mobile);
            doctorRequest.setEmail(email);
            doctorRequest.setUsername(email);
            doctorRequest.setSpecialization(specialization);
            doctorRequest.setDescription(description);
            clinicalRemoteClient.createDoctor(doctorRequest, adminToken);

            log.warn("Temporary password for doctor {} ({}): {}", name, email, password);
            model.addAttribute("message", "Doctor account created. Password was printed to server logs.");
            model.addAttribute("doctorEmail", email);
            return "admin/doctor-created";
        } catch (Exception ex) {
            log.error("Failed to create doctor: {}", ex.getMessage());
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("hospitals", clinicalRemoteClient.hospitals(adminToken));
            return "admin/doctor-new";
        }
    }

    private String randomPassword(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(PASSWORD_ALPHABET.charAt(secureRandom.nextInt(PASSWORD_ALPHABET.length())));
        }
        return sb.toString();
    }
}
