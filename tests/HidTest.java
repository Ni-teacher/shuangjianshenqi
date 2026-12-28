package local.pager.duo;

public class HidTest {
    static byte[] bytes(int... values){
        byte[] out=new byte[values.length];
        for(int i=0;i<values.length;i++)out[i]=(byte)values[i];
        return out;
    }
    public static void main(String[] args){
        assert Hid.describe(0x2908,bytes(7,3)).contains("ID 7 · 功能");
        assert Hid.describe(0x2908,bytes(2,2)).contains("输出");
        assert Hid.describe(0x2a50,bytes(2,0x34,0x12,0x78,0x56,0,1)).contains("VID 1234 · PID 5678");
        byte[] map=bytes(5,1,9,6,0xa1,1,0x85,1,5,8,0x75,1,0x95,5,0x91,2,0x95,3,0x91,1,
            0xa4,0x85,7,6,0,255,0x75,8,0x95,32,0xb1,2,0xb4,0xc0);
        String s=Hid.summary(map);
        System.out.println(s);
        assert s.contains("ID 1 输出 · 8 位 · 用途页 [0008 指示灯]");
        assert s.contains("ID 7 功能 · 256 位 · 用途页 [FF00 厂商定义]");
        assert Hid.summary(bytes(0x06,0xff)).contains("不完整");
        assert Hid.summary(bytes(0xa1,1)).contains("未闭合");
        System.out.println("HID tests passed");
    }
}
