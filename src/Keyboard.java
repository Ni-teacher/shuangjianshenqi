package local.pager.duo;

import android.accessibilityservice.InputMethod;
import android.os.SystemClock;
import android.view.*;

final class Keyboard {
    static final int[] MOD={KeyEvent.KEYCODE_CTRL_LEFT,KeyEvent.KEYCODE_SHIFT_LEFT,KeyEvent.KEYCODE_ALT_LEFT,KeyEvent.KEYCODE_META_LEFT};
    static final int[] BITS={KeyEvent.META_CTRL_LEFT_ON,KeyEvent.META_SHIFT_LEFT_ON,KeyEvent.META_ALT_LEFT_ON,KeyEvent.META_META_LEFT_ON};
    static int contextMenu(int code){
        switch(code){
            case KeyEvent.KEYCODE_X:return android.R.id.cut;
            case KeyEvent.KEYCODE_C:return android.R.id.copy;
            case KeyEvent.KEYCODE_V:return android.R.id.paste;
            case KeyEvent.KEYCODE_A:return android.R.id.selectAll;
            case KeyEvent.KEYCODE_Z:return android.R.id.undo;
            case KeyEvent.KEYCODE_Y:return android.R.id.redo;
            default:return 0;
        }
    }
    static boolean send(Mapper svc,Plan.Step s){
        InputMethod im=svc.getInputMethod();
        if(im==null||!im.getCurrentInputStarted())return false;
        InputMethod.AccessibilityInputConnection conn=im.getCurrentInputConnection();
        if(conn==null)return false;
        int code=Keys.codes[s.x],menu=contextMenu(code);
        if(s.u==0 && s.y==1 && menu!=0){
            conn.performContextMenuAction(menu);return true;
        }
        int mask=0;long t=SystemClock.uptimeMillis();
        try{
            for(int i=0;i<4;i++)if((s.y&(1<<i))!=0){
                mask|=BITS[i];emit(conn,t,MOD[i],mask,0);
            }
            emit(conn,t,code,mask,0);
            emit(conn,t,code,mask,1);
        }finally{
            for(int i=3;i>=0;i--)if((mask&BITS[i])!=0){
                mask&=~BITS[i];emit(conn,t,MOD[i],mask,1);
            }
        }
        return true;
    }
    static void emit(InputMethod.AccessibilityInputConnection c,long t,int key,int mask,int action){
        c.sendKeyEvent(new KeyEvent(t,SystemClock.uptimeMillis(),action,key,0,KeyEvent.normalizeMetaState(mask),
            KeyCharacterMap.VIRTUAL_KEYBOARD,0,KeyEvent.FLAG_SOFT_KEYBOARD,InputDevice.SOURCE_KEYBOARD));
    }
}
