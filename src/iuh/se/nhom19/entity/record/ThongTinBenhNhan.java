package iuh.se.nhom19.entity.record;

import iuh.se.nhom19.entity.BenhNhan;
import iuh.se.nhom19.entity.HoSoBenhAn;
import iuh.se.nhom19.entity.ThamChieu;

public record ThongTinBenhNhan(BenhNhan benhNhan, HoSoBenhAn hoSoBenhAn) {
    public static ThongTinBenhNhan tuMaBenhAn(BenhNhan benhNhan, String maHSBA) {
        HoSoBenhAn hoSo = ThamChieu.tuMa(maHSBA, HoSoBenhAn::new, HoSoBenhAn::setMaHSBA);
        if (hoSo != null) hoSo.setBenhNhan(benhNhan);
        return new ThongTinBenhNhan(benhNhan, hoSo);
    }

    public String maHSBA() { return ThamChieu.ma(hoSoBenhAn, HoSoBenhAn::getMaHSBA); }

    public boolean coBenhAn() {
        return hoSoBenhAn != null;
    }
}
