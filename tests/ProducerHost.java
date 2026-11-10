package org.egmp.carplay.ev.app;
// SPDX-License-Identifier: GPL-3.0-or-later
import org.json.*;
import java.nio.file.*;
import java.util.Arrays;
public final class ProducerHost {
    static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);}
    public static void main(String[] args) throws Exception {
        JSONArray fixtures=new JSONArray(new String(Files.readAllBytes(Paths.get(args[0])),"UTF-8"));
        for(int i=0;i<fixtures.length();i++){
            JSONObject f=fixtures.getJSONObject(i);JSONArray s=f.getJSONArray("sample");int[] expected=new int[9];for(int n=0;n<9;n++)expected[n]=s.getInt(n);
            VehicleSource.Snapshot actual=VehicleSource.encode(expected[0],expected[1],f.getString("charging"),f.getString("consumption"),expected[7]==1?Double.valueOf(expected[3]/1000.0):null,expected[7]==1?Integer.valueOf(expected[4]):null,null,false);
            check(Arrays.equals(expected,actual.values),f.getString("name"));
            check(new JSONObject(new String(actual.charging,"UTF-8")).toString().equals(new JSONObject(f.getString("charging")).toString()),"charging");
            check(new JSONObject(new String(actual.consumption,"UTF-8")).toString().equals(new JSONObject(f.getString("consumption")).toString()),"consumption");
        }
        check(VehicleSource.auxiliary(0,31,0,0)==310,"observed auxiliary");
        check(VehicleSource.auxiliary(26,24,10,20)==2960,"mixed auxiliary");
        check(VehicleSource.auxiliary(0,0,0,0)==0,"zero auxiliary");
        check(VehicleSource.displayedSoc(0)==0 && VehicleSource.displayedSoc(0.5)==0,"floor zero half-step");
        check(VehicleSource.displayedSoc(74)==74 && VehicleSource.displayedSoc(74.5)==74,"floor display SOC");
        check(VehicleSource.displayedSoc(99.5)==99 && VehicleSource.displayedSoc(100)==100,"floor upper half-step");
        for(double bad:new double[]{-0.5,100.5,Double.NaN,Double.POSITIVE_INFINITY})try{VehicleSource.displayedSoc(bad);throw new AssertionError("accepted invalid SOC");}catch(IllegalArgumentException expected){}
        VehicleSource.AuxiliaryAverage avg=new VehicleSource.AuxiliaryAverage(400);
        for(int i=0;i<6;i++)check(avg.update(Integer.valueOf(300+i*10),i*10000000000L)==400,"hold auxiliary during first minute");
        check(avg.update(Integer.valueOf(1000),60000000000L)==325 && avg.hasAverage(),"publish rounded one-minute average");
        check(avg.update(null,70000000000L)==325,"hold published auxiliary on missing sample");
        check(avg.update(Integer.valueOf(1049),120000000000L)==1000,"publish available samples only");
        String profile=new String(Files.readAllBytes(Paths.get(args[1])),"UTF-8");
        VehicleSource ioniq=new VehicleSource(null,profile);
        check(ioniq.dcType==0 && ioniq.acType==2,"CCS1/J1772 wire values unchanged");
        check(VehicleSource.connectorWire("ccs2")==1 && VehicleSource.connectorWire("type2")==4,"CCS2/Type 2 wire values");
        check(VehicleSource.displaySoc(100).doubleValue()==50.0 && VehicleSource.displaySoc(200).doubleValue()==100.0 && VehicleSource.displaySoc(255)==null,"display SOC half percent");
        for(int i=2;i<args.length;i++){
            String other=new String(Files.readAllBytes(Paths.get(args[i])),"UTF-8");
            VehicleSource v=new VehicleSource(null,other);
            JSONObject q=new JSONObject(other);int max=q.getJSONObject("battery").getInt("maximum_energy_wh");
            String c1=q.getJSONObject("charging_contract").toString(),c2=q.getJSONObject("consumption_contract").toString();
            VehicleSource.Snapshot half=VehicleSource.encode(0,max,c1,c2,Double.valueOf(50),Integer.valueOf(200),null,false);
            check(half.values[1]==max && half.values[2]==max/2 && half.values[6]==400,args[i]+" half charge");
            System.out.println("profile "+v.displayName+": DC "+v.dcType+" "+v.dcW+" W, AC "+v.acType+" "+v.acW+" W, "+max+" Wh");
        }
        for(String bad:new String[]{"{\"maximum_energy_wh\":46400}","{\"maximum_energy_wh\":46401}"}){
            JSONObject q=new JSONObject(args.length>2?new String(Files.readAllBytes(Paths.get(args[2])),"UTF-8"):profile);
            q.put("battery",new JSONObject(bad).put("minimum_energy_wh",0));
            boolean axisEnd=q.getJSONObject("charging_contract").getJSONObject("vehicle_parameters").getJSONArray("vehicle_energy_axis_wh").getInt(10)==q.getJSONObject("battery").getInt("maximum_energy_wh");
            boolean refused=false;try{new VehicleSource(null,q.toString());}catch(IllegalArgumentException e){refused=true;}
            check(refused!=axisEnd,"capacity must match the energy axis end: "+bad);
        }
        JSONObject p=new JSONObject(profile);
        String ch=p.getJSONObject("charging_contract").toString(),co=p.getJSONObject("consumption_contract").toString();
        VehicleSource.Snapshot held=VehicleSource.encode(0,77400,ch,co,Double.valueOf(50),Integer.valueOf(206),Integer.valueOf(310),false);
        check(held.auxiliarySource.equals("profile_default") && held.auxiliaryW==310,"profile auxiliary before first average");
        check(VehicleSource.fresh(1,15000000001L) && !VehicleSource.fresh(1,15000000002L) && !VehicleSource.fresh(2,1),"sample freshness");
        Subscription gate=new Subscription();gate.connected(3);long a=gate.start();check(gate.current(a),"start");
        check(gate.start()==a,"duplicate start idempotent");check(!gate.disconnected(4) && gate.current(a),"unrelated component");
        gate.stop();check(!gate.current(a),"stop invalidates worker");long b=gate.start();check(b!=a && gate.current(b),"rapid resubscribe");
        gate.connected(5);check(!gate.current(b),"new transport invalidates old worker");long c=gate.start();check(gate.disconnected(5) && !gate.current(c),"matching disconnect");
        gate.close();check(gate.start()==0,"closed provider cannot restart");
        System.out.println("PASS nine producer reference fixtures, Hyundai SOC flooring, one-minute auxiliary averaging, and semantic subscription lifecycle");
    }
}
