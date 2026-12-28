package local.pager.duo;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class Main extends Activity {
    static final int BLUE=0xff334fe2, INK=0xff111c34, GREY=0xff57657b, BG=0xfff3f5fa, PALE=0xffeaf0ff, LINE=0xffdce2ef, WHITE=Color.WHITE;
    SharedPreferences p;
    LinearLayout root,content;
    TextView status,caption,info,profile;
    Button bind,tab0,tab1,home,settingsTab;
    LinearLayout[] edit=new LinearLayout[Plan.triggers.length]; TextView[] value=new TextView[Plan.triggers.length];
    Switch enabled;
    int learning=-1,slot=0,page=0;
    Probe probe;
    Shot shot;
    Handler timer=new Handler(Looper.getMainLooper());
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    GradientDrawable box(int color,int r){
        GradientDrawable b=new GradientDrawable();b.setColor(color);b.setCornerRadius(dp(r));return b;
    }
    void pad(View v,int x,int y){v.setPadding(dp(x),dp(y),dp(x),dp(y));}
    LinearLayout col(){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);return c;}
    LinearLayout row(LinearLayout c){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);c.addView(r,-1,-2);return r;}
    void flex(View v){LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)v.getLayoutParams();lp.weight=1;lp.width=0;v.setLayoutParams(lp);}
    void margin(View v,int x,int y){LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)v.getLayoutParams();lp.setMargins(dp(x),dp(y),dp(x),0);v.setLayoutParams(lp);}
    LinearLayout section(LinearLayout parent){
        LinearLayout c=col();c.setBackground(box(WHITE,20));pad(c,16,15);
        parent.addView(c,-1,-2);margin(c,0,14);return c;
    }
    TextView label(LinearLayout c,String s,int size,int color){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        pad(t,0,4);t.setLineSpacing(0,1.09f);if(size>=17)t.setTypeface(Typeface.create("sans-serif-medium",0));
        c.addView(t,-2,-2);return t;
    }
    void style(Button b,int color,int fg){
        b.setTextColor(fg);b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x256d82ed),box(color,13),box(WHITE,13)));
        pad(b,10,10);
    }
    Button button(LinearLayout c,String title,View.OnClickListener listener){
        Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextSize(15);b.setLetterSpacing(0);
        b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setStateListAnimator(null);
        style(b,PALE,BLUE);b.setOnClickListener(listener);
        c.addView(b,c.getOrientation()==LinearLayout.VERTICAL?-1:-2,-2);
        if(c.getOrientation()==LinearLayout.VERTICAL)margin(b,0,7);return b;
    }
    Button split(LinearLayout r,String title,View.OnClickListener action){
        Button b=button(r,title,action);flex(b);margin(b,2,0);return b;
    }
    Button line(LinearLayout c,String title,View.OnClickListener action){
        Button b=button(c,title,action);style(b,BG,INK);b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);pad(b,14,14);return b;
    }
    Button primary(LinearLayout c,String title,View.OnClickListener action){
        Button b=button(c,title,action);style(b,BLUE,WHITE);return b;
    }
    EditText input(LinearLayout c,String value){
        EditText e=new EditText(this);e.setTextColor(INK);e.setTextSize(17);e.setSingleLine();e.setText(value);
        e.setSelectAllOnFocus(true);e.setBackground(box(BG,12));pad(e,13,12);e.setMinHeight(dp(48));
        c.addView(e,-1,-2);margin(e,0,4);return e;
    }
    ScrollView scroll(LinearLayout c){ScrollView s=new ScrollView(this);s.setVerticalScrollBarEnabled(false);s.addView(c,-1,-2);return s;}
    Dialog sheet(String heading,LinearLayout body,String done,View.OnClickListener save){
        Dialog d=new Dialog(this,android.R.style.Theme_Material_Light_NoActionBar);
        LinearLayout shell=col();shell.setBackgroundColor(BG);
        LinearLayout head=row(shell);head.setBackgroundColor(WHITE);pad(head,8,6);
        Button back=button(head,"返回",v->d.dismiss());style(back,WHITE,GREY);
        TextView title=label(head,heading,18,INK);title.setGravity(Gravity.CENTER);flex(title);
        Button ok=button(head,done==null?"关闭":done,done==null?v->d.dismiss():save);
        if(done!=null)style(ok,BLUE,WHITE);else ok.setVisibility(View.INVISIBLE);
        pad(body,16,12);body.setPadding(dp(16),0,dp(16),dp(32));
        shell.addView(scroll(body),new LinearLayout.LayoutParams(-1,0,1));
        d.setContentView(shell);d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        bars(d.getWindow());d.show();return d;
    }
    void bars(Window w){
        w.setStatusBarColor(BG);w.setNavigationBarColor(WHITE);
        w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);bars(getWindow());p=getSharedPreferences("duo",0);
        if(!p.contains("v2"))p.edit().putBoolean("v2",true).putBoolean("enabled",false).apply();
        probe=new Probe(this);shot=new Shot(this);
        root=col();root.setBackgroundColor(BG);setContentView(root);
        content=col();root.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=row(root);nav.setBackgroundColor(WHITE);pad(nav,15,9);
        home=split(nav,"按键配置",v->render(0));settingsTab=split(nav,"设备与设置",v->render(1));
        if(state!=null)slot=state.getInt("slot");render(state==null?0:state.getInt("page"));shot.restore(state);
    }
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putInt("page",page);out.putInt("slot",slot);shot.save(out);}
    void eventRow(LinearLayout card,int k){
        LinearLayout r=row(card);edit[k]=r;pad(r,13,14);margin(r,0,8);
        r.setBackground(new RippleDrawable(ColorStateList.valueOf(0x22334fe2),box(BG,14),box(WHITE,14)));
        r.setOnClickListener(v->{cancel();new Editor(this,slot,k).show();});
        r.setFocusable(true);
        TextView key=label(r,Plan.triggers[k],16,INK);key.setTypeface(Typeface.DEFAULT_BOLD);
        key.setMinWidth(dp(53));value[k]=label(r,"",14,GREY);flex(value[k]);value[k].setGravity(Gravity.END);
        TextView arrow=label(r,"›",20,BLUE);arrow.setPadding(dp(10),0,0,0);
    }
    void render(int target){
        learning=-1;timer.removeCallbacksAndMessages(null);page=target;
        content.removeAllViews();LinearLayout body=col();body.setPadding(dp(17),dp(14),dp(17),dp(28));content.addView(scroll(body),-1,-1);
        style(home,page==0?PALE:WHITE,page==0?BLUE:GREY);style(settingsTab,page==1?PALE:WHITE,page==1?BLUE:GREY);
        LinearLayout title=row(body);flex(label(title,page==0?"双键翻页":"设备与设置",27,INK));
        label(title,"v3.2",14,GREY);
        LinearLayout hero=section(body);hero.setBackground(box(INK,21));pad(hero,19,17);
        enabled=new Switch(this);enabled.setText("手机映射");enabled.setTextSize(19);enabled.setTextColor(WHITE);
        enabled.setTrackTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{0xff627aff,0xff697385}));
        enabled.setThumbTintList(ColorStateList.valueOf(WHITE));
        enabled.setMinHeight(dp(44));enabled.setChecked(p.getBoolean("enabled",false));hero.addView(enabled,-1,-2);
        enabled.setOnCheckedChangeListener((v,on)->{p.edit().putBoolean("enabled",on).apply();update();if(on&&!Mapper.ready)access();});
        status=label(hero,"",14,0xffc4ceeb);
        if(page==0){
            LinearLayout h=row(hero);margin(h,0,12);
            profile=label(h,"",17,WHITE);flex(profile);
            Button change=button(h,"切换预设",v->selectProfile());style(change,0xff2a395a,WHITE);
            LinearLayout r=row(body);margin(r,0,18);r.setBackground(box(0xffe2e7f2,16));pad(r,3,4);
            tab0=split(r,"左键",v->select(0));tab1=split(r,"右键",v->select(1));
            LinearLayout card=section(body);
            LinearLayout line=row(card);caption=label(line,"",19,INK);flex(caption);
            bind=button(line,"学习按键",v->learnNow());
            info=label(card,"",13,GREY);
            for(int k:new int[]{0,1,3,2})eventRow(card,k);
            label(body,"双击、三击时，每次松开后请在 400 毫秒内再按同一键。启用三击后，双击会等待 400 毫秒。循环时可按音量减或绑定键停止。",13,GREY).setPadding(dp(6),dp(14),dp(6),0);
            if(!Mapper.ready)primary(body,"开启无障碍服务",v->access());
        }else{
            LinearLayout c=section(body);label(c,"首次设置",18,INK);
            label(c,"系统蓝牙连接 iKeyMouse_KM，使用场景十。返回按键配置，分别学习左键 F7、右键 F8。",14,GREY);
            line(c,"系统蓝牙设置",v->settings(Settings.ACTION_BLUETOOTH_SETTINGS));
            line(c,"无障碍服务",v->access());
            c=section(body);label(c,"按键绑定",18,INK);
            for(int j=0;j<2;j++){int i=j;line(c,(j==0?"左键    ":"右键    ")+p.getString("name"+j,"未绑定"),v->manage(i));}
            c=section(body);label(c,"蓝牙检测",18,INK);
            label(c,"读取已配对设备的版本、标识与 HID 描述。日常使用无需此权限。",14,GREY);
            button(c,"选择已配对设备",v->probe.pick());
            c=section(body);label(c,"使用提示",18,INK);
            label(c,"截图只在本机选点，保存后只记录坐标。键盘动作需 Android 13 以上和可用的输入框。\n\n宏会在当前应用执行，切换应用前请先停止。完整循环最长一小时。",14,GREY);
        }
        update();
    }
    void access(){
        cancel();new AlertDialog.Builder(this).setTitle("开启双键翻页")
          .setMessage("服务会过滤按键，执行触摸、系统动作，并通过输入连接向当前编辑区发送按键。应用不读取输入文本，不联网。\n\n请在已安装的服务中开启「双键翻页」。")
          .setPositiveButton("前往设置",(d,w)->settings(Settings.ACTION_ACCESSIBILITY_SETTINGS)).setNegativeButton("取消",null).show();
    }
    void manage(int i){
        new AlertDialog.Builder(this).setTitle(i==0?"左键":"右键").setItems(new String[]{"重新学习","解除绑定，保留宏"},(d,w)->{
            slot=i;if(w==0){render(0);learnNow();}else{p.edit().remove("key"+i).remove("name"+i).apply();render(1);}
        }).show();
    }
    void select(int i){slot=i;cancel();}
    void learnNow(){
        if(learning==slot){cancel();return;}
        cancel();learning=slot;update();
        timer.postDelayed(()->{cancel();msg("未收到外接键，请确认连接或开启无障碍服务");},15000);
    }
    void update(){
        if(status==null)return;
        int n=(p.contains("key0")?1:0)+(p.contains("key1")?1:0);
        status.setText((Mapper.ready?"服务已开启":"无障碍服务未开启")+"   ·   "+(n==0?"等待绑定":!enabled.isChecked()?"映射已暂停":Mapper.ready?"离开本页后生效":"映射未生效"));
        if(page!=0)return;
        int cur=Profiles.current(p);
        profile.setText(Profiles.name(p,cur));
        style(tab0,slot==0?WHITE:0,slot==0?BLUE:GREY);style(tab1,slot==1?WHITE:0,slot==1?BLUE:GREY);
        caption.setText(slot==0?"左键动作":"右键动作");
        info.setText(learning>=0?"请在 15 秒内按一下翻页器":p.getString("name"+slot,slot==0?"等待绑定左键 F7":"等待绑定右键 F8"));
        bind.setText(learning==slot?"取消学习":p.contains("key"+slot)?"重新学习":"学习按键");
        boolean pass=Profiles.read(p,slot,0).steps.isEmpty();
        for(int k=0;k<Plan.triggers.length;k++){
            View b=edit[k];b.setEnabled(k==0||!pass);b.setAlpha(b.isEnabled()?1f:.45f);
            value[k].setText(Profiles.read(p,slot,k).title(k));
        }
    }
    void selectProfile(){
        cancel();
        LinearLayout body=col(),list=section(body);
        label(list,"切换后，两个按键的动作同时更新。",14,GREY);
        Dialog[] d=new Dialog[1];
        for(int j=0;j<Profiles.COUNT;j++){
            int id=j;boolean selected=id==Profiles.current(p);
            Button b=line(list,"0"+(j+1)+"     "+Profiles.name(p,j)+(selected?"    ✓":""),v->{
                p.edit().putInt("current",id).apply();d[0].dismiss();update();
            });
            if(selected)style(b,PALE,BLUE);
        }
        button(body,"重命名当前预设",v->{d[0].dismiss();rename();});
        d[0]=sheet("手机预设",body,null,null);
    }
    void rename(){
        cancel();int id=Profiles.current(p);
        LinearLayout form=col();pad(form,20,12);EditText field=input(form,Profiles.name(p,id));
        new AlertDialog.Builder(this).setTitle("预设名称").setView(form).setNegativeButton("取消",null)
          .setPositiveButton("保存",(d,w)->{
              String name=field.getText().toString().trim();
              if(name.isEmpty()||name.length()>24){msg("请填写 1 到 24 个字符");return;}
              p.edit().putString("profile"+id,name).apply();update();
          }).show();
    }
    void cancel(){learning=-1;timer.removeCallbacksAndMessages(null);update();}
    boolean learn(KeyEvent e){
        if(learning<0 || e.getAction()!=0 || e.getRepeatCount()!=0)return false;
        String key=Mapper.identity(e);
        if(key.isEmpty())return false;
        int i=learning;
        if(key.equals(p.getString("key"+(1-i),""))){msg("这个键已绑定到另一个位置");cancel();return true;}
        String name=e.getDevice().getName()+" · "+KeyEvent.keyCodeToString(e.getKeyCode()).replace("KEYCODE_","")+" / "+e.getScanCode();
        p.edit().putString("key"+i,key).putString("name"+i,name).putInt("tap"+i,p.getInt("tap"+i,Actions.initial(i))).apply();
        cancel();msg("已绑定按键 "+(i+1));return true;
    }
    @Override public boolean dispatchKeyEvent(KeyEvent e){return learn(e)||super.dispatchKeyEvent(e);}
    @Override protected void onResume(){super.onResume();Mapper.screen=this;if(Mapper.instance!=null)Mapper.instance.halt();update();}
    @Override protected void onPause(){if(shot.editor==null)Mapper.screen=null;cancel();super.onPause();}
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==Shot.REQUEST)shot.result(result,data);
    }
    @Override protected void onDestroy(){if(Mapper.screen==this)Mapper.screen=null;probe.close();super.onDestroy();}
    @Override public void onRequestPermissionsResult(int code,String[] names,int[] grants){
        super.onRequestPermissionsResult(code,names,grants);
        if(code==7 && grants.length>0 && grants[0]==0)probe.pick();else msg("未授权蓝牙检测，不影响按键映射");
    }
    void settings(String s){try{startActivity(new Intent(s));}catch(Exception e){msg("请手动打开系统设置");}}
    void msg(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
