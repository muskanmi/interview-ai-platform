import { Button, Dialog, DialogActions, DialogContent, DialogContentText, DialogTitle } from "@mui/material";

/** Small "are you sure?" dialog; `children` can hold extra inputs. */
export default function ConfirmDialog({ open, title, text, confirmLabel = "Delete", busy, onConfirm, onClose, children }) {
    return (
        <Dialog open={open} onClose={busy ? undefined : onClose} fullWidth maxWidth="xs">
            <DialogTitle>{title}</DialogTitle>
            <DialogContent>
                <DialogContentText>{text}</DialogContentText>
                {children}
            </DialogContent>
            <DialogActions>
                <Button onClick={onClose} disabled={busy}>
                    Cancel
                </Button>
                <Button color="error" variant="contained" onClick={onConfirm} disabled={busy}>
                    {busy ? "Working..." : confirmLabel}
                </Button>
            </DialogActions>
        </Dialog>
    );
}
