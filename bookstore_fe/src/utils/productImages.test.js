import test from 'node:test';
import assert from 'node:assert/strict';
import {
    MAX_PRODUCT_IMAGES,
    parseProductImages,
    mergeProductImages,
    removeProductImageAt,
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
