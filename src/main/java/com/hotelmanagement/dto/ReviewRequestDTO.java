package com.hotelmanagement.dto;


import java.time.LocalDate;

public class ReviewRequestDTO {
    private Integer rating;
    private String comment;
    private LocalDate reviewDate;

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDate getReviewDate() { return reviewDate; }
    public void setReviewDate(LocalDate reviewDate) { this.reviewDate = reviewDate; }
}