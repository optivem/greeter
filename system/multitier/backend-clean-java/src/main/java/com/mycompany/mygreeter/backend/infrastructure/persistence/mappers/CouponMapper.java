package com.mycompany.mygreeter.backend.infrastructure.persistence.mappers;

import com.mycompany.mygreeter.backend.domain.entities.Coupon;
import com.mycompany.mygreeter.backend.domain.values.CouponCode;
import com.mycompany.mygreeter.backend.domain.values.Rate;
import com.mycompany.mygreeter.backend.domain.values.UsageQuota;
import com.mycompany.mygreeter.backend.domain.values.ValidityPeriod;
import com.mycompany.mygreeter.backend.infrastructure.persistence.entities.CouponJpaEntity;

public final class CouponMapper {

    private CouponMapper() {
    }

    public static Coupon toDomain(CouponJpaEntity entity) {
        return new Coupon(
                CouponCode.of(entity.getCode()),
                Rate.of(entity.getDiscountRate()),
                new ValidityPeriod(entity.getValidFrom(), entity.getValidTo()),
                UsageQuota.of(entity.getUsageLimit(), entity.getUsedCount()));
    }

    public static CouponJpaEntity toEntity(Coupon coupon) {
        var entity = new CouponJpaEntity();
        entity.setCode(coupon.getCode().value());
        entity.setDiscountRate(coupon.getDiscountRate().value());
        entity.setValidFrom(coupon.getValidity().validFrom());
        entity.setValidTo(coupon.getValidity().validTo());
        entity.setUsageLimit(coupon.getQuota().limit());
        entity.setUsedCount(coupon.getQuota().used());
        return entity;
    }
}
