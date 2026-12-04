package iuh.se.nhom19.gui;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputMethodEvent;
import java.text.CharacterIterator;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

final class ONhapSoDienThoai extends JTextField {
    private static final int TOI_DA_CHU_SO = 10;
    private int batDauToHop = -1;
    private int doDaiToHop;
    private boolean dangXuLyBoGo;
    private boolean dangKetThucToHop;

    ONhapSoDienThoai() {
        ((AbstractDocument) getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attrs)
                    throws BadLocationException {
                replace(fb, offset, 0, text, attrs);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                String so = text == null ? "" : text;
                if (!so.matches("[0-9]*")) return;
                so = boSoDu(so, fb.getDocument().getLength() - length);
                if (length == 0 && so.isEmpty()) return;
                if (!dangXuLyBoGo) xoaToHop();
                super.replace(fb, offset, length, so, attrs);
            }

            @Override
            public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
                if (!dangXuLyBoGo) xoaToHop();
                super.remove(fb, offset, length);
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (!e.isTemporary()) xoaToHop();
            }
        });
        enableInputMethods(true);
    }

    private static String boSoDu(String soMoi, int soCuConLai) {
        // Chỉ bỏ phần dư của lần nhập này, kể cả khi con trỏ nằm giữa dãy số.
        int conCho = Math.max(0, TOI_DA_CHU_SO - soCuConLai);
        return soMoi.substring(0, Math.min(soMoi.length(), conCho));
    }

    private void xoaToHop() {
        batDauToHop = -1;
        doDaiToHop = 0;
    }

    private void ketThucToHop() {
        var boGo = getInputContext();
        if (boGo == null || dangKetThucToHop) return;
        dangKetThucToHop = true;
        try {
            // Xóa bộ đệm của bộ gõ để Backspace xóa chữ số đang hiện ngay.
            boGo.endComposition();
        } finally {
            dangKetThucToHop = false;
        }
    }

    @Override
    protected void processInputMethodEvent(InputMethodEvent e) {
        e.consume();
        if (e.getID() != InputMethodEvent.INPUT_METHOD_TEXT_CHANGED || !isEditable() || !isEnabled())
            return;
        var vanBan = e.getText();
        if (vanBan == null) {
            xoaToHop();
            return;
        }
        StringBuilder dangNhap = new StringBuilder();
        for (char kyTu = vanBan.first(); kyTu != CharacterIterator.DONE; kyTu = vanBan.next())
            dangNhap.append(kyTu);
        String so = dangNhap.toString();

        // Thay trực tiếp đoạn đang tổ hợp sau khi kiểm tra, để bộ gõ không xóa số trước.
        boolean cungToHop = batDauToHop >= 0 && getSelectionStart() == getSelectionEnd()
                && getCaretPosition() == batDauToHop + doDaiToHop;
        int batDau = cungToHop ? batDauToHop : getSelectionStart();
        int doDai = cungToHop ? doDaiToHop : getSelectionEnd() - batDau;
        int daChot = e.getCommittedCharacterCount();
        boolean chuaChotHet = daChot < so.length();
        if (!so.matches("[0-9]*")) {
            if (chuaChotHet) ketThucToHop();
            else xoaToHop();
            return;
        }
        int doDaiBanDau = so.length();
        so = boSoDu(so, getDocument().getLength() - doDai);
        daChot = Math.min(daChot, so.length());
        if (so.length() != doDai || !getText().regionMatches(batDau, so, 0, doDai)) {
            dangXuLyBoGo = true;
            try {
                select(batDau, batDau + doDai);
                replaceSelection(so);
            } finally {
                dangXuLyBoGo = false;
            }
        }
        setCaretPosition(batDau + so.length());
        doDaiToHop = so.length() - daChot;
        batDauToHop = doDaiToHop == 0 ? -1 : batDau + daChot;
        if (chuaChotHet && so.length() < doDaiBanDau) ketThucToHop();
    }
}
