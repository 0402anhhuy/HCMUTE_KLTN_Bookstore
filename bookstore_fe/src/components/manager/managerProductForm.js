export const isReviewStatusLocked = (status) =>
    status === "PENDING" || status === "REJECTED";

export const getInitialEditProductStatus = (status) =>
    status === "REJECTED" ? "PENDING" : (status || "ACTIVE");

export const resolveManagerProductSaveStatus = (originalStatus, formStatus) =>
    originalStatus === "REJECTED"
        ? getInitialEditProductStatus(originalStatus)
        : (formStatus || "ACTIVE");

const isBlankValue = (value) =>
    value === "" || value === null || value === undefined || String(value).trim() === "";

const checkNumberRange = (value, { required, min, max, missingMsg, rangeMsg }) => {
    if (isBlankValue(value)) return required ? missingMsg : null;
    const num = Number(value);
    if (Number.isNaN(num) || (min !== undefined && num < min) || (max !== undefined && num > max)) {
        return rangeMsg;
    }
    return null;
};

/** Validates Manager add/edit product form and returns a Vietnamese toast message or null. */
export const validateManagerProductForm = (form = {}) => {
    if (isBlankValue(form.name)) return "Vui lòng nhập tên sản phẩm sách!";
    if (isBlankValue(form.categoryId)) return "Vui lòng chọn danh mục sách!";

    return (
        checkNumberRange(form.price, {
            required: true,
            min: 0,
            missingMsg: "Vui lòng nhập giá bán!",
            rangeMsg: "Giá bán không được nhỏ hơn 0!",
        }) ||
        checkNumberRange(form.stockQuantity, {
            required: true,
            min: 0,
            missingMsg: "Vui lòng nhập số lượng tồn kho!",
            rangeMsg: "Số lượng tồn kho không được nhỏ hơn 0!",
        }) ||
        checkNumberRange(form.page, {
            required: true,
            min: 1,
            missingMsg: "Vui lòng nhập số trang!",
            rangeMsg: "Số trang phải lớn hơn hoặc bằng 1!",
        }) ||
        (isBlankValue(form.language) ? "Vui lòng nhập ngôn ngữ!" : null) ||
        checkNumberRange(form.publicationYear, {
            required: false,
            min: 1900,
            max: 2100,
            rangeMsg: "Năm xuất bản phải từ 1900 đến 2100!",
        }) ||
        checkNumberRange(form.weight, {
            required: false,
            min: 0,
            rangeMsg: "Trọng lượng không được nhỏ hơn 0!",
        })
    );
};
