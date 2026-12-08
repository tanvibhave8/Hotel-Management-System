
package com.hotelmanagement.dto;

import java.util.List;

public class AmenityPageResponse {

    private long totalRecords;
    private int currentPage;
    private int pageSize;
    private int totalPages;
    private List<AmenityResponse> records;

    public AmenityPageResponse() {
    }

    public AmenityPageResponse(
            long totalRecords,
            int currentPage,
            int pageSize,
            int totalPages,
            List<AmenityResponse> records) {

        this.totalRecords = totalRecords;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalPages = totalPages;
        this.records = records;
    }

    public long getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(long totalRecords) {
        this.totalRecords = totalRecords;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public List<AmenityResponse> getRecords() {
        return records;
    }

    public void setRecords(List<AmenityResponse> records) {
        this.records = records;
    }
}
