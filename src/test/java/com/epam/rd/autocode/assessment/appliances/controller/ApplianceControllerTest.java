package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.util.PaginationHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplianceControllerTest {

    @Mock
    private ApplianceService applianceService;

    @Mock
    private ManufacturerMapper manufacturerMapper;

    @Mock
    private ManufacturerRepository manufacturerRepository;

    @Mock
    private PaginationHelper paginationHelper;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private ApplianceController applianceController;

    private ApplianceDto applianceDto;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        applianceDto = new ApplianceDto();
        applianceDto.setId(1L);
        applianceDto.setName("Washing Machine");

        pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"));
    }

    @Test
    void getAppliances_returnsIndexViewName() {
        Page<ApplianceDto> page = new PageImpl<>(List.of(applianceDto), pageable, 1);
        when(applianceService.getAllAppliances(pageable)).thenReturn(page);

        ModelAndView mav = applianceController.getAppliances(pageable);

        assertThat(mav.getViewName()).isEqualTo("index");
    }

    @Test
    void getAppliances_returnsAppliancesInModel() {
        Page<ApplianceDto> page = new PageImpl<>(List.of(applianceDto), pageable, 1);
        when(applianceService.getAllAppliances(pageable)).thenReturn(page);

        ModelAndView mav = applianceController.getAppliances(pageable);

        assertThat(mav.getModel()).containsKey("appliances");
        assertThat(mav.getModel().get("appliances")).isEqualTo(page);
    }

    @Test
    void getAppliances_delegatesToService() {
        when(applianceService.getAllAppliances(pageable)).thenReturn(new PageImpl<>(List.of()));

        applianceController.getAppliances(pageable);

        verify(applianceService).getAllAppliances(pageable);
    }

    @Test
    void getAppliances_withEmptyPage_returnsEmptyContent() {
        Page<ApplianceDto> emptyPage = new PageImpl<>(List.of());
        when(applianceService.getAllAppliances(pageable)).thenReturn(emptyPage);

        ModelAndView mav = applianceController.getAppliances(pageable);

        Page<?> result = (Page<?>) mav.getModel().get("appliances");
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void newAppliances_returnsCorrectViewName() {
        ModelAndView mav = applianceController.newAppliances();

        assertThat(mav.getViewName()).isEqualTo("appliance/newAppliance");
    }

    @Test
    void newAppliances_returnsEmptyDtoInModel() {
        ModelAndView mav = applianceController.newAppliances();

        assertThat(mav.getModel()).containsKey("applianceDto");
        assertThat(mav.getModel().get("applianceDto")).isInstanceOf(ApplianceDto.class);
    }

    @Test
    void newAppliances_doesNotInteractWithService() {
        applianceController.newAppliances();

        verifyNoInteractions(applianceService);
    }

    @Test
    void addNewAppliance_withNoErrors_savesAndRedirects() {
        when(bindingResult.hasErrors()).thenReturn(false);

        ModelAndView mav = applianceController.addNewAppliance(applianceDto, bindingResult);

        verify(applianceService).saveAppliance(applianceDto);
        assertThat(mav.getViewName()).isEqualTo("redirect:/");
    }

    @Test
    void addNewAppliance_withErrors_returnsFormView() {
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView mav = applianceController.addNewAppliance(applianceDto, bindingResult);

        assertThat(mav.getViewName()).isEqualTo("appliance/newAppliance");
    }

    @Test
    void addNewAppliance_withErrors_doesNotCallService() {
        when(bindingResult.hasErrors()).thenReturn(true);

        applianceController.addNewAppliance(applianceDto, bindingResult);

        verify(applianceService, never()).saveAppliance(any());
    }

    @Test
    void addNewAppliance_withNoErrors_passesCorrectDtoToService() {
        when(bindingResult.hasErrors()).thenReturn(false);

        applianceController.addNewAppliance(applianceDto, bindingResult);

        verify(applianceService).saveAppliance(applianceDto);
    }

    @Test
    void editAppliancePage_returnsCorrectViewName() {
        when(applianceService.getApplianceById(1L)).thenReturn(applianceDto);

        ModelAndView mav = applianceController.editAppliancePage(1L);

        assertThat(mav.getViewName()).isEqualTo("appliance/editAppliance");
    }

    @Test
    void editAppliancePage_returnsDtoInModel() {
        when(applianceService.getApplianceById(1L)).thenReturn(applianceDto);

        ModelAndView mav = applianceController.editAppliancePage(1L);

        assertThat(mav.getModel().get("applianceDto")).isEqualTo(applianceDto);
    }

    @Test
    void editAppliancePage_delegatesToService() {
        when(applianceService.getApplianceById(1L)).thenReturn(applianceDto);

        applianceController.editAppliancePage(1L);

        verify(applianceService).getApplianceById(1L);
    }

    @Test
    void editAppliancePage_withDifferentId_callsServiceWithThatId() {
        ApplianceDto other = new ApplianceDto();
        other.setId(77L);
        when(applianceService.getApplianceById(77L)).thenReturn(other);

        ModelAndView mav = applianceController.editAppliancePage(77L);

        verify(applianceService).getApplianceById(77L);
        assertThat(mav.getModel().get("applianceDto")).isEqualTo(other);
    }

    @Test
    void editAppliance_withNoErrors_updatesAndRedirects() {
        when(bindingResult.hasErrors()).thenReturn(false);

        ModelAndView mav = applianceController.editAppliance(applianceDto, bindingResult);

        verify(applianceService).updateAppliance(applianceDto.getId(), applianceDto);
        assertThat(mav.getViewName()).isEqualTo("redirect:/");
    }

    @Test
    void editAppliance_withErrors_returnsFormView() {
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView mav = applianceController.editAppliance(applianceDto, bindingResult);

        assertThat(mav.getViewName()).isEqualTo("appliance/editAppliance");
    }

    @Test
    void editAppliance_withErrors_doesNotCallService() {
        when(bindingResult.hasErrors()).thenReturn(true);

        applianceController.editAppliance(applianceDto, bindingResult);

        verify(applianceService, never()).updateAppliance(anyLong(), any());
    }

    @Test
    void editAppliance_withNoErrors_usesIdFromDto() {
        when(bindingResult.hasErrors()).thenReturn(false);
        applianceDto.setId(55L);

        applianceController.editAppliance(applianceDto, bindingResult);

        verify(applianceService).updateAppliance(eq(55L), eq(applianceDto));
    }

    @Test
    void deleteAppliance_deletesAndRedirectsWithPaginationParams() {
        Sort sort = Sort.by(Sort.Direction.ASC, "id");
        Pageable pageableWithSort = PageRequest.of(2, 10, sort);
        when(paginationHelper.formatSort(sort)).thenReturn("id,asc");

        ModelAndView mav = applianceController.deleteAppliance(5L, pageableWithSort);

        verify(applianceService).deleteAppliance(5L);
        assertThat(mav.getViewName()).isEqualTo("redirect:/?page=3&size=10&sort=id,asc");
    }

    @Test
    void deleteAppliance_delegatesDeletionToService() {
        when(paginationHelper.formatSort(any())).thenReturn("id,asc");

        applianceController.deleteAppliance(9L, pageable);

        verify(applianceService).deleteAppliance(9L);
    }

    @Test
    void deleteAppliance_pageNumberIsIncrementedByOne() {
        Pageable zeroBasedPage = PageRequest.of(0, 5, Sort.by("id"));
        when(paginationHelper.formatSort(any())).thenReturn("id,asc");

        ModelAndView mav = applianceController.deleteAppliance(1L, zeroBasedPage);

        assertThat(mav.getViewName()).contains("page=1");
    }

    @Test
    void deleteAppliance_redirectContainsCorrectSize() {
        Pageable customSize = PageRequest.of(1, 50, Sort.by("name"));
        when(paginationHelper.formatSort(any())).thenReturn("name,asc");

        ModelAndView mav = applianceController.deleteAppliance(3L, customSize);

        assertThat(mav.getViewName()).contains("size=50");
    }

    @Test
    void deleteAppliance_redirectContainsSortFromHelper() {
        Pageable sortedPage = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "name"));
        when(paginationHelper.formatSort(sortedPage.getSort())).thenReturn("name,desc");

        ModelAndView mav = applianceController.deleteAppliance(2L, sortedPage);

        assertThat(mav.getViewName()).contains("sort=name,desc");
    }

    @Test
    void manufacturers_returnsAllMappedDtos() {
        Manufacturer entity1 = new Manufacturer();
        Manufacturer entity2 = new Manufacturer();
        ManufacturerDto dto1 = new ManufacturerDto();
        ManufacturerDto dto2 = new ManufacturerDto();

        when(manufacturerRepository.findAll()).thenReturn(List.of(entity1, entity2));
        when(manufacturerMapper.toDto(entity1)).thenReturn(dto1);
        when(manufacturerMapper.toDto(entity2)).thenReturn(dto2);

        List<ManufacturerDto> result = applianceController.manufacturers();

        assertThat(result).containsExactly(dto1, dto2);
    }

    @Test
    void manufacturers_delegatesToRepositoryAndMapper() {
        Manufacturer entity = new Manufacturer();
        ManufacturerDto dto = new ManufacturerDto();
        when(manufacturerRepository.findAll()).thenReturn(List.of(entity));
        when(manufacturerMapper.toDto(entity)).thenReturn(dto);

        applianceController.manufacturers();

        verify(manufacturerRepository).findAll();
        verify(manufacturerMapper).toDto(entity);
    }

    @Test
    void manufacturers_withEmptyRepository_returnsEmptyList() {
        when(manufacturerRepository.findAll()).thenReturn(List.of());

        List<ManufacturerDto> result = applianceController.manufacturers();

        assertThat(result).isEmpty();
        verifyNoInteractions(manufacturerMapper);
    }

    @Test
    void categories_returnsBigAndSmall() {
        List<Category> result = applianceController.categories();

        assertThat(result).containsExactly(Category.BIG, Category.SMALL);
    }

    @Test
    void categories_returnsListOfSizeTwo() {
        List<Category> result = applianceController.categories();

        assertThat(result).hasSize(2);
    }

    @Test
    void powerTypes_returnsAllThreeTypes() {
        List<PowerType> result = applianceController.powerTypes();

        assertThat(result).containsExactly(PowerType.ACCUMULATOR, PowerType.AC110, PowerType.AC220);
    }

    @Test
    void powerTypes_returnsListOfSizeThree() {
        List<PowerType> result = applianceController.powerTypes();

        assertThat(result).hasSize(3);
    }

    @Test
    void applianceHeaders_returnsAllTenHeaders() {
        List<String> headers = applianceController.applianceHeaders();

        assertThat(headers).containsExactly(
                "id", "name", "category", "model", "manufacturer",
                "powerType", "characteristic", "description", "power", "price"
        );
    }

    @Test
    void applianceHeaders_returnsListOfSizeTen() {
        List<String> headers = applianceController.applianceHeaders();

        assertThat(headers).hasSize(10);
    }

    @Test
    void applianceHeaders_doesNotInteractWithAnyDependency() {
        applianceController.applianceHeaders();

        verifyNoInteractions(applianceService, manufacturerRepository, manufacturerMapper, paginationHelper);
    }

    @Test
    void categories_doesNotInteractWithAnyDependency() {
        applianceController.categories();

        verifyNoInteractions(applianceService, manufacturerRepository, manufacturerMapper, paginationHelper);
    }

    @Test
    void powerTypes_doesNotInteractWithAnyDependency() {
        applianceController.powerTypes();

        verifyNoInteractions(applianceService, manufacturerRepository, manufacturerMapper, paginationHelper);
    }
}