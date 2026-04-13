package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.util.PaginationHelper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ApplianceController {
    private final ApplianceService applianceService;
    private final ManufacturerMapper manufacturerMapper;
    private final ManufacturerRepository manufacturerRepository;
    private final PaginationHelper paginationHelper;

    @GetMapping("/")
    public ModelAndView getAppliances(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        Page<ApplianceDto> appliances = applianceService.getAllAppliances(pageable);

        return new ModelAndView(
                "index",
                "appliances",
                appliances
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/appliances/add")
    public ModelAndView newAppliances() {
        return new ModelAndView(
                "appliance/newAppliance",
                "applianceDto",
                new ApplianceDto()
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/appliances/new")
    public ModelAndView addNewAppliance(
            @Valid @ModelAttribute("applianceDto") ApplianceDto applianceDto,
            BindingResult result
    ) {

        if (!result.hasErrors()) {
            applianceService.saveAppliance(applianceDto);
            return new ModelAndView("redirect:/");
        }

        return new ModelAndView("appliance/newAppliance");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/appliances/edit/{applianceId}")
    public ModelAndView editAppliancePage(
            @PathVariable Long applianceId
    ) {
        ApplianceDto applianceDto = applianceService.getApplianceById(applianceId);

        return new ModelAndView(
                "appliance/editAppliance",
                "applianceDto",
                applianceDto
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/appliances/edit")
    public ModelAndView editAppliance(
            @Valid @ModelAttribute("applianceDto") ApplianceDto applianceDto,
            BindingResult result
    ) {
        if (!result.hasErrors()) {
            applianceService.updateAppliance(applianceDto.getId(), applianceDto);
            return new ModelAndView("redirect:/");
        }

        return new ModelAndView("appliance/editAppliance");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/appliances/delete/{id}")
    public ModelAndView deleteAppliance(
            @PathVariable Long id,
            Pageable pageable
    ) {
        applianceService.deleteAppliance(id);

        return new ModelAndView(
                "redirect:/?page=" + (pageable.getPageNumber() + 1) +
                        "&size=" + pageable.getPageSize() +
                        "&sort=" + paginationHelper.formatSort(pageable.getSort())
        );
    }

    @ModelAttribute("manufacturers")
    public List<ManufacturerDto> manufacturers() {
        return manufacturerRepository.findAll()
                .stream()
                .map(manufacturerMapper::toDto)
                .toList();
    }

    @ModelAttribute("categories")
    public List<Category> categories() {
        return List.of(Category.BIG, Category.SMALL);
    }

    @ModelAttribute("powerTypes")
    public List<PowerType> powerTypes() {
        return List.of(PowerType.ACCUMULATOR, PowerType.AC110, PowerType.AC220);
    }

    @ModelAttribute("applianceHeaders")
    public List<String> applianceHeaders() {
        return List.of(
                "id",
                "name",
                "category",
                "model",
                "manufacturer",
                "powerType",
                "characteristic",
                "description",
                "power",
                "price"
        );
    }
}

