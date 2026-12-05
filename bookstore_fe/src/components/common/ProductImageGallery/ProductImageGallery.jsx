import { useState, useEffect } from "react";
import { createPortal } from "react-dom";
import {
    BookOpen,
    ChevronLeft,
    ChevronRight,
    Maximize2,
    X,
    ZoomIn,
    ZoomOut,
} from "lucide-react";
import { MAX_PRODUCT_IMAGES } from "@/utils/productImages";
import "./ProductImageGallery.css";

const ZOOM_LEVELS = [1.0, 1.25, 1.5, 1.75, 2.0, 2.5, 3.0];

const getClampedPan = (pos, currentZoom) => {
    if (currentZoom <= 1.0) return { x: 0, y: 0 };
    const maxOffsetFactor = 0.5 * (currentZoom - 1);
    const isMobileViewport = window.innerWidth <= 768;
    const maxX = window.innerWidth * maxOffsetFactor;
    const maxY = window.innerHeight * maxOffsetFactor;
    return {
        x: isMobileViewport ? Math.max(-maxX, Math.min(maxX, pos.x)) : 0,
        y: Math.max(-maxY, Math.min(maxY, pos.y)),
    };
};

/**
 * Hiển thị khung ảnh bìa, dải tối đa 4 ảnh thumbnail (+N nếu nhiều hơn)
 * và modal Lightbox phóng to/kéo ảnh dùng chung cho chi tiết & kiểm duyệt sản phẩm.
 */
const ProductImageGallery = ({
    images = [],
    productName = "",
    className = "",
    zoomHintText = "Phóng to xem chi tiết",
}) => {
    const validImages = Array.isArray(images) ? images.filter(Boolean) : [];
    const totalImagesCount = validImages.length;
    const [activeImageIdx, setActiveImageIdx] = useState(0);
    const [isLightboxOpen, setIsLightboxOpen] = useState(false);
    const [lightboxIdx, setLightboxIdx] = useState(0);
    const [zoomLevel, setZoomLevel] = useState(1.0);
    const [panPosition, setPanPosition] = useState({ x: 0, y: 0 });
    const [isDragging, setIsDragging] = useState(false);
    const [dragStart, setDragStart] = useState({ x: 0, y: 0 });
    const [hasDragged, setHasDragged] = useState(false);
    const [brokenMainUrl, setBrokenMainUrl] = useState(null);

    const safeActiveIdx = activeImageIdx < totalImagesCount ? activeImageIdx : 0;
    const safeLightboxIdx = lightboxIdx < totalImagesCount ? lightboxIdx : 0;
    const activeUrl = validImages[safeActiveIdx] || "";
    const hasMoreThumbs = totalImagesCount > MAX_PRODUCT_IMAGES;
    const visibleThumbs = hasMoreThumbs
        ? validImages.slice(0, MAX_PRODUCT_IMAGES)
        : validImages;
    const remainingCount = totalImagesCount - (MAX_PRODUCT_IMAGES - 1);

    const resetPan = () => {
        setPanPosition({ x: 0, y: 0 });
        setIsDragging(false);
        setHasDragged(false);
    };

    const resetZoom = () => {
        setZoomLevel(1.0);
        resetPan();
    };

    const openLightbox = (idx = 0) => {
        if (totalImagesCount === 0) return;
        setLightboxIdx(idx < totalImagesCount ? idx : 0);
        resetZoom();
        setIsLightboxOpen(true);
    };

    const closeLightbox = () => {
        setIsLightboxOpen(false);
        resetZoom();
    };

    useEffect(() => {
        if (!isLightboxOpen) return;
        const onKeyDown = (e) => {
            if (e.key === "Escape") {
                setIsLightboxOpen(false);
                setZoomLevel(1.0);
                setPanPosition({ x: 0, y: 0 });
                setIsDragging(false);
                setHasDragged(false);
            }
        };
        document.addEventListener("keydown", onKeyDown);
        return () => document.removeEventListener("keydown", onKeyDown);
    }, [isLightboxOpen]);

    const zoomIn = () => {
        setZoomLevel((prev) => {
            const nextIdx = ZOOM_LEVELS.findIndex((val) => val > prev + 0.001);
            return nextIdx !== -1 ? ZOOM_LEVELS[nextIdx] : prev;
        });
    };

    const zoomOut = () => {
        resetPan();
        setZoomLevel((prev) => {
            const reversedIdx = [...ZOOM_LEVELS]
                .reverse()
                .findIndex((val) => val < prev - 0.001);
            if (reversedIdx !== -1) {
                return ZOOM_LEVELS[ZOOM_LEVELS.length - 1 - reversedIdx];
            }
            return 1.0;
        });
    };

    const nextLightboxImage = () => {
        resetZoom();
        setLightboxIdx((prev) => (prev + 1) % totalImagesCount);
    };

    const prevLightboxImage = () => {
        resetZoom();
        setLightboxIdx(
            (prev) => (prev - 1 + totalImagesCount) % totalImagesCount,
        );
    };

    const handleImageClick = (e) => {
        if (hasDragged) {
            e?.stopPropagation?.();
            setHasDragged(false);
            return;
        }
        setZoomLevel((prev) => {
            if (prev > 1.0) {
                resetPan();
                return 1.0;
            }
            return 1.5;
        });
    };

    const startDrag = (clientX, clientY) => {
        if (zoomLevel <= 1.0) return;
        setIsDragging(true);
        setHasDragged(false);
        setDragStart({ x: clientX - panPosition.x, y: clientY - panPosition.y });
    };

    const moveDrag = (clientX, clientY) => {
        if (!isDragging || zoomLevel <= 1.0) return;
        const isMobileViewport = window.innerWidth <= 768;
        const newX = isMobileViewport ? clientX - dragStart.x : 0;
        const newY = clientY - dragStart.y;
        if (
            Math.abs(newX - panPosition.x) > 3 ||
            Math.abs(newY - panPosition.y) > 3
        ) {
            setHasDragged(true);
        }
        setPanPosition({ x: newX, y: newY });
    };

    const endDrag = () => {
        if (!isDragging) return;
        setIsDragging(false);
        setPanPosition((prev) => getClampedPan(prev, zoomLevel));
    };

    return (
        <>
            <div className={`product-detail-left-card ${className}`.trim()}>
                <div
                    className={`product-detail-main-cover-box group ${
                        totalImagesCount === 0 ? "is-empty" : ""
                    }`}
                    onClick={() => openLightbox(safeActiveIdx)}
                    title={totalImagesCount > 0 ? zoomHintText : undefined}
                >
                    {activeUrl && brokenMainUrl !== activeUrl ? (
                        <>
                            <img
                                src={activeUrl}
                                alt={productName || "Ảnh sản phẩm"}
                                className="product-detail-main-cover-img"
                                onError={() => setBrokenMainUrl(activeUrl)}
                            />
                            <div className="product-detail-cover-hover-hint">
                                <Maximize2 size={16} /> {zoomHintText}
                            </div>
                        </>
                    ) : (
                        <div className="product-detail-cover-placeholder">
                            <BookOpen size={48} color="#94a3b8" />
                            <span>Không có ảnh bìa</span>
                        </div>
                    )}
                </div>

                {totalImagesCount > 0 && (
                    <div className="product-detail-thumbs-strip">
                        {visibleThumbs.map((url, idx) => {
                            const isFourthItemWithMore =
                                hasMoreThumbs && idx === MAX_PRODUCT_IMAGES - 1;
                            return (
                                <div
                                    key={`${url}-${idx}`}
                                    onClick={() => {
                                        setBrokenMainUrl(null);
                                        if (isFourthItemWithMore) {
                                            openLightbox(MAX_PRODUCT_IMAGES - 1);
                                        } else {
                                            setActiveImageIdx(idx);
                                        }
                                    }}
                                    className={`product-detail-thumb-box ${
                                        safeActiveIdx === idx ? "active" : ""
                                    } ${isFourthItemWithMore ? "thumb-has-more" : ""}`}
                                >
                                    <img
                                        src={url}
                                        alt={`thumb-${idx + 1}`}
                                        className="product-detail-thumb-img"
                                    />
                                    {isFourthItemWithMore && (
                                        <div className="product-detail-thumb-overlay-more">
                                            <span>+{remainingCount}</span>
                                        </div>
                                    )}
                                </div>
                            );
                        })}
                    </div>
                )}
            </div>

            {isLightboxOpen &&
                totalImagesCount > 0 &&
                createPortal(
                    <div
                        className="product-detail-lightbox-overlay"
                        onClick={closeLightbox}
                    >
                        <div
                            className="product-detail-lightbox-card"
                            onClick={(e) => e.stopPropagation()}
                        >
                            <div className="product-detail-lightbox-header">
                                <div className="lightbox-title-box">
                                    <span className="lightbox-book-title">
                                        {productName}
                                    </span>
                                    <span className="lightbox-page-badge">
                                        Ảnh {safeLightboxIdx + 1} /{" "}
                                        {totalImagesCount}
                                    </span>
                                </div>
                                <div className="lightbox-actions-group">
                                    <div className="lightbox-zoom-controller">
                                        <button
                                            type="button"
                                            onClick={zoomOut}
                                            disabled={zoomLevel <= 1.0}
                                            className="lightbox-zoom-btn"
                                            title="Thu nhỏ về 100%"
                                            aria-label="Thu nhỏ"
                                        >
                                            <ZoomOut size={18} />
                                        </button>
                                        <span
                                            className="lightbox-zoom-label tabular-nums"
                                            onClick={resetZoom}
                                            title="Nhấp để đặt lại về 100%"
                                        >
                                            {Math.round(zoomLevel * 100)}%
                                        </span>
                                        <button
                                            type="button"
                                            onClick={zoomIn}
                                            disabled={zoomLevel >= 3.0}
                                            className="lightbox-zoom-btn"
                                            title="Phóng to"
                                            aria-label="Phóng to"
                                        >
                                            <ZoomIn size={18} />
                                        </button>
                                    </div>
                                    <button
                                        type="button"
                                        onClick={closeLightbox}
                                        className="lightbox-close-btn"
                                        title="Đóng preview"
                                        aria-label="Đóng preview"
                                    >
                                        <X size={22} />
                                    </button>
                                </div>
                            </div>

                            <div className="product-detail-lightbox-stage">
                                {totalImagesCount > 1 && (
                                    <button
                                        type="button"
                                        onClick={prevLightboxImage}
                                        className="lightbox-arrow-btn prev"
                                        title="Ảnh trước"
                                        aria-label="Ảnh trước"
                                    >
                                        <ChevronLeft size={36} />
                                    </button>
                                )}

                                <div
                                    className={`lightbox-image-wrapper ${
                                        zoomLevel > 1 ? "can-drag" : ""
                                    } ${isDragging ? "dragging" : ""}`}
                                    onClick={handleImageClick}
                                    onMouseDown={(e) =>
                                        startDrag(e.clientX, e.clientY)
                                    }
                                    onMouseMove={(e) =>
                                        moveDrag(e.clientX, e.clientY)
                                    }
                                    onMouseUp={endDrag}
                                    onMouseLeave={endDrag}
                                    onTouchStart={(e) => {
                                        if (e.touches?.[0]) {
                                            startDrag(
                                                e.touches[0].clientX,
                                                e.touches[0].clientY,
                                            );
                                        }
                                    }}
                                    onTouchMove={(e) => {
                                        if (e.touches?.[0]) {
                                            moveDrag(
                                                e.touches[0].clientX,
                                                e.touches[0].clientY,
                                            );
                                        }
                                    }}
                                    onTouchEnd={endDrag}
                                >
                                    <img
                                        src={validImages[safeLightboxIdx]}
                                        alt={`Ảnh ${safeLightboxIdx + 1}`}
                                        className={`lightbox-main-img ${
                                            zoomLevel > 1.0 ? "zoomed" : ""
                                        }`}
                                        style={{
                                            transform: `translate(${panPosition.x}px, ${panPosition.y}px) scale(${zoomLevel})`,
                                            transition: isDragging
                                                ? "none"
                                                : "transform 0.35s cubic-bezier(0.25, 1, 0.5, 1)",
                                            cursor:
                                                zoomLevel > 1.0
                                                    ? isDragging
                                                        ? "grabbing"
                                                        : "grab"
                                                    : "zoom-in",
                                        }}
                                        draggable={false}
                                    />
                                </div>

                                {totalImagesCount > 1 && (
                                    <button
                                        type="button"
                                        onClick={nextLightboxImage}
                                        className="lightbox-arrow-btn next"
                                        title="Ảnh tiếp theo"
                                        aria-label="Ảnh tiếp theo"
                                    >
                                        <ChevronRight size={36} />
                                    </button>
                                )}
                            </div>

                            {totalImagesCount > 1 && (
                                <div className="product-detail-lightbox-thumbs-bar">
                                    {validImages.map((url, idx) => (
                                        <div
                                            key={`${url}-${idx}`}
                                            onClick={() => {
                                                setLightboxIdx(idx);
                                                resetZoom();
                                            }}
                                            className={`lightbox-mini-thumb ${
                                                safeLightboxIdx === idx
                                                    ? "active"
                                                    : ""
                                            }`}
                                        >
                                            <img
                                                src={url}
                                                alt={`thumb-${idx + 1}`}
                                            />
                                        </div>
                                    ))}
                                </div>
                            )}
                        </div>
                    </div>,
                    document.body,
                )}
        </>
    );
};

export default ProductImageGallery;
