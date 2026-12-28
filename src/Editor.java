package local.pager.duo;

import android.app.*;
import android.view.*;
import android.widget.*;
import android.text.InputType;
import java.util.Collections;

final class Editor {
    final Main ui;
    Plan plan;
    final int slot,kind,profile;
    LinearLayout rows;
    EditText times,gap;
    Dialog dialog;
    Button quick;
    void refreshQuick(){
        if(quick!=null)quick.setVisibility(plan.steps.size()==1?View.VISIBLE:View.GONE);
    }
    Editor(Main m,int s,int k){
        ui=m;slot=s;kind=k;profile=Profiles.current(m.p);plan=Profiles.read(m.p,s,k);
    }
    LinearLayout col(){
        LinearLayout c=new LinearLayout(ui);c.setOrientation(LinearLayout.VERTICAL);return c;
    }
    EditText field(LinearLayout parent,String title,int value){
        ui.label(parent,title,14,Main.GREY).setPadding(0,ui.dp(10),0,ui.dp(4));
        EditText f=ui.input(parent,""+value);f.setInputType(InputType.TYPE_CLASS_NUMBER);return f;
    }
    int value(EditText f,int min,int max){
        try{return Plan.check(Integer.parseInt(f.getText().toString()),min,max);}
        catch(IllegalArgumentException ex){
            f.requestFocus();f.setError("请输入 "+min+" 到 "+max+" 的整数");throw ex;
        }
    }
    void show(){
        LinearLayout body=col();
        LinearLayout actions=ui.section(body);
        ui.label(actions,"执行步骤",19,Main.INK);
        ui.label(actions,"点步骤可替换、调整顺序或删除。",14,Main.GREY);
        rows=col();actions.addView(rows,-1,-2);render();
        LinearLayout immediate=ui.row(actions);ui.margin(immediate,0,10);
        quick=ui.split(immediate,"替换动作",v->pick(0));
        Button append=ui.split(immediate,"＋ 添加步骤",v->pick(-1));
        ui.style(append,Main.BLUE,Main.WHITE);
        refreshQuick();
        LinearLayout repeat=ui.section(body);
        ui.label(repeat,"循环",18,Main.INK);
        times=field(repeat,"执行次数（0 为持续循环）",plan.repeats);
        gap=field(repeat,"轮次间隔（毫秒，至少 100）",plan.gap);
        ui.label(repeat,"一次最多运行 1 小时。按音量减可停止后续操作。",13,Main.GREY);
        ui.button(body,new String[]{"保留原键","停用双击","同单击","停用三击"}[kind],v->{
            new AlertDialog.Builder(ui).setMessage(kind==0?"放行原键会让此键的双击、三击和长按暂停生效。确定移除单击步骤？":"确定移除此动作的全部步骤？")
            .setPositiveButton("确定",(d,w)->save(new Plan())).setNegativeButton("取消",null).show();
        });
        dialog=ui.sheet((slot==0?"左键":"右键")+" · "+Plan.triggers[kind],body,"保存",v->{
            if(plan.steps.isEmpty()){ui.msg("请先添加步骤，或使用下方的选项");return;}
            try{plan.repeats=value(times,0,9999);plan.gap=value(gap,100,3600000);}
            catch(IllegalArgumentException ex){return;}
            if(plan.repeats==0)new AlertDialog.Builder(ui).setTitle("保存持续循环？")
                .setMessage("下次触发会反复执行。按手机音量减、绑定键或红色停止按钮可停止后续步骤。")
                .setPositiveButton("保存",(d,w)->save(plan)).setNegativeButton("返回",null).show();
            else save(plan);
        });
    }
    void save(Plan p){
        ui.p.edit().putString(Profiles.key(profile,slot,kind),p.encode()).apply();
        dialog.dismiss();ui.update();ui.msg("已保存到手机");
    }
    void render(){
        rows.removeAllViews();refreshQuick();
        if(plan.steps.isEmpty())ui.label(rows,"当前"+plan.title(kind),16,Main.INK);
        for(int j=0;j<plan.steps.size();j++){
            int n=j;Button b=ui.line(rows,(j+1)+"    "+plan.steps.get(j).title(),v->menu(n));
            b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);b.setPadding(ui.dp(12),ui.dp(6),ui.dp(8),ui.dp(6));
        }
    }
    void menu(int i){
        Plan.Step s=plan.steps.get(i);
        new AlertDialog.Builder(ui).setTitle(s.title()).setItems(new String[]{"修改动作或参数","换成其他动作","上移","下移","复制一步","移除这一步"},(d,j)->{
            int n=plan.steps.size();
            if(j==0){if(s.a==23)keyboard(i,s);else if(s.a>=16||s.a>=3&&s.a<=6)configure(i,s);else pick(i);return;}
            if(j==1){pick(i);return;}
            if(j==2&&i>0)Collections.swap(plan.steps,i,i-1);
            if(j==3&&i<n-1)Collections.swap(plan.steps,i,i+1);
            if(j==4){if(n>=100){ui.msg("最多 100 步");return;}plan.steps.add(i+1,s);}
            if(j==5)plan.steps.remove(i);
            render();
        }).show();
    }
    void pick(int i){
        if(i<0 && plan.steps.size()>=100){ui.msg("最多 100 步");return;}
        LinearLayout body=col();
        Dialog[] d=new Dialog[1];
        String[] sections={"精确操作","垂直滑动","常用手势","音频与系统"};
        int[][] groups={{24,25,23,18,16,17},{21,22,19,20},{1,2,7,3,4,5,6},{8,9,10,11,12,13,14,15}};
        for(int j=0;j<groups.length;j++){
            LinearLayout c=ui.section(body);
            ui.label(c,sections[j],18,Main.INK);
            if(j==1)ui.label(c,"按屏幕高度计算，实际滚动距离取决于应用。",13,Main.GREY);
            for(int k=0;k<groups[j].length;k+=2){
                LinearLayout r=ui.row(c);ui.margin(r,0,7);
                for(int n=k;n<Math.min(k+2,groups[j].length);n++){
                    int a=groups[j][n];
                    String text=a==24?"截图选点":a==25?"截图滑动":a==23?"键盘组合键":a==5?"上滑 · 原版":a==6?"下滑 · 原版":Plan.name(a);
                    Button b=ui.split(r,text,v->{
                        d[0].dismiss();
                        if(a==24||a==25)ui.shot.pick(this,i,a==25,null);
                        else if(a==23)keyboard(i,Keys.key(23,1,false));
                        else{
                            Plan.Step s=Plan.simple(a,a==17?25:50,50);
                            if(a>=16&&a<=18)configure(i,s);else put(i,s);
                        }
                    });
                    if(a==24)ui.style(b,Main.BLUE,Main.WHITE);
                }
            }
        }
        d[0]=ui.sheet(i<0?"添加步骤":"替换步骤",body,null,null);
    }
    void keyboard(int i,Plan.Step step){
        if(android.os.Build.VERSION.SDK_INT<33){ui.msg("键盘动作需 Android 13 及以上");return;}
        LinearLayout body=col(),header=ui.section(body);
        header.setBackground(ui.box(Main.INK,18));
        ui.label(header,"组合方式",18,Main.WHITE);TextView preview=new TextView(ui);preview.setTextColor(Main.BLUE);preview.setTextSize(18);preview.setGravity(Gravity.CENTER);
        ui.label(header,"需先点入目标应用的输入框。部分应用不响应外接键。",13,0xffc4ceeb);
        LinearLayout c=ui.section(body);ui.label(c,"常用编辑",17,Main.INK);
        int[] current={step.x,step.y};
        Button[] mods=new Button[4],keys=new Button[Keys.codes.length];
        CheckBox raw=new CheckBox(ui);raw.setChecked(step.u==1);
        Runnable draw=()->{
            preview.setText(Keys.title(current[0],current[1]));
            for(int j=0;j<4;j++){
                boolean on=(current[1]&(1<<j))!=0;ui.style(mods[j],on?Main.BLUE:Main.BG,on?Main.WHITE:Main.INK);
                ui.pad(mods[j],1,6);
            }
            for(int j=0;j<keys.length;j++){
                boolean on=j==current[0];ui.style(keys[j],on?Main.BLUE:Main.BG,on?Main.WHITE:Main.INK);
                ui.pad(keys[j],0,5);
            }
        };
        String[] labels={"剪切","复制","粘贴","全选","撤销","重做"};
        int[] indices={23,2,21,0,25,24};
        for(int n=0;n<6;n+=3){
            LinearLayout r=ui.row(c);ui.margin(r,0,6);
            for(int j=n;j<n+3;j++){
                int index=indices[j];
                Button b=ui.split(r,labels[j]+"\nCtrl+"+Keys.names[index],v->{current[0]=index;current[1]=1;raw.setChecked(false);draw.run();});
                b.setTextSize(13);ui.pad(b,0,5);
            }
        }
        raw.setText("发送原始按键事件");raw.setTextSize(14);raw.setTextColor(Main.INK);c.addView(raw);
        ui.label(c,"默认优先调用输入框的编辑命令。若目标应用需要实际组合键，可勾选上方选项。",13,Main.GREY);
        c=ui.section(body);ui.label(c,"修饰键 · 可多选",17,Main.INK);
        LinearLayout r=ui.row(c);
        for(int j=0;j<4;j++){
            int bit=1<<j;mods[j]=ui.split(r,Keys.mods[j],v->{current[1]^=bit;draw.run();});mods[j].setTextSize(14);
        }
        int[] cuts={0,26,36,51,63,keys.length};
        String[] titles={"字母","数字","导航与编辑","功能键","符号"};
        for(int t=0;t<5;t++){
            ui.label(c,titles[t],15,Main.GREY).setPadding(0,ui.dp(14),0,ui.dp(4));
            int cols=t==2?3:6;
            for(int n=cuts[t];n<cuts[t+1];n+=cols){
                r=ui.row(c);ui.margin(r,0,4);
                for(int j=n;j<n+cols;j++){
                    if(j>=cuts[t+1]){ui.split(r,"",null).setVisibility(View.INVISIBLE);continue;}
                    int index=j;keys[j]=ui.split(r,Keys.names[j],v->{current[0]=index;draw.run();});keys[j].setTextSize(t==2||t==3?13:15);
                }
            }
        }
        draw.run();Dialog[] d=new Dialog[1];
        d[0]=ui.sheet("键盘按键",body,"确定",v->{put(i,Keys.key(current[0],current[1],raw.isChecked()));d[0].dismiss();});
        ui.pad(preview,8,8);preview.setBackgroundColor(Main.PALE);
        LinearLayout shell=(LinearLayout)body.getParent().getParent();
        shell.addView(preview,1,new LinearLayout.LayoutParams(-1,-2));
    }
    void put(int i,Plan.Step s){
        if(i<0)plan.steps.add(s);else plan.steps.set(i,s);render();
    }
    void configure(int i,Plan.Step s){
        LinearLayout body=col(),c=ui.section(body);EditText[] f=new EditText[4];
        Button again=null;
        boolean wait=s.a==18,swipe=s.a==17;
        if(s.a>=24){
            ui.label(c,s.title(),17,Main.INK);
            again=ui.button(c,"从截图重新选点",null);
        }
        if(s.a==16||swipe){
            ui.label(c,"从全屏左上角计算百分比，范围 1–99。中心为 50、50。循环时请避开右上角停止按钮。",14,Main.GREY);
            f[0]=field(c,swipe?"起点 X  横向 %":"X  横向 %",s.x);
            f[1]=field(c,swipe?"起点 Y  纵向 %":"Y  纵向 %",s.y);
            if(swipe){f[2]=field(c,"终点 X  横向 %",s.u);f[3]=field(c,"终点 Y  纵向 %",s.v);}
        }
        EditText ms=field(c,wait?"等待毫秒数":(swipe||s.a==25||s.a>=19&&s.a<=22||s.a>=3&&s.a<=6)?"滑动时长（毫秒）":"按住时长（毫秒）",s.ms);
        Dialog[] d=new Dialog[1];
        d[0]=ui.sheet(Plan.name(s.a),body,"确定",v->{
            try{
                int[] xy={s.x,s.y,s.u,s.v};
                for(int k=0;k<4;k++)if(f[k]!=null)xy[k]=value(f[k],1,99);
                put(i,new Plan.Step(s.a,xy[0],xy[1],xy[2],xy[3],value(ms,1,wait?3600000:5000)));
                d[0].dismiss();
            }catch(IllegalArgumentException ignored){}
        });
        if(again!=null)again.setOnClickListener(v->{d[0].dismiss();ui.shot.pick(this,i,s.a==25,s);});
    }
}
