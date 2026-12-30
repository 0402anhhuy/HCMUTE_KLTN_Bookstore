# API Performance / SLA Report

- **Target:** https://hcmute-kltn-bookstore.onrender.com
- **Started:** 2026-12-30 11:03:03 +0700
- **Runs per endpoint:** 3
- **Average latency SLA:** 3000 ms
- **Mutating requests allowed:** 0

| Endpoint | Method | Requests | Success | Success rate | Avg (ms) | Min (ms) | Max (ms) | P95 (ms) | P99 (ms) | Result |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---|
| Health root | GET | 3 | 3 | 100.00% | 396.10 | 321.09 | 493.77 | 373.45 | 373.45 | **PASS** (HTTP 200) |
| Health check | GET | 3 | 3 | 100.00% | 308.77 | 251.64 | 359.80 | 314.88 | 314.88 | **PASS** (HTTP 200) |
| Danh sach san pham | GET | 3 | 3 | 100.00% | 484.90 | 478.61 | 496.49 | 479.60 | 479.60 | **PASS** (HTTP 200) |
| Tim kiem & loc san pham | GET | 3 | 3 | 100.00% | 329.56 | 283.60 | 401.89 | 303.18 | 303.18 | **PASS** (HTTP 200) |
| Bo loc format/ngon ngu | GET | 3 | 3 | 100.00% | 261.38 | 250.84 | 268.49 | 264.82 | 264.82 | **PASS** (HTTP 200) |
| NXB phuc vu bo loc | GET | 3 | 3 | 100.00% | 284.41 | 255.53 | 312.54 | 285.17 | 285.17 | **PASS** (HTTP 200) |
| Top ban chay | GET | 3 | 3 | 100.00% | 308.93 | 249.92 | 418.07 | 258.79 | 258.79 | **PASS** (HTTP 200) |
| Chi tiet san pham #1 | GET | 3 | 3 | 100.00% | 313.86 | 299.66 | 325.27 | 316.65 | 316.65 | **PASS** (HTTP 200) |
| San pham theo trang thai ACTIVE | GET | 3 | 3 | 100.00% | 1605.20 | 1483.76 | 1747.15 | 1584.68 | 1584.68 | **PASS** (HTTP 200) |
| Dem san pham ACTIVE | GET | 3 | 3 | 100.00% | 442.89 | 259.96 | 581.31 | 487.39 | 487.39 | **PASS** (HTTP 200) |
| Lich su giao dich kho (MANAGER/ADMIN) | GET | 3 | 3 | 100.00% | 422.17 | 319.96 | 605.82 | 340.73 | 340.73 | **PASS** (HTTP 200) |
| Danh sach yeu thich (auth) | GET | 3 | 3 | 100.00% | 316.08 | 277.17 | 368.45 | 302.62 | 302.62 | **PASS** (HTTP 200) |
| Tat ca danh muc | GET | 3 | 3 | 100.00% | 531.23 | 427.68 | 607.42 | 558.60 | 558.60 | **PASS** (HTTP 200) |
| Danh muc goc | GET | 3 | 3 | 100.00% | 289.32 | 278.04 | 298.16 | 291.76 | 291.76 | **PASS** (HTTP 200) |
| Danh muc con | GET | 3 | 3 | 100.00% | 375.10 | 245.20 | 612.90 | 267.20 | 267.20 | **PASS** (HTTP 200) |
| Danh sach NXB | GET | 3 | 3 | 100.00% | 304.55 | 269.15 | 344.19 | 300.32 | 300.32 | **PASS** (HTTP 200) |
| Chi tiet NXB #1 | GET | 3 | 3 | 100.00% | 258.42 | 249.27 | 265.47 | 260.51 | 260.51 | **PASS** (HTTP 200) |
| Khuyen mai dang chay (public) | GET | 3 | 3 | 100.00% | 282.30 | 271.65 | 296.21 | 279.03 | 279.03 | **PASS** (HTTP 200) |
| Danh sach ma giam gia (auth - PUBLIC NHUNG controller goi getAuthenticatedUser, can token) | GET | 3 | 3 | 100.00% | 296.51 | 272.20 | 334.73 | 282.60 | 282.60 | **PASS** (HTTP 200) |
| Danh gia cua san pham #1 (public) | GET | 3 | 3 | 100.00% | 242.31 | 233.34 | 250.02 | 243.57 | 243.57 | **PASS** (HTTP 200) |
| Tat ca danh gia (MANAGER/ADMIN) | GET | 3 | 3 | 100.00% | 571.42 | 350.76 | 715.48 | 648.01 | 648.01 | **PASS** (HTTP 200) |
| Ho so ca nhan | GET | 3 | 3 | 100.00% | 287.34 | 255.20 | 322.25 | 284.56 | 284.56 | **PASS** (HTTP 200) |
| Danh sach thong bao | GET | 3 | 3 | 100.00% | 370.11 | 353.39 | 387.12 | 369.81 | 369.81 | **PASS** (HTTP 200) |
| Tong so nguoi dung | GET | 3 | 3 | 100.00% | 296.05 | 284.29 | 305.82 | 298.04 | 298.04 | **PASS** (HTTP 200) |
| Danh sach nguoi dung | GET | 3 | 3 | 100.00% | 408.52 | 265.76 | 679.65 | 280.16 | 280.16 | **PASS** (HTTP 200) |
| Xem gio hang | GET | 3 | 3 | 100.00% | 444.15 | 294.27 | 683.08 | 355.11 | 355.11 | **PASS** (HTTP 200) |
| Lich su don hang cua toi (auth) | GET | 3 | 3 | 100.00% | 263.47 | 241.09 | 288.85 | 260.48 | 260.48 | **PASS** (HTTP 200) |
| Chi tiet don hang (auth) | GET | 3 | 3 | 100.00% | 393.54 | 373.25 | 431.45 | 375.92 | 375.92 | **PASS** (HTTP 200) |
| Yeu cau doi tra cua toi (auth) | GET | 3 | 3 | 100.00% | 369.29 | 259.02 | 584.97 | 263.89 | 263.89 | **PASS** (HTTP 200) |
| Yeu cau doi tra cua don (auth) | GET | 3 | 3 | 100.00% | 298.55 | 275.25 | 336.82 | 283.59 | 283.59 | **PASS** (HTTP 200) |
| Tat ca yeu cau doi tra (MANAGER/ADMIN) | GET | 3 | 3 | 100.00% | 270.12 | 269.53 | 270.43 | 270.39 | 270.39 | **PASS** (HTTP 200) |
| Tat ca don hang (MANAGER/ADMIN) | GET | 3 | 3 | 100.00% | 477.52 | 429.35 | 508.32 | 494.90 | 494.90 | **PASS** (HTTP 200) |
| Danh sach shipper | GET | 3 | 3 | 100.00% | 285.10 | 274.78 | 293.01 | 287.51 | 287.51 | **PASS** (HTTP 200) |
| Danh sach chuong trinh khuyen mai | GET | 3 | 3 | 100.00% | 463.02 | 400.21 | 556.06 | 432.80 | 432.80 | **PASS** (HTTP 200) |
| Bao cao hieu qua khuyen mai | GET | 3 | 3 | 100.00% | 552.56 | 424.50 | 659.07 | 574.11 | 574.11 | **PASS** (HTTP 200) |
| Nhat ky kiem toan | GET | 3 | 3 | 100.00% | 1097.40 | 1027.04 | 1218.52 | 1046.65 | 1046.65 | **PASS** (HTTP 200) |
| VNPay callback (chi hop le khi co chu ky vnp_SecureHash) | GET | 3 | 0 | 0.00% | 268.83 | 259.44 | 283.22 | 263.83 | 263.83 | **FAIL** (HTTP 400) |

## Summary

- **Finished:** 2026-12-30 11:06:09 +0700
- **Executed endpoints:** 37
- **Passed:** 36
- **Failed:** 1
- **Skipped:** 48
- **Log:** `/d/AnhHuy/Code/Project/BookStore/report/api-sla/logs/api-sla-20261230_110303.log`

> This is a sequential response-time/availability check, not a concurrent load test. P95/P99 are calculated from the measured samples for each endpoint.
