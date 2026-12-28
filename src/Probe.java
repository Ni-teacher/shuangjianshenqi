package local.pager.duo;

import android.app.*;
import java.util.*;
import android.bluetooth.*;
import android.content.*;
import android.os.*;
import android.widget.TextView;

final class Probe {
    final Main ui;
    BluetoothGatt active;
    Handler timer=new Handler(Looper.getMainLooper());
    TextView report;
    Probe(Main main){ui=main;}
    void pick(){
        if(Build.VERSION.SDK_INT>=31 && ui.checkSelfPermission("android.permission.BLUETOOTH_CONNECT")!=0){
            ui.requestPermissions(new String[]{"android.permission.BLUETOOTH_CONNECT"},7);return;
        }
        try{
            BluetoothAdapter adapter=ui.getSystemService(BluetoothManager.class).getAdapter();
            if(adapter==null||!adapter.isEnabled()){ui.msg("请先打开蓝牙");return;}
            BluetoothDevice[] list=adapter.getBondedDevices().toArray(new BluetoothDevice[0]);
            if(list.length==0){ui.msg("请先在系统中配对翻页器");return;}
            String[] labels=new String[list.length];
            for(int i=0;i<list.length;i++)labels[i]=list[i].getName()+" · "+list[i].getAddress().substring(12);
            new AlertDialog.Builder(ui).setTitle("选择翻页器").setItems(labels,(d,i)->start(list[i]))
                .setNegativeButton("取消",null).show();
        }catch(RuntimeException e){ui.msg("无法访问已配对设备");}
    }
    void start(BluetoothDevice device){
        close();
        android.widget.LinearLayout body=ui.col(),panel=ui.section(body);
        report=ui.label(panel,"正在查找 BLE 服务，请保持设备唤醒…",14,Main.INK);
        report.setTextIsSelectable(true);report.setTypeface(android.graphics.Typeface.MONOSPACE);
        Dialog dialog=ui.sheet("蓝牙检测",body,"复制",v->{
            if(active!=null){ui.msg("请等待检测结束");return;}
            ui.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("BLE",report.getText()));
            ui.msg("报告已复制");
        });
        dialog.setOnDismissListener(d->close());
        try{
            if(device.getType()==BluetoothDevice.DEVICE_TYPE_CLASSIC){finish("系统标记为经典蓝牙，无法用 BLE 检测。");return;}
            active=device.connectGatt(ui,false,new BluetoothGattCallback(){
                @Override public void onConnectionStateChange(BluetoothGatt g,int s,int state){
                    timer.post(()->{
                        if(active!=g)return;
                        try{
                            if(s==0 && state==2 && g.discoverServices())return;
                            finish("未能连接 BLE，状态码 "+s+"。请唤醒后重试。");
                        }catch(RuntimeException e){finish("无法请求服务列表");}
                    });
                }
                @Override public void onServicesDiscovered(BluetoothGatt g,int s){
                    timer.post(()->{
                        if(active!=g)return;
                        if(s!=0){finish("查询失败，状态码 "+s);return;}
                        StringBuilder b=new StringBuilder("安卓可见的 BLE 服务与特征\nR 读取 · W 写入 · WNR 无响应写入 · N 通知 · I 指示\n可写属性不能证明支持改键。\n");
                        for(BluetoothGattService service:g.getServices()){
                            b.append("\n服务 ").append(service.getUuid()).append("\n");
                            for(BluetoothGattCharacteristic c:service.getCharacteristics()){
                                int flags=c.getProperties();
                                b.append(c.getUuid()).append("  ");
                                int bit=1;
                                for(String tag:new String[]{"广播","R","WNR","W","N","I","签名写","扩展"}){
                                    if((flags&bit)!=0)b.append(tag).append(" ");
                                    bit*=2;
                                }
                                b.append("\n");
                            }
                        }
                        b.append("\n共 ").append(g.getServices().size()).append(" 个服务");
                        inspect(g,b.toString());
                    });
                }
                @Override public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic c,int status){received(g,c,status,c.getValue());}
                @Override public void onCharacteristicRead(BluetoothGatt g,BluetoothGattCharacteristic c,byte[] value,int status){received(g,c,status,value);}
                @Override public void onDescriptorRead(BluetoothGatt g,BluetoothGattDescriptor d,int status){received(g,d,status,d.getValue());}
                @Override public void onDescriptorRead(BluetoothGatt g,BluetoothGattDescriptor d,int status,byte[] value){received(g,d,status,value);}
            },BluetoothDevice.TRANSPORT_LE);
            if(active==null){finish("未能建立 BLE 连接");return;}
            timer.postDelayed(()->finish("等待超时，请唤醒设备后重试。检测失败不影响按键映射。"),15000);
        }catch(RuntimeException ex){finish("蓝牙检测不可用");}
    }
    static UUID uuid(int code){
        return UUID.fromString(String.format(Locale.ROOT,"0000%04x-0000-1000-8000-00805f9b34fb",code));
    }
    static final class Task {
        final Object target;
        final int code;
        final String title;
        Task(Object target,int code,String title){this.target=target;this.code=code;this.title=title;}
    }
    final ArrayDeque<Task> queue=new ArrayDeque<>();
    StringBuilder log;
    String services;
    final Runnable deadline=()->{
        Task t=queue.peek();
        if(t!=null)finish(t.title+" 超时，后续项目未读。");
    };
    void inspect(BluetoothGatt g,String list){
        timer.removeCallbacksAndMessages(null);
        services=list;
        log=new StringBuilder("双键翻页 3.2 · Android "+Build.VERSION.RELEASE+"\n");
        BluetoothGattService info=g.getService(uuid(0x180a));
        if(info!=null){
            int[] ids={0x2a24,0x2a26,0x2a29,0x2a27,0x2a28,0x2a50};
            String[] names={"型号","固件","厂商","硬件","软件","PnP"};
            for(int i=0;i<ids.length;i++){
                BluetoothGattCharacteristic c=info.getCharacteristic(uuid(ids[i]));
                if(c!=null && (c.getProperties()&2)!=0)queue.add(new Task(c,ids[i],names[i]));
            }
        }
        for(BluetoothGattService hid:g.getServices()){
            if(!hid.getUuid().equals(uuid(0x1812)))continue;
            BluetoothGattCharacteristic map=hid.getCharacteristic(uuid(0x2a4b));
            if(map!=null)queue.add(new Task(map,0x2a4b,"报告映射 2A4B"));
            int index=0;
            for(BluetoothGattCharacteristic c:hid.getCharacteristics()){
                if(!c.getUuid().equals(uuid(0x2a4d)))continue;
                int flags=c.getProperties();
                String label="2A4D #"+(++index)+" "+((flags&8)!=0?"W ":"")+((flags&4)!=0?"WNR ":"")+((flags&16)!=0?"N ":"")+"2908";
                queue.add(new Task(c.getDescriptor(uuid(0x2908)),0x2908,label));
            }
        }
        next();
    }
    void next(){
        while(!queue.isEmpty()){
            Task t=queue.element();
            report.setText(log.toString()+"正在读取 "+t.title+"…");
            String failure="读取未启动";
            try{
                if(t.target==null)failure="未发现描述符";
                else if(t.target instanceof BluetoothGattDescriptor ?
                    active.readDescriptor((BluetoothGattDescriptor)t.target):
                    active.readCharacteristic((BluetoothGattCharacteristic)t.target)){
                    timer.postDelayed(deadline,7000);return;
                }
            }catch(SecurityException e){failure="系统限制访问";}
            catch(RuntimeException e){failure="无法读取";}
            log.append(t.title).append(" · ").append(failure).append("\n");
            queue.remove();
        }
        finish("检测结束。读取失败或可写属性均不能单独判定能否改键。");
    }
    void received(BluetoothGatt g,Object target,int status,byte[] data){
        byte[] value=data==null?null:data.clone();
        timer.post(()->{
            if(g!=active || queue.isEmpty() || queue.element().target!=target)return;
            timer.removeCallbacks(deadline);
            Task t=queue.remove();
            log.append(t.title).append(" · ").append(status==0?Hid.describe(t.code,value):"读取失败，状态 "+status).append("\n");
            next();
        });
    }
    void finish(String text){
        report.setText(log==null?text:log.toString()+text+"\n\n"+services);close();
    }
    void close(){
        timer.removeCallbacksAndMessages(null);
        queue.clear(); log=null; services=null;
        BluetoothGatt g=active;active=null;
        if(g!=null)try{g.close();}catch(RuntimeException ignored){}
    }
}
