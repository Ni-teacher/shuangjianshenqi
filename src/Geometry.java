package local.pager.duo;

final class Geometry {
    final float left,top,w,h;
    Geometry(int width,int height,int iw,int ih){
        float scale=Math.min(width/(float)iw,height/(float)ih);
        w=iw*scale;h=ih*scale;left=(width-w)/2;top=(height-h)/2;
    }
    boolean contains(float x,float y){return x>=left&&x<=left+w&&y>=top&&y<=top+h;}
    static int clamp(int v){return Math.min(9999,Math.max(1,v));}
    int x(float px){return clamp(Math.round((px-left)*10000/w));}
    int y(float py){return clamp(Math.round((py-top)*10000/h));}
    float px(int v){return left+v*w/10000;}
    float py(int v){return top+v*h/10000;}
}
