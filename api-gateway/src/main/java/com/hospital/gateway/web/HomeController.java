package com.hospital.gateway.web;

import com.hospital.gateway.remote.ClinicalRemoteClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ClinicalRemoteClient clinicalRemoteClient;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("doctors", clinicalRemoteClient.publicDoctors());
        return "index";
    }
}
