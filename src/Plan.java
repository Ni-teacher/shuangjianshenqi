package local.pager.duo;

import java.util.*;

final class Plan {
    static final int SWIPE=17, WAIT=18, KEY=23, POINT=24, DRAG=25, MULTI_MS=400, LIMIT=60*60*1000;
    static final String[] triggers={"单击","双击","长按","三击"};
    int repeats=1,gap=500;
    final ArrayList<Step> steps=new ArrayList<>();
    boolean complex(){return repeats!=1 || steps.size()>1;}
    static String name(int a){return a<17?Actions.names[a]:new String[]{"自定义滑动","等待","上滑 50%","下滑 50%","上滑 25%","下滑 25%","键盘按键","截图点击","截图滑动"}[a-17];}
    static int check(int v,int low,int high){
        if(v<low||v>high)throw new IllegalArgumentException();
        return v;
    }
    static final class Step {
        final int a,x,y,u,v,ms;
        Step(int a,int x,int y,int u,int v,int ms){
            this.a=check(a,1,25);
            if(a==KEY){
                this.x=check(x,0,Keys.codes.length-1);this.y=check(y,0,15);
                this.u=check(u,0,1);this.v=1;
            }else{
                int max=a>=POINT?9999:99;
                this.x=check(x,1,max);this.y=check(y,1,max);
                this.u=check(u,1,max);this.v=check(v,1,max);
            }
            this.ms=check(ms,1,a==WAIT?3600000:5000);
        }
        float[] points(){
            if(a==POINT)return new float[]{x/10000f,y/10000f};
            if(a==DRAG)return new float[]{x/10000f,y/10000f,u/10000f,v/10000f};
            if(a>=19&&a<=22){
                float d=(a<21?.25f:.125f)*(a%2==1?1:-1);
                return new float[]{.5f,.5f+d,.5f,.5f-d};
            }
            return a==SWIPE?new float[]{x/100f,y/100f,u/100f,v/100f}:Actions.path(a,x,y);}
        String title(){
            if(a==KEY)return Keys.title(x,y);
            if(a>=POINT)return (a==POINT?"点击 ":"滑动 ")+percent(x)+" · "+percent(y)+(a==DRAG?" → "+percent(u)+" · "+percent(v):"")+"  /  "+ms+" ms";
            String start=x+"%, "+y+"%";
            if(a==WAIT)return "等待 "+ms+" ms";
            if(a==SWIPE)return "滑动 "+start+" → "+u+"%, "+v+"% · "+ms+" ms";
            if(a==16)return "点击 "+start+" · "+ms+" ms";
            return name(a);
        }
        String encode(){return a+","+x+","+y+","+u+","+v+","+ms;}
    }
    static String percent(int v){return (v/100)+"."+String.format(Locale.ROOT,"%02d",v%100)+"%";}
    static Step simple(int a,int x,int y){return new Step(a,x,y,75,50,(a>=3&&a<=6)||a==SWIPE?250:a>=19&&a<=22?400:a==WAIT?500:65);}
    static Plan one(int a,int x,int y){
        Plan p=new Plan();if(a!=0)p.steps.add(simple(a,x,y));return p;
    }
    String title(int kind){
        if(steps.isEmpty())return new String[]{"保留原键","未启用","同单击","未启用"}[kind];
        String t=steps.size()==1?steps.get(0).title():steps.size()+" 步 · "+name(steps.get(0).a)+"…";
        return t+(repeats==1?"":repeats==0?" · 循环":" × "+repeats);
    }
    String encode(){
        StringBuilder s=new StringBuilder(repeats+","+gap);
        for(Step step:steps)s.append(';').append(step.encode());
        return s.toString();
    }
    static Plan parse(String data){
        String[] rows=data.split(";",-1);check(rows.length,1,101);
        String[] h=rows[0].split(",");check(h.length,2,2);
        Plan plan=new Plan();
        plan.repeats=check(Integer.parseInt(h[0]),0,9999);
        plan.gap=check(Integer.parseInt(h[1]),100,3600000);
        for(int k=1;k<rows.length;k++){
            String[] fields=rows[k].split(",");check(fields.length,6,6);
            int[] a=new int[6];for(int j=0;j<6;j++)a[j]=Integer.parseInt(fields[j]);
            plan.steps.add(new Step(a[0],a[1],a[2],a[3],a[4],a[5]));
        }
        return plan;
    }
    boolean another(int completed){return repeats==0||completed<repeats;}
    static int trigger(long duration,int taps,boolean hasHold){
        if(duration>=Actions.HOLD_MS)return hasHold?2:0;
        return taps==3?3:taps==2?1:0;
    }
}
