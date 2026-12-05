import api from "./api";
import { mergeDashboardProducts } from "../utils/productImages";

export const productService = {
    getProducts: (params = {}) =>
        api.get("/products", { params: { size: 1000, ...params } }),
    getBestsellers: (params = {}) => api.get("/products/bestsellers", { params }),
    getProductsByStatus: (status) => api.get(`/products/status/${status}`),
    getPendingProducts: () => api.get("/products/status/PENDING"),
    getApprovedProducts: () => api.get("/products/status/ACTIVE"),
    getRejectedProducts: () => api.get("/products/status/REJECTED"),
    getProductsCountByStatus: (status) => api.get(`/products/count/status/${status}`),
    getPendingCount: () => api.get("/products/count/status/PENDING"),
    getApprovedCount: () => api.get("/products/count/status/ACTIVE"),
    getRejectedCount: () => api.get("/products/count/status/REJECTED"),
    fetchDashboardProducts: async () => {
        const [activeRes, pendingRes, inactiveRes, rejectedRes] =
            await Promise.all([
                api.get("/products/status/ACTIVE").catch(() => ({ data: [] })),
                api.get("/products/status/PENDING").catch(() => ({ data: [] })),
                api.get("/products/status/INACTIVE").catch(() => ({ data: [] })),
                api.get("/products/status/REJECTED").catch(() => ({ data: [] })),
            ]);
        return mergeDashboardProducts({
            active: activeRes.data,
            pending: pendingRes.data,
            inactive: inactiveRes.data,
            rejected: rejectedRes.data,
        });
    },
};
