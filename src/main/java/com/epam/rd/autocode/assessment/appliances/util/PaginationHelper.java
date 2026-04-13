package com.epam.rd.autocode.assessment.appliances.util;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component("paginationHelper")
public class PaginationHelper {

    public String formatSort(Sort sort) {
        if (sort == null || sort.isEmpty()) {
            return "";
        }
        return sort.stream()
                .map(
                        order -> order.getProperty() + "," + order.getDirection())
                .collect(Collectors.joining(","));
    }

    public List<Integer> pageNumbers(Page<?> page) {
        List<Integer> pageNumbers = new ArrayList<>();
        for (int i = 1; i <= page.getTotalPages(); i++) {
            pageNumbers.add(i);
        }

        return pageNumbers;
    }

    public boolean isActivePage(int currentPage, int buttonPage) {
        return currentPage == buttonPage - 1;
    }

    public String applyActiveStyles(int currentPage, int buttonPage) {
        return isActivePage(currentPage, buttonPage) ? "disabled" : "";

    }

    public String toggleSort(Sort currentSort, String newProperty) {
        if (newProperty == null || newProperty.isEmpty()) {
            return "";
        }

        if (currentSort == null || currentSort.isEmpty()) {
            return newProperty + ",ASC";
        }

        Sort.Order currentOrder = currentSort.iterator().next();

        if (currentOrder.getProperty().equals(newProperty)) {
            Sort.Direction newDirection = currentOrder.getDirection() == Sort.Direction.ASC
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            return newProperty + "," + newDirection;
        } else {
            return newProperty + ",ASC";
        }
    }
}