import test from 'node:test';
import assert from 'node:assert/strict';
import {
    MAX_EVIDENCE_FILE_BYTES,
    RETURN_WINDOW_DAYS,
    isOrderReturnable,
    validateEvidenceFile,
    shouldCompressImage,
} from './returnUpload.js';

test('validateEvidenceFile rejects missing or non-image files', () => {
    assert.equal(validateEvidenceFile(null).valid, false);
    const pdfResult = validateEvidenceFile({ name: 'doc.pdf', type: 'application/pdf', size: 1024 });
    assert.equal(pdfResult.valid, false);
    assert.match(pdfResult.error, /ảnh/i);
});

test('validateEvidenceFile rejects files exceeding hard limit', () => {
    const oversized = {
        name: 'huge.jpg',
        type: 'image/jpeg',
        size: MAX_EVIDENCE_FILE_BYTES + 1,
    };
    const result = validateEvidenceFile(oversized);
    assert.equal(result.valid, false);
    assert.match(result.error, /MB/);
});

test('validateEvidenceFile accepts valid images and flags large images for compression', () => {
    const smallImg = { name: 'small.png', type: 'image/png', size: 200 * 1024 };
    const largeImg = { name: 'camera.jpg', type: 'image/jpeg', size: 4 * 1024 * 1024 };
    const gifImg = { name: 'anim.gif', type: 'image/gif', size: 2 * 1024 * 1024 };

    assert.equal(validateEvidenceFile(smallImg).valid, true);
    assert.equal(validateEvidenceFile(largeImg).valid, true);
    assert.equal(shouldCompressImage(smallImg), false);
    assert.equal(shouldCompressImage(largeImg), true);
    assert.equal(shouldCompressImage(gifImg), false);
});

test('isOrderReturnable checks 7-day window from deliveredAt with createdAt fallback', () => {
    const now = new Date('2026-11-30T12:00:00+07:00');
    assert.equal(RETURN_WINDOW_DAYS, 7);

    // Delivered 3 days ago even if ordered 12 days ago => allowed
    assert.equal(
        isOrderReturnable(
            {
                status: 'delivered',
                createdAt: '2026-11-18T10:00:00',
                deliveredAt: '2026-11-27T12:00:00',
            },
            now,
        ),
        true,
    );

    // Delivered 8 days ago => expired (must NOT allow up to 30 days)
    assert.equal(
        isOrderReturnable(
            {
                status: 'delivered',
                createdAt: '2026-11-20T10:00:00',
                deliveredAt: '2026-11-22T11:59:59',
            },
            now,
        ),
        false,
    );

    // Fallback to createdAt when deliveredAt is absent
    assert.equal(
        isOrderReturnable(
            {
                status: 'delivered',
                createdAt: '2026-11-25T10:00:00',
            },
            now,
        ),
        true,
    );
    assert.equal(
        isOrderReturnable(
            {
                status: 'delivered',
                createdAt: '2026-11-22T10:00:00',
            },
            now,
        ),
        false,
    );

    // Non-delivered orders are not returnable
    assert.equal(
        isOrderReturnable(
            { status: 'shipping', createdAt: '2026-11-29T10:00:00' },
            now,
        ),
        false,
    );
});
