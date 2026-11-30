export const isReviewStatusLocked = (status) =>
    status === "PENDING" || status === "REJECTED";

export const getInitialEditProductStatus = (status) =>
    status === "REJECTED" ? "PENDING" : (status || "ACTIVE");

export const resolveManagerProductSaveStatus = (originalStatus, formStatus) =>
    originalStatus === "REJECTED"
        ? getInitialEditProductStatus(originalStatus)
        : (formStatus || "ACTIVE");
