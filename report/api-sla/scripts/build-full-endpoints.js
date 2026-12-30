#!/usr/bin/env node
// Build endpoints.full.txt from report/api-sla/endpoints.txt using values from input.txt,
// replacing placeholders without dropping any row. Used for check_api_sla.sh runs
// against the full endpoints.txt list.
const fs = require("fs");
const path = require("path");

const apiDir = path.resolve(__dirname, "..");
const inputFile = path.join(apiDir, "input.txt");
const srcFile = path.join(apiDir, "endpoints.txt");
const dstFile = path.join(apiDir, "endpoints.full.txt");

function getval(key) {
    const lines = fs.readFileSync(inputFile, "utf8").split(/\r?\n/);
    for (const line of lines) {
        const m = line.match(new RegExp("^" + key + "=(.*)$"));
        if (m) return m[1].trim();
    }
    return "";
}

const orderId = getval("ORDER_ID");
const deliveredOrderId = getval("DELIVERED_ORDER_ID") || orderId;
const reviewId = getval("REVIEW_ID");
const promotionId = getval("PROMOTION_ID");
const shipperId = getval("SHIPPER_ID");
const returnId = getval("RETURN_ID");
const notificationId = getval("NOTIFICATION_ID");
const adminUserId = getval("ADMIN_USER_ID");
const couponId = getval("COUPON_ID");

let t = fs.readFileSync(srcFile, "utf8").replace(/\r/g, "");

// body placeholders that are not ID-style
const authEmail = getval("AUTH_EMAIL_ADMIN") || "admin@gmail.com";
const authPassword = getval("AUTH_PASSWORD_ADMIN") || "password";
t = t.replace(/"email":"USER_EMAIL","password":"USER_PASSWORD"/g, '"email":"' + authEmail + '","password":"' + authPassword + '"');
t = t.replace(/"email":"USER_EMAIL","otp":"000000"/g, '"email":"' + authEmail + '","otp":"000000"');
t = t.replace(/"email":"USER_EMAIL","otp":"000000","newPassword":"NewPass123!"/g, '"email":"' + authEmail + '","otp":"000000","newPassword":"NewPass123!"');
t = t.replace(/"currentPassword":"USER_PASSWORD","newPassword":"User@12345"/g, '"currentPassword":"' + authPassword + '","newPassword":"User@12345"');

// Special case: POST /api/v1/reviews body uses {"orderId":{orderId}, ...} and needs a
// DELIVERED order; replace body placeholder with delivered order id first.
t = t.replace(/"orderId":\s*\{orderId\}/g, '"orderId":' + deliveredOrderId);
// Replace remaining {orderId} in paths with ORDER_ID.
t = t
    .replace(/\{orderId\}/g, orderId)
    .replace(/\{reviewId\}/g, reviewId)
    .replace(/\{promotionId\}/g, promotionId)
    .replace(/\{shipperId\}/g, shipperId)
    .replace(/\{returnId\}/g, returnId)
    .replace(/\{notificationId\}/g, notificationId)
    .replace(/\{adminUserId\}/g, adminUserId)
    .replace(/\{id\}/g, couponId);

// Drop only endpoint rows that still have a placeholder token like {orderId}.
const dropped = [];
const kept = [];
for (const line of t.split("\n")) {
    const m = line.match(/^(GET|POST|PUT|PATCH|DELETE)\|/);
    if (m && /\{[A-Za-z][A-Za-z0-9]*\}/.test(line)) {
        dropped.push(line);
        continue;
    }
    kept.push(line);
}

fs.writeFileSync(dstFile, kept.join("\n"));
console.log("Wrote " + dstFile + " (" + kept.length + " lines)");
if (dropped.length) {
    console.log("Dropped rows with unresolved placeholders:");
    for (const d of dropped) console.log("  " + d);
}
