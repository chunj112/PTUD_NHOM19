package iuh.se.nhom19.utils.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class MatKhau {
    private static final String TIEN_TO="$df-pbkdf2-sha256$";
    private static final int SO_VONG=600_000;
    private static final SecureRandom NGAN_NHIEN=new SecureRandom();

    private MatKhau() {}

    public static String bam(String nhap){
        byte[] muoi=new byte[16];
        NGAN_NHIEN.nextBytes(muoi);
        var ma=Base64.getEncoder();
        return TIEN_TO+ma.encodeToString(muoi)+"$"+ma.encodeToString(khoa(nhap,muoi));
    }

    public static boolean khop(String nhap,String daLuu){
        if(nhap==null||daLuu==null)return false;
        if(!daLuu.startsWith(TIEN_TO)){
            byte[] a=nhap.getBytes(StandardCharsets.UTF_8),b=daLuu.getBytes(StandardCharsets.UTF_8);
            try{return MessageDigest.isEqual(a,b);}finally{Arrays.fill(a,(byte)0);Arrays.fill(b,(byte)0);}
        }
        String[] phan=daLuu.substring(TIEN_TO.length()).split("\\$",-1);
        if(phan.length!=2)return false;
        try{
            var giai=Base64.getDecoder();
            byte[] muoi=giai.decode(phan[0]),ketQua=giai.decode(phan[1]);
            return muoi.length==16&&ketQua.length==32&&MessageDigest.isEqual(ketQua,khoa(nhap,muoi));
        }catch(IllegalArgumentException e){return false;}
    }

    private static byte[] khoa(String nhap,byte[] muoi){
        char[] kyTu=nhap.toCharArray();
        var dacTa=new PBEKeySpec(kyTu,muoi,SO_VONG,256);
        Arrays.fill(kyTu,'\0');
        try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(dacTa).getEncoded();}
        catch(GeneralSecurityException e){throw new IllegalStateException("Không khởi tạo được mã hóa mật khẩu.",e);}
        finally{dacTa.clearPassword();}
    }
}
