package local.pager.duo;

import java.util.*;
import java.nio.charset.StandardCharsets;

final class Hid {
    static int u(byte b){return b&255;}
    static int word(byte[] b,int i){return u(b[i])+256*u(b[i+1]);}
    static String hex(byte[] b){
        StringBuilder s=new StringBuilder();
        for(byte x:b)s.append(String.format(Locale.ROOT,"%02X",u(x)));
        return s.toString();
    }
    static String describe(int code,byte[] b){
        if(b==null||b.length==0)return "空值";
        if(code==0x2a50 && b.length==7)
            return String.format(Locale.ROOT,"来源 %d · VID %04X · PID %04X · 版本 %04X",u(b[0]),word(b,1),word(b,3),word(b,5));
        if(code==0x2908 && b.length==2){
            int type=u(b[1]);
            return "ID "+u(b[0])+" · "+(type==1?"输入":type==2?"输出":type==3?"功能 (Feature)":"未知类型 "+type);
        }
        if(code==0x2a4b)return b.length+" 字节\n"+summary(b)+"原始数据 "+hex(b);
        if(code==0x2908||code==0x2a50)return "异常长度 "+hex(b);
        return new String(b,StandardCharsets.UTF_8).replaceAll("\\p{C}","").trim();
    }
    // Summarize Output/Feature main items. Include constant padding in report sizes.
    static String summary(byte[] b){
        long[] state=new long[4]; // usage page, report size, report count, report id
        Deque<long[]> stack=new ArrayDeque<>();
        Map<String,Long> bits=new LinkedHashMap<>();
        Map<String,Set<String>> pages=new HashMap<>();
        int depth=0;
        for(int pos=0;pos<b.length;){
            int tag=u(b[pos++]);
            if(tag==254)return "含长项目，需人工解析\n";
            int n=tag&3;if(n==3)n=4;
            if(pos+n>b.length)return "描述不完整\n";
            long v=0;
            for(int k=0;k<n;k++)v|=(long)u(b[pos++])<<(8*k);
            switch(tag&252){
                case 4: state[0]=v;break;
                case 116: state[1]=v;break;
                case 148: state[2]=v;break;
                case 132: state[3]=v;break;
                case 164:stack.push(state.clone());break;
                case 180:if(stack.isEmpty())return "描述栈异常\n";state=stack.pop();break;
                case 160:depth++;break;
                case 192:if(--depth<0)return "集合异常\n";break;
                case 144:case 176:
                    String name="ID "+state[3]+((tag&252)==144?" 输出":" 功能");
                    if(state[1]>65535||state[2]>65535)return "字段过大\n";
                    bits.put(name,bits.getOrDefault(name,0L)+state[1]*state[2]);
                    Set<String> set=pages.computeIfAbsent(name,x->new LinkedHashSet<>());
                    if((v&1)==0)set.add(String.format(Locale.ROOT,"%04X",state[0])+
                        (state[0]>=0xff00?" 厂商定义":state[0]==8?" 指示灯":""));
                    break;
            }
        }
        if(depth!=0)return "集合未闭合，描述可能不完整\n";
        StringBuilder out=new StringBuilder();
        for(String key:bits.keySet())out.append(key).append(" · ").append(bits.get(key)).append(" 位 · 用途页 ").append(pages.get(key)).append("\n");
        return out.length()==0?"未找到输出或功能项\n":out.toString();
    }
}
