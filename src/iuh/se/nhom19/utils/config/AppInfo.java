package iuh.se.nhom19.utils.config;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public final class AppInfo {
    private static final Properties CAU_HINH=doc();
    private AppInfo(){}

    public static String ten(){return CAU_HINH.getProperty("app.name","DentaFlow");}
    public static String phienBan(){return CAU_HINH.getProperty("app.version","Chưa xác định");}
    public static String moTa(){return CAU_HINH.getProperty("app.description","Hệ thống quản lý phòng khám nha khoa");}
    public static String nhom(){return CAU_HINH.getProperty("app.team","Nhóm 19");}

    private static Properties doc(){
        var p=new Properties();
        try(var tep=AppInfo.class.getResourceAsStream("/app.properties")){
            if(tep!=null)p.load(new InputStreamReader(tep,StandardCharsets.UTF_8));
        }catch(IOException e){p.clear();}
        return p;
    }
}
