/**
 * Utility functions for real admin-configured product discounts and original pricing.
 * Product `price` is the original price; active Flash Sale promotions subtract from it.
 */

const parsePromotionTimestampMs = (dateValue) => {
    if (!dateValue) return Number.NaN;
    if (dateValue instanceof Date) return dateValue.getTime();
    const raw = String(dateValue).trim();
    if (!raw) return Number.NaN;
    // Backend LocalDateTime values omit timezone offsets and represent Asia/Ho_Chi_Minh (+07:00).
    const hasOffset = /(?:Z|[+-]\d{2}:\d{2})$/i.test(raw);
    return new Date(hasOffset ? raw : `${raw}+07:00`).getTime();
};

export const getEffectivePromotionStatus = (promo, now = new Date()) => {
    if (!promo) return "";
    if (promo.status === "INACTIVE") return "INACTIVE";
    const currentMs = now instanceof Date ? now.getTime() : new Date(now).getTime();
    if (promo.endDate) {
        const endMs = parsePromotionTimestampMs(promo.endDate);
        if (!Number.isNaN(endMs) && endMs <= currentMs) {
            return "EXPIRED";
        }
    }
    if (promo.status === "PENDING" && promo.startDate) {
        const startMs = parsePromotionTimestampMs(promo.startDate);
        if (!Number.isNaN(startMs) && startMs <= currentMs) {
            return "ACTIVE";
        }
    }
    return promo.status || "";
};

export const calculatePromoUnitDiscount = (product, promo) => {
    const originalPrice = Number(product?.price) || 0;
    const discountValue = Number(promo?.discountValue) || 0;
    if (originalPrice <= 0 || discountValue <= 0) return 0;

    if (promo?.discountType === "PERCENT") {
        return Math.min(originalPrice, Math.round((originalPrice * discountValue) / 100));
    }
    return Math.min(originalPrice, Math.max(0, Math.round(discountValue)));
};

export const buildActivePromoDiscountMap = (promotions = [], now = new Date()) => {
    const map = new Map();
    if (!Array.isArray(promotions) || promotions.length === 0) {
        return map;
    }

    promotions.forEach((promo) => {
        if (getEffectivePromotionStatus(promo, now) !== "ACTIVE") {
            return;
        }
        if (Array.isArray(promo.applicableProducts) && promo.applicableProducts.length > 0) {
            promo.applicableProducts.forEach((p) => {
                if (!p || p.id == null) return;
                const originalPrice = Number(p.price) || 0;
                const unitDiscount = calculatePromoUnitDiscount(p, promo);
                if (unitDiscount <= 0) return;

                const discountPercent =
                    promo.discountType === "PERCENT"
                        ? Math.round(Number(promo.discountValue) || 0)
                        : originalPrice > 0
                          ? Math.round((unitDiscount / originalPrice) * 100)
                          : 0;

                const pId = String(p.id);
                const existing = map.get(pId);
                if (!existing || unitDiscount > existing.promotionUnitDiscount) {
                    map.set(pId, {
                        ...p,
                        promotionUnitDiscount: unitDiscount,
                        promotionDiscountPercent: discountPercent,
                        promotionTitle: promo.title,
                        promotionEndDate: promo.endDate,
                        promoUsedCount: promo.usedCount || 0,
                    });
                }
            });
        }
    });

    return map;
};

export const getProductDiscountPercent = (product) => {
    if (!product) return 0;

    if (
        product.promotionDiscountPercent !== undefined &&
        product.promotionDiscountPercent !== null
    ) {
        const promoDisc = Number(product.promotionDiscountPercent);
        if (!isNaN(promoDisc) && promoDisc > 0) return Math.round(promoDisc);
    }

    if (
        product.promotionUnitDiscount !== undefined &&
        product.promotionUnitDiscount !== null &&
        Number(product.price) > 0
    ) {
        const unitDisc = Number(product.promotionUnitDiscount);
        if (!isNaN(unitDisc) && unitDisc > 0) {
            return Math.round((unitDisc / Number(product.price)) * 100);
        }
    }

    if (
        product.discountPercent !== undefined &&
        product.discountPercent !== null
    ) {
        const disc = Number(product.discountPercent);
        if (!isNaN(disc) && disc > 0) return Math.round(disc);
    }

    if (
        product.originalPrice &&
        Number(product.originalPrice) > Number(product.price)
    ) {
        return Math.round(
            ((Number(product.originalPrice) - Number(product.price)) /
                Number(product.originalPrice)) *
            100,
        );
    }

    return 0;
};

export const getProductSalePrice = (product) => {
    if (!product) return 0;
    const basePrice = Number(product.price) || 0;
    if (basePrice <= 0) return 0;

    if (
        product.promotionUnitDiscount !== undefined &&
        product.promotionUnitDiscount !== null &&
        Number(product.promotionUnitDiscount) > 0
    ) {
        return Math.max(0, basePrice - Number(product.promotionUnitDiscount));
    }

    if (
        product.promotionDiscountPercent !== undefined &&
        product.promotionDiscountPercent !== null &&
        Number(product.promotionDiscountPercent) > 0
    ) {
        const discAmt = Math.round(
            (basePrice * Number(product.promotionDiscountPercent)) / 100,
        );
        return Math.max(0, basePrice - discAmt);
    }

    return basePrice;
};

export const getProductOriginalPrice = (product, explicitDiscount) => {
    if (!product || !product.price) return null;
    if (
        product.originalPrice &&
        Number(product.originalPrice) > Number(product.price)
    ) {
        return Number(product.originalPrice);
    }

    const discount =
        explicitDiscount !== undefined
            ? explicitDiscount
            : getProductDiscountPercent(product);
    if (discount > 0 && Number(product.price) > 0) {
        return Number(product.price);
    }

    return null;
};

export const calculatePromotionCartDiscount = (
    items = [],
    promotions = [],
    now = new Date(),
) => {
    if (!Array.isArray(items) || items.length === 0 || !Array.isArray(promotions) || promotions.length === 0) {
        return 0;
    }

    const activePromos = promotions.filter(
        (promo) => getEffectivePromotionStatus(promo, now) === "ACTIVE",
    );
    if (activePromos.length === 0) return 0;

    const validLines = items.filter(
        (item) => item && item.product && item.product.id != null && Number(item.quantity) > 0,
    );
    if (validLines.length === 0) return 0;

    const contributionByPromoId = new Map();
    const promoById = new Map();

    validLines.forEach((line) => {
        const lineProductId = String(line.product.id);
        const qty = Number(line.quantity) || 1;
        let bestLineDiscount = 0;
        let bestPromo = null;

        activePromos.forEach((promo) => {
            const applicable = Array.isArray(promo.applicableProducts)
                ? promo.applicableProducts
                : [];
            if (applicable.length === 0) return;

            const applicableIds = new Set(
                applicable.filter((p) => p && p.id != null).map((p) => String(p.id)),
            );
            if (!applicableIds.has(lineProductId)) return;

            const eligibleSubtotal = validLines.reduce((sum, candidate) => {
                if (!applicableIds.has(String(candidate.product.id))) return sum;
                return sum + (Number(candidate.product.price) || 0) * (Number(candidate.quantity) || 1);
            }, 0);
            const minOrder = Number(promo.minOrderValue) || 0;
            if (eligibleSubtotal < minOrder) return;

            const unitPrice = Number(line.product.price) || 0;
            const candidateDisc =
                promo.discountType === "PERCENT"
                    ? Math.round(
                          (unitPrice * qty * (Number(promo.discountValue) || 0)) / 100,
                      )
                    : calculatePromoUnitDiscount(line.product, promo) * qty;

            if (candidateDisc > bestLineDiscount) {
                bestLineDiscount = candidateDisc;
                bestPromo = promo;
            }
        });

        if (bestPromo && bestLineDiscount > 0) {
            const promoKey = String(bestPromo.id ?? bestPromo.title ?? "promo");
            promoById.set(promoKey, bestPromo);
            contributionByPromoId.set(
                promoKey,
                (contributionByPromoId.get(promoKey) || 0) + bestLineDiscount,
            );
        }
    });

    let totalPromoDiscount = 0;
    contributionByPromoId.forEach((amount, key) => {
        const promo = promoById.get(key);
        const maxCap = Number(promo?.maxDiscountAmount) || 0;
        totalPromoDiscount += maxCap > 0 && amount > maxCap ? maxCap : amount;
    });

    const grossSubtotal = validLines.reduce(
        (sum, item) => sum + (Number(item.product.price) || 0) * (Number(item.quantity) || 1),
        0,
    );
    return Math.min(grossSubtotal, totalPromoDiscount);
};

export const resolveCartItemPromotionPricing = (product, promoProductMap) => {
    if (!product) {
        return {
            discountPercent: 0,
            originalPrice: null,
            salePrice: 0,
        };
    }
    const promo = promoProductMap?.get(String(product.id));
    const enrichedProduct = promo
        ? {
              ...product,
              promotionDiscountPercent: promo.promotionDiscountPercent,
              promotionUnitDiscount: promo.promotionUnitDiscount,
          }
        : product;
    const discountPercent = getProductDiscountPercent(enrichedProduct);
    const originalPrice =
        discountPercent > 0 ? getProductOriginalPrice(enrichedProduct, discountPercent) : null;
    const salePrice = getProductSalePrice(enrichedProduct);
    return { discountPercent, originalPrice, salePrice };
};
