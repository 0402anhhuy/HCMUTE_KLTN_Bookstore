import test from "node:test";
import assert from "node:assert/strict";
import {
    getEditUserInitialValues,
    shouldSyncEditUserForm,
} from "./adminEditUserForm.js";

test("getEditUserInitialValues prefills editable fields from selected user", () => {
    const values = getEditUserInitialValues({
        id: 12,
        fullName: "Nguyễn Văn A",
        email: "vana@example.com",
        phone: "0901234567",
        role: "MANAGER",
        status: "LOCKED",
    });

    assert.deepEqual(values, {
        fullName: "Nguyễn Văn A",
        email: "vana@example.com",
        phone: "0901234567",
        role: "MANAGER",
        status: "LOCKED",
    });
});

test("getEditUserInitialValues provides safe defaults when user or fields are nullish", () => {
    assert.deepEqual(getEditUserInitialValues(null), {
        fullName: "",
        email: "",
        phone: "",
        role: "USER",
        status: "ACTIVE",
    });

    assert.deepEqual(getEditUserInitialValues({ id: 5 }), {
        fullName: "",
        email: "",
        phone: "",
        role: "USER",
        status: "ACTIVE",
    });
});

test("shouldSyncEditUserForm detects changes across any editable field or user id without string-key collisions", () => {
    const base = {
        id: 1,
        fullName: "A-B",
        email: "a-b@example.com",
        phone: "0901234567",
        role: "USER",
        status: "ACTIVE",
    };

    assert.equal(shouldSyncEditUserForm(base, base), false);
    assert.equal(shouldSyncEditUserForm(base, { ...base }), false);
    assert.equal(shouldSyncEditUserForm(base, { ...base, fullName: "Updated" }), true);
    assert.equal(shouldSyncEditUserForm(base, { ...base, phone: "0987654321" }), true);
    assert.equal(shouldSyncEditUserForm(base, { ...base, role: "ADMIN" }), true);
    assert.equal(shouldSyncEditUserForm(base, { ...base, status: "LOCKED" }), true);
    assert.equal(shouldSyncEditUserForm(base, { ...base, id: 2 }), true);
    assert.equal(shouldSyncEditUserForm(base, null), true);
});
