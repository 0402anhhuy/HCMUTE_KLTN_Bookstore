import { useNavigate } from "react-router-dom";
import {
    ShoppingCart,
    Star,
    Truck,
    RotateCcw,
    Zap,
    ChevronDown,
    ChevronUp,
    Heart,
    User,
    Building2,
    BookOpenText,
    Store,
    BookX,
    ShieldCheck,
    ArrowLeft,
} from "lucide-react";
import {
    Breadcrumb,
    RecommendationSection,
    BookCard,
    EmptyState,
    ProductImageGallery,
} from "@/components/common";
import { buildCategoryBreadcrumbs } from "@/utils/categoryTree";
import { useProductDetail } from "./useProductDetail";
import ProductDetailSkeleton from "./ProductDetailSkeleton";
import {
    filterReviewsByRating,
    formatReviewDate,
    getRatingCounts,
} from "./productReviews";
import "./ProductDetail.css";

const ProductDetail = () => {
    const navigate = useNavigate();
    const {
        product,
        similarProducts,
        qty,
        setQty,
        loading,
        reviews,
        averageRating,
        ratingFilter,
        setRatingFilter,
        productImages,
        isFavorite,
        formatPrice,
        discountPercent,
        originalPrice,
        salePrice,
        timeLeft,
        isDescExpanded,
        setIsDescExpanded,
        handleAddToCart,
        handleToggleFavorite,
        handleBuyNow,
        getProductImagesList,
    } = useProductDetail();

    if (loading) {
        return <ProductDetailSkeleton />;
    }

    if (!product) {
        return (
            <div className="page-container product-detail-notfound-container">
                <EmptyState
                    icon={BookX}
                    variant="danger"
                    title="Không tìm thấy sản phẩm"
                    description="Tựa sách bạn đang tìm kiếm có thể đã tạm thời ngừng kinh doanh hoặc liên kết không chính xác."
                    actionText="Quay lại kho sách"
                    onAction={() => navigate("/catalog")}
                    actionIcon={ArrowLeft}
                />
            </div>
        );
    }

    const breadcrumbItems = [
        { label: "Khám phá kho sách", path: "/catalog" },
        ...buildCategoryBreadcrumbs(product.category, product.name),
    ];

    return (
        <div className="page-container animate-fade-in product-detail-container">
            {/* Breadcrumb */}
            <div className="product-detail-breadcrumb-wrapper">
                <Breadcrumb items={breadcrumbItems} />
            </div>

            {/* Top Layout */}
            <div className="product-detail-main-layout">
                {/* CỘT TRÁI - KHUNG HÌNH VÀ THUMBNAILS (STICKY TRÊN DESKTOP) */}
                <ProductImageGallery
                    key={product.id}
                    images={productImages}
                    productName={product.name}
                    zoomHintText="Phóng to đọc thử"
                />

                {/* CỘT PHẢI - THÔNG TIN, VẬN CHUYỂN, CHI TIẾT & MÔ TẢ SẢN PHẨM */}
                <div className="product-detail-right-col">
                    {/* Card 1: Thông tin chính, giá, nút mua */}
                    <div className="product-detail-card-box product-detail-main-info-card">
                        <div className="product-detail-header-block">
                            <div className="product-detail-title-row">
                                <h1
                                    className="product-detail-book-title"
                                    style={{ textWrap: "balance" }}
                                >
                                    {product.name}
                                </h1>
                                <button
                                    type="button"
                                    onClick={handleToggleFavorite}
                                    className={`product-detail-btn-fav-round ${isFavorite ? "active" : ""
                                        }`}
                                    title={
                                        isFavorite ? "Bỏ thích" : "Yêu thích"
                                    }
                                    aria-label={
                                        isFavorite ? "Bỏ thích" : "Yêu thích"
                                    }
                                >
                                    <Heart
                                        size={18}
                                        fill={isFavorite ? "#ef4444" : "none"}
                                        color={
                                            isFavorite ? "#ef4444" : "#94a3b8"
                                        }
                                    />
                                </button>
                            </div>

                            <div className="product-detail-meta-line">
                                <span className="product-detail-meta-item">
                                    <Store size={15} color="#0a422d" />
                                    <span>
                                        Nhà cung cấp:{" "}
                                        <strong>
                                            {product.supplierName ||
                                                "Chưa cập nhật"}
                                        </strong>
                                    </span>
                                </span>
                                <span className="product-detail-meta-item">
                                    <User size={15} color="#0a422d" />
                                    <span>
                                        Tác giả:{" "}
                                        <strong>
                                            {product.author ||
                                                "Chưa rõ tác giả"}
                                        </strong>
                                    </span>
                                </span>
                                <span className="product-detail-meta-item">
                                    <Building2 size={15} color="#0a422d" />
                                    <span>
                                        Nhà xuất bản:{" "}
                                        <strong>
                                            {product.publisher ||
                                                "Chưa cập nhật"}
                                        </strong>
                                    </span>
                                </span>
                                <span className="product-detail-meta-item">
                                    <BookOpenText size={15} color="#0a422d" />
                                    <span>
                                        Hình thức bìa:{" "}
                                        <strong>
                                            {product.format || "Chưa cập nhật"}
                                        </strong>
                                    </span>
                                </span>
                            </div>

                            <div className="product-detail-rating-meta-row">
                                <div className="product-detail-stars-list">
                                    {[1, 2, 3, 4, 5].map((i) => (
                                        <Star
                                            key={i}
                                            size={14}
                                            fill={
                                                averageRating >= i
                                                    ? "#ecc94b"
                                                    : "none"
                                            }
                                            stroke={
                                                averageRating >= i
                                                    ? "none"
                                                    : "#cbd5e1"
                                            }
                                        />
                                    ))}
                                </div>
                                <span className="product-detail-review-count-text">
                                    ({reviews.length} đánh giá)
                                </span>
                                <span className="product-detail-divider-dot">
                                    |
                                </span>
                                <span className="product-detail-sold-stat">
                                    Còn lại:{" "}
                                    <strong>{product.stockQuantity}</strong>
                                </span>
                            </div>
                        </div>

                        {/* Flash Sale Banner */}
                        {discountPercent > 0 && (
                            <div className="product-detail-flashsale-banner">
                                <div className="product-detail-flashsale-label">
                                    <Zap size={16} fill="#ffffff" /> FLASH SALE
                                </div>
                                <div className="product-detail-flashsale-timer tabular-nums">
                                    <span>Kết thúc trong</span>
                                    <span className="timer-badge">
                                        {timeLeft.hours}
                                    </span>{" "}
                                    :
                                    <span className="timer-badge">
                                        {timeLeft.minutes}
                                    </span>{" "}
                                    :
                                    <span className="timer-badge">
                                        {timeLeft.seconds}
                                    </span>
                                </div>
                            </div>
                        )}

                        {/* Giá tiền */}
                        <div className="product-detail-pricing-box tabular-nums">
                            <span className="product-detail-sale-price">
                                {formatPrice(salePrice)}
                            </span>
                            {originalPrice && (
                                <span className="product-detail-old-price">
                                    {formatPrice(originalPrice)}
                                </span>
                            )}
                            {discountPercent > 0 && (
                                <span className="product-detail-discount-tag">
                                    -{discountPercent}%
                                </span>
                            )}
                        </div>

                        {/* Số lượng */}
                        <div className="product-detail-quantity-row">
                            <span className="product-detail-qty-title">
                                Số lượng:
                            </span>
                            <div className="product-detail-qty-picker">
                                <button
                                    type="button"
                                    onClick={() => setQty(Math.max(1, qty - 1))}
                                    className="qty-picker-btn"
                                    aria-label="Giảm số lượng"
                                >
                                    <span>-</span>
                                </button>
                                <input
                                    type="number"
                                    min="1"
                                    max={product.stockQuantity || 99}
                                    value={qty}
                                    onChange={(e) => {
                                        const val = parseInt(e.target.value, 10);
                                        if (!isNaN(val) && val >= 1) {
                                            setQty(Math.min(product.stockQuantity || 99, val));
                                        }
                                    }}
                                    className="qty-picker-val qty-picker-input tabular-nums"
                                    aria-label="Số lượng sản phẩm"
                                />
                                <button
                                    type="button"
                                    onClick={() =>
                                        setQty(
                                            Math.min(
                                                product.stockQuantity || 99,
                                                qty + 1,
                                            ),
                                        )
                                    }
                                    className="qty-picker-btn"
                                    disabled={qty >= product.stockQuantity}
                                    aria-label="Tăng số lượng"
                                >
                                    <span>+</span>
                                </button>
                            </div>
                        </div>

                        {/* CTA Buttons */}
                        <div className="product-detail-cta-group">
                            <button
                                type="button"
                                onClick={handleAddToCart}
                                disabled={product.stockQuantity === 0}
                                className="product-detail-btn-outline-cart"
                            >
                                <ShoppingCart size={18} /> Thêm vào giỏ hàng
                            </button>
                            <button
                                type="button"
                                onClick={handleBuyNow}
                                disabled={product.stockQuantity === 0}
                                className="product-detail-btn-solid-buy"
                            >
                                {product.stockQuantity === 0 ? "Hết hàng" : "Mua ngay"}
                            </button>
                        </div>

                        {/* Trust Badges Bar (Gắn liền với card mua hàng để tối ưu conversion) */}
                        <div className="product-detail-trust-badges">
                            <div className="trust-badge-item">
                                <Truck size={16} className="trust-badge-icon" />
                                <span>Giao nhanh toàn quốc</span>
                            </div>
                            <div className="trust-badge-item">
                                <RotateCcw size={16} className="trust-badge-icon" />
                                <span>Đổi trả 07 ngày</span>
                            </div>
                            <div className="trust-badge-item">
                                <ShieldCheck size={16} className="trust-badge-icon" />
                                <span>Sách chính hãng 100%</span>
                            </div>
                        </div>
                    </div>

                    {/* Card 2: Thông tin chi tiết (Bảng thông số) */}
                    <div className="product-detail-card-box">
                        <h4 className="product-detail-card-heading">
                            Thông tin chi tiết
                        </h4>
                        <table className="product-detail-specs-table">
                            <tbody>
                                <tr>
                                    <td className="spec-name">Nhà cung cấp</td>
                                    <td className="spec-value">
                                        {product.supplierName || "Chưa cập nhật"}
                                    </td>
                                </tr>
                                <tr>
                                    <td className="spec-name">Tác giả</td>
                                    <td className="spec-value">
                                        {product.author || "Chưa cập nhật"}
                                    </td>
                                </tr>
                                {product.translator && (
                                    <tr>
                                        <td className="spec-name">
                                            Người dịch
                                        </td>
                                        <td className="spec-value">
                                            {product.translator}
                                        </td>
                                    </tr>
                                )}
                                <tr>
                                    <td className="spec-name">Nhà xuất bản</td>
                                    <td className="spec-value">
                                        {product.publisher || "Chưa cập nhật"}
                                    </td>
                                </tr>
                                <tr>
                                    <td className="spec-name">Năm xuất bản</td>
                                    <td className="spec-value">
                                        {product.publicationYear ||
                                            "Chưa cập nhật"}
                                    </td>
                                </tr>
                                <tr>
                                    <td className="spec-name">Ngôn ngữ</td>
                                    <td className="spec-value">
                                        {product.language || "Tiếng Việt"}
                                    </td>
                                </tr>
                                <tr>
                                    <td className="spec-name">
                                        Trọng lượng (gr)
                                    </td>
                                    <td className="spec-value">
                                        {product.weight || "Chưa cập nhật"}
                                    </td>
                                </tr>
                                <tr>
                                    <td className="spec-name">
                                        Kích thước bao bì
                                    </td>
                                    <td className="spec-value">
                                        {product.dimensions || "Chưa cập nhật"}
                                    </td>
                                </tr>
                                <tr>
                                    <td className="spec-name">Số trang</td>
                                    <td className="spec-value">
                                        {product.page || "Chưa cập nhật"}
                                    </td>
                                </tr>
                                <tr>
                                    <td className="spec-name">Hình thức</td>
                                    <td className="spec-value">
                                        {product.format || "Chưa cập nhật"}
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>

                    {/* Card 3: Mô tả sản phẩm */}
                    <div className="product-detail-card-box">
                        <h4 className="product-detail-card-heading">
                            Mô tả sản phẩm
                        </h4>
                        <div className="product-detail-desc-content">
                            <h5 className="product-detail-desc-book-name">
                                {product.name}
                            </h5>
                            <div
                                className={`product-detail-desc-text ${!isDescExpanded ? "collapsed" : ""
                                    }`}
                            >
                                {product.description ||
                                    "Chưa có mô tả cho tác phẩm này."}
                            </div>
                            {product.description &&
                                product.description.length > 100 && (
                                    <div className="product-detail-desc-toggle-wrapper">
                                        <button
                                            type="button"
                                            className="product-detail-btn-toggle-desc"
                                            onClick={() =>
                                                setIsDescExpanded(
                                                    !isDescExpanded,
                                                )
                                            }
                                        >
                                            {isDescExpanded ? (
                                                <>
                                                    Thu gọn{" "}
                                                    <ChevronUp size={16} />
                                                </>
                                            ) : (
                                                <>
                                                    Xem thêm{" "}
                                                    <ChevronDown size={16} />
                                                </>
                                            )}
                                        </button>
                                    </div>
                                )}
                        </div>
                    </div>
                </div>
            </div>

            {/* Đánh giá sản phẩm */}
            <div className="product-detail-section-card">
                <h3 className="product-detail-section-heading">
                    Đánh giá sản phẩm
                </h3>
                <div className="product-detail-review-summary-row">
                    <div className="product-detail-score-box">
                        <span className="big-score tabular-nums">
                            {averageRating > 0 ? averageRating.toFixed(1) : "0"}
                            <small>/5</small>
                        </span>
                        <div className="score-stars">
                            {[1, 2, 3, 4, 5].map((i) => (
                                <Star
                                    key={i}
                                    size={16}
                                    fill={
                                        averageRating >= i ? "#ecc94b" : "none"
                                    }
                                    stroke={
                                        averageRating >= i ? "none" : "#cbd5e1"
                                    }
                                />
                            ))}
                        </div>
                        <span className="score-count">
                            {reviews.length} đánh giá
                        </span>
                    </div>

                    {reviews.length === 0 ? (
                        <div className="product-detail-reviews-empty">
                            Chưa có đánh giá nào cho sản phẩm này.
                        </div>
                    ) : (
                        <div className="product-detail-review-filter-bar">
                            {(() => {
                                const counts = getRatingCounts(reviews);
                                const options = [
                                    { label: "Tất cả", count: reviews.length },
                                    ...[5, 4, 3, 2, 1].map((s) => ({
                                        label: `${s} sao`,
                                        count: counts[s],
                                    })),
                                ];
                                return options.map((opt) => (
                                    <button
                                        key={opt.label}
                                        type="button"
                                        onClick={() => setRatingFilter(opt.label)}
                                        className={`product-detail-review-filter-chip ${ratingFilter === opt.label ? "active" : ""
                                            }`}
                                    >
                                        {opt.label} ({opt.count})
                                    </button>
                                ));
                            })()}
                        </div>
                    )}
                </div>

                {reviews.length > 0 && (() => {
                    const visibleReviews = filterReviewsByRating(reviews, ratingFilter);
                    if (visibleReviews.length === 0) {
                        return (
                            <div className="product-detail-reviews-empty" style={{ marginTop: "16px" }}>
                                Chưa có đánh giá nào ở mức {ratingFilter}.
                            </div>
                        );
                    }
                    return (
                        <div className="product-detail-reviews-list">
                            {visibleReviews.map((rev) => {
                                const reviewerName = rev.user?.fullName || "Độc giả BookStore";
                                const initials = reviewerName.trim().charAt(0).toUpperCase() || "Đ";
                                const dateLabel = formatReviewDate(rev.reviewedAt);
                                return (
                                    <div key={rev.id} className="product-detail-review-card">
                                        <div className="product-detail-review-card-header">
                                            <div className="product-detail-reviewer-info">
                                                <div className="product-detail-reviewer-avatar">
                                                    {initials}
                                                </div>
                                                <div>
                                                    <div className="product-detail-reviewer-name">
                                                        {reviewerName}
                                                    </div>
                                                    {dateLabel && (
                                                        <div className="product-detail-review-date">
                                                            {dateLabel}
                                                        </div>
                                                    )}
                                                </div>
                                            </div>
                                            <div className="product-detail-review-stars">
                                                {[1, 2, 3, 4, 5].map((s) => (
                                                    <Star
                                                        key={s}
                                                        size={14}
                                                        fill={(rev.rating || 0) >= s ? "#f59e0b" : "none"}
                                                        stroke={(rev.rating || 0) >= s ? "none" : "#cbd5e1"}
                                                    />
                                                ))}
                                            </div>
                                        </div>

                                        {rev.comment && (
                                            <p className="product-detail-review-comment">
                                                {rev.comment}
                                            </p>
                                        )}

                                        {rev.reply && (
                                            <div className="product-detail-review-reply-box">
                                                <div className="product-detail-review-reply-label">
                                                    Phản hồi từ BookStore
                                                </div>
                                                <div className="product-detail-review-reply-text">
                                                    {rev.reply}
                                                </div>
                                            </div>
                                        )}
                                    </div>
                                );
                            })}
                        </div>
                    );
                })()}
            </div>

            {/* Sản phẩm tương tự */}
            {similarProducts.length > 0 && (
                <div className="product-detail-section-card">
                    <h3 className="product-detail-section-heading">
                        Sản phẩm tương tự
                    </h3>
                    <div className="product-detail-similar-grid">
                        {similarProducts.slice(0, 5).map((simProd) => {
                            const simImgs = getProductImagesList(simProd);
                            return (
                                <BookCard
                                    key={simProd.id}
                                    product={simProd}
                                    openProductDetail={(p) => navigate(`/product/${p.id}`)}
                                    addToCart={handleAddToCart}
                                    formatPrice={formatPrice}
                                    getProductImage={() => simImgs[0] || simProd.imageUrl}
                                />
                            );
                        })}
                    </div>
                </div>
            )}

            <RecommendationSection title="GỢI Ý CHO BẠN" limit={10} />

            {/* MOBILE STICKY BOTTOM ACTION BAR (iPhone 14 Pro Max & Mobile devices) */}
            <div className="product-detail-mobile-sticky-bar">
                <div className="mobile-sticky-price-wrap tabular-nums">
                    <span className="mobile-sticky-price">
                        {formatPrice(salePrice)}
                    </span>
                    {originalPrice && (
                        <span className="mobile-sticky-old-price">
                            {formatPrice(originalPrice)}
                        </span>
                    )}
                </div>
                <div className="mobile-sticky-cta-wrap">
                    <button
                        type="button"
                        disabled={product.stockQuantity === 0}
                        onClick={handleAddToCart}
                        className="mobile-sticky-btn-cart"
                        title="Thêm vào giỏ"
                        aria-label="Thêm vào giỏ hàng"
                    >
                        <ShoppingCart size={18} />
                    </button>
                    <button
                        type="button"
                        disabled={product.stockQuantity === 0}
                        onClick={handleBuyNow}
                        className="mobile-sticky-btn-buy"
                    >
                        {product.stockQuantity === 0 ? "Hết hàng" : "Mua ngay"}
                    </button>
                </div>
            </div>
        </div>
    );
};

export default ProductDetail;
