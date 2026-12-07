import test from "node:test";
import assert from "node:assert/strict";
import {
    getInitialEditProductStatus,
    isReviewStatusLocked,
    resolveManagerProductSaveStatus,
} from "./managerProductForm.js";

test("isReviewStatusLocked locks status for any Manager edit so Admin must re-approve", () => {
    assert.equal(isReviewStatusLocked("ACTIVE"), true);
    assert.equal(isReviewStatusLocked("INACTIVE"), true);
    assert.equal(isReviewStatusLocked("PENDING"), true);
    assert.equal(isReviewStatusLocked("REJECTED"), true);
});

test("getInitialEditProductStatus always defaults edit flow to PENDING for Admin review", () => {
    assert.equal(getInitialEditProductStatus("REJECTED"), "PENDING");
    assert.equal(getInitialEditProductStatus("PENDING"), "PENDING");
    assert.equal(getInitialEditProductStatus("ACTIVE"), "PENDING");
    assert.equal(getInitialEditProductStatus("INACTIVE"), "PENDING");
    assert.equal(getInitialEditProductStatus(undefined), "PENDING");
});

test("resolveManagerProductSaveStatus always forces PENDING when Manager saves product edits", () => {
    assert.equal(resolveManagerProductSaveStatus("REJECTED", "REJECTED"), "PENDING");
    assert.equal(resolveManagerProductSaveStatus("REJECTED", "PENDING"), "PENDING");
    assert.equal(resolveManagerProductSaveStatus("PENDING", "PENDING"), "PENDING");
    assert.equal(resolveManagerProductSaveStatus("ACTIVE", "ACTIVE"), "PENDING");
    assert.equal(resolveManagerProductSaveStatus("ACTIVE", "INACTIVE"), "PENDING");
    assert.equal(resolveManagerProductSaveStatus("INACTIVE", "INACTIVE"), "PENDING");
});
