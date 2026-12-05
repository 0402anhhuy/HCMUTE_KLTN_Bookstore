import { useEffect, useState } from "react";
import api from "@/services/api";
import { useApp } from "@/context/AppContext";
import { getProductImagesList } from "@/utils/productImages";

export const useAdminDetailProduct = ({ productId, onBack, loadMainData }) => {
    const { showToast } = useApp();
    const [product, setProduct] = useState(null);
    const [loading, setLoading] = useState(true);
    const [isRejectModalOpen, setIsRejectModalOpen] = useState(false);
    const [rejectReason, setRejectReason] = useState("");
    const [rejectError, setRejectError] = useState("");
    const [submittingReject, setSubmittingReject] = useState(false);

    useEffect(() => {
        const fetchProduct = async () => {
            try {
                const response = await api.get(`/products/${productId}`);
                setProduct(response.data);
            } catch (err) {
                console.error(err);
                showToast?.("Không thể tải chi tiết sản phẩm", "error");
            } finally {
                setLoading(false);
            }
        };
        if (productId) fetchProduct();
    }, [productId, showToast]);

    const updateProductStatus = async (statusPatch, successMessage, fallbackError) => {
        const categoryId = product?.category?.id;
        const url = categoryId
            ? `/products/${productId}?categoryId=${categoryId}`
            : `/products/${productId}`;
        try {
            await api.put(url, {
                ...product,
                ...statusPatch,
            });
            showToast?.(successMessage, "success");
            loadMainData?.();
            onBack?.();
            return true;
        } catch (err) {
            console.error(err);
            const message =
                err?.response?.data?.error ||
                err?.response?.data?.message ||
                fallbackError;
            showToast?.(message, "error");
            return false;
        }
    };

    const handleApprove = () =>
        updateProductStatus(
            { status: "ACTIVE", rejectionReason: null },
            "Đã duyệt sản phẩm thành công",
            "Lỗi khi duyệt sản phẩm",
        );

    const openRejectModal = () => {
        setRejectReason("");
        setRejectError("");
        setIsRejectModalOpen(true);
    };

    const closeRejectModal = () => {
        if (submittingReject) return;
        setIsRejectModalOpen(false);
        setRejectError("");
    };

    const handleConfirmReject = async (e) => {
        e?.preventDefault?.();
        const trimmedReason = rejectReason.trim();
        if (!trimmedReason) {
            setRejectError("Vui lòng nhập lý do từ chối sản phẩm.");
            return;
        }
        setSubmittingReject(true);
        try {
            const ok = await updateProductStatus(
                { status: "REJECTED", rejectionReason: trimmedReason },
                "Đã từ chối sản phẩm",
                "Lỗi khi từ chối sản phẩm",
            );
            if (ok) {
                setIsRejectModalOpen(false);
            }
        } finally {
            setSubmittingReject(false);
        }
    };

    const handleDeactivate = () =>
        updateProductStatus(
            { status: "INACTIVE" },
            "Đã tạm ẩn sản phẩm",
            "Lỗi khi cập nhật trạng thái sản phẩm",
        );

    const images = getProductImagesList(product);

    return {
        product,
        loading,
        images,
        isRejectModalOpen,
        rejectReason,
        rejectError,
        submittingReject,
        setRejectReason,
        openRejectModal,
        closeRejectModal,
        handleApprove,
        handleConfirmReject,
        handleDeactivate,
    };
};
