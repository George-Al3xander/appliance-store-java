package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.appliance.GetApplianceResponseDto;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@Controller
public class ApplianceController {
    private final ApplianceService applianceService;

    public ApplianceController(ApplianceService applianceService) {
        this.applianceService = applianceService;
    }

    @GetMapping("/")
    public ModelAndView getAppliances(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        Page<GetApplianceResponseDto> appliances = applianceService.getAllAppliances(pageable);
        return new ModelAndView(
                "index",
                "appliances",
                appliances
        );
    }

    @GetMapping("/appliances")
    public RedirectView redirectToIndex() {
        return new RedirectView("/");
    }


    @GetMapping("/appliances/add")
    public String newAppliances() {
        return "appliance/newAppliance";
    }
}

