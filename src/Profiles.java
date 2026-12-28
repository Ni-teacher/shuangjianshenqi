package local.pager.duo;

import android.content.SharedPreferences;

final class Profiles {
    static final int COUNT=6;
    static String key(int profile,int slot,int kind){return "macro."+profile+"."+slot+"."+kind;}
    static int current(SharedPreferences p){return p.getInt("current",0);}
    static String name(SharedPreferences p,int i){return p.getString("profile"+i,i==0?"日常翻页":"预设 "+(i+1));}
    static Plan read(SharedPreferences p,int slot,int kind){
        int i=current(p);
        String data=p.getString(key(i,slot,kind),null);
        if(data!=null){
            try{return Plan.parse(data);}catch(IllegalArgumentException e){return new Plan();}
        }
        int a=kind==0?Actions.initial(slot):0;
        if(i==0 && (kind==0||kind==2))a=p.getInt((kind==0?"tap":"hold")+slot,a);
        return Plan.one(a,p.getInt("x"+slot,50),p.getInt("y"+slot,50));
    }
}
