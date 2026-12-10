import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Alert, Button, Stack, TextField, Typography } from "@mui/material";

import { changePasswordApi, deleteAccountApi, errorMessage, updateProfileApi } from "../api/interviewApi";
import { useAuth } from "../auth/AuthContext";
import ConfirmDialog from "../components/ConfirmDialog";
import { Card, PageHeader, PageShell } from "../components/ui";
import useToast from "../useToast";

/** Account settings: name, password and permanent account deletion. */
export default function Profile() {
    const { user, setUser, logout } = useAuth();
    const navigate = useNavigate();
    const toast = useToast();

    const [name, setName] = useState(user?.name || "");
    const [savingName, setSavingName] = useState(false);

    const [currentPassword, setCurrentPassword] = useState("");
    const [newPassword, setNewPassword] = useState("");
    const [passwordError, setPasswordError] = useState("");
    const [savingPassword, setSavingPassword] = useState(false);

    const [confirmOpen, setConfirmOpen] = useState(false);
    const [deletePassword, setDeletePassword] = useState("");
    const [deleteError, setDeleteError] = useState("");
    const [deleting, setDeleting] = useState(false);

    const saveName = async (event) => {
        event.preventDefault();
        setSavingName(true);

        try {
            const response = await updateProfileApi({ name });
            setUser(response.data);
            toast.success("Profile updated");
        } catch (err) {
            toast.error(errorMessage(err));
        } finally {
            setSavingName(false);
        }
    };

    const savePassword = async (event) => {
        event.preventDefault();
        setPasswordError("");
        setSavingPassword(true);

        try {
            await changePasswordApi({ currentPassword, newPassword });
            setCurrentPassword("");
            setNewPassword("");
            toast.success("Password changed");
        } catch (err) {
            setPasswordError(errorMessage(err));
        } finally {
            setSavingPassword(false);
        }
    };

    const deleteAccount = async () => {
        setDeleteError("");
        setDeleting(true);

        try {
            await deleteAccountApi(deletePassword);
            logout();
            navigate("/register", { replace: true });
        } catch (err) {
            setDeleteError(errorMessage(err));
            setDeleting(false);
        }
    };

    return (
        <PageShell maxWidth="sm">
            <PageHeader title="Profile" subtitle={user?.email} />

            <Stack spacing={3}>
                <Card title="Your details">
                    <form onSubmit={saveName}>
                        <Stack spacing={2}>
                            <TextField label="Name" value={name} onChange={(event) => setName(event.target.value)} fullWidth required slotProps={{ htmlInput: { maxLength: 80 } }} />
                            <TextField label="Email" value={user?.email || ""} fullWidth disabled />
                            <Button type="submit" variant="contained" disabled={savingName || !name.trim() || name.trim() === user?.name} sx={{ alignSelf: "flex-start" }}>
                                {savingName ? "Saving..." : "Save changes"}
                            </Button>
                        </Stack>
                    </form>
                </Card>

                <Card title="Change password">
                    <form onSubmit={savePassword}>
                        <Stack spacing={2}>
                            {passwordError && <Alert severity="error">{passwordError}</Alert>}
                            <TextField label="Current password" type="password" autoComplete="current-password" value={currentPassword} onChange={(event) => setCurrentPassword(event.target.value)} fullWidth required />
                            <TextField
                                label="New password"
                                type="password"
                                autoComplete="new-password"
                                value={newPassword}
                                onChange={(event) => setNewPassword(event.target.value)}
                                helperText="At least 8 characters"
                                fullWidth
                                required
                            />
                            <Button type="submit" variant="contained" disabled={savingPassword || newPassword.length < 8 || !currentPassword} sx={{ alignSelf: "flex-start" }}>
                                {savingPassword ? "Updating..." : "Update password"}
                            </Button>
                        </Stack>
                    </form>
                </Card>

                <Card title="Danger zone" sx={{ borderColor: "error.main" }}>
                    <Typography sx={{ color: "text.secondary", mb: 2 }}>
                        Deleting your account permanently removes your resumes, interviews and reports. This cannot be undone.
                    </Typography>
                    <Button color="error" variant="outlined" onClick={() => setConfirmOpen(true)}>
                        Delete my account
                    </Button>
                </Card>
            </Stack>

            <ConfirmDialog
                open={confirmOpen}
                title="Delete your account?"
                text="Enter your password to confirm. Everything you have created will be erased."
                confirmLabel="Delete account"
                busy={deleting}
                onConfirm={deleteAccount}
                onClose={() => {
                    setConfirmOpen(false);
                    setDeletePassword("");
                    setDeleteError("");
                }}
            >
                {deleteError && (
                    <Alert severity="error" sx={{ mt: 2 }}>
                        {deleteError}
                    </Alert>
                )}
                <TextField label="Password" type="password" autoComplete="current-password" value={deletePassword} onChange={(event) => setDeletePassword(event.target.value)} fullWidth sx={{ mt: 2 }} />
            </ConfirmDialog>
        </PageShell>
    );
}
