import test from 'node:test';
import assert from 'node:assert/strict';
import {
    MAX_PRODUCT_IMAGES,
    parseProductImages,
    getProductImagesList,
    mergeProductImages,
    removeProductImageAt,
    sortProductsByReviewPriority,
    mergeDashboardProducts,
} from './productImages.js';

test('parseProductImages parses string and array inputs cleanly', () => {
    assert.deepEqual(
        parseProductImages('https://a.jpg ||  https://b.jpg  || '),
        ['https://a.jpg', 'https://b.jpg'],
    );
    assert.deepEqual(
        parseProductImages(['https://a.jpg', '', null, 'https://c.jpg']),
        ['https://a.jpg', 'https://c.jpg'],
    );
    assert.deepEqual(parseProductImages(''), []);
});

test('mergeProductImages caps total images at MAX_PRODUCT_IMAGES (4)', () => {
    assert.equal(MAX_PRODUCT_IMAGES, 4);

    const first = mergeProductImages(['1.jpg'], ['2.jpg', '3.jpg']);
    assert.deepEqual(first.images, ['1.jpg', '2.jpg', '3.jpg']);
    assert.equal(first.addedCount, 2);
    assert.equal(first.truncatedCount, 0);

    const capped = mergeProductImages(
        ['1.jpg', '2.jpg'],
        ['3.jpg', '4.jpg', '5.jpg', '6.jpg'],
    );
    assert.deepEqual(capped.images, ['1.jpg', '2.jpg', '3.jpg', '4.jpg']);
    assert.equal(capped.addedCount, 2);
    assert.equal(capped.truncatedCount, 2);
});

test('removeProductImageAt removes selected image and preserves order', () => {
    assert.equal(
        removeProductImageAt('1.jpg || 2.jpg || 3.jpg', 1),
        '1.jpg || 3.jpg',
    );
});

test('getProductImagesList reads imageUrls array first and falls back to imageUrl', () => {
    assert.deepEqual(
        getProductImagesList({
            imageUrls: ['1.jpg', '2.jpg', '3.jpg', '4.jpg'],
            imageUrl: '1.jpg',
        }),
        ['1.jpg', '2.jpg', '3.jpg', '4.jpg'],
    );
    assert.deepEqual(
        getProductImagesList({
            imageUrls: [],
            imageUrl: '1.jpg || 2.jpg',
        }),
        ['1.jpg', '2.jpg'],
    );
    assert.deepEqual(getProductImagesList(null), []);
});

test('sortProductsByReviewPriority puts PENDING first, then REJECTED, ACTIVE, INACTIVE with newest id first', () => {
    const input = [
        { id: 10, status: 'ACTIVE' },
        { id: 12, status: 'INACTIVE' },
        { id: 15, status: 'PENDING' },
        { id: 11, status: 'ACTIVE' },
        { id: 14, status: 'REJECTED' },
        { id: 18, status: 'PENDING' },
    ];
    const sorted = sortProductsByReviewPriority(input);
    assert.deepEqual(
        sorted.map((p) => p.id),
        [18, 15, 14, 11, 10, 12],
    );
    assert.deepEqual(
        input.map((p) => p.id),
        [10, 12, 15, 11, 14, 18],
    );
    assert.deepEqual(sortProductsByReviewPriority(null), []);
});

test('mergeDashboardProducts deduplicates status lists and prioritizes PENDING first', () => {
    const merged = mergeDashboardProducts({
        active: { content: [{ id: 10, status: 'ACTIVE' }, { id: 11, status: 'ACTIVE' }] },
        pending: [{ id: 15, status: 'PENDING' }, { id: 10, status: 'PENDING' }],
        inactive: [{ id: 12, status: 'INACTIVE' }],
        rejected: [null, { id: 14, status: 'REJECTED' }, {}],
    });

    assert.deepEqual(
        merged.map((p) => [p.id, p.status]),
        [
            [15, 'PENDING'],
            [14, 'REJECTED'],
            [11, 'ACTIVE'],
            [10, 'ACTIVE'],
            [12, 'INACTIVE'],
        ],
    );
});
