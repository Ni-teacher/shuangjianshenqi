package local.pager.duo;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;

final class Shot {
    static final int REQUEST=36;
    final Main ui;
    Editor editor;
    int index,ms;
    boolean swipe;
    int[] point;
    Shot(Main m){ui=m;}
    void pick(Editor e,int i,boolean two,Plan.Step old){
        editor=e;index=i;swipe=two;ms=old==null?(two?350:65):old.ms;
        point=old==null?new int[4]:new int[]{old.x,old.y,old.u,old.v};
        Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
        try{ui.startActivityForResult(intent,REQUEST);}catch(ActivityNotFoundException ex){editor=null;ui.msg("没有可用的图片选择器");}
    }
    void save(Bundle out){
        if(editor==null)return;
        out.putInt("which",editor.kind);out.putString("pending",editor.plan.encode());
        out.putInt("index",index);out.putBoolean("swipe",swipe);out.putInt("ms",ms);out.putIntArray("xy",point);
        out.putString("times",editor.times.getText().toString());out.putString("gap",editor.gap.getText().toString());
    }
    void restore(Bundle state){
        if(state==null||!state.containsKey("pending"))return;
        editor=new Editor(ui,ui.slot,state.getInt("which"));editor.plan=Plan.parse(state.getString("pending"));editor.show();
        editor.times.setText(state.getString("times"));editor.gap.setText(state.getString("gap"));
        index=state.getInt("index");swipe=state.getBoolean("swipe");ms=state.getInt("ms");point=state.getIntArray("xy");
    }
    void result(int code,Intent intent){
        Editor e=editor;editor=null;
        if(e==null||code!=Activity.RESULT_OK||intent==null||intent.getData()==null)return;
        Uri uri=intent.getData();
        if(!"content".equals(uri.getScheme())){ui.msg("请选择相册或文件中的图片");return;}
        Dialog progress=new Dialog(ui);TextView t=new TextView(ui);t.setText("正在读取截图…");ui.pad(t,28,22);progress.setContentView(t);progress.show();
        new Thread(()->{
            try{
                ImageDecoder.Source src=ImageDecoder.createSource(ui.getContentResolver(),uri);
                Bitmap b=ImageDecoder.decodeBitmap(src,(decoder,info,s)->{
                    int w=info.getSize().getWidth(),h=info.getSize().getHeight();
                    float f=Math.min(1f,3000f/Math.max(w,h));
                    decoder.setTargetSize(Math.max(1,Math.round(w*f)),Math.max(1,Math.round(h*f)));
                    decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                });
                ui.runOnUiThread(()->{
                    if(ui.isDestroyed()||ui.isFinishing()||!progress.isShowing())return;
                    progress.dismiss();if(e.dialog.isShowing())display(b,e);
                });
            }catch(Exception|OutOfMemoryError ex){
                ui.runOnUiThread(()->{if(!ui.isDestroyed()){progress.dismiss();ui.msg("无法读取图片，请选择另一张截图");}});
            }
        }).start();
    }
    void display(Bitmap b,Editor e){
        Dialog d=new Dialog(ui,android.R.style.Theme_Material_Light_NoActionBar);ui.bars(d.getWindow());
        LinearLayout root=ui.col();root.setBackgroundColor(Main.BG);
        LinearLayout top=ui.row(root);ui.pad(top,10,6);
        ui.button(top,"取消",v->d.dismiss());TextView title=ui.label(top,swipe?"选取滑动路径":"选取点击位置",17,Main.INK);
        title.setGravity(Gravity.CENTER);ui.flex(title);
        CanvasView canvas=new CanvasView(b);
        Button done=ui.primary(top,"使用",v->{
            if(point[0]==0||swipe&&point[2]==0){ui.msg("请在截图中选好位置");return;}
            if(swipe&&point[0]==point[2]&&point[1]==point[3]){ui.msg("起点和终点不能重合");return;}
            d.dismiss();e.put(index,new Plan.Step(swipe?Plan.DRAG:Plan.POINT,point[0],point[1],swipe?point[2]:1,swipe?point[3]:1,ms));
        });
        root.addView(canvas,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout controls=ui.col();ui.pad(controls,14,9);root.addView(controls,-1,-2);
        if(swipe){
            LinearLayout tabs=ui.row(controls);
            canvas.start=ui.split(tabs,"起点",v->{canvas.active=0;canvas.refresh();});
            canvas.end=ui.split(tabs,"终点",v->{canvas.active=2;canvas.refresh();});
        }
        canvas.hint=ui.label(controls,"",14,Main.INK);
        LinearLayout r=ui.row(controls);
        ui.split(r,"←",v->canvas.nudge(-1,0));ui.split(r,"↑",v->canvas.nudge(0,-1));
        ui.split(r,"↓",v->canvas.nudge(0,1));ui.split(r,"→",v->canvas.nudge(1,0));
        canvas.refresh();d.setContentView(root);d.show();
    }
    final class CanvasView extends View {
        final Bitmap bmp;
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
        Geometry g;
        int active=0;
        TextView hint;Button start,end;
        CanvasView(Bitmap b){super(ui);bmp=b;setBackgroundColor(Main.INK);setContentDescription("在完整截图上点按或拖动定位");}
        void refresh(){
            if(swipe){ui.style(start,active==0?Main.BLUE:Main.WHITE,active==0?Main.WHITE:Main.GREY);
                ui.style(end,active==2?Main.BLUE:Main.WHITE,active==2?Main.WHITE:Main.GREY);}
            hint.setText(point[active]==0?"轻点或拖动选择"+(swipe?(active==0?"起点":"终点"):"位置")+"，请使用未裁剪的全屏截图":
              "X "+Plan.percent(point[active])+"     Y "+Plan.percent(point[active+1])+"    ·    微调 0.1%");
            invalidate();
        }
        void nudge(int dx,int dy){
            if(point[active]==0)return;
            point[active]=Geometry.clamp(point[active]+10*dx);point[active+1]=Geometry.clamp(point[active+1]+10*dy);refresh();
        }
        @Override protected void onSizeChanged(int w,int h,int ow,int oh){g=new Geometry(w,h,bmp.getWidth(),bmp.getHeight());}
        @Override protected void onDraw(Canvas c){
            if(g==null)return;
            paint.setStyle(Paint.Style.FILL);paint.setColor(Color.WHITE);
            c.drawBitmap(bmp,null,new RectF(g.left,g.top,g.left+g.w,g.top+g.h),paint);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(ui.dp(2));paint.setColor(Main.BLUE);
            if(swipe&&point[0]!=0&&point[2]!=0)c.drawLine(g.px(point[0]),g.py(point[1]),g.px(point[2]),g.py(point[3]),paint);
            for(int k=0;k<(swipe?4:2);k+=2){
                if(point[k]==0)continue;
                float x=g.px(point[k]),y=g.py(point[k+1]),r=ui.dp(k==active?12:8);
                paint.setColor(Color.WHITE);paint.setStrokeWidth(ui.dp(5));c.drawCircle(x,y,r,paint);
                paint.setColor(k==0?Main.BLUE:0xffef532c);paint.setStrokeWidth(ui.dp(2));c.drawCircle(x,y,r,paint);
                c.drawLine(x-r*1.6f,y,x+r*1.6f,y,paint);c.drawLine(x,y-r*1.6f,x,y+r*1.6f,paint);
            }
        }
        @Override public boolean onTouchEvent(MotionEvent ev){
            int a=ev.getActionMasked();if(g==null||a==0&&!g.contains(ev.getX(),ev.getY()))return false;
            if(a==0||a==1||a==2){
                point[active]=g.x(ev.getX());point[active+1]=g.y(ev.getY());
                if(a==1&&swipe&&active==0&&point[2]==0)active=2;
                refresh();
            }
            return true;
        }
    }
}
