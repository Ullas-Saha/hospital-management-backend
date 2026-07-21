package com.derpstack.hospital_management_system_backend.aggregrate;

public interface DoctorWiseTestBookingSummaryAggregate {
    Integer getDoctorId();
    void setDoctorId(Integer doctorId);
    String getName();
    void setName(String name);
    String getPhone();
    void setPhone(String phone);
    Double getGrossTotal();
    void setGrossTotal(Double grossTotal);
    Double getDiscount();
    void setDiscount(Double discount);
    Double getNetBill();
    void setNetBill(Double netBill);
    Double getDue();
    void setDue(Double due);
}