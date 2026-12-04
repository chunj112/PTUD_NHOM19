package iuh.se.nhom19.entity;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Tạo liên kết chỉ có mã khi truy vấn chưa cần đọc các thuộc tính còn lại của đối tượng. */
public final class ThamChieu {
    private ThamChieu() { }

    public static <T> T tuMa(String ma, Supplier<T> tao, BiConsumer<T, String> ganMa) {
        if (ma == null) return null;
        T doiTuong = tao.get();
        ganMa.accept(doiTuong, ma);
        return doiTuong;
    }

    public static <T> String ma(T doiTuong, Function<T, String> docMa) {
        return doiTuong == null ? null : docMa.apply(doiTuong);
    }

    public static DichVu dichVu(String ma) {
        return tuMa(ma, DichVu::new, DichVu::setMaDV);
    }
}
