import { useState, useEffect } from "react";
import { promotionService } from "@/services/promotionService";

export const useAdminViewPromotion = ({ promotionId, onClose, showToast }) => {
    const [report, setReport] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchReport = async () => {
            try {
                const res =
                    await promotionService.getPromotionReport(promotionId);
                setReport(res.data);
            } catch (error) {
                console.error("Lỗi tải báo cáo khuyến mãi", error);
                showToast?.("Không thể tải báo cáo hệ thống", "error");
                onClose?.();
            } finally {
                setLoading(false);
            }
        };
        fetchReport();
    }, [promotionId, showToast, onClose]);

    const formatDateTime = (dateStr) => {
        if (!dateStr) return "";
        return new Date(dateStr).toLocaleString("vi-VN");
    };

    const formatOrderDateTime = (dateStr) => {
        if (!dateStr) return "";
        const normalizedStr =
            typeof dateStr === "string" &&
            !dateStr.endsWith("Z") &&
            !/[+-]\d{2}:\d{2}$/.test(dateStr)
                ? `${dateStr}Z`
                : dateStr;
        const parsed = new Date(normalizedStr);
        const date = Number.isNaN(parsed.getTime()) ? new Date(dateStr) : parsed;
        if (Number.isNaN(date.getTime())) return String(dateStr);
        return date.toLocaleString("vi-VN", {
            timeZone: "Asia/Ho_Chi_Minh",
        });
    };

    const formatCurrency = (amount) =>
        `${Number(amount || 0).toLocaleString("vi-VN")}đ`;

    const getOrderStatusInfo = (status) => {
        switch (status) {
            case "pending":
                return { className: "order-status-pending", text: "Chờ xác nhận" };
            case "confirmed":
                return { className: "order-status-progress", text: "Đã xác nhận" };
            case "preparing":
                return { className: "order-status-progress", text: "Đang đóng gói" };
            case "shipping":
                return { className: "order-status-progress", text: "Đang giao" };
            case "delivered":
                return { className: "order-status-success", text: "Hoàn thành" };
            case "cancel_requested":
                return { className: "order-status-warning", text: "Yêu cầu đổi trả" };
            case "cancelled":
                return { className: "order-status-danger", text: "Đã hủy" };
            case "refunded":
                return { className: "order-status-danger", text: "Trả hàng" };
            default:
                return { className: "order-status-default", text: status || "Không rõ" };
        }
    };

    const getStatusInfo = (status) => {
        let className = "status-default";
        let text = status;

        switch (status) {
            case "PENDING":
                className = "status-pending";
                text = "CHỜ KÍCH HOẠT";
                break;
            case "ACTIVE":
                className = "status-active";
                text = "ĐANG DIỄN RA";
                break;
            case "INACTIVE":
                className = "status-inactive";
                text = "VÔ HIỆU HÓA";
                break;
            case "EXPIRED":
                className = "status-expired";
                text = "HẾT CHƯƠNG TRÌNH";
                break;
            default:
                break;
        }

        return { className, text };
    };

    return {
        report,
        loading,
        formatDateTime,
        formatOrderDateTime,
        formatCurrency,
        getOrderStatusInfo,
        getStatusInfo,
    };
};
