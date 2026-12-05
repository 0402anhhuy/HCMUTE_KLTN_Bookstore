import assert from "node:assert/strict";
import test from "node:test";
import {
    getAuditLogMetrics,
    getSafeCurrentPage,
} from "./useAdminAuditLogs.js";

test("KPI counts actions supported by the action filter", () => {
    const metrics = getAuditLogMetrics([
        { action: "REGISTER" },
        { action: "REPLY_REVIEW" },
        { action: "UPDATE_ORDER_STATUS" },
        { action: "DELETE_COUPON" },
        { action: "RESET_PASSWORD" },
        { action: "LOGIN_SUCCESS" },
    ]);

    assert.deepEqual(metrics, {
        total: 6,
        createCount: 1,
        updateCount: 2,
        sensitiveCount: 2,
    });
});

test("current page stays within the available page range after data changes", () => {
    assert.equal(getSafeCurrentPage(4, 2), 2);
    assert.equal(getSafeCurrentPage(3, 0), 1);
    assert.equal(getSafeCurrentPage(1, 5), 1);
});

test("KPI metrics handle a missing log list", () => {
    assert.deepEqual(getAuditLogMetrics(null), {
        total: 0,
        createCount: 0,
        updateCount: 0,
        sensitiveCount: 0,
    });
});
