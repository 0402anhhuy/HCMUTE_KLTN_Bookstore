import test from "node:test";
import assert from "node:assert/strict";
import {
    getInitialEditProductStatus,
    isReviewStatusLocked,
    resolveManagerProductSaveStatus,
    validateManagerProductForm,
} from "./managerProductForm.js";

const validForm = {
    name: "Tâm lý học tội phạm",
    categoryId: "12",
    price: "100000",
    stockQuantity: "10",
    page: "320",
    language: "Tiếng Việt",
    publicationYear: "",
    weight: "",
};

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

test("validateManagerProductForm accepts valid form including zero price or stock", () => {
    assert.equal(validateManagerProductForm(validForm), null);
    assert.equal(
        validateManagerProductForm({ ...validForm, price: 0, stockQuantity: 0 }),
        null,
    );
});

test("validateManagerProductForm rejects negative stockQuantity, price, weight or invalid page/year", () => {
    assert.equal(
        validateManagerProductForm({ ...validForm, stockQuantity: "-9" }),
        "Số lượng tồn kho không được nhỏ hơn 0!",
    );
    assert.equal(
        validateManagerProductForm({ ...validForm, price: "-1000" }),
        "Giá bán không được nhỏ hơn 0!",
    );
    assert.equal(
        validateManagerProductForm({ ...validForm, page: "0" }),
        "Số trang phải lớn hơn hoặc bằng 1!",
    );
    assert.equal(
        validateManagerProductForm({ ...validForm, weight: "-5" }),
        "Trọng lượng không được nhỏ hơn 0!",
    );
    assert.equal(
        validateManagerProductForm({ ...validForm, publicationYear: "1800" }),
        "Năm xuất bản phải từ 1900 đến 2100!",
    );
});

test("validateManagerProductForm rejects missing required fields with Vietnamese messages", () => {
    assert.equal(
        validateManagerProductForm({ ...validForm, name: "   " }),
        "Vui lòng nhập tên sản phẩm sách!",
    );
    assert.equal(
        validateManagerProductForm({ ...validForm, categoryId: "" }),
        "Vui lòng chọn danh mục sách!",
    );
    assert.equal(
        validateManagerProductForm({ ...validForm, price: "" }),
        "Vui lòng nhập giá bán!",
    );
    assert.equal(
        validateManagerProductForm({ ...validForm, stockQuantity: "" }),
        "Vui lòng nhập số lượng tồn kho!",
    );
    assert.equal(
        validateManagerProductForm({ ...validForm, page: "" }),
        "Vui lòng nhập số trang!",
    );
    assert.equal(
        validateManagerProductForm({ ...validForm, language: "" }),
        "Vui lòng nhập ngôn ngữ!",
    );
});
