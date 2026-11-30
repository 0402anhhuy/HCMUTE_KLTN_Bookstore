import { useState } from "react";
import api from "@/services/api";
import {
    getEditUserInitialValues,
    shouldSyncEditUserForm,
} from "./adminEditUserForm";

export const useAdminEditUser = ({ user, onSave, showToast }) => {
    const [formData, setFormData] = useState(() => getEditUserInitialValues(user));
    const [prevUser, setPrevUser] = useState(user);
    if (shouldSyncEditUserForm(prevUser, user)) {
        setPrevUser(user);
        setFormData(getEditUserInitialValues(user));
    }
    const [isSaving, setIsSaving] = useState(false);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData((prev) => ({
            ...prev,
            [name]: value,
        }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        const phoneTrimmed = formData.phone ? formData.phone.trim() : "";
        if (phoneTrimmed) {
            const phoneRegex = /^(0|\+84)[35789]\d{8}$/;
            if (!phoneRegex.test(phoneTrimmed)) {
                showToast?.("Số điện thoại không hợp lệ", "error");
                return;
            }
        }

        setIsSaving(true);
        try {
            const response = await api.put(`/admin/users/${user.id}`, formData);
            showToast?.("Cập nhật thông tin người dùng thành công!", "success");
            onSave?.(response.data.user || formData);
        } catch (error) {
            console.error("Lỗi cập nhật người dùng:", error);
            showToast?.(
                error.response?.data?.error ||
                    "Lỗi cập nhật người dùng. Vui lòng thử lại sau.",
                "error",
            );
        } finally {
            setIsSaving(false);
        }
    };

    return {
        formData,
        isSaving,
        handleChange,
        handleSubmit,
    };
};
