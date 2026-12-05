export const MAX_PRODUCT_IMAGES = 4;

export const parseProductImages = (urlStr) => {
    if (!urlStr) return [];
    if (Array.isArray(urlStr)) {
        return urlStr.map((item) => String(item || "").trim()).filter(Boolean);
    }
    return String(urlStr)
        .split("||")
        .map((s) => s.trim())
        .filter(Boolean);
};

export const mergeProductImages = (
    existingImages,
    addedUrls,
    maxImages = MAX_PRODUCT_IMAGES,
) => {
    const base = parseProductImages(existingImages);
    const additions = parseProductImages(addedUrls);
    const remainingSlots = Math.max(0, maxImages - base.length);
    const accepted = additions.slice(0, remainingSlots);
    const images = [...base, ...accepted];
    return {
        images,
        addedCount: accepted.length,
        truncatedCount: Math.max(0, additions.length - accepted.length),
        limitReached: images.length >= maxImages,
    };
};

export const removeProductImageAt = (urlStr, index) => {
    return parseProductImages(urlStr)
        .filter((_, idx) => idx !== index)
        .join(" || ");
};

/** Extracts normalized image URLs from a product object (`imageUrls` array first, then `imageUrl`). */
export const getProductImagesList = (product) => {
    if (!product) return [];
    const fromList = parseProductImages(product.imageUrls);
    return fromList.length > 0 ? fromList : parseProductImages(product.imageUrl);
};

const STATUS_REVIEW_ORDER = {
    PENDING: 0,
    REJECTED: 1,
    ACTIVE: 2,
    INACTIVE: 3,
};

/** Sorts products so PENDING/REJECTED items appear first, with newest IDs first in each group. */
export const sortProductsByReviewPriority = (products) => {
    if (!Array.isArray(products)) return [];
    return [...products].sort((a, b) => {
        const rankA = STATUS_REVIEW_ORDER[a?.status] ?? 4;
        const rankB = STATUS_REVIEW_ORDER[b?.status] ?? 4;
        if (rankA !== rankB) return rankA - rankB;
        return (Number(b?.id) || 0) - (Number(a?.id) || 0);
    });
};

const normalizeList = (value) =>
    Array.isArray(value?.content) ? value.content : Array.isArray(value) ? value : [];

/** Merges product status buckets, deduplicating by ID and sorting by review priority. */
export const mergeDashboardProducts = ({
    active = [],
    pending = [],
    inactive = [],
    rejected = [],
} = {}) => {
    const productMap = new Map();
    [
        ...normalizeList(pending),
        ...normalizeList(rejected),
        ...normalizeList(active),
        ...normalizeList(inactive),
    ].forEach((product) => {
        if (product?.id) {
            productMap.set(product.id, product);
        }
    });
    return sortProductsByReviewPriority(Array.from(productMap.values()));
};
