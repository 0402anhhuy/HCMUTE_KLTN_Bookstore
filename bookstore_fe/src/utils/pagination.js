export const paginateItems = (items = [], page = 1, pageSize = 5) => {
    const list = Array.isArray(items) ? items : [];
    const safePageSize = Math.max(1, Number(pageSize) || 5);
    const totalItems = list.length;
    const totalPages = Math.max(1, Math.ceil(totalItems / safePageSize));
    const parsedPage = Number(page) || 1;
    const currentPage = Math.min(Math.max(1, parsedPage), totalPages);
    const startIndex = (currentPage - 1) * safePageSize;

    return {
        items: list.slice(startIndex, startIndex + safePageSize),
        currentPage,
        totalPages,
        totalItems,
    };
};
