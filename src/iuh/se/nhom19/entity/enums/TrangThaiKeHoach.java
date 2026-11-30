package iuh.se.nhom19.entity.enums;
public enum TrangThaiKeHoach {
    NHAP("Nháp"),DANG_THUC_HIEN("Đang thực hiện"),TAM_DUNG("Tạm dừng"),HOAN_THANH("Hoàn thành"),DA_HUY("Đã hủy");
    private final String ten;
    TrangThaiKeHoach(String ten){
        this.ten=ten;
    }
    @Override public String toString(){
        return ten;
    }
    public boolean sang(TrangThaiKeHoach moi){
        if(moi==null)return false;
        if(this==moi)return true;
        return switch(this){
            case NHAP->moi==DANG_THUC_HIEN||moi==DA_HUY;
            case DANG_THUC_HIEN->moi==TAM_DUNG||moi==HOAN_THANH||moi==DA_HUY;
            case TAM_DUNG->moi==DANG_THUC_HIEN||moi==DA_HUY;
            default->false;
        }
        ;
    }
}
