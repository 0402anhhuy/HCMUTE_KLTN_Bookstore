export const getEditUserInitialValues = (user) => ({
    fullName: user?.fullName || "",
    email: user?.email || "",
    phone: user?.phone ?? "",
    role: user?.role || "USER",
    status: user?.status || "ACTIVE",
});

export const shouldSyncEditUserForm = (prevUser, nextUser) => {
    if (Object.is(prevUser, nextUser)) return false;
    if (!prevUser || !nextUser) return true;
    const prevValues = getEditUserInitialValues(prevUser);
    const nextValues = getEditUserInitialValues(nextUser);
    return (
        prevUser.id !== nextUser.id ||
        prevValues.fullName !== nextValues.fullName ||
        prevValues.email !== nextValues.email ||
        prevValues.phone !== nextValues.phone ||
        prevValues.role !== nextValues.role ||
        prevValues.status !== nextValues.status
    );
};
