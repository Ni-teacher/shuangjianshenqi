package local.pager.duo;

import android.accessibilityservice.*;
import android.app.KeyguardManager;
import android.content.*;
import android.graphics.*;
import android.hardware.input.InputManager;
import android.media.AudioManager;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import android.widget.*;
import java.util.*;

public class Mapper extends AccessibilityService implements InputManager.InputDeviceListener {
    static boolean ready;
    static Main screen;
    static Mapper instance;
    final Handler timer=new Handler(Looper.getMainLooper());
    final Map<String,Press> pressed=new HashMap<>();
    SharedPreferences prefs;
    int waiting=-1,waitingDevice,source=-1,step,round,token,rotation;
    int waitingTaps;
    Runnable pending;
    Plan job;
    TextView stopView;
    boolean guarded;
    long ignoreUntil;
    final BroadcastReceiver off=new BroadcastReceiver(){
        @Override public void onReceive(Context c,Intent i){halt();}
    };
    @Override protected void onServiceConnected(){
        if(instance!=this){
            prefs=getSharedPreferences("duo",0);
            registerReceiver(off,new IntentFilter(Intent.ACTION_SCREEN_OFF));
            getSystemService(InputManager.class).registerInputDeviceListener(this,timer);
        }
        instance=this;ready=true;if(screen!=null)screen.update();
    }
    @Override public void onDestroy(){
        halt();
        if(instance==this){
            unregisterReceiver(off);getSystemService(InputManager.class).unregisterInputDeviceListener(this);
            ready=false;instance=null;if(screen!=null)screen.update();
        }
        super.onDestroy();
    }
    @Override public void onInputDeviceChanged(int id){}
    @Override public void onInputDeviceAdded(int id){}
    @Override public void onInputDeviceRemoved(int id){if(id==source||waiting>=0&&id==waitingDevice)halt();}
    @Override public void onAccessibilityEvent(AccessibilityEvent event){}
    @Override public void onInterrupt(){halt();}
    static String identity(KeyEvent event){
        InputDevice d=event.getDevice();
        if(d==null||d.isVirtual()||!d.isExternal()||event.getKeyCode()==KeyEvent.KEYCODE_POWER)return "";
        if(event.getKeyCode()==0 && event.getScanCode()==0)return "";
        return d.getDescriptor()+"/"+event.getKeyCode()+"/"+event.getScanCode();
    }
    boolean allowed(){
        return screen==null && prefs!=null && prefs.getBoolean("enabled",false)
            && getSystemService(PowerManager.class).isInteractive() && !getSystemService(KeyguardManager.class).isKeyguardLocked();
    }
    @Override protected boolean onKeyEvent(KeyEvent e){
        boolean down=e.getAction()==KeyEvent.ACTION_DOWN;
        if(down && e.getKeyCode()==KeyEvent.KEYCODE_VOLUME_DOWN && (job!=null||waiting>=0)){
            halt();return false;
        }
        String key=identity(e);
        if(key.isEmpty())return false;
        if(e.getAction()==KeyEvent.ACTION_UP && pressed.containsKey(key)){
            Press press=pressed.remove(key);
            if(press.slot>=0&&!e.isCanceled()&&allowed()&&key.equals(prefs.getString(press.binding(),"")))
                release(press.slot,e.getDeviceId(),e.getEventTime()-e.getDownTime(),press.taps);
            return true;
        }
        if(!down)return false;
        if(e.getRepeatCount()>0)return pressed.containsKey(key);
        pressed.remove(key);
        if(screen!=null){
            if(!screen.learn(e))return false;
            pressed.put(key,Press.IGNORE);return true;
        }
        if(!allowed())return false;
        for(int i=0;i<2;i++){
            if(!key.equals(prefs.getString("key"+i,"")))continue;
            if(job!=null && guarded){
                halt();pressed.put(key,Press.IGNORE);return true;
            }
            if(SystemClock.uptimeMillis()<ignoreUntil){pressed.put(key,Press.IGNORE);return true;}
            if(Profiles.read(prefs,i,0).steps.isEmpty())return false;
            if(job!=null)halt();
            Press press=Press.down(i,waiting,waitingTaps);
            cancelPending();
            pressed.put(key,press);return true;
        }
        return false;
    }
    void cancelPending(){
        if(pending!=null)timer.removeCallbacks(pending);
        pending=null;waiting=-1;waitingTaps=0;
    }
    void release(int i,int id,long duration,int taps){
        if(job!=null && guarded){halt();return;}
        cancelPending();
        int kind=Plan.trigger(duration,taps,!Profiles.read(prefs,i,2).steps.isEmpty());
        Plan action=Profiles.read(prefs,i,kind);
        boolean canContinue=duration<Actions.HOLD_MS && taps<3 &&
            (!Profiles.read(prefs,i,3).steps.isEmpty() ||
             (taps==1&&!Profiles.read(prefs,i,1).steps.isEmpty()));
        if(canContinue){
            waiting=i;waitingDevice=id;waitingTaps=taps;
            Plan fallback=action.steps.isEmpty()?Profiles.read(prefs,i,0):action;
            pending=()->{cancelPending();start(fallback,id);};
            timer.postDelayed(pending,Plan.MULTI_MS);
        }else start(action,id);
    }
    void halt(){
        if(guarded)ignoreUntil=SystemClock.uptimeMillis()+350;
        cancelPending();token++;job=null;source=-1;guarded=false;pressed.clear();
        timer.removeCallbacksAndMessages(this);
        if(stopView!=null){
            try{getSystemService(WindowManager.class).removeViewImmediate(stopView);}catch(RuntimeException ignored){}
            stopView=null;
        }
    }
    void schedule(Runnable r,long delay){timer.postDelayed(r,this,delay);}
    void start(Plan p,int id){
        halt();
        if(p.steps.isEmpty()||!allowed())return;
        job=p;step=round=0;source=id;
        rotation=getSystemService(WindowManager.class).getDefaultDisplay().getRotation();
        guarded=p.complex()||p.steps.get(0).ms>500;
        if(guarded){
            try{
                stopView=new TextView(this);stopView.setText("■   停止");stopView.setTextSize(16);
                stopView.setTextColor(Color.WHITE);android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(0xffbf343d);bg.setCornerRadius(90);stopView.setBackground(bg);
                int pad=(int)(16*getResources().getDisplayMetrics().density);
                stopView.setPadding(pad,pad,pad,pad);stopView.setOnClickListener(v->halt());
                WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-2,-2,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
                lp.gravity=Gravity.TOP|Gravity.END;lp.x=pad;lp.y=pad;
                getSystemService(WindowManager.class).addView(stopView,lp);
            }catch(RuntimeException e){fail("无法显示停止按钮，已取消宏");return;}
            schedule(()->fail("已达到一小时上限"),Plan.LIMIT);
            schedule(this::next,180);
        }else next();
    }
    void next(){
        if(job==null)return;
        Display display=getSystemService(WindowManager.class).getDefaultDisplay();
        if(!allowed()||InputDevice.getDevice(source)==null||display.getRotation()!=rotation){halt();return;}
        if(step>=job.steps.size()){
            if(!job.another(++round)){halt();return;}
            step=0;schedule(this::next,job.gap);return;
        }
        Plan.Step s=job.steps.get(step++);
        int a=s.a;
        if(a==Plan.WAIT){schedule(this::next,s.ms);return;}
        try{
            if(a==Plan.KEY){
                if(Build.VERSION.SDK_INT<33){fail("键盘动作需 Android 13 或更高版本");return;}
                if(!Keyboard.send(this,s)){fail("没有可用输入框，请先点入编辑区");return;}
                schedule(this::advance,90);return;
            }
            float[] pts=s.points();
            if(pts!=null){
                DisplayMetrics m=new DisplayMetrics();display.getRealMetrics(m);
                Path path=new Path();path.moveTo(pts[0]*m.widthPixels,pts[1]*m.heightPixels);
                if(pts.length==4)path.lineTo(pts[2]*m.widthPixels,pts[3]*m.heightPixels);
                GestureDescription.StrokeDescription stroke=new GestureDescription.StrokeDescription(path,0,s.ms);
                int run=token;
                GestureResultCallback cb=new GestureResultCallback(){
                    @Override public void onCompleted(GestureDescription g){if(run==token)advance();}
                    @Override public void onCancelled(GestureDescription g){if(run==token)halt();}
                };
                if(!dispatchGesture(new GestureDescription.Builder().addStroke(stroke).build(),cb,timer))fail("手势未执行，已停止");
                return;
            }
            if(a==13||a==14){
                if(!performGlobalAction(a==13?GLOBAL_ACTION_BACK:GLOBAL_ACTION_HOME)){fail("系统动作失败");return;}
            }else if(a==8||a==9){
                getSystemService(AudioManager.class).adjustStreamVolume(AudioManager.STREAM_MUSIC,a==8?1:-1,AudioManager.FLAG_SHOW_UI);
            }else if(a>=10&&a<=12){
                int code=new int[]{85,88,87}[a-10];AudioManager audio=getSystemService(AudioManager.class);
                long t=SystemClock.uptimeMillis();
                for(int state=0;state<=1;state++)audio.dispatchMediaKeyEvent(new KeyEvent(t,t,state,code,0));
            }
            advance();
        }catch(RuntimeException e){fail("动作失败，已停止");}
    }
    void advance(){
        if(step==job.steps.size()&&!job.another(round+1)){halt();return;}
        schedule(this::next,step==job.steps.size()?0:35);
    }
    void fail(String msg){halt();Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();}
}
