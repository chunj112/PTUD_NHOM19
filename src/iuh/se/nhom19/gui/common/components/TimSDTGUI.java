package iuh.se.nhom19.gui.common.components;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import iuh.se.nhom19.bus.hosobenhan.HoSoBenhNhanBUS;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;

/** Gợi ý khi nhập SĐT. Lượt tra cứu cũ không được cập nhật kết quả của từ khóa mới. */
public final class TimSDTGUI {
    private TimSDTGUI() { }

    @FunctionalInterface
    public interface Nguon<T> {
        List<T> tim(String so) throws Exception;
    }

    public static void khiNhap(JTextField o, Runnable doi) {
        o.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { doi.run(); }
            @Override public void removeUpdate(DocumentEvent e) { doi.run(); }
            @Override public void changedUpdate(DocumentEvent e) { doi.run(); }
        });
    }

    public static boolean khop(String soDienThoai,String tuKhoa) {
        return tuKhoa.isEmpty() || soDienThoai!=null && soDienThoai.contains(tuKhoa);
    }

    static <T> Runnable ganTraCuu(JTextField o, Nguon<T> nguon, BooleanSupplier conHieuLuc,
                                 Runnable xoa, Consumer<List<T>> hien, Consumer<Throwable> baoLoi) {
        class TraCuu {
            private int lan;
            private final Timer hen = new Timer(250, e -> tra());

            void doi() {
                lan++;
                hen.stop();
                xoa.run();
                if (conHieuLuc.getAsBoolean() && HoSoBenhNhanBUS.tuKhoaSDTHopLe(o.getText().trim()))
                    hen.restart();
            }

            void tra() {
                hen.stop();
                String tu = o.getText().trim();
                int phien = ++lan;
                if (!conHieuLuc.getAsBoolean() || !HoSoBenhNhanBUS.tuKhoaSDTHopLe(tu)) return;
                new SwingWorker<List<T>, Void>() {
                    @Override protected List<T> doInBackground() throws Exception { return nguon.tim(tu); }

                    @Override protected void done() {
                        if (phien != lan || !conHieuLuc.getAsBoolean() || !tu.equals(o.getText().trim())) return;
                        try {
                            hien.accept(get());
                        } catch (ExecutionException e) {
                            baoLoi.accept(e.getCause());
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }.execute();
            }
        }
        var traCuu = new TraCuu();
        traCuu.hen.setRepeats(false);
        khiNhap(o,traCuu::doi);
        return traCuu::tra;
    }

    public static void goiYHoSo(JTextField o, Nguon<BenhNhan> nguon, BooleanSupplier coTheTim,
                         Runnable khiChon, Consumer<Throwable> baoLoi) {
        var popup = new JPopupMenu();
        popup.setFocusable(false);
        ganTraCuu(o,nguon,() -> o.isShowing() && o.isFocusOwner() && o.isEnabled() && o.isEditable()
                        && !Boolean.TRUE.equals(popup.getClientProperty("daChon")) && coTheTim.getAsBoolean(),
                () -> {
                    popup.putClientProperty("daChon",false);
                    popup.setVisible(false);
                }, ds -> {
                    popup.removeAll();
                    for (var b : ds.stream().limit(8).toList()) {
                        var item = new JMenuItem(b.getSoDienThoai()+"  ·  "+b.getHoTen()+"  ·  "+b.getMaBN());
                        item.addActionListener(e -> {
                            popup.setVisible(false);
                            if (!o.isEditable() || !coTheTim.getAsBoolean()) return;
                            o.setText(b.getSoDienThoai());
                            popup.putClientProperty("daChon",true);
                            khiChon.run();
                        });
                        popup.add(item);
                    }
                    if (popup.getComponentCount()>0) popup.show(o,0,o.getHeight());
                },baoLoi);
        o.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { popup.setVisible(false); }
        });
        o.addActionListener(e -> {
            popup.putClientProperty("daChon",true);
            popup.setVisible(false);
        });
    }
}
