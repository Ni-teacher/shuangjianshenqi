package local.pager.duo;

final class Actions {
    static final String[] names = {"保留原键","点击左侧","点击右侧","向左滑","向右滑","向上滑","向下滑","点击中央","音量加","音量减","播放 / 暂停","上一曲","下一曲","系统返回","回到桌面","屏蔽按键","指定位置点击"};
    static final int HOLD_MS = 500;
    static int initial(int slot){return slot==0?1:2;}
    static int choose(int tap,int hold,long elapsed){
        return hold>0 && elapsed>=HOLD_MS ? hold : tap;
    }
    static float[] path(int action,int x,int y){
        switch(action){
            case 1:return new float[]{.17f,.5f};
            case 2:return new float[]{.83f,.5f};
            case 3:return new float[]{.78f,.5f,.22f,.5f};
            case 4:return new float[]{.22f,.5f,.78f,.5f};
            case 5:return new float[]{.5f,.76f,.5f,.24f};
            case 6:return new float[]{.5f,.24f,.5f,.76f};
            case 7:return new float[]{.5f,.5f};
            case 16:return new float[]{x/100f,y/100f};
            default:return null;
        }
    }
}
