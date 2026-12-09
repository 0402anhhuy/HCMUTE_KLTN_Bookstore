import { useState, useEffect, useMemo, useCallback } from "react";
import { useSearchParams } from "react-router-dom";
import { useApp } from "@/context/AppContext";
import { useHome } from "@/components/user/home";
import api from "@/services/api";

/**
 * Hook của trang Catalog.
 *
 * Phần tải/lọc sản phẩm được dùng chung với trang chủ (`useHome`) để tránh 2 nguồn
 * logic khác nhau: trang chủ lọc theo state cục bộ, còn Catalog đồng bộ bộ lọc lên URL.
 * Nhờ vậy, mọi lựa chọn ở bộ lọc (danh mục, giá, NXB) đều thực sự được gửi xuống API.
 */
export const useCatalog = () => {
    const { addToCart } = useApp();
    const [searchParams, setSearchParams] = useSearchParams();
    const [sortOrder, setSortOrder] = useState("price,asc");
    const [availableFormats, setAvailableFormats] = useState([]);
    const [availableLanguages, setAvailableLanguages] = useState([]);

    useEffect(() => {
        let active = true;
        api.get("/products/filter-options")
            .then((response) => {
                if (!active) return;
                setAvailableFormats(
                    Array.isArray(response.data?.formats)
                        ? response.data.formats
                        : [],
                );
                setAvailableLanguages(
                    Array.isArray(response.data?.languages)
                        ? response.data.languages
                        : [],
                );
            })
            .catch((error) => {
                console.error("Failed to load catalog filter options:", error);
            });
        return () => {
            active = false;
        };
    }, []);

    const {
        keyword,
        selectedCategory,
        setSelectedCategory,
        minPrice,
        setMinPrice,
        maxPrice,
        setMaxPrice,
        selectedPublishers,
        setSelectedPublishers,
        selectedFormats,
        setSelectedFormats,
        selectedLanguages,
        setSelectedLanguages,
        products,
        page,
        setPage,
        totalPages,
        loading,
        categories,
        categoryTree,
        publishers,
        openProductDetail,
        formatPrice,
        getProductImage,
        fetchProducts,
    } = useHome({ syncFiltersWithUrl: true, sort: sortOrder });

    // ===== Ô tìm kiếm trên trang =====
    // Chỉ là bản nháp của người dùng; khi URL đổi (bấm tìm kiếm ở navbar) thì khoá lại theo URL
    const [searchDraft, setSearchDraft] = useState(null);
    const searchInput = searchDraft ?? keyword;
    const setSearchInput = setSearchDraft;

    // ===== Danh sách toàn bộ NXB =====
    // Lấy tên hiển thị theo bảng publisher, nhưng id luôn là khóa ngoại `product.publisher_id`
    // để bộ lọc gửi `?publisher=<id>` xuống API.
    const availablePublishers = useMemo(() => {
        const list = (publishers || [])
            .filter((p) => p && p.name)
            .map((p) => ({ id: p.id ?? p.name, name: p.name }));
        if (list.length === 0) {
            const seen = new Set();
            const fallback = [];
            products.forEach((p) => {
                const name = p?.publisherInfo?.name ?? p?.publisher;
                if (name && !seen.has(name)) {
                    seen.add(name);
                    fallback.push({
                        id: p?.publisherInfo?.id ?? p?.publisherId ?? name,
                        name,
                    });
                }
            });
            return fallback;
        }

        // NXB chưa được gán publisher_id trong bảng publisher -> tra theo tên ở sản phẩm
        return list.map((pub) => {
            if (/^\d+$/.test(String(pub.id))) return pub;
            const match = (products || []).find(
                (p) =>
                    p?.publisherInfo?.name === pub.name ||
                    p?.publisher === pub.name,
            );
            const resolvedId =
                match?.publisherInfo?.id ?? match?.publisherId ?? pub.id;
            return { ...pub, id: resolvedId };
        });
    }, [publishers, products]);

    // ===== Khoảng giá dạng checkbox =====
    const [selectedPriceRanges, setSelectedPriceRanges] = useState([]);

    const togglePriceRange = (min, max) => {
        setSelectedPriceRanges((prev) => {
            const exists = prev.some((r) => r.min === min && r.max === max);
            const updated = exists
                ? prev.filter((r) => !(r.min === min && r.max === max))
                : [...prev, { min, max }];

            // Gửi khoảng giá bao trùm các lựa chọn xuống API
            if (updated.length === 0) {
                setMinPrice("");
                setMaxPrice("");
            } else {
                const mins = updated.map((r) =>
                    r.min !== "" ? Number(r.min) : 0,
                );
                const overallMin = Math.min(...mins);
                const hasNoMax = updated.some((r) => r.max === "");
                const maxs = updated
                    .map((r) => (r.max !== "" ? Number(r.max) : 0))
                    .filter(Boolean);
                const overallMax =
                    hasNoMax || maxs.length === 0
                        ? ""
                        : String(Math.max(...maxs));
                setMinPrice(String(overallMin));
                setMaxPrice(overallMax);
            }

            return updated;
        });
        setPage(0);
    };

    // ===== NXB =====
    // Nhận vào object { id, name } (hoặc id/tên dạng chuỗi) và lưu id vào state
    const togglePublisher = useCallback(
        (pub) => {
            let key = String(pub?.id ?? pub?.name ?? pub ?? "");
            if (!key) return;
            // NXB chỉ có tên (không có id trong bảng publisher) -> quy về id sản phẩm đang hiển thị
            // để bộ lọc luôn gửi publisher_id đúng khóa ngoại xuống API (backend chỉ nhận id/số)
            if (!/^\d+$/.test(key)) {
                const match = (products || []).find(
                    (p) =>
                        p?.publisherInfo?.name === key || p?.publisher === key,
                );
                const resolvedId = match?.publisherInfo?.id ?? match?.publisherId;
                if (resolvedId != null && /^\d+$/.test(String(resolvedId))) {
                    key = String(resolvedId);
                }
            }
            setSelectedPublishers((prev) =>
                prev.includes(key)
                    ? prev.filter((item) => item !== key)
                    : [...prev, key],
            );
            setPage(0);
        },
        [setSelectedPublishers, setPage, products],
    );

    const toggleFilterValue = useCallback((value, setter) => {
        setter((prev) =>
            prev.includes(value)
                ? prev.filter((item) => item !== value)
                : [...prev, value],
        );
        setPage(0);
    }, [setPage]);

    const toggleFormat = useCallback(
        (format) => toggleFilterValue(format, setSelectedFormats),
        [setSelectedFormats, toggleFilterValue],
    );

    const toggleLanguage = useCallback(
        (language) => toggleFilterValue(language, setSelectedLanguages),
        [setSelectedLanguages, toggleFilterValue],
    );

    // ===== Chip xoá từng bộ lọc =====
    const removeCategoryFilter = () => {
        setSelectedCategory("");
        setPage(0);
    };

    const removePriceFilter = () => {
        setMinPrice("");
        setMaxPrice("");
        setSelectedPriceRanges([]);
        setPage(0);
    };

    const removePublisherFilters = () => {
        setSelectedPublishers([]);
        setPage(0);
    };

    const removeFormatFilters = () => {
        setSelectedFormats([]);
        setPage(0);
    };

    const removeLanguageFilters = () => {
        setSelectedLanguages([]);
        setPage(0);
    };

    const removeKeywordFilter = () => {
        setSearchDraft(null);
        setPage(0);
        // Xoá keyword khỏi URL nhưng giữ lại các bộ lọc khác
        const next = new URLSearchParams(searchParams);
        next.delete("keyword");
        setSearchParams(next, { replace: true });
    };

    // ===== Tìm kiếm theo từ khoá =====
    const handleSearch = (e) => {
        if (e && e.preventDefault) e.preventDefault();
        setPage(0);
        // Đẩy từ khoá lên URL ngay để hook tự tải lại danh sách
        const next = new URLSearchParams(searchParams);
        next.delete("page");
        if (searchInput.trim()) next.set("keyword", searchInput.trim());
        else next.delete("keyword");
        setSearchParams(next);
    };

    const handleClearFilters = () => {
        setSelectedPriceRanges([]);
        setSearchDraft(null);
        setSelectedPublishers([]);
        setSelectedFormats([]);
        setSelectedLanguages([]);
        setMinPrice("");
        setMaxPrice("");
        setPage(0);

        const next = new URLSearchParams();
        if (selectedCategory) {
            next.set("categoryId", String(selectedCategory));
        }
        setSearchParams(next, { replace: true });
    };

    const [showMoreCategory, setShowMoreCategory] = useState(false);

    return {
        // Dữ liệu & trạng thái
        keyword,
        searchInput,
        setSearchInput,
        categories,
        categoryTree,
        selectedCategory,
        setSelectedCategory,
        minPrice,
        setMinPrice,
        maxPrice,
        setMaxPrice,
        selectedPriceRanges,
        togglePriceRange,
        sortOrder,
        setSortOrder,
        products,
        page,
        setPage,
        totalPages,
        loading,

        // Hành động
        handleSearch,
        handleClearFilters,
        openProductDetail,
        addToCart,
        formatPrice,
        getProductImage,
        fetchProducts,

        // Bộ lọc NXB
        availablePublishers,
        selectedPublishers,
        togglePublisher,
        removePublisherFilters,
        availableFormats,
        selectedFormats,
        toggleFormat,
        removeFormatFilters,
        availableLanguages,
        selectedLanguages,
        toggleLanguage,
        removeLanguageFilters,

        // Chip bộ lọc
        removeCategoryFilter,
        removePriceFilter,
        removeKeywordFilter,

        showMoreCategory,
        setShowMoreCategory,
    };
};
