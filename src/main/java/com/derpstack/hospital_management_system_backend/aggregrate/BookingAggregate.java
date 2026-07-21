package com.derpstack.hospital_management_system_backend.aggregrate;

public interface BookingAggregate {
    Double getGrossTotal();
    Double getDiscountAmount();
    Double getDiscountPercentage();
    Double getNetTotal();
    Double getReceivedAmount();
    Double getDueAmount();
}
