import {
    getProductDiscountPercent,
    getProductOriginalPrice,
    getProductSalePrice,
} from "../../../utils/productPricing.js";

const parseBadgePercent = (showBadge) => {
    if (showBadge && typeof showBadge === "string" && showBadge.includes("%")) {
        const parsed = parseInt(showBadge.replace(/[^0-9]/g, ""), 10);
        if (!isNaN(parsed) && parsed > 0) return parsed;
    }
    return 0;
};

export const resolveBookCardPricing = ({
    product,
    originalPrice,
    showBadge,
    getDiscountPercent = getProductDiscountPercent,
    getOriginalPrice = getProductOriginalPrice,
    getSalePrice = getProductSalePrice,
} = {}) => {
    if (!product) {
        return {
            discountPercent: 0,
            computedOriginalPrice: null,
            salePrice: 0,
            hasDiscount: false,
        };
    }

    const basePrice = Number(product.price || 0);
    const badgePercent = parseBadgePercent(showBadge);
    const explicitOriginal =
        originalPrice && Number(originalPrice) > basePrice
            ? Number(originalPrice)
            : null;

    if (explicitOriginal) {
        const discountPercent =
            badgePercent ||
            Math.round(((explicitOriginal - basePrice) / explicitOriginal) * 100);
        const hasDiscount = discountPercent > 0 && explicitOriginal > basePrice;
        return {
            discountPercent: hasDiscount ? discountPercent : 0,
            computedOriginalPrice: hasDiscount ? explicitOriginal : null,
            salePrice: basePrice,
            hasDiscount,
        };
    }

    const discountPercent = badgePercent || getDiscountPercent(product);
    const computedOriginalPrice = getOriginalPrice(product, discountPercent);
    const salePrice = discountPercent > 0 ? getSalePrice(product) : basePrice;
    const hasDiscount =
        discountPercent > 0 &&
        Boolean(computedOriginalPrice) &&
        Number(computedOriginalPrice) > Number(salePrice);

    return {
        discountPercent: hasDiscount ? discountPercent : 0,
        computedOriginalPrice: hasDiscount ? computedOriginalPrice : null,
        salePrice: hasDiscount ? salePrice : basePrice,
        hasDiscount,
    };
};
