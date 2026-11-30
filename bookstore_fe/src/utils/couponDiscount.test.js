import test from 'node:test';
import assert from 'node:assert/strict';
import {
    calculateCouponDiscount,
    findBestCoupon,
    sortCouponsByBestDiscount,
    resolveEffectiveCouponCode,
} from './couponDiscount.js';

test('findBestCoupon selects highest valid coupon discount and ignores expired/ineligible ones', () => {
    const coupons = [
        {
            code: 'EXPIRED50',
            status: 'ACTIVE',
            discountType: 'PERCENT',
            discountValue: 50,
            minOrderValue: 0,
            endDate: '2020-01-01T00:00:00Z',
            usageLimit: 10,
            usedCount: 0,
        },
        {
            code: 'SAVE20K',
            status: 'ACTIVE',
            discountType: 'FIXED',
            discountValue: 20000,
            minOrderValue: 100000,
            endDate: '2099-01-01T00:00:00Z',
            usageLimit: 10,
            usedCount: 0,
        },
        {
            code: 'PCT15',
            status: 'ACTIVE',
            discountType: 'PERCENT',
            discountValue: 15,
            maxDiscountAmount: 50000,
            minOrderValue: 100000,
            endDate: '2099-01-01T00:00:00Z',
            usageLimit: 10,
            usedCount: 0,
        },
    ];

    assert.equal(calculateCouponDiscount(coupons[0], 200000), 0);
    const best = findBestCoupon(coupons, 200000, 30000);
    assert.equal(best?.code, 'PCT15');
    assert.equal(calculateCouponDiscount(best, 200000, 30000), 30000);
});

test('findBestCoupon matches sortCouponsByBestDiscount order even when discounts tie', () => {
    const coupons = [
        {
            id: 1,
            code: 'WELCOME10',
            status: 'ACTIVE',
            discountType: 'PERCENT',
            discountValue: 10,
            maxDiscountAmount: 50000,
            minOrderValue: 0,
            endDate: '2099-01-01T00:00:00Z',
            usageLimit: 100,
            usedCount: 13,
        },
        {
            id: 2,
            code: 'GIAM50K',
            status: 'ACTIVE',
            discountType: 'FIXED',
            discountValue: 50000,
            maxDiscountAmount: 50000,
            minOrderValue: 300000,
            endDate: '2099-08-15T00:00:00Z',
            usageLimit: 1000,
            usedCount: 5,
        },
    ];

    const sorted = sortCouponsByBestDiscount(coupons, 500000, 0);
    const best = findBestCoupon(coupons, 500000, 0);

    assert.equal(sorted[0].code, 'GIAM50K');
    assert.equal(best?.code, sorted[0].code);
});

test('findBestCoupon respects actual shipping fee when comparing freeship and order coupons', () => {
    const coupons = [
        {
            id: 1,
            code: 'FREESHIP',
            status: 'ACTIVE',
            discountType: 'FREESHIP',
            discountValue: 30000,
            maxDiscountAmount: 30000,
            minOrderValue: 150000,
            endDate: '2099-09-24T00:00:00Z',
            usageLimit: 1000,
            usedCount: 2,
        },
        {
            id: 2,
            code: 'WELCOME10',
            status: 'ACTIVE',
            discountType: 'PERCENT',
            discountValue: 10,
            maxDiscountAmount: 50000,
            minOrderValue: 0,
            endDate: '2099-02-15T00:00:00Z',
            usageLimit: 100,
            usedCount: 13,
        },
    ];

    // Subtotal 200k, inner-city shipping 15k => WELCOME10 saves 20k > FREESHIP saves 15k
    const best = findBestCoupon(coupons, 200000, 15000);
    assert.equal(best?.code, 'WELCOME10');
});

test('resolveEffectiveCouponCode auto-selects best coupon initially and when cart context changes', () => {
    const coupons = [
        {
            id: 1,
            code: 'WELCOME10',
            status: 'ACTIVE',
            discountType: 'PERCENT',
            discountValue: 10,
            maxDiscountAmount: 50000,
            minOrderValue: 0,
            endDate: '2099-02-15T00:00:00Z',
            usageLimit: 100,
            usedCount: 13,
        },
        {
            id: 2,
            code: 'GIAM50K',
            status: 'ACTIVE',
            discountType: 'FIXED',
            discountValue: 50000,
            maxDiscountAmount: 50000,
            minOrderValue: 300000,
            endDate: '2099-08-15T00:00:00Z',
            usageLimit: 1000,
            usedCount: 5,
        },
    ];

    // 1. Initial load at 350k => auto-picks GIAM50K
    assert.equal(
        resolveEffectiveCouponCode({
            coupons,
            subtotal: 350000,
            rawShipping: 30000,
            manualSelection: null,
            contextKey: '350000:30000',
        }),
        'GIAM50K',
    );

    // 2. Manual pick WELCOME10 for same cart context => keeps WELCOME10
    assert.equal(
        resolveEffectiveCouponCode({
            coupons,
            subtotal: 350000,
            rawShipping: 30000,
            manualSelection: { contextKey: '350000:30000', code: 'WELCOME10' },
            contextKey: '350000:30000',
        }),
        'WELCOME10',
    );

    // 3. Explicit clear ('') for same context => returns ''
    assert.equal(
        resolveEffectiveCouponCode({
            coupons,
            subtotal: 350000,
            rawShipping: 30000,
            manualSelection: { contextKey: '350000:30000', code: '' },
            contextKey: '350000:30000',
        }),
        '',
    );

    // 4. Cart quantity/subtotal changes => re-evaluates and auto-picks best coupon again
    assert.equal(
        resolveEffectiveCouponCode({
            coupons,
            subtotal: 400000,
            rawShipping: 30000,
            manualSelection: { contextKey: '350000:30000', code: 'WELCOME10' },
            contextKey: '400000:30000',
        }),
        'GIAM50K',
    );
});
