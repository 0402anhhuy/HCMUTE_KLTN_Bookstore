import { ChevronLeft, ChevronRight } from "lucide-react";
import "./AdminPagination.css";

const AdminPagination = ({
    currentPage,
    totalPages,
    visibleCount,
    totalCount,
    itemLabel = "mục",
    onPageChange,
}) => {
    if (totalCount === 0) return null;

    return (
        <div className="admin-shared-pagination">
            <span className="admin-shared-pagination-info">
                Hiển thị <strong>{visibleCount}</strong> trên tổng số{" "}
                <strong>{totalCount}</strong> {itemLabel} (Trang{" "}
                <strong>{currentPage}</strong>/{totalPages})
            </span>

            <div className="admin-shared-pagination-controls">
                <button
                    type="button"
                    disabled={currentPage <= 1}
                    onClick={() => onPageChange(Math.max(1, currentPage - 1))}
                    className="admin-shared-page-btn arrow"
                    title="Trang trước"
                >
                    <ChevronLeft size={16} />
                    <span>Trước</span>
                </button>

                {Array.from({ length: totalPages }, (_, idx) => idx + 1).map(
                    (pageNum) => (
                        <button
                            type="button"
                            key={pageNum}
                            onClick={() => onPageChange(pageNum)}
                            className={`admin-shared-page-btn ${
                                currentPage === pageNum ? "active" : ""
                            }`}
                        >
                            {pageNum}
                        </button>
                    ),
                )}

                <button
                    type="button"
                    disabled={currentPage >= totalPages}
                    onClick={() =>
                        onPageChange(Math.min(totalPages, currentPage + 1))
                    }
                    className="admin-shared-page-btn arrow"
                    title="Trang sau"
                >
                    <span>Sau</span>
                    <ChevronRight size={16} />
                </button>
            </div>
        </div>
    );
};

export default AdminPagination;
