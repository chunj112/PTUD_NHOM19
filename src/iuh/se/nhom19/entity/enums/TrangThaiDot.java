package iuh.se.nhom19.entity.enums;
public enum TrangThaiDot {
    CHUA_LEN_LICH("Chưa lên lịch"),DA_LEN_LICH("Đã lên lịch"),DANG_THUC_HIEN("Đang thực hiện"),HOAN_THANH("Hoàn thành"),BO_QUA("Bỏ qua");
    private final String ten;
    TrangThaiDot(String ten){
        this.ten=ten;
    }
    @Override public String toString(){
        return ten;
    }
    public boolean sang(TrangThaiDot moi){
        if(moi==null)return false;
        if(this==moi)return true;
        return switch(this){
            case CHUA_LEN_LICH->moi==DA_LEN_LICH||moi==DANG_THUC_HIEN||moi==BO_QUA;
            case DA_LEN_LICH->moi==CHUA_LEN_LICH||moi==DANG_THUC_HIEN;
            case DANG_THUC_HIEN->moi==HOAN_THANH;
            default->false;
        }
        ;
    }
}
