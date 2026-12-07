import { ArrowLeft, Check, X, Layers } from "lucide-react";
import { ProductImageGallery } from "@/components/common";
import { getCategoryPath } from "@/utils/categoryTree";
import { useAdminDetailProduct } from "./useAdminDetailProduct";
import "./AdminDetailProduct.css";

const AdminDetailProduct = ({ productId, onBack, loadMainData }) => {
    const {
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
    } = useAdminDetailProduct({ productId, onBack, loadMainData });

    if (loading) {
        return (
            <div className="admin-detail-product-state">
                <div className="admin-detail-spinner" />
                <p>Đang tải thông tin sản phẩm...</p>
            </div>
        );
    }

    if (!product) {
        return (
            <div className="admin-detail-product-state error">
                <p>Không tìm thấy thông tin sản phẩm!</p>
                <button
                    type="button"
                    onClick={onBack}
                    className="admin-detail-product-back-btn"
                >
                    <ArrowLeft size={16} /> Quay lại danh sách
                </button>
            </div>
        );
    }

    const isPending = product.status === "PENDING";
    const isActive = product.status === "ACTIVE";
    const isRejected = product.status === "REJECTED";

    return (
        <div className="admin-detail-product-container">
            {/* Top Navigation */}
            <div className="admin-detail-nav-bar">
                <button
                    type="button"
                    onClick={onBack}
                    className="admin-detail-product-back-btn"
                >
                    <ArrowLeft size={16} />
                    <span>Quay lại danh sách sản phẩm</span>
                </button>
            </div>

            {/* Main Detail Card */}
            <div className="admin-detail-product-card">
                {/* Header inside card */}
                <div className="admin-detail-product-card-header">
                    <div className="admin-detail-product-id-wrapper">
                        <Layers size={18} className="admin-detail-id-icon" />
                        <span className="admin-detail-product-id-text">
                            SẢN PHẨM #{product.id}
                        </span>
                    </div>
                    <div className="admin-detail-product-badges-group">
                        <span
                            className={`admin-detail-status-pill ${
                                isActive
                                    ? "active"
                                    : isPending
                                    ? "pending"
                                    : isRejected
                                    ? "rejected"
                                    : "inactive"
                            }`}
                        >
                            <span className="admin-status-dot" />
                            {isActive
                                ? "Đã duyệt"
                                : isPending
                                ? "Chờ duyệt"
                                : isRejected
                                ? "Bị từ chối"
                                : "Tạm ẩn"}
                        </span>
                        <span className="admin-detail-product-category-badge">
                            {getCategoryPath(product.category) ||
                                product.category?.name ||
                                "Chưa phân loại"}
                        </span>
                    </div>
                </div>

                {/* Body Content */}
                <div className="admin-detail-product-body">
                    {/* Left Gallery (4 ảnh + Lightbox phóng to như trang chi tiết) */}
                    <ProductImageGallery
                        key={product.id}
                        images={images}
                        productName={product.name}
                        className="admin-detail-gallery-col"
                        zoomHintText="Phóng to kiểm duyệt ảnh"
                    />

                    {/* Right Details */}
                    <div className="admin-detail-product-info-panel">
                        <h2 className="admin-detail-product-name">
                            {product.name}
                        </h2>
                        <div className="admin-detail-product-author-wrap">
                            <span className="admin-detail-author-label">Tác giả:</span>
                            <span className="admin-detail-product-author">
                                {product.author || "Đang cập nhật"}
                            </span>
                        </div>

                        {/* Price & Stock highlight box */}
                        <div className="admin-detail-price-box">
                            <div>
                                <div className="admin-detail-box-label">ĐƠN GIÁ NIÊM YẾT</div>
                                <div className="admin-detail-product-price">
                                    {product.price?.toLocaleString("vi-VN")}₫
                                </div>
                            </div>
                            <div className="admin-detail-box-divider" />
                            <div>
                                <div className="admin-detail-box-label">TỒN KHO</div>
                                <div className="admin-detail-product-stock">
                                    {product.stockQuantity || 0} <span className="stock-unit">cuốn</span>
                                </div>
                            </div>
                        </div>

                        {isRejected && product.rejectionReason && (
                            <div className="admin-detail-rejection-banner">
                                <strong>Lý do từ chối:</strong> {product.rejectionReason}
                            </div>
                        )}

                        {/* Description Section */}
                        <div className="admin-detail-section-title">Mô tả sản phẩm</div>
                        <div className="admin-detail-product-description">
                            {product.description || "Chưa có nội dung mô tả cho sản phẩm này."}
                        </div>

                        {/* Specifications Grid */}
                        <div className="admin-detail-section-title">Thông số xuất bản</div>
                        <div className="admin-detail-product-specs-grid">
                            <div className="admin-detail-product-spec-item">
                                <span className="spec-label">Nhà xuất bản:</span>
                                <span className="spec-value">{product.publisher || "Đang cập nhật"}</span>
                            </div>
                            <div className="admin-detail-product-spec-item">
                                <span className="spec-label">Dịch giả:</span>
                                <span className="spec-value">{product.translator || "Đang cập nhật"}</span>
                            </div>
                            <div className="admin-detail-product-spec-item">
                                <span className="spec-label">Nhà cung cấp:</span>
                                <span className="spec-value">{product.supplierName || "Đang cập nhật"}</span>
                            </div>
                            <div className="admin-detail-product-spec-item">
                                <span className="spec-label">Năm XB:</span>
                                <span className="spec-value">{product.publicationYear || "Đang cập nhật"}</span>
                            </div>
                            <div className="admin-detail-product-spec-item">
                                <span className="spec-label">Số trang:</span>
                                <span className="spec-value">{product.page || "Đang cập nhật"}</span>
                            </div>
                            <div className="admin-detail-product-spec-item">
                                <span className="spec-label">Ngôn ngữ:</span>
                                <span className="spec-value">{product.language || "Đang cập nhật"}</span>
                            </div>
                            <div className="admin-detail-product-spec-item">
                                <span className="spec-label">Định dạng:</span>
                                <span className="spec-value">{product.format || "Đang cập nhật"}</span>
                            </div>
                            <div className="admin-detail-product-spec-item">
                                <span className="spec-label">Kích thước:</span>
                                <span className="spec-value">{product.dimensions || "Đang cập nhật"}</span>
                            </div>
                            <div className="admin-detail-product-spec-item">
                                <span className="spec-label">Trọng lượng:</span>
                                <span className="spec-value">
                                    {product.weight ? `${product.weight} g` : "Đang cập nhật"}
                                </span>
                            </div>
                            <div className="admin-detail-product-spec-item">
                                <span className="spec-label">Mã ISBN:</span>
                                <span className="spec-value isbn">{product.isbn || "Đang cập nhật"}</span>
                            </div>
                        </div>
                    </div>
                </div>

                {/* Footer Actions */}
                <div className="admin-detail-product-footer">
                    {isPending ? (
                        <>
                            <button
                                type="button"
                                onClick={openRejectModal}
                                className="admin-detail-product-btn-reject"
                            >
                                <X size={16} />
                                <span>Từ chối sản phẩm</span>
                            </button>
                            <button
                                type="button"
                                onClick={handleApprove}
                                className="admin-detail-product-btn-approve"
                            >
                                <Check size={16} />
                                <span>Phê duyệt sản phẩm</span>
                            </button>
                        </>
                    ) : isActive ? (
                        <button
                            type="button"
                            onClick={handleDeactivate}
                            className="admin-detail-product-btn-reject"
                            title="Tạm ẩn sản phẩm khỏi sàn bán"
                        >
                            <X size={16} />
                            <span>Tạm ẩn (Ngừng bán)</span>
                        </button>
                    ) : (
                        <button
                            type="button"
                            onClick={handleApprove}
                            className="admin-detail-product-btn-approve"
                        >
                            <Check size={16} />
                            <span>Mở bán lại</span>
                        </button>
                    )}
                </div>
            </div>

            {isRejectModalOpen && (
                <div className="admin-detail-modal-overlay" role="dialog" aria-modal="true">
                    <div className="admin-detail-modal">
                        <div className="admin-detail-modal-header">
                            <h3>Từ chối duyệt sản phẩm</h3>
                            <button
                                type="button"
                                onClick={closeRejectModal}
                                className="admin-detail-modal-close"
                                aria-label="Đóng"
                            >
                                <X size={20} />
                            </button>
                        </div>
                        <form onSubmit={handleConfirmReject}>
                            <div className="admin-detail-modal-body">
                                <p className="admin-detail-modal-desc">
                                    Vui lòng nhập lý do từ chối sản phẩm{" "}
                                    <strong>{product.name}</strong> để Manager chỉnh sửa và gửi duyệt lại.
                                </p>
                                <textarea
                                    rows={4}
                                    value={rejectReason}
                                    onChange={(e) => setRejectReason(e.target.value)}
                                    placeholder="Ví dụ: Ảnh bìa bị mờ, thiếu thông tin ISBN..."
                                    className="admin-detail-modal-textarea"
                                    autoFocus
                                />
                                {rejectError && (
                                    <p className="admin-detail-modal-error">{rejectError}</p>
                                )}
                            </div>
                            <div className="admin-detail-modal-footer">
                                <button
                                    type="button"
                                    onClick={closeRejectModal}
                                    className="admin-detail-modal-cancel"
                                >
                                    Hủy bỏ
                                </button>
                                <button
                                    type="submit"
                                    disabled={submittingReject}
                                    className="admin-detail-modal-confirm"
                                >
                                    {submittingReject ? "Đang gửi..." : "Xác nhận từ chối"}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
};

export default AdminDetailProduct;
