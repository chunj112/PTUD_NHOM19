package iuh.se.nhom19.gui.common.navigation;

import java.util.List;
import iuh.se.nhom19.entity.enums.ChucVu;

public enum MucSidebar {
    DASHBOARD("Dashboard",Nhom.TONG_QUAN,BieuTuongMenu.DASHBOARD,"start"),
    NHAN_SU("Quản lý nhân sự",Nhom.QUAN_TRI,BieuTuongMenu.NHAN_SU,"staff"),
    PHAN_CONG("Phân công lịch làm việc",Nhom.QUAN_TRI,BieuTuongMenu.CA,"assignment"),
    DICH_VU("Quản lý dịch vụ",Nhom.QUAN_TRI,BieuTuongMenu.DICH_VU,"services"),
    THUOC("Quản lý thuốc",Nhom.QUAN_TRI,BieuTuongMenu.THUOC,"medicine"),
    GOI_DIEU_TRI("Gói điều trị",Nhom.QUAN_TRI,BieuTuongMenu.PHAC_DO,"package"),
    BAO_CAO("Báo cáo thống kê",Nhom.THONG_KE,BieuTuongMenu.BAO_CAO,"reports"),
    LICH_HEN("Tiếp nhận & Lịch hẹn",Nhom.NGHIEP_VU,BieuTuongMenu.LICH_HEN,"booking"),
    THU_NGAN("Thu ngân",Nhom.NGHIEP_VU,BieuTuongMenu.THU_NGAN,"payment"),
    HO_SO("Hồ sơ bệnh nhân",Nhom.NGHIEP_VU,BieuTuongMenu.DICH_VU,"patient"),
    CHO_KHAM("Danh sách chờ khám",Nhom.NGHIEP_VU,BieuTuongMenu.DANH_SACH,"queue"),
    KHAM_BENH("Khám bệnh",Nhom.CHUYEN_MON,BieuTuongMenu.KHAM,"exam"),
    LICH_LAM_VIEC("Lịch làm việc",Nhom.CA_NHAN,BieuTuongMenu.LICH,"schedule");

    enum Nhom {
        TONG_QUAN("Tổng quan"),QUAN_TRI("Quản trị"),THONG_KE("Thống kê"),
        NGHIEP_VU("Nghiệp vụ"),CHUYEN_MON("Chuyên môn"),CA_NHAN("Cá nhân");
        final String ten;
        Nhom(String ten){this.ten=ten;}
    }

    final String ten;
    final Nhom nhom;
    public final BieuTuongMenu icon;
    public final String huongDan;

    MucSidebar(String ten,Nhom nhom,BieuTuongMenu icon,String huongDan){
        this.ten=ten;this.nhom=nhom;this.icon=icon;this.huongDan=huongDan;
    }

    static List<MucSidebar> theoChucVu(ChucVu chucVu){
        return switch(chucVu){
            case NHAN_VIEN_QUAN_LY -> List.of(DASHBOARD,NHAN_SU,PHAN_CONG,DICH_VU,THUOC,GOI_DIEU_TRI,BAO_CAO);
            case LE_TAN -> List.of(DASHBOARD,LICH_HEN,THU_NGAN,HO_SO,LICH_LAM_VIEC);
            case NHA_SI -> List.of(DASHBOARD,CHO_KHAM,KHAM_BENH,LICH_LAM_VIEC);
            case Y_TA -> List.of(DASHBOARD,CHO_KHAM,LICH_LAM_VIEC);
        };
    }

    String tenNhom(ChucVu chucVu){
        return this==CHO_KHAM&&chucVu==ChucVu.NHA_SI?Nhom.CHUYEN_MON.ten:nhom.ten;
    }
}
