package iuh.se.nhom19.utils.image;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

public final class DocAnhXQuang {
    public static final int TOI_DA_BYTE=10*1024*1024;
    private static final long TOI_DA_PIXEL=16_000_000;
    private DocAnhXQuang() {}
    public record Tep(String ten,String mime,byte[] goc,byte[] anhNho) {}

    public static Tep doc(Path p) throws IOException {
        if(!Files.isRegularFile(p)||!Files.isReadable(p)) throw new IOException("Không đọc được tập tin ảnh.");
        String ten=p.getFileName().toString();
        if(!ten.toLowerCase(Locale.ROOT).matches(".+\\.(jpg|jpeg|png)"))
            throw new IOException("Chọn tệp JPG, JPEG hoặc PNG.");
        byte[] duLieu;
        try(var in=Files.newInputStream(p)) { duLieu=in.readNBytes(TOI_DA_BYTE+1); }
        return kiemTra(ten,duLieu);
    }

    public static Tep kiemTra(String ten,byte[] duLieu) throws IOException {
        if(duLieu.length==0||duLieu.length>TOI_DA_BYTE) throw new IOException("Ảnh phải có dung lượng từ 1 byte đến 10 MB.");
        try(var vao=new MemoryCacheImageInputStream(new ByteArrayInputStream(duLieu))) {
            var boDoc=ImageIO.getImageReaders(vao);
            if(!boDoc.hasNext()) throw new IOException("Tập tin không phải ảnh JPG hoặc PNG hợp lệ.");
            var doc=boDoc.next();
            try {
                String mime=switch(doc.getFormatName().toLowerCase(Locale.ROOT)) {
                    case "jpeg","jpg" -> "image/jpeg";
                    case "png" -> "image/png";
                    default -> throw new IOException("Chỉ hỗ trợ nội dung JPG hoặc PNG.");
                };
                doc.setInput(vao,true,true);
                int w=doc.getWidth(0), h=doc.getHeight(0);
                if(w<=0||h<=0||(long)w*h>TOI_DA_PIXEL) throw new IOException("Ảnh vượt quá giới hạn 16 triệu điểm ảnh.");
                var anh=doc.read(0);
                if(anh==null) throw new IOException("Không giải mã được ảnh.");
                double tyLe=Math.min(1,Math.min(260.0/w,160.0/h));
                var nho=new BufferedImage(Math.max(1,(int)(w*tyLe)),Math.max(1,(int)(h*tyLe)),BufferedImage.TYPE_INT_RGB);
                var g=nho.createGraphics();
                g.setColor(Color.WHITE);g.fillRect(0,0,nho.getWidth(),nho.getHeight());
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(anh,0,0,nho.getWidth(),nho.getHeight(),null);
                g.dispose();anh.flush();
                var ra=new ByteArrayOutputStream();
                ImageIO.write(nho,"png",ra);
                nho.flush();
                return new Tep(ten,mime,duLieu,ra.toByteArray());
            } finally { doc.dispose(); }
        }
    }

    public static BufferedImage giaiMa(byte[] bytes) throws IOException {
        try(var vao=new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
            var boDoc=ImageIO.getImageReaders(vao);
            if(!boDoc.hasNext())throw new IOException("Không giải mã được ảnh đã lưu.");
            var doc=boDoc.next();
            try{
                doc.setInput(vao,true,true);
                if((long)doc.getWidth(0)*doc.getHeight(0)>TOI_DA_PIXEL)
                    throw new IOException("Ảnh vượt giới hạn điểm ảnh.");
                return doc.read(0);
            }finally{doc.dispose();}
        }
    }
}
