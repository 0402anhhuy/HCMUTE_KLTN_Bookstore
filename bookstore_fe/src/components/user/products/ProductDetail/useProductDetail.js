import { useState, useEffect, useMemo } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { useApp } from "@/context/AppContext";
import api from "@/services/api";
import {
    buildActivePromoDiscountMap,
    getProductDiscountPercent,
    getProductOriginalPrice,
    getProductSalePrice,
} from "@/utils/productPricing";
import { getProductImagesList } from "@/utils/productImages";

export const useProductDetail = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const { addToCart, favorites = [], addFavorite, removeFavorite } = useApp();

    const [product, setProduct] = useState(null);
    const [similarProducts, setSimilarProducts] = useState([]);
    const [qty, setQty] = useState(1);
    const [loading, setLoading] = useState(true);
    const [reviews, setReviews] = useState([]);
    const [ratingFilter, setRatingFilter] = useState("Tất cả");
    const [isDescExpanded, setIsDescExpanded] = useState(false);
    const [timeLeft, setTimeLeft] = useState({
        hours: "01",
        minutes: "36",
        seconds: "05",
    });

    useEffect(() => {
        const timer = setInterval(() => {
            const now = new Date();
            const midnight = new Date();
            midnight.setHours(24, 0, 0, 0);
            const diff = midnight - now;

            if (diff > 0) {
                const h = String(
                    Math.floor((diff / (1000 * 60 * 60)) % 24),
                ).padStart(2, "0");
                const m = String(
                    Math.floor((diff / (1000 * 60)) % 60),
                ).padStart(2, "0");
                const s = String(Math.floor((diff / 1000) % 60)).padStart(
                    2,
                    "0",
                );
                setTimeLeft({ hours: h, minutes: m, seconds: s });
            }
        }, 1000);
        return () => clearInterval(timer);
    }, []);

    useEffect(() => {
        const fetchProductDetail = async () => {
            setLoading(true);
            setQty(1);
            setRatingFilter("Tất cả");
            setIsDescExpanded(false);
            try {
                const prodRes = await api.get(`/products/${id}`);
                setProduct(prodRes.data);

                try {
                    const revRes = await api.get(`/reviews/product/${id}`);
                    setReviews(revRes.data || []);
                } catch (revErr) {
                    console.error("Lỗi lấy reviews:", revErr);
                    setReviews([]);
                }

                if (prodRes.data.category?.id) {
                    const simRes = await api.get(
                        `/products?categoryId=${prodRes.data.category.id}&size=6`,
                    );
                    setSimilarProducts(
                        (simRes.data.content || [])
                            .filter((p) => p.id !== prodRes.data.id)
                            .slice(0, 4),
                    );
                }
            } catch (e) {
                console.error(e);
            } finally {
                setLoading(false);
            }
        };

        if (id) fetchProductDetail();
    }, [id]);

    const [activePromo, setActivePromo] = useState(null);

    useEffect(() => {
        const checkPromo = async () => {
            try {
                const res = await api.get("/promotions/active");
                const promoMap = buildActivePromoDiscountMap(res.data || []);
                setActivePromo(promoMap.get(String(id)) || null);
            } catch (err) {
                console.error("Failed to check active promotions for product:", err);
                setActivePromo(null);
            }
        };

        if (id) {
            checkPromo();
        }
    }, [id]);

    const formatPrice = (price) => {
        return new Intl.NumberFormat("vi-VN", {
            style: "currency",
            currency: "VND",
        })
            .format(price || 0)
            .replace("₫", "đ");
    };

    const pricedProduct = useMemo(() => {
        if (!product) return null;
        if (!activePromo) return product;
        return {
            ...product,
            promotionDiscountPercent: activePromo.promotionDiscountPercent,
            promotionUnitDiscount: activePromo.promotionUnitDiscount,
        };
    }, [product, activePromo]);

    const discountPercent = getProductDiscountPercent(pricedProduct);
    const originalPrice = getProductOriginalPrice(pricedProduct, discountPercent);
    const salePrice = getProductSalePrice(pricedProduct);

    const averageRating = useMemo(() => {
        if (!reviews || reviews.length === 0) return 0;
        return reviews.reduce((sum, r) => sum + r.rating, 0) / reviews.length;
    }, [reviews]);

    const handleAddToCart = async () => {
        if (product && product.stockQuantity > 0) {
            await addToCart(product.id, qty, product);
        }
    };

    const isFavorite = useMemo(() => {
        if (!product) return false;
        return favorites.some(
            (fav) =>
                String(fav.product?.id || fav.productId) === String(product.id),
        );
    }, [favorites, product]);

    const handleToggleFavorite = () => {
        if (!product) return;
        if (isFavorite) {
            removeFavorite(product.id);
        } else {
            addFavorite(product.id);
        }
    };

    const handleBuyNow = async () => {
        if (product && product.stockQuantity > 0) {
            navigate(`/checkout?productId=${product.id}&qty=${qty}`);
        }
    };

    const productImages = getProductImagesList(product);

    return {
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
    };
};
