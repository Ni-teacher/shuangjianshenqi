package local.pager.duo;
import java.util.*;
public class Version3Test {
    public static void main(String[] args){
        assert Keys.names.length==Keys.codes.length;
        assert Keys.codes[23]==52;
        assert Keys.title(23,1).equals("Ctrl + X");
        assert Keys.title(25,3).equals("Ctrl + Shift + Z");
        assert Keys.title(38,4).equals("Alt + Tab");
        assert Keys.title(51,0).equals("F1");
        assert Keys.title(62,0).equals("F12");
        assert Keys.title(36,0).equals("Enter");
        for(int j=0;j<4;j++){
            Plan.Step s=Plan.simple(j+19,50,50);
            assert s.ms==400;
            float[] path=s.points();
            assert path[0]==path[2] && path[1]+path[3]==1f;
            assert path[1]-path[3]==new float[]{.5f,-.5f,.25f,-.25f}[j];
        }
        String old="3,225;1,50,50,75,50,65;17,10,32,81,57,371;18,50,50,75,50,550";
        assert old.equals(Plan.parse(old).encode());
        for(int i=0;i<Keys.codes.length;i++)for(int mod=0;mod<16;mod++){
            Plan p=Plan.parse(old);
            p.steps.add(Keys.key(i,mod,true));p.steps.add(Keys.key(i,mod,false));
            p.steps.add(new Plan.Step(24,59,9978,1,1,111));
            p.steps.add(new Plan.Step(25,1,9999,9786,1234,315));
            Plan v=Plan.parse(p.encode());
            assert p.encode().equals(v.encode());
            assert v.steps.get(3).title().equals(Keys.title(i,mod));
            assert v.steps.get(4).points()==null;
            assert v.steps.get(5).points()[0]==.0059f;
            assert v.steps.get(6).points()[2]==.9786f;
        }
        Geometry g=new Geometry(300,300,1200,2400);
        assert !g.contains(50,200) && g.contains(150,150);
        assert g.x(150)==5000 && g.x(112.5f)==2500 && g.y(75)==2500;
        assert g.x(0)==1 && g.y(400)==9999;
        g=new Geometry(300,300,2400,1200);
        assert !g.contains(150,5) && g.y(112.5f)==2500;
        for(int i=1;i<10000;i++){
            assert g.x(g.px(i))==i && g.y(g.py(i))==i;
        }
        System.out.println("v3 tests passed, "+Keys.codes.length+" keys, 16 modifier sets each");
    }
}
