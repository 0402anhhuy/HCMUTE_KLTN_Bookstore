import test from "node:test";
import assert from "node:assert/strict";
import {
    getInitialEditProductStatus,
    resolveManagerProductSaveStatus,
} from "./managerProductForm.js";

test("getInitialEditProductStatus converts REJECTED products to PENDING for resubmission", () => {
    assert.equal(getInitialEditProductStatus("REJECTED"), "PENDING");
    assert.equal(getInitialEditProductStatus("PENDING"), "PENDING");
    assert.equal(getInitialEditProductStatus("ACTIVE"), "ACTIVE");
    assert.equal(getInitialEditProductStatus("INACTIVE"), "INACTIVE");
    assert.equal(getInitialEditProductStatus(undefined), "ACTIVE");
});

test("resolveManagerProductSaveStatus forces PENDING when editing a REJECTED product", () => {
    assert.equal(resolveManagerProductSaveStatus("REJECTED", "REJECTED"), "PENDING");
    assert.equal(resolveManagerProductSaveStatus("REJECTED", "PENDING"), "PENDING");
    assert.equal(resolveManagerProductSaveStatus("PENDING", "PENDING"), "PENDING");
    assert.equal(resolveManagerProductSaveStatus("ACTIVE", "INACTIVE"), "INACTIVE");
});
