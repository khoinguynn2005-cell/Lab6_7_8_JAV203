package com.poly.lab6.dto;

// Projection cho bao cao theo workshop: ten ham get... phai trung voi ten sau AS trong truy van
public interface WorkshopReport {

    Integer getId();

    String getTitle();

    String getTopic();

    Long getTotalRegistrations();

    Long getPaidCount();

    Long getUnpaidCount();

    Double getRevenue();
}
