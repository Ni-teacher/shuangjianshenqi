package local.pager.duo;

/** Another down changes the gesture, never the physical binding. */
final class Press {
    static final Press IGNORE=new Press(-1,0);
    final int slot;
    final int taps;
    private Press(int slot,int taps){this.slot=slot;this.taps=taps;}
    static Press down(int slot,int waiting,int count){return new Press(slot,waiting==slot?count+1:1);}
    String binding(){return "key"+slot;}
}
