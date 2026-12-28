package local.pager.duo;

public class PlanTest {
    public static void main(String[] args){
        Plan p=Plan.one(16,34,67);
        assert !p.complex() && !p.another(1);
        p.steps.add(Plan.simple(18,50,50));
        p.steps.add(new Plan.Step(17,10,20,80,92,360));
        p.repeats=3;p.gap=250;
        String encoded=p.encode();p=Plan.parse(encoded);
        assert p.encode().equals(encoded);
        assert p.complex() && p.steps.get(1).ms==500;
        assert p.steps.get(2).points()[3]==.92f;
        int count=0;do{count++;}while(p.another(count));assert count==3;
        p.repeats=0;assert Plan.parse(p.encode()).another(100000);
        assert Plan.trigger(499,1,true)==0;
        assert Plan.trigger(500,1,true)==2;
        assert Plan.trigger(500,1,false)==0;
        assert Plan.trigger(110,2,true)==1;
        assert Plan.trigger(900,2,true)==2;
        assert Plan.parse(new Plan().encode()).steps.isEmpty();
        for(int i=1;i<=18;i++)assert Plan.parse(Plan.one(i,50,50).encode()).steps.get(0).a==i;
        for(String s:new String[]{"","1,10","-1,200","1,250;16,0,30,10,10,50","1,200;26,50,50,50,50,10","1,200;18,50,50,50,50,-1"}){
            try{Plan.parse(s);throw new AssertionError(s);}catch(IllegalArgumentException ok){}
        }
        System.out.println("Plan tests passed");
    }
}
