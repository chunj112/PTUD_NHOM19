package iuh.se.nhom19.utils.format;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JTextField;
import javax.swing.text.*;

/** Nhập tiền VND nguyên đồng; dấu chấm chỉ dùng phân cách hàng nghìn. */
public final class DinhDangTienNhap {
    private DinhDangTienNhap() { }

    public static BigDecimal layTien(String chu) {
        String so = chu.strip();
        if (!so.matches("[0-9]+|[0-9]{1,3}(\\.[0-9]{3})+"))
            throw new NumberFormatException("Nhập số tiền nguyên đồng.");
        return new BigDecimal(so.replace(".", ""));
    }

    public static void gan(JTextField o) {
        NumberFormat dinhDang = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
        ((AbstractDocument) o.getDocument()).setDocumentFilter(new DocumentFilter() {
            public void insertString(FilterBypass fb, int viTri, String chu, AttributeSet a)
                    throws BadLocationException {
                replace(fb, viTri, 0, chu, a);
            }

            public void remove(FilterBypass fb, int viTri, int doDai) throws BadLocationException {
                replace(fb, viTri, doDai, "", null);
            }

            public void replace(FilterBypass fb, int viTri, int doDai, String chu, AttributeSet a)
                    throws BadLocationException {
                String them = chu == null ? "" : chu.strip();
                if (!them.matches("[0-9.]*"))
                    return;
                String cu = fb.getDocument().getText(0, fb.getDocument().getLength());
                // Xóa dấu phân cách cũng xóa chữ số trước nó để Backspace không bị đứng.
                if (them.isEmpty() && doDai == 1 && viTri > 0 && cu.charAt(viTri) == '.') {
                    viTri--;
                    doDai++;
                }
                String truoc = (cu.substring(0, viTri) + them).replace(".", "");
                String so = (cu.substring(0, viTri) + them + cu.substring(viTri + doDai)).replace(".", "");
                if (so.length() > 15)
                    return;
                String moi = so.isEmpty() ? "" : dinhDang.format(new BigDecimal(so));
                fb.replace(0, fb.getDocument().getLength(), moi, a);
                int dem = 0, conTro = 0;
                while (conTro < moi.length() && dem < truoc.length()) {
                    if (Character.isDigit(moi.charAt(conTro)))
                        dem++;
                    conTro++;
                }
                o.setCaretPosition(conTro);
            }
        });
    }
}
