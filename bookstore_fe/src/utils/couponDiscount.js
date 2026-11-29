export const calculateCouponDiscount = (
    coupon,
    currentSubtotal,
    rawShipping = 30000,
    now = new Date(),
) => {
    if (!coupon) return 0;
    if (currentSubtotal < coupon.minOrderValue) return 0;

    const isExpired = new Date(coupon.endDate) < now;
    const isLimitReached = coupon.usedCount >= coupon.usageLimit;
    if (coupon.status !== "ACTIVE" || isExpired || isLimitReached) return 0;

    if (coupon.discountType === "PERCENT") {
        let disc = (currentSubtotal * coupon.discountValue) / 100;
        if (coupon.maxDiscountAmount && disc > coupon.maxDiscountAmount) {
            disc = coupon.maxDiscountAmount;
        }
        return disc;
    }
    if (coupon.discountType === "FREESHIP") {
        const val = coupon.discountValue || rawShipping;
        let disc = Math.min(rawShipping, val);
        if (coupon.maxDiscountAmount && disc > coupon.maxDiscountAmount) {
            disc = coupon.maxDiscountAmount;
        }
        return disc;
    }
    return coupon.discountValue;
};

export const sortCouponsByBestDiscount = (
    coupons,
    currentSubtotal,
    rawShipping = 30000,
    now = new Date(),
) => {
    if (!Array.isArray(coupons) || coupons.length === 0) return [];
    return [...coupons].sort((a, b) => {
        const discB = calculateCouponDiscount(b, currentSubtotal, rawShipping, now);
        const discA = calculateCouponDiscount(a, currentSubtotal, rawShipping, now);
        if (discB !== discA) return discB - discA;

        const valB = Number(b?.discountValue) || 0;
        const valA = Number(a?.discountValue) || 0;
        return valB - valA;
    });
};

export const findBestCoupon = (
    coupons,
    currentSubtotal,
    rawShipping = 30000,
    now = new Date(),
) => {
    const sorted = sortCouponsByBestDiscount(
        coupons,
        currentSubtotal,
        rawShipping,
        now,
    );
    if (sorted.length === 0) return null;
    const top = sorted[0];
    return calculateCouponDiscount(top, currentSubtotal, rawShipping, now) > 0
        ? top
        : null;
};

export const resolveEffectiveCouponCode = ({
    coupons,
    subtotal,
    rawShipping = 30000,
    manualSelection = null,
    contextKey = "",
    now = new Date(),
}) => {
    if (manualSelection && manualSelection.contextKey === contextKey) {
        if (manualSelection.code === "") {
            return "";
        }
        if (manualSelection.code && Array.isArray(coupons)) {
            const matched = coupons.find((c) => c?.code === manualSelection.code);
            if (
                matched &&
                calculateCouponDiscount(matched, subtotal, rawShipping, now) > 0
            ) {
                return matched.code;
            }
        }
    }

    const best = findBestCoupon(coupons, subtotal, rawShipping, now);
    return best?.code || "";
};
