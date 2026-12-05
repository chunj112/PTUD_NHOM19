package iuh.se.nhom19.entity.enums;

public enum GoiYDiUng {
    LIDOCAINE("Thuốc tê Lidocaine"),
    PENICILLIN("Kháng sinh Penicillin"),
    LATEX("Latex"),
    ARTICAINE("Thuốc tê Articaine"),
    AMOXICILLIN("Kháng sinh Amoxicillin"),
    CHLORHEXIDINE("Chlorhexidine"),
    ACRYLIC("Vật liệu nhựa Acrylic");

    private final String tenHienThi;

    GoiYDiUng(String tenHienThi) {
        this.tenHienThi=tenHienThi;
    }

    @Override
    public String toString() {
        return tenHienThi;
    }
}
