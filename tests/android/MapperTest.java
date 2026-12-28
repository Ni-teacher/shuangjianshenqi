package local.pager.duo;

import android.os.Looper;
import android.view.*;
import android.content.SharedPreferences;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadow.api.Shadow;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;
import java.util.*;
import java.util.concurrent.TimeUnit;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=36,manifest=Config.NONE,shadows={MapperTest.External.class})
@LooperMode(LooperMode.Mode.PAUSED)
public class MapperTest {

    @Implements(InputDevice.class)
    public static class External {
        @Implementation protected static InputDevice getDevice(int id){return Shadow.newInstanceOf(InputDevice.class);}
        @Implementation protected boolean isVirtual(){return false;}
        @Implementation protected boolean isExternal(){return true;}
        @Implementation protected String getDescriptor(){return "duo";}
    }
    final List<Integer> actions=new ArrayList<>();
    Mapper service;
    @Before public void init(){
        service=new Mapper(){
            @Override boolean allowed(){return true;}
            @Override void start(Plan p,int id){actions.add(p.steps.get(0).a);}
        };
        service.prefs=RuntimeEnvironment.getApplication().getSharedPreferences("duo",0);
        SharedPreferences.Editor ed=service.prefs.edit().clear();
        for(int i=0;i<2;i++){
            ed.putString("key"+i,"duo/"+(137+i)+"/"+(65+i));
            for(int j=0;j<3;j++)ed.putString(Profiles.key(0,i,j),Plan.one(i*3+j+1,50,50).encode());
        }
        ed.commit();
    }
    void tap(int i,int duration){
        long t=android.os.SystemClock.uptimeMillis();
        KeyEvent down=new KeyEvent(t,t,0,137+i,0,0,9,65+i);shadowOf(down).setDevice(Shadow.newInstanceOf(InputDevice.class));assertTrue("ID "+Mapper.identity(down)+" scan "+down.getScanCode(),service.onKeyEvent(down));
        waitMs(duration);
        KeyEvent up=new KeyEvent(t,t+duration,1,137+i,0,0,9,65+i);shadowOf(up).setDevice(Shadow.newInstanceOf(InputDevice.class));assertTrue(service.onKeyEvent(up));
    }
    void waitMs(int time){shadowOf(Looper.getMainLooper()).idleFor(time,TimeUnit.MILLISECONDS);}
    void twice(int i,int interval){
        tap(i,60);waitMs(interval);tap(i,70);waitMs(600);
        assertEquals(Arrays.asList(2+i*3),actions);
    }
    void enableTriple(int i){
        service.prefs.edit().putString(Profiles.key(0,i,3),Plan.one(7+i,50,50).encode()).commit();
    }
    @Test public void tripleBoth(){
        for(int i=0;i<2;i++){
            enableTriple(i);
            tap(i,40);waitMs(350);tap(i,80);waitMs(370);
            assertTrue(actions.isEmpty());
            tap(i,60);assertEquals(Arrays.asList(7+i),actions);
            waitMs(500);assertEquals(1,actions.size());actions.clear();
        }
    }
    @Test public void doubleWaitsOnlyWithTriple(){
        tap(0,50);tap(0,50);assertEquals(Arrays.asList(2),actions);
        enableTriple(1);tap(1,50);tap(1,50);waitMs(399);
        assertEquals(Arrays.asList(2),actions);
        waitMs(1);assertEquals(Arrays.asList(2,5),actions);
        tap(1,50);waitMs(450);assertEquals(Arrays.asList(2,5,4),actions);
    }
    @Test public void tripleWithoutDouble(){
        enableTriple(0);service.prefs.edit().remove(Profiles.key(0,0,1)).commit();
        tap(0,50);tap(0,50);tap(0,50);waitMs(500);
        tap(0,50);tap(0,50);waitMs(500);
        assertEquals(Arrays.asList(7,1),actions);
    }
    @Test public void thirdHeld(){
        enableTriple(0);tap(0,50);tap(0,50);tap(0,550);waitMs(500);
        assertEquals(Arrays.asList(3),actions);
    }
    @Test public void legacyHoldIsNotTriple(){
        service.prefs.edit().remove(Profiles.key(0,0,2)).putInt("hold0",6).commit();
        assertTrue(Profiles.read(service.prefs,0,3).steps.isEmpty());
        tap(0,550);assertEquals(Arrays.asList(6),actions);
    }
    @Test public void cancelTriple(){
        enableTriple(0);tap(0,50);tap(0,50);service.halt();waitMs(500);
        assertTrue(actions.isEmpty());
    }
    @Test public void left(){twice(0,130);}
    @Test public void right(){twice(1,175);}
    @Test public void slower(){twice(1,355);}
    @Test public void single(){tap(0,80);waitMs(600);assertEquals(Arrays.asList(1),actions);}
    @Test public void held(){tap(1,600);assertEquals(Arrays.asList(6),actions);}
    @Test public void separate(){tap(0,55);waitMs(550);tap(0,60);waitMs(600);assertEquals(Arrays.asList(1,1),actions);}
}
