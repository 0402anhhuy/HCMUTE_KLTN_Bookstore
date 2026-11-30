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
