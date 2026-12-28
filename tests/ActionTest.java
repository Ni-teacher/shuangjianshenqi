package local.pager.duo;

public class ActionTest {
    public static void main(String[] args) {
        assert Actions.choose(1,3,499)==1;
        assert Actions.choose(1,3,500)==3;
        assert Actions.choose(2,0,5000)==2;
        assert Actions.path(Actions.initial(0),0,0)[0]<.5f;
        assert Actions.path(Actions.initial(1),0,0)[0]>.5f;
        for(int i=3;i<=6;i++){
            float[] p=Actions.path(i,0,0);
            int axis=i<5?0:1;
            assert (p[axis+2]-p[axis])*(i%2==0?1:-1)>0;
            assert p[1-axis]==p[3-axis];
        }
        float[] tap=Actions.path(16,23,85);
        assert tap[0]==.23f && tap[1]==.85f;
        for(int a=8;a<=15;a++)assert Actions.path(a,0,0)==null;
        System.out.println("Action tests passed");
    }
}
