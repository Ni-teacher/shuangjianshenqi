package local.pager.duo;

final class Keys {
    static final int[] codes={29,30,31,32,33,34,35,36,37,38,39,40,41,42,43,44,45,46,47,48,49,50,51,52,53,54,
        7,8,9,10,11,12,13,14,15,16,
        66,62,61,67,112,111,19,20,21,22,92,93,122,123,124,
        131,132,133,134,135,136,137,138,139,140,141,142,
        55,56,68,69,70,71,72,73,74,75,76};
    static final String[] mods={"Ctrl","Shift","Alt","Meta"};
    static final String[] names=("A B C D E F G H I J K L M N O P Q R S T U V W X Y Z "+
        "0 1 2 3 4 5 6 7 8 9 Enter Space Tab Backspace Delete Esc ↑ ↓ ← → PgUp PgDn Home End Ins "+
        "F1 F2 F3 F4 F5 F6 F7 F8 F9 F10 F11 F12 , . ` - = [ ] \\ ; ' /").split(" ");
    static String title(int index,int flags){
        StringBuilder b=new StringBuilder();
        for(int j=0;j<4;j++)if((flags&(1<<j))!=0)b.append(mods[j]).append(" + ");
        return b.append(names[index]).toString();
    }
    static Plan.Step key(int index,int flags,boolean raw){return new Plan.Step(Plan.KEY,index,flags,raw?1:0,1,65);}
}
