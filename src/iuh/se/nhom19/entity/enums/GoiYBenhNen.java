package iuh.se.nhom19.entity.enums;

public enum GoiYBenhNen {
    TANG_HUYET_AP("Tăng huyết áp"),
    TIEU_DUONG("Tiểu đường"),
    TIM_MACH("Bệnh tim mạch"),
    ROI_LOAN_DONG_MAU("Rối loạn đông máu"),
    HEN_PHE_QUAN("Hen phế quản"),
    BENH_GAN("Bệnh gan"),
    BENH_THAN("Bệnh thận"),
    VIEM_GAN_B("Viêm gan B");

    private final String tenHienThi;

    GoiYBenhNen(String tenHienThi) {
        this.tenHienThi=tenHienThi;
    }

    @Override
    public String toString() {
        return tenHienThi;
    }
}
