import { useState, useEffect, useRef, useMemo, useCallback } from "react";
import { useSearchParams, useNavigate } from "react-router-dom";
import { useApp } from "@/context/AppContext";
import api from "@/services/api";
import {
    calculateCouponDiscount,
    findBestCoupon,
    sortCouponsByBestDiscount,
    resolveEffectiveCouponCode,
} from "@/utils/couponDiscount";
import {
    buildActivePromoDiscountMap,
    calculatePromotionCartDiscount,
    resolveCartItemPromotionPricing,
} from "@/utils/productPricing";

const parseAddress = (addrStr, defaultName = "", defaultPhone = "") => {
    if (!addrStr) return { name: defaultName, phone: defaultPhone, address: "" };
    const parts = addrStr.split("|").map((s) => s.trim());
    if (parts.length >= 3) {
        return {
            name: parts[0],
            phone: parts[1],
            address: parts.slice(2).join(" | "),
        };
    }
    return {
        name: defaultName,
        phone: defaultPhone,
        address: addrStr,
    };
};

export const useCheckout = () => {
    const { user, cart, fetchCart, showToast, reloadUserProfile } = useApp();
    const [searchParams] = useSearchParams();
    const navigate = useNavigate();

    const initialCoupon = searchParams.get("coupon") || "";
    const isInitialManualCoupon = searchParams.get("manualCoupon") === "1";
    const initialManualContext = searchParams.get("manualContext") || "";
    const productId = searchParams.get("productId");
    const qty = parseInt(searchParams.get("qty") || "1", 10);

    const [buyNowProduct, setBuyNowProduct] = useState(null);
    const [fetchingProduct, setFetchingProduct] = useState(!!productId);

    // Lấy danh sách địa chỉ thực tế từ User profile
    const savedAddresses = useMemo(() => {
        if (!user || !user.address) return [];
        return user.address
            .split(" || ")
            .map((s) => s.trim())
            .filter(Boolean);
    }, [user]);

    const [selectedAddressIdx, setSelectedAddressIdx] = useState(0);
    const [customAddress, setCustomAddress] = useState("");
    const [useCustomAddress, setUseCustomAddress] = useState(
        () => !user?.address || savedAddresses.length === 0,
    );
    const [paymentMethod, setPaymentMethod] = useState("COD");
    const [manualSelection, setManualSelection] = useState(() =>
        isInitialManualCoupon && initialCoupon && initialManualContext
            ? {
                contextKey: initialManualContext,
                code: initialCoupon.trim().toUpperCase(),
            }
            : null,
    );
    const [editedCouponInput, setEditedCouponInput] = useState(null);

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const [coupons, setCoupons] = useState([]);
    const [activePromotions, setActivePromotions] = useState([]);
    const [usePoints, setUsePoints] = useState(
        searchParams.get("usePoints") === "true",
    );
    const [recipientName, setRecipientName] = useState(() => user?.fullName || "");
    const [recipientPhone, setRecipientPhone] = useState(() => user?.phone || "");
    const couponVersionRef = useRef("");

    const [prevUserAddressKey, setPrevUserAddressKey] = useState(
        () => `${user?.id || ""}-${savedAddresses.length}`,
    );
    const currentUserAddressKey = `${user?.id || ""}-${savedAddresses.length}`;
    if (user && currentUserAddressKey !== prevUserAddressKey) {
        setPrevUserAddressKey(currentUserAddressKey);
        if (!user.address || savedAddresses.length === 0) {
            setUseCustomAddress(true);
            setRecipientName(user.fullName || "");
            setRecipientPhone(user.phone || "");
        } else {
            setUseCustomAddress(false);
            setSelectedAddressIdx(0);
        }
    }

    const [prevSelectionKey, setPrevSelectionKey] = useState(
        () => `${user?.id || ""}-${useCustomAddress}-${selectedAddressIdx}-${savedAddresses.length}`,
    );
    const currentSelectionKey = `${user?.id || ""}-${useCustomAddress}-${selectedAddressIdx}-${savedAddresses.length}`;
    if (currentSelectionKey !== prevSelectionKey) {
        setPrevSelectionKey(currentSelectionKey);
        if (!useCustomAddress && savedAddresses[selectedAddressIdx]) {
            const parsed = parseAddress(
                savedAddresses[selectedAddressIdx],
                user?.fullName,
                user?.phone,
            );
            setRecipientName(parsed.name || user?.fullName || "");
            setRecipientPhone(parsed.phone || user?.phone || "");
        } else if (useCustomAddress && user) {
            if (!recipientName) setRecipientName(user.fullName || "");
            if (!recipientPhone) setRecipientPhone(user.phone || "");
        }
    }

    const fetchCoupons = useCallback(async (notifyChange = false) => {
        try {
            const res = await api.get("/coupons");
            const nextCoupons = res.data || [];
            const nextVersion = JSON.stringify(
                nextCoupons.map((c) => ({
                    id: c.id,
                    code: c.code,
                    discountType: c.discountType,
                    discountValue: c.discountValue,
                    minOrderValue: c.minOrderValue,
                    maxDiscountAmount: c.maxDiscountAmount,
                    status: c.status,
                    endDate: c.endDate,
                    usageLimit: c.usageLimit,
                    usedCount: c.usedCount,
                })),
            );
            if (
                notifyChange &&
                couponVersionRef.current &&
                couponVersionRef.current !== nextVersion
            ) {
                showToast?.(
                    "Voucher đã được cập nhật. Hệ thống đang tính lại ưu đãi tốt nhất.",
                    "info",
                );
            }
            couponVersionRef.current = nextVersion;
            setCoupons(nextCoupons);
        } catch (err) {
            console.error("Failed to fetch coupons", err);
        }
    }, [showToast]);

    useEffect(() => {
        api.get("/promotions/active")
            .then((res) => setActivePromotions(res.data || []))
            .catch(() => setActivePromotions([]));
    }, []);

    useEffect(() => {
        if (!user) return;
        let active = true;
        Promise.resolve().then(() => {
            if (active) fetchCoupons();
        });
        const refreshTimer = setInterval(() => fetchCoupons(true), 10000);
        return () => {
            active = false;
            clearInterval(refreshTimer);
        };
    }, [user, fetchCoupons]);

    useEffect(() => {
        if (productId) {
            const fetchProduct = async () => {
                try {
                    const res = await api.get(`/products/${productId}`);
                    setBuyNowProduct(res.data);
                } catch (err) {
                    console.error(
                        "Failed to fetch buy-now product details",
                        err,
                    );
                    showToast?.(
                        err.response?.data?.error ||
                        "Sản phẩm này không còn khả dụng hoặc đã được tạm ẩn.",
                        "error",
                    );
                    setError("Không thể tải thông tin sản phẩm mua ngay.");
                } finally {
                    setFetchingProduct(false);
                }
            };
            fetchProduct();
        }
    }, [productId, showToast]);

    const addressOnly = useCustomAddress
        ? customAddress
        : parseAddress(savedAddresses[selectedAddressIdx], user?.fullName, user?.phone).address;

    const safeRecipientName = String(recipientName || "").trim();
    const safeRecipientPhone = String(recipientPhone || "").trim();
    const safeAddressOnly = String(addressOnly || "").trim();

    const shippingAddress = safeAddressOnly
        ? `${safeRecipientName} | ${safeRecipientPhone} | ${safeAddressOnly}`
        : "";

    const formatPrice = (price) =>
        new Intl.NumberFormat("vi-VN", {
            style: "currency",
            currency: "VND",
        }).format(price || 0);

    const cartItemIdsParam = searchParams.get("cartItemIds") || "";
    const selectedCartItemIds = useMemo(
        () => (cartItemIdsParam ? cartItemIdsParam.split(",").map(Number) : []),
        [cartItemIdsParam],
    );

    const checkoutItems = useMemo(
        () =>
            productId
                ? []
                : selectedCartItemIds.length > 0
                  ? (cart?.items || []).filter(
                        (item) =>
                            item && item.product && selectedCartItemIds.includes(item.id),
                    )
                  : (cart?.items || []).filter((item) => item && item.product),
        [productId, cart?.items, selectedCartItemIds],
    );

    const activeCheckoutLines = useMemo(
        () =>
            productId
                ? buyNowProduct
                    ? [{ product: buyNowProduct, quantity: qty }]
                    : []
                : checkoutItems,
        [productId, buyNowProduct, qty, checkoutItems],
    );

    const promoProductMap = useMemo(
        () => buildActivePromoDiscountMap(activePromotions),
        [activePromotions],
    );

    const getCheckoutItemPricing = useCallback(
        (prod) => resolveCartItemPromotionPricing(prod, promoProductMap),
        [promoProductMap],
    );

    const subtotal = productId
        ? (buyNowProduct ? (Number(buyNowProduct.price) || 0) * qty : 0)
        : checkoutItems.reduce(
            (sum, item) => sum + (Number(item?.product?.price) || 0) * (Number(item?.quantity) || 1),
            0,
        );

    const promotionDiscount = useMemo(
        () => calculatePromotionCartDiscount(activeCheckoutLines, activePromotions),
        [activeCheckoutLines, activePromotions],
    );

    const subtotalAfterPromo = Math.max(0, subtotal - promotionDiscount);

    const getShippingFee = (address, amt) => {
        if (amt >= 500000) return 0;
        if (!address) return 30000;
        const addrLower = address.toLowerCase();

        // 1. Nội tỉnh HCMC
        if (
            addrLower.includes("hồ chí minh") ||
            addrLower.includes("hcm") ||
            addrLower.includes("sài gòn") ||
            addrLower.includes("sai gon")
        ) {
            return 15000;
        }

        // 2. Miền Nam & Lân cận
        const southernProvinces = [
            "bình dương",
            "binh duong",
            "bình phước",
            "binh phuoc",
            "tây ninh",
            "tay ninh",
            "đồng nai",
            "dong nai",
            "bà rịa",
            "ba ria",
            "vũng tàu",
            "vung tau",
            "brvt",
            "long an",
            "tiền giang",
            "tien giang",
            "bến tre",
            "ben tre",
            "trà vinh",
            "tra vinh",
            "vĩnh long",
            "vinh long",
            "đồng tháp",
            "dong thap",
            "an giang",
            "kiên giang",
            "kien giang",
            "cần thơ",
            "can tho",
            "hậu giang",
            "hau giang",
            "sóc trăng",
            "soc trang",
            "bạc liêu",
            "bac lieu",
            "cà mau",
            "ca mau",
        ];
        if (southernProvinces.some((p) => addrLower.includes(p))) {
            return 25000;
        }

        // 3. Miền Bắc
        const northernProvinces = [
            "hà nội",
            "ha noi",
            "hải phòng",
            "hai phong",
            "hải dương",
            "hai duong",
            "hưng yên",
            "hung yen",
            "thái bình",
            "thai binh",
            "nam định",
            "nam dinh",
            "hà nam",
            "ha nam",
            "ninh bình",
            "ninh binh",
            "vĩnh phúc",
            "vinh phuc",
            "bắc ninh",
            "bac ninh",
            "quảng ninh",
            "quang ninh",
            "lạng sơn",
            "lang son",
            "cao bằng",
            "cao bang",
            "hà giang",
            "ha giang",
            "tuyên quang",
            "tuyen quang",
            "bắc kạn",
            "bac kan",
            "thái nguyên",
            "thai nguyen",
            "phú thọ",
            "phu tho",
            "bắc giang",
            "bac giang",
            "lai châu",
            "lai chau",
            "điện biên",
            "dien bien",
            "sơn la",
            "son la",
            "hòa bình",
            "hoa binh",
            "yên bái",
            "yen bai",
            "lào cai",
            "lao cai",
        ];
        if (northernProvinces.some((p) => addrLower.includes(p))) {
            return 45000;
        }

        // 4. Miền Trung / Tây Nguyên
        return 35000;
    };

    const rawShippingFee = getShippingFee(addressOnly, subtotalAfterPromo);
    const checkoutItemsSignature = productId
        ? `${productId}:${qty}`
        : checkoutItems.map((item) => `${item.id}:${item.quantity || 1}`).join(",");
    const currentCheckoutContextKey = `${subtotalAfterPromo}:${rawShippingFee}:${checkoutItemsSignature}`;

    const calculateDiscount = calculateCouponDiscount;

    const sortedCoupons = useMemo(
        () => sortCouponsByBestDiscount(coupons, subtotalAfterPromo, rawShippingFee),
        [coupons, subtotalAfterPromo, rawShippingFee],
    );

    const bestCoupon = useMemo(
        () => findBestCoupon(sortedCoupons, subtotalAfterPromo, rawShippingFee),
        [sortedCoupons, subtotalAfterPromo, rawShippingFee],
    );

    const couponCode = resolveEffectiveCouponCode({
        coupons: sortedCoupons,
        subtotal: subtotalAfterPromo,
        rawShipping: rawShippingFee,
        manualSelection,
        contextKey: currentCheckoutContextKey,
    });
    const couponInput =
        editedCouponInput &&
            editedCouponInput.contextKey === currentCheckoutContextKey
            ? editedCouponInput.value
            : couponCode;

    const setCouponInput = (val) => {
        setEditedCouponInput({
            contextKey: currentCheckoutContextKey,
            value: val,
        });
    };

    const setCouponCode = (code, isManual = true) => {
        setEditedCouponInput(null);
        if (isManual) {
            setManualSelection({
                contextKey: currentCheckoutContextKey,
                code: (code || "").trim().toUpperCase(),
            });
        } else {
            setManualSelection(null);
        }
    };

    const activeCouponObj = sortedCoupons.find((c) => c.code === couponCode);
    const couponDiscount = calculateDiscount(activeCouponObj, subtotalAfterPromo, rawShippingFee);
    const isFreeshipCoupon = activeCouponObj?.discountType === "FREESHIP";

    // For freeship coupons, discount reduces shipping fee
    const shippingFee = isFreeshipCoupon
        ? Math.max(0, rawShippingFee - couponDiscount)
        : rawShippingFee;
    const finalCouponDiscount = isFreeshipCoupon ? 0 : couponDiscount;

    const rewardPoints = user?.rewardPoints || 0;
    const maxPointsValue = rewardPoints * 1000;
    const remainingAfterCoupon = Math.max(
        0,
        subtotalAfterPromo + shippingFee - finalCouponDiscount,
    );
    const pointsDiscount = usePoints
        ? Math.min(maxPointsValue, remainingAfterCoupon)
        : 0;
    const pointsUsed = usePoints ? Math.ceil(pointsDiscount / 1000) : 0;

    const total = Math.max(
        0,
        subtotalAfterPromo + shippingFee - finalCouponDiscount - pointsDiscount,
    );

    const handlePlaceOrder = async (e) => {
        e.preventDefault();
        if (!shippingAddress.trim()) {
            setError("Vui lòng chọn hoặc nhập địa chỉ nhận hàng.");
            return;
        }
        if (paymentMethod === "WALLET" && (user?.walletBalance || 0) < total) {
            setError(
                "Số dư ví không đủ để thanh toán đơn hàng này. Vui lòng nạp thêm tiền hoặc chọn phương thức khác.",
            );
            return;
        }
        setLoading(true);
        setError("");
        try {
            const payload = {
                shippingAddress: shippingAddress.trim(),
                recipientPhone: recipientPhone.trim(),
                paymentMethod,
                couponCode: couponCode.trim() || null,
                couponSnapshot: activeCouponObj
                    ? {
                        id: activeCouponObj.id,
                        discountType: activeCouponObj.discountType,
                        discountValue: activeCouponObj.discountValue,
                        minOrderValue: activeCouponObj.minOrderValue,
                        maxDiscountAmount: activeCouponObj.maxDiscountAmount,
                    }
                    : null,
                usePoints,
                ...(productId
                    ? { productId: Number(productId), quantity: qty }
                    : { cartItemIds: selectedCartItemIds }),
            };
            const response = await api.post("/orders/checkout", payload);
            await fetchCart?.();
            await reloadUserProfile?.();
            if (paymentMethod === "VNPAY" && response.data?.paymentUrl) {
                window.location.href = response.data.paymentUrl;
            } else {
                showToast?.(
                    "Đặt hàng thành công! Cảm ơn quý khách.",
                    "success",
                );
                navigate("/orders");
            }
        } catch (err) {
            const message =
                err.response?.data?.error ||
                "Không thể đặt hàng. Vui lòng thử lại.";
            setError(message);
            showToast?.(message, "error");
            await fetchCart?.();
            if (message.toLowerCase().includes("mã giảm giá")) {
                setCouponCode("");
                await fetchCoupons();
            }
        } finally {
            setLoading(false);
        }
    };

    const handleApplyManualCoupon = (inputCode = couponInput) => {
        const code = (inputCode || "").trim().toUpperCase();
        if (!code) {
            setCouponCode("");
            showToast?.("Đã gỡ bỏ mã giảm giá", "info");
            return;
        }
        const targetCoupon = coupons.find((c) => String(c?.code || "").toUpperCase() === code);
        if (!targetCoupon) {
            showToast?.(`Mã giảm giá "${code}" không tồn tại hoặc đã hết hạn`, "error");
            return;
        }
        const disc = calculateDiscount(targetCoupon, subtotalAfterPromo, rawShippingFee);
        if (disc <= 0) {
            if (subtotalAfterPromo < targetCoupon.minOrderValue) {
                showToast?.(
                    `Đơn hàng chưa đạt mức tối thiểu ${formatPrice(targetCoupon.minOrderValue)} để áp dụng mã này`,
                    "warning",
                );
            } else {
                showToast?.("Mã giảm giá chưa đủ điều kiện áp dụng", "warning");
            }
            return;
        }
        setCouponCode(targetCoupon.code);
        showToast?.(`Áp dụng thành công mã giảm giá ${targetCoupon.code}!`, "success");
    };

    return {
        user,
        cart,
        productId,
        qty,
        buyNowProduct,
        fetchingProduct,
        savedAddresses,
        selectedAddressIdx,
        setSelectedAddressIdx,
        customAddress,
        setCustomAddress,
        useCustomAddress,
        setUseCustomAddress,
        paymentMethod,
        setPaymentMethod,
        couponCode,
        setCouponCode,
        couponInput,
        setCouponInput,
        handleApplyManualCoupon,
        loading,
        error,
        coupons: sortedCoupons,
        usePoints,
        setUsePoints,
        bestCoupon,
        recipientName,
        setRecipientName,
        recipientPhone,
        setRecipientPhone,
        shippingAddress,
        formatPrice,
        checkoutItems,
        subtotal,
        promotionDiscount,
        subtotalAfterPromo,
        getCheckoutItemPricing,
        shippingFee,
        rawShippingFee,
        calculateDiscount,
        couponDiscount,
        rewardPoints,
        maxPointsValue,
        pointsDiscount,
        pointsUsed,
        total,
        handlePlaceOrder,
    };
};
