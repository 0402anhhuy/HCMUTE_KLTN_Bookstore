import { useState, useMemo, useCallback, useEffect } from "react";

const normalizeAuditText = (value) =>
    String(value || "")
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .replace(/đ/g, "d")
        .replace(/Đ/g, "D")
        .toUpperCase();

const ACTION_FILTER_TERMS = {
    CREATE: ["CREATE", "ADD", "INSERT", "REGISTER"],
    UPDATE: [
        "UPDATE",
        "EDIT",
        "MODIFY",
        "TOGGLE",
        "STATUS",
        "REPLY",
        "PROCESS",
        "ASSIGN",
        "DELIVER",
        "STOCK_MOVEMENT",
        "PAYMENT",
        "WALLET",
        "RETURN",
        "CANCEL",
    ],
    DELETE: ["DELETE", "REMOVE"],
    SECURITY: [
        "REJECT",
        "BLOCK",
        "BAN",
        "APPROVE",
        "RESET_PASSWORD",
        "CHANGE_PASSWORD",
    ],
    LOGIN: ["LOGIN", "AUTH"],
};

const ENTITY_FILTER_TERMS = {
    USER: ["USER", "REGISTER", "PASSWORD", "PROFILE", "TAI KHOAN", "NGUOI DUNG", "DANG NHAP"],
    PRODUCT: ["PRODUCT", "STOCK", "REVIEW", "SAN PHAM", "SACH", "DANH GIA"],
    COUPON: ["COUPON", "MA GIAM GIA", "MA GIAM"],
    PROMOTION: ["PROMOTION", "KHUYEN MAI", "UU DAI"],
    ORDER: [
        "ORDER",
        "PAYMENT",
        "WALLET",
        "RETURN",
        "SHIPPER",
        "DON HANG",
        "THANH TOAN",
        "HOAN TIEN",
        "DOI TRA",
    ],
    CATEGORY: ["CATEGORY", "DANH MUC"],
    SYSTEM: ["SYSTEM", "HE THONG"],
};

const ENTITY_ACTIONS = {
    USER: [
        "LOGIN",
        "AUTH",
        "REGISTER",
        "RESET_PASSWORD",
        "CHANGE_PASSWORD",
        "UPDATE_PROFILE",
        "CREATE_USER_BY_ADMIN",
        "UPDATE_USER_BY_ADMIN",
        "UPDATE_STATUS_BY_ADMIN",
    ],
    PRODUCT: [
        "STOCK_MOVEMENT",
        "ADD_REVIEW",
        "DELETE_REVIEW",
        "REPLY_REVIEW",
    ],
    COUPON: ["COUPON"],
    PROMOTION: ["PROMOTION"],
    ORDER: [
        "CREATE_ORDER",
        "WALLET_REFUND",
        "CANCEL_ORDER",
        "UPDATE_ORDER",
        "RETURN",
        "PROCESS_RETURN",
        "DELIVER_ORDER",
        "ASSIGN_SHIPPER",
        "PAYMENT",
    ],
    CATEGORY: ["CATEGORY"],
    SYSTEM: ["SYSTEM"],
};

const containsAny = (value, terms) =>
    terms.some((term) => value.includes(term));

const matchesActionFilter = (action, actionFilter) => {
    const actionTerms = ACTION_FILTER_TERMS[actionFilter];
    return (
        actionTerms !== undefined &&
        containsAny(normalizeAuditText(action), actionTerms)
    );
};

export const getAuditLogMetrics = (auditLogs = []) => {
    const logs = auditLogs || [];
    const countMatching = (filters) =>
        logs.filter((log) =>
            filters.some((filter) => matchesActionFilter(log.action, filter))
        ).length;

    return {
        total: logs.length,
        createCount: countMatching(["CREATE"]),
        updateCount: countMatching(["UPDATE"]),
        sensitiveCount: countMatching(["DELETE", "SECURITY"]),
    };
};

export const getSafeCurrentPage = (currentPage, totalPages) =>
    Math.min(Math.max(1, currentPage), Math.max(1, totalPages));

const matchesEntityFilter = (log, entityFilter) => {
    const action = normalizeAuditText(log.action);
    const knownEntity = Object.entries(ENTITY_ACTIONS).find(([, actions]) =>
        actions.some(
            (term) => action === term || action.startsWith(`${term}_`)
        )
    );

    if (knownEntity) {
        return knownEntity[0] === entityFilter;
    }

    return containsAny(
        normalizeAuditText(
            [log.entityName, log.description].filter(Boolean).join(" ")
        ),
        ENTITY_FILTER_TERMS[entityFilter] || []
    );
};

export const useAdminAuditLogs = ({ auditLogs = [], loadData }) => {
    const [searchTerm, setSearchTerm] = useState("");
    const [actionFilter, setActionFilter] = useState("ALL");
    const [entityFilter, setEntityFilter] = useState("ALL");
    const [currentPageState, setCurrentPageState] = useState(1);
    const [isRefreshing, setIsRefreshing] = useState(false);
    const [selectedLog, setSelectedLog] = useState(null);
    const pageSize = 10;

    useEffect(() => {
        if (!loadData) return undefined;

        let isLoading = false;
        const refreshLogs = async () => {
            if (
                isLoading ||
                document.visibilityState === "hidden"
            ) {
                return;
            }

            isLoading = true;
            try {
                await loadData();
            } catch (error) {
                console.error("Lỗi khi đồng bộ nhật ký:", error);
            } finally {
                isLoading = false;
            }
        };

        refreshLogs();
        const intervalId = window.setInterval(refreshLogs, 5000);
        window.addEventListener("focus", refreshLogs);
        document.addEventListener("visibilitychange", refreshLogs);

        return () => {
            window.clearInterval(intervalId);
            window.removeEventListener("focus", refreshLogs);
            document.removeEventListener("visibilitychange", refreshLogs);
        };
    }, [loadData]);

    // 1. TỔNG HỢP KPI THỐNG KÊ LOGS
    const kpiMetrics = useMemo(
        () => getAuditLogMetrics(auditLogs),
        [auditLogs]
    );

    // 2. LỌC DANH SÁCH LOGS THEO TỪ KHÓA, HÀNH ĐỘNG VÀ THỰC THỂ
    const filteredLogs = useMemo(() => {
        return (auditLogs || []).filter((log) => {
            const term = searchTerm.trim().toLowerCase();
            const actionStr = normalizeAuditText(log.action);
            const entityStr = normalizeAuditText(log.entityName);
            const usernameStr = normalizeAuditText(log.username);
            const descStr = normalizeAuditText(log.description);
            const entityIdStr = String(log.entityId || "").toLowerCase();
            const matchesSearch =
                !term ||
                actionStr.includes(normalizeAuditText(term)) ||
                entityStr.includes(normalizeAuditText(term)) ||
                usernameStr.includes(normalizeAuditText(term)) ||
                descStr.includes(normalizeAuditText(term)) ||
                entityIdStr.includes(term);

            let matchesAction = true;
            if (actionFilter !== "ALL") {
                matchesAction = matchesActionFilter(log.action, actionFilter);
            }

            let matchesEntity = true;
            if (entityFilter !== "ALL") {
                matchesEntity = matchesEntityFilter(log, entityFilter);
            }

            return matchesSearch && matchesAction && matchesEntity;
        });
    }, [auditLogs, searchTerm, actionFilter, entityFilter]);

    // 3. PHÂN TRANG
    const totalPages = Math.max(1, Math.ceil(filteredLogs.length / pageSize));
    const currentPage = getSafeCurrentPage(currentPageState, totalPages);

    const paginatedLogs = useMemo(() => {
        const start = (currentPage - 1) * pageSize;
        return filteredLogs.slice(start, start + pageSize);
    }, [filteredLogs, currentPage, pageSize]);

    // 4. LÀM MỚI DỮ LIỆU
    const handleRefresh = useCallback(async () => {
        if (!loadData) return;
        setIsRefreshing(true);
        try {
            await loadData();
        } catch (error) {
            console.error("Lỗi khi tải lại nhật ký:", error);
        } finally {
            setTimeout(() => {
                setIsRefreshing(false);
            }, 400);
        }
    }, [loadData]);

    // 5. KHÔI PHỤC BỘ LỌC
    const handleResetFilter = useCallback(() => {
        setSearchTerm("");
        setActionFilter("ALL");
        setEntityFilter("ALL");
        setCurrentPageState(1);
    }, []);

    // 6. XUẤT BÁO CÁO CSV (UTF-8 có BOM)
    const exportToCSV = useCallback(() => {
        if (!filteredLogs || filteredLogs.length === 0) {
            alert("Không có nhật ký nào để xuất báo cáo!");
            return;
        }

        const headers = [
            "Mã Log",
            "Thời gian",
            "Hành động",
            "Đối tượng",
            "ID Đối tượng",
            "Người thực hiện",
            "Mô tả chi tiết",
        ];

        const rows = filteredLogs.map((log) => {
            const id = `#${log.id || ""}`;
            const time = log.createdAt
                ? `"${new Date(log.createdAt).toLocaleString("vi-VN")}"`
                : '""';
            const action = `"${(log.action || "").replace(/"/g, '""')}"`;
            const entity = `"${(log.entityName || "").replace(/"/g, '""')}"`;
            const entityId = `"${String(log.entityId || "").replace(/"/g, '""')}"`;
            const username = `"${(log.username || "").replace(/"/g, '""')}"`;
            const desc = `"${(log.description || "").replace(/"/g, '""')}"`;

            return [id, time, action, entity, entityId, username, desc].join(
                ","
            );
        });

        const csvContent = "\uFEFF" + [headers.join(","), ...rows].join("\r\n");
        const blob = new Blob([csvContent], {
            type: "text/csv;charset=utf-8;",
        });
        const url = URL.createObjectURL(blob);
        const link = document.createElement("a");
        const dateStr = new Date().toISOString().slice(0, 10);
        link.setAttribute("href", url);
        link.setAttribute(
            "download",
            `nhat-ky-giam-sat-admin-${dateStr}.csv`
        );
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        URL.revokeObjectURL(url);
    }, [filteredLogs]);

    return {
        searchTerm,
        setSearchTerm: (val) => {
            setSearchTerm(val);
            setCurrentPageState(1);
        },
        actionFilter,
        setActionFilter: (val) => {
            setActionFilter(val);
            setCurrentPageState(1);
        },
        entityFilter,
        setEntityFilter: (val) => {
            setEntityFilter(val);
            setCurrentPageState(1);
        },
        currentPage,
        setCurrentPage: (nextPage) => {
            setCurrentPageState((previousPage) => {
                const page =
                    typeof nextPage === "function"
                        ? nextPage(getSafeCurrentPage(previousPage, totalPages))
                        : nextPage;
                return getSafeCurrentPage(page, totalPages);
            });
        },
        totalPages,
        pageSize,
        filteredLogs,
        paginatedLogs,
        kpiMetrics,
        isRefreshing,
        selectedLog,
        setSelectedLog,
        handleRefresh,
        handleResetFilter,
        exportToCSV,
    };
};
