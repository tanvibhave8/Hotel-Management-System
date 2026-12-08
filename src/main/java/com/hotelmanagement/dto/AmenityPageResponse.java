
package com.hotelmanagement.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AmenityPageResponse {

    private long totalRecords;
    private int currentPage;
    private int pageSize;
    private int totalPages;
    private List<AmenityResponse> records;
}
