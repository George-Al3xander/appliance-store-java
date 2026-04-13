package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/manufacturers")
@RequiredArgsConstructor
public class ManufacturerController {
    private final ManufacturerService manufacturerService;
    private final PaginationHelper paginationHelper;

    @GetMapping
    public ModelAndView getManufacturers(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        Page<ManufacturerDto> manufacturers = manufacturerService.getAllManufacturers(pageable);

        return new ModelAndView(
                "manufacture/manufacturers",
                "manufacturers",
                manufacturers
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/add")
    public ModelAndView newManufacturers() {
        return new ModelAndView(
                "manufacture/newManufacturer",
                "manufacturerDto",
                new ManufacturerDto()
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/new")
    public ModelAndView addNewManufacturer(
            @Valid @ModelAttribute("manufacturerDto") ManufacturerDto manufacturerDto,
            BindingResult result
    ) {

        if (!result.hasErrors()) {
            manufacturerService.saveManufacturer(manufacturerDto);
            return new ModelAndView("redirect:/manufacturers");
        }

        return new ModelAndView("manufacture/newManufacturer");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/edit/{manufacturerId}")
    public ModelAndView editManufacturerPage(
            @PathVariable Long manufacturerId
    ) {
        ManufacturerDto manufacturerDto = manufacturerService.getManufacturerById(manufacturerId);

        return new ModelAndView(
                "manufacture/editManufacturer",
                "manufacturerDto",
                manufacturerDto
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/edit")
    public ModelAndView editManufacturer(
            @Valid @ModelAttribute("manufacturerDto") ManufacturerDto manufacturerDto,
            BindingResult result
    ) {
        if (!result.hasErrors()) {
            manufacturerService.updateManufacturer(manufacturerDto.getId(), manufacturerDto);
            return new ModelAndView("redirect:/manufacturers");
        }

        return new ModelAndView("manufacture/editManufacturer");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/delete/{id}")
    public ModelAndView deleteManufacturer(
            @PathVariable Long id,
            Pageable pageable
    ) {
        manufacturerService.deleteManufacturer(id);

        return new ModelAndView(
                "redirect:/manufacturers?page=" + (pageable.getPageNumber() + 1) +
                        "&size=" + pageable.getPageSize() +
                        "&sort=" + paginationHelper.formatSort(pageable.getSort())
        );
    }

    @ModelAttribute("manufacturerHeaders")
    public List<String> getManufacturerHeader() {
        return List.of("id", "name");
    }

}


