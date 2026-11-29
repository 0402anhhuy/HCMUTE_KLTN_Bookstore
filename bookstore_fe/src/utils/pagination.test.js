import test from 'node:test';
import assert from 'node:assert/strict';
import { paginateItems } from './pagination.js';

test('paginateItems slices items, clamps out-of-range page, and computes totalPages', () => {
    const items = [1, 2, 3, 4, 5, 6, 7, 8];

    const page1 = paginateItems(items, 1, 5);
    assert.deepEqual(page1.items, [1, 2, 3, 4, 5]);
    assert.equal(page1.currentPage, 1);
    assert.equal(page1.totalPages, 2);

    const page2 = paginateItems(items, 2, 5);
    assert.deepEqual(page2.items, [6, 7, 8]);
    assert.equal(page2.currentPage, 2);
    assert.equal(page2.totalPages, 2);

    // Out-of-bounds page (e.g. after filtering from 2 pages down to 1 page) clamps safely to last valid page
    const clamped = paginateItems([1, 2, 3], 5, 5);
    assert.deepEqual(clamped.items, [1, 2, 3]);
    assert.equal(clamped.currentPage, 1);
    assert.equal(clamped.totalPages, 1);

    const empty = paginateItems([], 1, 5);
    assert.deepEqual(empty.items, []);
    assert.equal(empty.currentPage, 1);
    assert.equal(empty.totalPages, 1);
});
