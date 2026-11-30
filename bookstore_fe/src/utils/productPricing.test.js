import test from "node:test";
import assert from "node:assert/strict";
import {
    buildActivePromoDiscountMap,
    calculatePromotionCartDiscount,
    getEffectivePromotionStatus,
    getProductDiscountPercent,
    getProductOriginalPrice,
    getProductSalePrice,
} from "./productPricing.js";

test("getProductDiscountPercent and getProductSalePrice return original price when no active promotion exists", () => {
    for (const id of [1, 2, 3, 4, 5, 10, 42]) {
        const product = { id, price: 80000 };
        assert.equal(getProductDiscountPercent(product), 0);
        assert.equal(getProductOriginalPrice(product), null);
        assert.equal(getProductSalePrice(product), 80000);
    }
});

test("Flash Sale treats product.price as original price and calculates discounted sale price", () => {
    const now = new Date("2026-11-26T15:30:00+07:00");
    const promoMap = buildActivePromoDiscountMap(
        [
            {
                id: 1,
                title: "Flash Sale 25%",
                discountType: "PERCENT",
                discountValue: 25,
                startDate: "2026-11-26T12:00:00",
                endDate: "2026-11-26T18:00:00",
                status: "ACTIVE",
                applicableProducts: [{ id: 7, price: 80000 }],
            },
            {
                id: 3,
                title: "Flash Sale 15k",
                discountType: "FIXED",
                discountValue: 15000,
                startDate: "2026-11-26T12:00:00",
                endDate: "2026-11-26T18:00:00",
                status: "ACTIVE",
                applicableProducts: [{ id: 9, price: 100000 }],
            },
            {
                id: 2,
                title: "Expired Sale",
                discountType: "PERCENT",
                discountValue: 50,
                startDate: "2026-08-29T04:25:00",
                endDate: "2026-08-29T06:25:00",
                status: "ACTIVE",
                applicableProducts: [{ id: 8, price: 80000 }],
            },
        ],
        now,
    );

    const promo7 = promoMap.get("7");
    const bookInPercentPromo = {
        id: 7,
        price: 80000,
        promotionDiscountPercent: promo7?.promotionDiscountPercent,
        promotionUnitDiscount: promo7?.promotionUnitDiscount,
    };
    const promo9 = promoMap.get("9");
    const bookInFixedPromo = {
        id: 9,
        price: 100000,
        promotionDiscountPercent: promo9?.promotionDiscountPercent,
        promotionUnitDiscount: promo9?.promotionUnitDiscount,
    };
    const bookInExpiredPromo = {
        id: 8,
        price: 80000,
        promotionDiscountPercent: promoMap.get("8")?.promotionDiscountPercent,
    };

    assert.equal(getProductDiscountPercent(bookInPercentPromo), 25);
    assert.equal(getProductOriginalPrice(bookInPercentPromo), 80000);
    assert.equal(getProductSalePrice(bookInPercentPromo), 60000);

    assert.equal(getProductDiscountPercent(bookInFixedPromo), 15);
    assert.equal(getProductOriginalPrice(bookInFixedPromo), 100000);
    assert.equal(getProductSalePrice(bookInFixedPromo), 85000);

    assert.equal(getProductDiscountPercent(bookInExpiredPromo), 0);
    assert.equal(getProductOriginalPrice(bookInExpiredPromo), null);
    assert.equal(getProductSalePrice(bookInExpiredPromo), 80000);
});

test("calculatePromotionCartDiscount applies discount only to items matching applicableProducts", () => {
    const now = new Date("2026-11-26T15:30:00+07:00");
    const promotions = [
        {
            id: 1,
            title: "Flash Sale 20%",
            discountType: "PERCENT",
            discountValue: 20,
            minOrderValue: 0,
            maxDiscountAmount: 0,
            startDate: "2026-11-26T12:00:00",
            endDate: "2026-11-26T18:00:00",
            status: "ACTIVE",
            applicableProducts: [{ id: 1, price: 100000 }],
        },
        {
            id: 2,
            title: "Flash Sale 10k",
            discountType: "FIXED",
            discountValue: 10000,
            minOrderValue: 0,
            maxDiscountAmount: 0,
            startDate: "2026-11-26T12:00:00",
            endDate: "2026-11-26T18:00:00",
            status: "ACTIVE",
            applicableProducts: [{ id: 3, price: 50000 }],
        },
    ];

    const items = [
        { product: { id: 1, price: 100000 }, quantity: 2 },
        { product: { id: 2, price: 200000 }, quantity: 1 },
        { product: { id: 3, price: 50000 }, quantity: 3 },
    ];

    // Item 1: 20% of 200k = 40k; Item 2: 0; Item 3: 3 * 10k = 30k => total 70k
    const discount = calculatePromotionCartDiscount(items, promotions, now);
    assert.equal(discount, 70000);
});

test("getEffectivePromotionStatus marks past endDate promotions EXPIRED regardless of stale DB status", () => {
    const now = new Date("2026-11-26T15:30:00+07:00");
    assert.equal(
        getEffectivePromotionStatus(
            {
                status: "ACTIVE",
                startDate: "2026-08-29T04:25:00",
                endDate: "2026-08-29T06:25:00",
            },
            now,
        ),
        "EXPIRED",
    );
    assert.equal(
        getEffectivePromotionStatus(
            {
                status: "INACTIVE",
                startDate: "2026-08-29T04:25:00",
                endDate: "2026-08-29T06:25:00",
            },
            now,
        ),
        "INACTIVE",
    );
    assert.equal(
        getEffectivePromotionStatus(
            {
                status: "PENDING",
                startDate: "2026-11-26T12:00:00",
                endDate: "2026-11-26T18:00:00",
            },
            now,
        ),
        "ACTIVE",
    );
    // Evaluates local DB timestamps using Asia/Ho_Chi_Minh (+07:00) even for UTC instants
    assert.equal(
        getEffectivePromotionStatus(
            {
                status: "ACTIVE",
                startDate: "2026-11-26T12:00:00",
                endDate: "2026-11-26T18:00:00",
            },
            new Date("2026-11-26T10:00:00Z"), // 17:00+07:00
        ),
        "ACTIVE",
    );
});
