package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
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
class ManufacturerControllerTest {

    @Mock
    private ManufacturerService manufacturerService;

    @Mock
    private PaginationHelper paginationHelper;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private ManufacturerController manufacturerController;

    private ManufacturerDto manufacturerDto;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        manufacturerDto = new ManufacturerDto();
        manufacturerDto.setId(1L);
        manufacturerDto.setName("Bosch");

        pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"));
    }

    @Test
    void getManufacturers_returnsCorrectViewName() {
        Page<ManufacturerDto> page = new PageImpl<>(List.of(manufacturerDto), pageable, 1);
        when(manufacturerService.getAllManufacturers(pageable)).thenReturn(page);

        ModelAndView mav = manufacturerController.getManufacturers(pageable);

        assertThat(mav.getViewName()).isEqualTo("manufacture/manufacturers");
    }

    @Test
    void getManufacturers_returnsManufacturersInModel() {
        Page<ManufacturerDto> page = new PageImpl<>(List.of(manufacturerDto), pageable, 1);
        when(manufacturerService.getAllManufacturers(pageable)).thenReturn(page);

        ModelAndView mav = manufacturerController.getManufacturers(pageable);

        assertThat(mav.getModel()).containsKey("manufacturers");
        assertThat(mav.getModel().get("manufacturers")).isEqualTo(page);
    }

    @Test
    void getManufacturers_delegatesToService() {
        Page<ManufacturerDto> page = new PageImpl<>(List.of());
        when(manufacturerService.getAllManufacturers(pageable)).thenReturn(page);

        manufacturerController.getManufacturers(pageable);

        verify(manufacturerService).getAllManufacturers(pageable);
    }

    @Test
    void getManufacturers_withEmptyPage_returnsEmptyModel() {
        Page<ManufacturerDto> emptyPage = new PageImpl<>(List.of());
        when(manufacturerService.getAllManufacturers(pageable)).thenReturn(emptyPage);

        ModelAndView mav = manufacturerController.getManufacturers(pageable);

        Page<?> result = (Page<?>) mav.getModel().get("manufacturers");
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void newManufacturers_returnsCorrectViewName() {
        ModelAndView mav = manufacturerController.newManufacturers();

        assertThat(mav.getViewName()).isEqualTo("manufacture/newManufacturer");
    }

    @Test
    void newManufacturers_returnsEmptyDtoInModel() {
        ModelAndView mav = manufacturerController.newManufacturers();

        assertThat(mav.getModel()).containsKey("manufacturerDto");
        assertThat(mav.getModel().get("manufacturerDto")).isInstanceOf(ManufacturerDto.class);
    }

    @Test
    void newManufacturers_doesNotInteractWithService() {
        manufacturerController.newManufacturers();

        verifyNoInteractions(manufacturerService);
    }

    @Test
    void addNewManufacturer_withNoErrors_savesAndRedirects() {
        when(bindingResult.hasErrors()).thenReturn(false);

        ModelAndView mav = manufacturerController.addNewManufacturer(manufacturerDto, bindingResult);

        verify(manufacturerService).saveManufacturer(manufacturerDto);
        assertThat(mav.getViewName()).isEqualTo("redirect:/manufacturers");
    }

    @Test
    void addNewManufacturer_withErrors_returnsFormView() {
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView mav = manufacturerController.addNewManufacturer(manufacturerDto, bindingResult);

        assertThat(mav.getViewName()).isEqualTo("manufacture/newManufacturer");
    }

    @Test
    void addNewManufacturer_withErrors_doesNotCallService() {
        when(bindingResult.hasErrors()).thenReturn(true);

        manufacturerController.addNewManufacturer(manufacturerDto, bindingResult);

        verify(manufacturerService, never()).saveManufacturer(any());
    }

    @Test
    void addNewManufacturer_withNoErrors_passesCorrectDtoToService() {
        when(bindingResult.hasErrors()).thenReturn(false);

        manufacturerController.addNewManufacturer(manufacturerDto, bindingResult);

        verify(manufacturerService).saveManufacturer(manufacturerDto);
    }

    @Test
    void editManufacturerPage_returnsCorrectViewName() {
        when(manufacturerService.getManufacturerById(1L)).thenReturn(manufacturerDto);

        ModelAndView mav = manufacturerController.editManufacturerPage(1L);

        assertThat(mav.getViewName()).isEqualTo("manufacture/editManufacturer");
    }

    @Test
    void editManufacturerPage_returnsDtoInModel() {
        when(manufacturerService.getManufacturerById(1L)).thenReturn(manufacturerDto);

        ModelAndView mav = manufacturerController.editManufacturerPage(1L);

        assertThat(mav.getModel().get("manufacturerDto")).isEqualTo(manufacturerDto);
    }

    @Test
    void editManufacturerPage_delegatesToService() {
        when(manufacturerService.getManufacturerById(1L)).thenReturn(manufacturerDto);

        manufacturerController.editManufacturerPage(1L);

        verify(manufacturerService).getManufacturerById(1L);
    }

    @Test
    void editManufacturerPage_withDifferentId_callsServiceWithThatId() {
        ManufacturerDto other = new ManufacturerDto();
        other.setId(99L);
        when(manufacturerService.getManufacturerById(99L)).thenReturn(other);

        ModelAndView mav = manufacturerController.editManufacturerPage(99L);

        verify(manufacturerService).getManufacturerById(99L);
        assertThat(mav.getModel().get("manufacturerDto")).isEqualTo(other);
    }

    @Test
    void editManufacturer_withNoErrors_updatesAndRedirects() {
        when(bindingResult.hasErrors()).thenReturn(false);

        ModelAndView mav = manufacturerController.editManufacturer(manufacturerDto, bindingResult);

        verify(manufacturerService).updateManufacturer(manufacturerDto.getId(), manufacturerDto);
        assertThat(mav.getViewName()).isEqualTo("redirect:/manufacturers");
    }

    @Test
    void editManufacturer_withErrors_returnsFormView() {
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView mav = manufacturerController.editManufacturer(manufacturerDto, bindingResult);

        assertThat(mav.getViewName()).isEqualTo("manufacture/editManufacturer");
    }

    @Test
    void editManufacturer_withErrors_doesNotCallService() {
        when(bindingResult.hasErrors()).thenReturn(true);

        manufacturerController.editManufacturer(manufacturerDto, bindingResult);

        verify(manufacturerService, never()).updateManufacturer(anyLong(), any());
    }

    @Test
    void editManufacturer_withNoErrors_usesIdFromDto() {
        when(bindingResult.hasErrors()).thenReturn(false);
        manufacturerDto.setId(42L);

        manufacturerController.editManufacturer(manufacturerDto, bindingResult);

        verify(manufacturerService).updateManufacturer(eq(42L), eq(manufacturerDto));
    }

    @Test
    void deleteManufacturer_deletesAndRedirectsWithPaginationParams() {
        Sort sort = Sort.by(Sort.Direction.ASC, "id");
        Pageable pageableWithSort = PageRequest.of(2, 10, sort);
        when(paginationHelper.formatSort(sort)).thenReturn("id,asc");

        ModelAndView mav = manufacturerController.deleteManufacturer(5L, pageableWithSort);

        verify(manufacturerService).deleteManufacturer(5L);
        assertThat(mav.getViewName()).isEqualTo("redirect:/manufacturers?page=3&size=10&sort=id,asc");
    }

    @Test
    void deleteManufacturer_delegatesDeletionToService() {
        when(paginationHelper.formatSort(any())).thenReturn("id,asc");

        manufacturerController.deleteManufacturer(7L, pageable);

        verify(manufacturerService).deleteManufacturer(7L);
    }

    @Test
    void deleteManufacturer_pageNumberIsIncrementedByOne() {
        Pageable zeroBasedPage = PageRequest.of(0, 5, Sort.by("id"));
        when(paginationHelper.formatSort(any())).thenReturn("id,asc");

        ModelAndView mav = manufacturerController.deleteManufacturer(1L, zeroBasedPage);

        assertThat(mav.getViewName()).contains("page=1");
    }

    @Test
    void deleteManufacturer_redirectContainsCorrectSize() {
        Pageable customSize = PageRequest.of(1, 50, Sort.by("name"));
        when(paginationHelper.formatSort(any())).thenReturn("name,asc");

        ModelAndView mav = manufacturerController.deleteManufacturer(3L, customSize);

        assertThat(mav.getViewName()).contains("size=50");
    }

    @Test
    void deleteManufacturer_redirectContainsSortFromHelper() {
        Pageable sortedPage = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "name"));
        when(paginationHelper.formatSort(sortedPage.getSort())).thenReturn("name,desc");

        ModelAndView mav = manufacturerController.deleteManufacturer(2L, sortedPage);

        assertThat(mav.getViewName()).contains("sort=name,desc");
    }

    @Test
    void getManufacturerHeader_returnsIdAndName() {
        List<String> headers = manufacturerController.getManufacturerHeader();

        assertThat(headers).containsExactly("id", "name");
    }

    @Test
    void getManufacturerHeader_returnsListOfSizeTwo() {
        List<String> headers = manufacturerController.getManufacturerHeader();

        assertThat(headers).hasSize(2);
    }

    @Test
    void getManufacturerHeader_doesNotInteractWithAnyDependency() {
        manufacturerController.getManufacturerHeader();

        verifyNoInteractions(manufacturerService, paginationHelper);
    }
}