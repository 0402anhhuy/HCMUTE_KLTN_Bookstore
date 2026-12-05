import { useState, useEffect, useCallback, useRef } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { userService } from "@/services/userService";
import { categoryService } from "@/services/categoryService";
import { productService } from "@/services/productService";
import { orderService } from "@/services/orderService";
import { couponService } from "@/services/couponService";
import { auditLogService } from "@/services/auditLogService";
import { shipperService } from "@/services/shipperService";
import { useApp } from "@/context/AppContext";
import {
    LayoutDashboard,
    Users,
    Package,
    Percent,
    Megaphone,
    Banknote,
    FileText,
} from "lucide-react";

export const useAdminDashboard = () => {
    const { user, logoutUser, showToast } = useApp();
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();

    const [activeTab, setActiveTab] = useState(
        () => searchParams.get("tab") || "dashboard"
    );

    const [loading, setLoading] = useState(false);
    const productsRequestIdRef = useRef(0);
    const [users, setUsers] = useState([]);
    const [totalUsers, setTotalUsers] = useState(0);
    const [products, setProducts] = useState([]);
    const [categories, setCategories] = useState([]);
    const [orders, setOrders] = useState([]);
    const [coupons, setCoupons] = useState([]);
    const [promotions] = useState([]);
    const [auditLogs, setAuditLogs] = useState([]);
    const [shippers, setShippers] = useState([]);

    const loadProducts = useCallback(async () => {
        const requestId = ++productsRequestIdRef.current;
        try {
            const mergedProducts = await productService.fetchDashboardProducts();
            if (requestId === productsRequestIdRef.current) {
                setProducts(mergedProducts);
            }
        } catch (error) {
            console.error("Error loading admin products", error);
        }
    }, []);

    const loadData = useCallback(async () => {
        setLoading(true);
        try {
            const [
                ,
                userRes,
                usersRes,
                catRes,
                orderRes,
                couponRes,
                logRes,
                shipperRes,
            ] = await Promise.all([
                loadProducts(),
                userService.getTotalUsers().catch(() => ({ data: 0 })),
                userService.getUsers().catch(() => ({ data: [] })),
                categoryService.getCategories().catch(() => ({ data: [] })),
                orderService.getOrders().catch(() => ({ data: [] })),
                couponService.getCoupons().catch(() => ({ data: [] })),
                auditLogService.getAuditLogs().catch(() => ({ data: [] })),
                shipperService.getShippers().catch(() => ({ data: [] })),
            ]);

            setUsers(usersRes.data || []);
            setTotalUsers(userRes.data || 0);
            setCategories(catRes.data || []);

            setOrders(orderRes.data || []);
            setCoupons(couponRes.data || []);
            setAuditLogs(logRes.data || []);
            setShippers(shipperRes.data || []);
        } catch (error) {
            console.error("Error loading admin dashboard data", error);
        } finally {
            setLoading(false);
        }
    }, [loadProducts]);

    const loadAuditLogs = useCallback(async () => {
        const response = await auditLogService.getAuditLogs();
        setAuditLogs(response.data || []);
    }, []);

    useEffect(() => {
        if (user?.role === "ADMIN") {
            const timer = window.setTimeout(() => {
                loadData();
            }, 0);
            return () => window.clearTimeout(timer);
        }
    }, [user?.id, user?.role, loadData]);

    useEffect(() => {
        if (user?.role !== "ADMIN") return;
        let orderTimer;
        let productTimer;
        const handleOrderRefresh = () => {
            if (orderTimer) window.clearTimeout(orderTimer);
            orderTimer = window.setTimeout(() => {
                loadData();
            }, 250);
        };
        const handleProductRefresh = () => {
            if (productTimer) window.clearTimeout(productTimer);
            productTimer = window.setTimeout(() => {
                loadProducts();
            }, 150);
        };
        window.addEventListener("order-updated", handleOrderRefresh);
        window.addEventListener("product-updated", handleProductRefresh);
        return () => {
            if (orderTimer) window.clearTimeout(orderTimer);
            if (productTimer) window.clearTimeout(productTimer);
            window.removeEventListener("order-updated", handleOrderRefresh);
            window.removeEventListener("product-updated", handleProductRefresh);
        };
    }, [user?.role, loadData, loadProducts]);

    const handleLogout = () => {
        logoutUser();
        navigate("/login");
    };

    const navTabs = [
        {
            id: "dashboard",
            label: "Tổng quan",
            icon: LayoutDashboard,
        },
        { id: "users", label: "Người dùng", icon: Users },
        { id: "products", label: "Sản phẩm", icon: Package },
        { id: "coupons", label: "Mã giảm giá", icon: Percent },
        { id: "promotions", label: "Khuyến mãi", icon: Megaphone },
        { id: "revenue", label: "Doanh thu", icon: Banknote },
        {
            id: "audit-logs",
            label: "Lịch sử hoạt động",
            icon: FileText,
        },
    ];

    return {
        user,
        activeTab,
        setActiveTab,
        loading,
        users,
        totalUsers,
        products,
        categories,
        orders,
        coupons,
        promotions,
        auditLogs,
        shippers,
        loadData,
        loadProducts,
        loadAuditLogs,
        handleLogout,
        showToast,
        navTabs,
    };
};