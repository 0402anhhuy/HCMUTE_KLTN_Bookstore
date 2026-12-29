import { useState, useEffect, useCallback, useRef } from 'react';
import { useNavigate, Link, useSearchParams } from 'react-router-dom';
import api from '../../services/api';
import { productService } from '../../services/productService';
import { useApp } from '../../context/AppContext';
import {
  LayoutDashboard,
  ShoppingBag,
  ClipboardList,
  Wallet,
  MessageSquare,
  Warehouse,
  LogOut,
  Home,
  Bell,
  Truck,
  Menu,
  X
} from 'lucide-react';
import './ManagerDashboard.css';

// Import subcomponents
import DashboardHome from './DashboardHome';
import ManagerProducts from './ManagerProducts';
import ManagerOrders from './ManagerOrders';
import ManagerRevenue from './ManagerRevenue';
import ManagerReviews from './ManagerReviews';
import ManagerWarehouse from './ManagerWarehouse';
import ManagerShippers from './ManagerShippers';

const ManagerDashboard = () => {
  const { 
    user, 
    logoutUser, 
    notifications, 
    unreadCount, 
    markNotificationRead,
    markAllNotificationsAsRead
  } = useApp();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  // Tab, Sidebar & Notification State
  const tabParam = searchParams.get('tab');
  const [prevTabParam, setPrevTabParam] = useState(tabParam);
  const [activeTab, setActiveTab] = useState(() => tabParam || 'dashboard');
  if (tabParam !== prevTabParam) {
    setPrevTabParam(tabParam);
    if (tabParam) {
      setActiveTab(tabParam);
    }
  }
  const [showNotifDropdown, setShowNotifDropdown] = useState(false);
  const [isMobileSidebarOpen, setIsMobileSidebarOpen] = useState(false);

  // Loading & Data State
  const [loading, setLoading] = useState(false);
  const hasLoadedOnceRef = useRef(false);
  const productsRequestIdRef = useRef(0);
  const reviewsRequestIdRef = useRef(0);
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [orders, setOrders] = useState([]);
  const [reviews, setReviews] = useState([]);
  const [stockMovements, setStockMovements] = useState([]);
  const [shippers, setShippers] = useState([]);

  const loadProducts = useCallback(async () => {
    const requestId = ++productsRequestIdRef.current;
    try {
      const mergedProducts = await productService.fetchDashboardProducts();
      if (requestId === productsRequestIdRef.current) {
        setProducts(mergedProducts);
      }
    } catch (error) {
      console.error('Error loading manager products', error);
    }
  }, []);

  const loadReviews = useCallback(async () => {
    const requestId = ++reviewsRequestIdRef.current;
    try {
      const reviewRes = await api.get('/reviews');
      if (requestId === reviewsRequestIdRef.current) {
        setReviews(reviewRes.data || []);
      }
    } catch (error) {
      console.error('Error loading manager reviews', error);
    }
  }, []);

  const loadData = useCallback(async () => {
    if (!hasLoadedOnceRef.current) {
      setLoading(true);
    }
    try {
      const [
        ,
        catRes,
        orderRes,
        ,
        movementRes,
        shipperRes
      ] = await Promise.all([
        loadProducts(),
        api.get('/categories').catch(() => ({ data: [] })),
        api.get('/orders/all').catch(() => ({ data: [] })),
        loadReviews(),
        api.get('/products/stock-movements').catch(() => ({ data: [] })),
        api.get('/shippers').catch(() => ({ data: [] }))
      ]);

      setCategories(catRes.data || []);

      const sortedOrders = (orderRes.data || []).sort((a, b) => b.id - a.id);
      setOrders(sortedOrders);

      const mappedMovements = (movementRes.data || []).map(m => ({
        id: `GD${m.id}`,
        date: new Date(m.createdAt).toLocaleDateString('vi-VN'),
        type: m.movementType,
        productName: m.product ? m.product.name : 'Sản phẩm',
        quantity: m.quantity,
        managerName: m.manager ? m.manager.fullName : 'Hệ thống'
      }));
      setStockMovements(mappedMovements);
      setShippers(shipperRes.data || []);

    } catch (error) {
      console.error('Error loading manager dashboard data', error);
    } finally {
      hasLoadedOnceRef.current = true;
      setLoading(false);
    }
  }, [loadProducts, loadReviews]);

  // Load all data on mount
  useEffect(() => {
    if (!user?.id || (user.role !== 'MANAGER' && user.role !== 'ADMIN')) return;
    let active = true;
    Promise.resolve().then(() => {
      if (active) loadData();
    });
    return () => {
      active = false;
    };
  }, [user?.id, user?.role, loadData]);

  const handleShipperAssigned = useCallback((orderId, shipper) => {
    setOrders(prevOrders => prevOrders.map(order =>
      order.id === orderId ? { ...order, shipper } : order
    ));
  }, []);

  useEffect(() => {
    if (!user?.id || (user.role !== 'MANAGER' && user.role !== 'ADMIN')) return;
    if (!hasLoadedOnceRef.current || activeTab !== 'reviews') return;
    loadReviews();
  }, [user?.id, user?.role, activeTab, loadReviews]);

  useEffect(() => {
    if (!user?.id || (user.role !== 'MANAGER' && user.role !== 'ADMIN')) return;
    let productRefreshTimer;
    let reviewRefreshTimer;
    const handleProductUpdated = () => {
      if (productRefreshTimer) window.clearTimeout(productRefreshTimer);
      productRefreshTimer = window.setTimeout(() => {
        loadProducts();
      }, 150);
    };
    const handleReviewUpdated = () => {
      if (reviewRefreshTimer) window.clearTimeout(reviewRefreshTimer);
      reviewRefreshTimer = window.setTimeout(() => {
        loadReviews();
      }, 150);
    };
    const handleOrderUpdated = () => {
      if (activeTab !== 'orders') {
        loadData();
      }
    };
    window.addEventListener('product-updated', handleProductUpdated);
    window.addEventListener('review-updated', handleReviewUpdated);
    window.addEventListener('order-updated', handleOrderUpdated);
    return () => {
      if (productRefreshTimer) window.clearTimeout(productRefreshTimer);
      if (reviewRefreshTimer) window.clearTimeout(reviewRefreshTimer);
      window.removeEventListener('product-updated', handleProductUpdated);
      window.removeEventListener('review-updated', handleReviewUpdated);
      window.removeEventListener('order-updated', handleOrderUpdated);
    };
  }, [user?.id, user?.role, activeTab, loadData, loadProducts, loadReviews]);

  const handleNotificationClick = (n) => {
    if (!n.read) {
      markNotificationRead(n.id);
    }
    setShowNotifDropdown(false);
    
    if (n.referenceType === 'orders' || n.type === 'ORDER') {
      setActiveTab('orders');
    } else if (n.referenceType === 'products' || n.type === 'PRODUCT') {
      setActiveTab('products');
    } else if (n.referenceType === 'reviews' || n.type === 'REVIEW') {
      if (activeTab === 'reviews') {
        loadReviews();
      } else {
        setActiveTab('reviews');
      }
    } else if (n.referenceType === 'return_requests' || n.type === 'RETURN') {
      setActiveTab('orders');
    } else {
      setActiveTab('dashboard');
    }
  };

  const handleLogout = () => {
    logoutUser();
    navigate('/login');
  };

  return (
    <div className="manager-layout-container">
      {/* Mobile Drawer Backdrop Overlay */}
      <div 
        className={`manager-sidebar-backdrop ${isMobileSidebarOpen ? 'show' : ''}`}
        onClick={() => setIsMobileSidebarOpen(false)}
      />

      {/* Sidebar container */}
      <aside className={`manager-sidebar ${isMobileSidebarOpen ? 'mobile-open' : ''}`}>
        {/* Brand/Logo header */}
        <div className="manager-sidebar-brand">
          <div className="manager-brand-group">
            <div className="manager-brand-logo-icon">
              <ShoppingBag size={20} />
            </div>
            <div>
              <div className="manager-brand-title">
                Bookstore
                <span className="manager-brand-badge">Manager</span>
              </div>
              <div className="manager-brand-subtitle">
                Hệ Thống Quản Trị
              </div>
            </div>
          </div>

          <button
            onClick={() => setIsMobileSidebarOpen(false)}
            className="manager-sidebar-close-btn"
            aria-label="Đóng thanh điều hướng"
          >
            <X size={20} />
          </button>
        </div>

        {/* Navigation list */}
        <nav className="manager-nav-list">
          {[
            { id: 'dashboard', label: 'Tổng quan', icon: LayoutDashboard },
            { id: 'products', label: 'Sản phẩm', icon: ShoppingBag },
            { id: 'orders', label: 'Đơn hàng', icon: ClipboardList },
            { id: 'revenue', label: 'Ví & Doanh thu', icon: Wallet },
            { id: 'reviews', label: 'Đánh giá & Bình luận', icon: MessageSquare },
            { id: 'warehouse', label: 'Quản lý giao dịch kho', icon: Warehouse },
            { id: 'shippers', label: 'Quản lý người giao hàng', icon: Truck }
          ].map(tab => {
            const Icon = tab.icon;
            const isActive = activeTab === tab.id;
            return (
              <button
                key={tab.id}
                onClick={() => {
                  setActiveTab(tab.id);
                  setIsMobileSidebarOpen(false);
                }}
                className={`manager-nav-item ${isActive ? 'active' : ''}`}
              >
                {isActive && <div className="manager-nav-indicator" />}
                <Icon size={18} style={{ color: isActive ? '#7c3aed' : '#64748b', flexShrink: 0 }} />
                <span>{tab.label}</span>
              </button>
            );
          })}
        </nav>

        {/* Footer actions */}
        <div className="manager-sidebar-footer">
          <button
            onClick={handleLogout}
            className="manager-logout-btn"
          >
            <LogOut size={16} />
            <span>Đăng xuất</span>
          </button>
        </div>
      </aside>

      {/* Main panel content wrapper */}
      <div className="manager-main-wrapper">
        
        {/* Top navbar header */}
        <header className="manager-header">
          <div className="manager-header-left">
            <button 
              className="manager-hamburger-btn"
              onClick={() => setIsMobileSidebarOpen(true)}
              aria-label="Toggle menu"
            >
              <Menu size={22} />
            </button>
            <span className="manager-header-title">Kênh Quản Lý</span>
          </div>

          <div className="manager-header-right">
            {/* Direct Home Link */}
            <Link 
              to="/" 
              className="manager-icon-circle-btn"
              title="Về trang chủ Bookstore"
            >
              <Home size={18} />
            </Link>

            {/* Bell icon & Notifications Dropdown */}
            <div style={{ position: 'relative' }}>
              <button 
                onClick={() => setShowNotifDropdown(!showNotifDropdown)}
                className="manager-notif-btn"
                aria-label="Thông báo"
              >
                <Bell size={20} />
                {unreadCount > 0 && (
                  <span className="manager-notif-badge">
                    {unreadCount > 99 ? '99+' : unreadCount}
                  </span>
                )}
              </button>

              {showNotifDropdown && (
                <div className="manager-notif-dropdown">
                  <div style={{
                    padding: '14px 18px',
                    borderBottom: '1px solid var(--mgr-border)',
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    backgroundColor: '#f8fafc'
                  }}>
                    <span style={{ fontWeight: 700, fontSize: '0.875rem', color: 'var(--mgr-text-dark)' }}>
                      Thông báo mới
                    </span>
                    <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
                      {unreadCount > 0 && (
                        <button 
                          onClick={(e) => { e.stopPropagation(); markAllNotificationsAsRead(); }}
                          style={{ fontSize: '0.75rem', color: '#7c3aed', border: 'none', background: 'none', cursor: 'pointer', fontWeight: 600, padding: 0 }}
                        >
                          Đã đọc tất cả
                        </button>
                      )}
                      {unreadCount > 0 && (
                        <span style={{ fontSize: '0.75rem', color: 'var(--mgr-text-muted)' }}>
                          ({unreadCount})
                        </span>
                      )}
                    </div>
                  </div>

                  <div style={{ maxHeight: '300px', overflowY: 'auto' }}>
                    {notifications.length === 0 ? (
                      <div style={{ padding: '28px 16px', textAlign: 'center', color: 'var(--mgr-text-muted)', fontSize: '0.85rem' }}>
                        Không có thông báo nào
                      </div>
                    ) : (
                      notifications.map(n => (
                        <div 
                          key={n.id}
                          onClick={() => handleNotificationClick(n)}
                          style={{
                            padding: '12px 18px',
                            borderBottom: '1px solid var(--mgr-border-light)',
                            backgroundColor: n.read ? '#ffffff' : '#f5f3ff',
                            cursor: 'pointer',
                            transition: 'background-color 0.2s',
                            textAlign: 'left'
                          }}
                          onMouseEnter={(e) => e.currentTarget.style.backgroundColor = n.read ? '#f8fafc' : '#ede9fe'}
                          onMouseLeave={(e) => e.currentTarget.style.backgroundColor = n.read ? '#ffffff' : '#f5f3ff'}
                        >
                          <div style={{ 
                            fontWeight: n.read ? 600 : 700, 
                            fontSize: '0.85rem', 
                            color: n.read ? 'var(--mgr-text-main)' : 'var(--mgr-primary)',
                            marginBottom: '2px' 
                          }}>
                            {n.title}
                          </div>
                          <div style={{ fontSize: '0.75rem', color: 'var(--mgr-text-muted)', lineHeight: '1.4' }}>
                            {n.message}
                          </div>
                          <div style={{ 
                            fontSize: '0.68rem', 
                            color: 'var(--mgr-text-light)', 
                            marginTop: '4px',
                            textAlign: 'right' 
                          }}>
                            {n.createdAt ? new Date(n.createdAt).toLocaleString('vi-VN') : ''}
                          </div>
                        </div>
                      ))
                    )}
                  </div>
                </div>
              )}
            </div>

            {/* User display */}
            <div className="manager-user-pill">
              <div className="manager-user-avatar">
                {user?.fullName ? user.fullName.charAt(0).toUpperCase() : 'M'}
              </div>
              <span className="manager-user-name">
                {user?.fullName || 'Manager'}
              </span>
            </div>
          </div>
        </header>

        {/* Content body */}
        <main className="manager-content-body">
          {loading ? (
            <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '300px', color: '#64748b', fontWeight: 600 }}>
              Đang tải dữ liệu...
            </div>
          ) : (
            <>
              {activeTab === 'dashboard' && (
                <DashboardHome user={user} products={products} orders={orders} />
              )}
              {activeTab === 'products' && (
                <ManagerProducts products={products} categories={categories} loadData={loadProducts} />
              )}
              {activeTab === 'orders' && (
                <ManagerOrders
                  orders={orders}
                  shippers={shippers}
                  loadData={loadData}
                  onShipperAssigned={handleShipperAssigned}
                />
              )}
              {activeTab === 'revenue' && (
                <ManagerRevenue user={user} orders={orders} />
              )}
              {activeTab === 'reviews' && (
                <ManagerReviews reviews={reviews} loadData={loadReviews} />
              )}
              {activeTab === 'warehouse' && (
                <ManagerWarehouse stockMovements={stockMovements} products={products} loadData={loadData} setStockMovements={setStockMovements} />
              )}
              {activeTab === 'shippers' && (
                <ManagerShippers shippers={shippers} orders={orders} loadData={loadData} />
              )}
            </>
          )}
        </main>
      </div>
    </div>
  );
};

export default ManagerDashboard;
