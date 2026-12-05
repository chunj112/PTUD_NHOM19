package iuh.se.nhom19.dao.common;
import java.sql.*;
import java.util.*;
/** Chỉ hỗ trợ JDBC bind tham số, không quyết định nghiệp vụ. */
public final class LenhDAO {
    private LenhDAO(){
    }
    @FunctionalInterface public interface Doc<T>{
        T lay(ResultSet r)throws SQLException;
    }
    public static PreparedStatement lenh(Connection c,String sql,Object... args)throws SQLException {
        var s=c.prepareStatement(sql);
        try{
            for(int i=0;
            i<args.length;
            i++)s.setObject(i+1,args[i] instanceof Enum<?> e?e.name():args[i]);
            return s;
        }
        catch(SQLException|RuntimeException e){
            s.close();
            throw e;
        }
    }
    public static int ghi(Connection c,String sql,Object... args)throws SQLException {
        try(var s=lenh(c,sql,args)){
            return s.executeUpdate();
        }
    }
    public static <T> List<T> doc(Connection c,String sql,Doc<T> map,Object... args)throws SQLException {
        var ds=new ArrayList<T>();
        try(var s=lenh(c,sql,args);
        var r=s.executeQuery()){
            while(r.next())ds.add(map.lay(r));
        }
        return ds;
    }
    public static void canBang(Connection c,String bang,String cot,String script)throws SQLException {
        if(!GiaoDichDAO.coCot(c,bang,cot))throw new IllegalArgumentException("Cần chạy database/"+script+" trong SSMS trước khi dùng chức năng này.");
    }
}
