import { X, Calendar, ShoppingCart, DollarSign, Package } from "lucide-react";
import { useAdminViewPromotion } from "./useAdminViewPromotion";
import "./AdminViewPromotion.css";

const AdminViewPromotion = ({ promotionId, onClose, showToast }) => {
    const {
        report,
        loading,
        formatDateTime,
        formatOrderDateTime,
        formatCurrency,
        getOrderStatusInfo,
        getStatusInfo,
    } = useAdminViewPromotion({ promotionId, onClose, showToast });
    const orders = report?.orders || [];

    return (
        <div className="admin-view-promotion-overlay">
            <div className="admin-view-promotion-modal">
                {/* Header */}
                <div className="admin-view-promotion-header">
                    <h2 className="admin-view-promotion-title">
                        Báo cáo Hiệu quả Khuyến mãi
                    </h2>
                    <button
                        type="button"
                        onClick={onClose}
                        className="admin-view-promotion-close-btn"
                    >
                        <X size={20} />
                    </button>
                </div>

                {/* Body */}
                <div className="admin-view-promotion-body">
                    {loading ? (
                        <div className="admin-view-promotion-loading">
                            Đang phân tích dữ liệu...
                        </div>
                    ) : report && report.promotion ? (
                        <div className="admin-view-promotion-content">
                            <div className="admin-view-promotion-heading-box">
                                <h3 className="admin-view-promotion-name">
                                    {report.promotion.title}
                                </h3>
                                <div>
                                    {(() => {
                                        const { className, text } = getStatusInfo(
                                            report.promotion.status
                                        );
                                        return (
                                            <span
                                                className={`admin-view-promotion-status-badge ${className}`}
                                            >
                                                {text}
                                            </span>
                                        );
                                    })()}
                                </div>
                            </div>

                            <div className="admin-view-promotion-grid">
                                <div className="admin-view-promotion-card">
                                    <div className="admin-view-promotion-icon-box icon-blue">
                                        <Calendar size={24} color="#3b82f6" />
                                    </div>
                                    <div>
                                        <p className="admin-view-promotion-card-label">
                                            Thời gian áp dụng
                                        </p>
                                        <p className="admin-view-promotion-card-text">
                                            {formatDateTime(report.promotion.startDate)}
                                            <br />
                                            đến {formatDateTime(report.promotion.endDate)}
                                        </p>
                                    </div>
                                </div>

                                <div className="admin-view-promotion-card">
                                    <div className="admin-view-promotion-icon-box icon-purple">
                                        <Package size={24} color="#8b5cf6" />
                                    </div>
                                    <div>
                                        <p className="admin-view-promotion-card-label">
                                            Phạm vi áp dụng
                                        </p>
                                        <p className="admin-view-promotion-card-text-lg">
                                            {report.promotion.applicableProducts?.length || 0} Sản phẩm
                                        </p>
                                    </div>
                                </div>

                                <div className="admin-view-promotion-card">
                                    <div className="admin-view-promotion-icon-box icon-green">
                                        <ShoppingCart size={24} color="#10b981" />
                                    </div>
                                    <div>
                                        <p className="admin-view-promotion-card-label">
                                            Tổng lượt sử dụng
                                        </p>
                                        <p className="admin-view-promotion-card-value">
                                            {report.totalUses}{" "}
                                            <span className="admin-view-promotion-card-unit">
                                                đơn hàng
                                            </span>
                                        </p>
                                    </div>
                                </div>

                                <div className="admin-view-promotion-card-revenue">
                                    <div className="admin-view-promotion-icon-box icon-amber">
                                        <DollarSign size={24} color="#f59e0b" />
                                    </div>
                                    <div>
                                        <p className="admin-view-promotion-card-label-amber">
                                            Doanh thu
                                        </p>
                                        <p className="admin-view-promotion-revenue-value">
                                            {report.totalRevenue?.toLocaleString()}đ
                                        </p>
                                    </div>
                                </div>
                            </div>

                            {/* Promotion Orders Section */}
                            <div className="admin-view-promotion-orders-section">
                                <h4 className="admin-view-promotion-orders-title">
                                    <ShoppingCart size={18} color="#7c3aed" /> Danh sách đơn hàng trong chương trình ({orders.length})
                                </h4>
                                {orders.length > 0 ? (
                                    <div className="admin-view-promotion-orders-list">
                                        {orders.map((order) => {
                                            const statusInfo = getOrderStatusInfo(order.status);
                                            const isExcluded = order.countedInRevenue === false;
                                            return (
                                                <div
                                                    key={order.id}
                                                    className={`admin-view-promotion-order-item ${isExcluded ? "excluded" : ""}`}
                                                >
                                                    <div className="admin-view-promotion-order-main">
                                                        <div className="admin-view-promotion-order-top">
                                                            <span className="admin-view-promotion-order-id">
                                                                #{order.id}
                                                            </span>
                                                            <span className="admin-view-promotion-order-customer">
                                                                {order.customerName || "Khách hàng"}
                                                            </span>
                                                        </div>
                                                        <div className="admin-view-promotion-order-meta">
                                                            {order.createdAt ? formatOrderDateTime(order.createdAt) : "Chưa rõ thời gian"}
                                                            {order.paymentMethod ? ` • ${order.paymentMethod}` : ""}
                                                        </div>
                                                    </div>

                                                    <div className="admin-view-promotion-order-right">
                                                        <span className={`admin-view-promotion-order-status ${statusInfo.className}`}>
                                                            {statusInfo.text}
                                                        </span>
                                                        <div className="admin-view-promotion-order-amount">
                                                            {formatCurrency(order.finalAmount)}
                                                        </div>
                                                        {isExcluded && (
                                                            <div className="admin-view-promotion-order-note">
                                                                Không tính doanh thu
                                                            </div>
                                                        )}
                                                    </div>
                                                </div>
                                            );
                                        })}
                                    </div>
                                ) : (
                                    <div className="admin-view-promotion-orders-empty">
                                        Chưa có đơn hàng nào sử dụng chương trình khuyến mãi này.
                                    </div>
                                )}
                            </div>
                        </div>
                    ) : null}
                </div>
            </div>
        </div>
    );
};

export default AdminViewPromotion;