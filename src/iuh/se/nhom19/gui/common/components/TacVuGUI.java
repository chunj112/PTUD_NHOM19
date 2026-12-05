package iuh.se.nhom19.gui.common.components;
import java.awt.*;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
/** Tác vụ DB chạy nền, khóa vùng đang ghi và luôn khôi phục khi lỗi. */
public final class TacVuGUI {
    private TacVuGUI(){
    }
    public static <T> void chay(JComponent panel,JLabel thongBao,Callable<T> viec,Consumer<T> xong) {
        if(Boolean.TRUE.equals(panel.getClientProperty("dangGhi")))return;
        panel.putClientProperty("dangGhi",true);
        Map<Component,Boolean> cu=new IdentityHashMap<>();
        khoa(panel,cu);
        thongBao.setText(" ");
        new SwingWorker<T,Void>() {
            protected T doInBackground() throws Exception{
                return viec.call();
            }
            protected void done(){
                panel.putClientProperty("dangGhi",false);
                cu.forEach(Component::setEnabled);
                try{
                    xong.accept(get());
                }
                catch(Exception e){
                    Throwable t=e;
                    while(t.getCause()!=null)t=t.getCause();
                    thongBao.setForeground(GiaoDienChung.DO);
                    thongBao.setText(t.getMessage()==null?"Không thực hiện được. Kiểm tra kết nối.":t.getMessage());
                }
            }
        }
        .execute();
    }
    private static void khoa(Component p,Map<Component,Boolean> cu){
        cu.put(p,p.isEnabled());
        p.setEnabled(false);
        if(p instanceof Container c)for(Component x:c.getComponents())khoa(x,cu);
    }
}
