package com.ilicitan_airlines.backend.payment.mapper;

import com.ilicitan_airlines.backend.payment.dto.user.response.RefundResponse;
import com.ilicitan_airlines.backend.payment.entity.PaymentRefund;

public final class RefundMapper {
    private RefundMapper() {}

    public static RefundResponse toResponse(PaymentRefund refund) {
        return new RefundResponse(refund.getId(), refund.getAmount(), refund.getStatus());
    }
}
