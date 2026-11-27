package com.presonus.compat;
import com.bitwig.extension.controller.api.*;
import com.bitwig.extension.callback.DoubleValueChangedCallback;
import java.lang.reflect.*;
public final class Smoke118 {
  static int passed=0, interested=0;
  static DoubleValueChangedCallback[] callbacks=new DoubleValueChangedCallback[8];
  static String name="Cutoff",display="500 Hz",dev="ANA 2";
  static int pageNum=1;static boolean alive=true;
  static void test(boolean b,String msg){if(!b) throw new AssertionError(msg);passed++;}
  @SuppressWarnings("unchecked") static <T>T mock(Class<T>t,InvocationHandler h){return (T)Proxy.newProxyInstance(t.getClassLoader(),new Class<?>[]{t},h);}
  static StringValue stringValue(java.util.function.Supplier<String>supplier){return mock(StringValue.class,(p,m,a)->switch(m.getName()){case "get"->supplier.get();case "markInterested"->{interested++;yield null;}default->null;});}
  static SettableStringValue label=mock(SettableStringValue.class,(p,m,a)->switch(m.getName()){case "get"->name;case "markInterested"->{interested++;yield null;}default->null;});
  static BooleanValue exists=mock(BooleanValue.class,(p,m,a)-> m.getName().startsWith("get")?alive:null);
  static CursorDevice device=mock(CursorDevice.class,(p,m,a)->switch(m.getName()){case "exists"->exists;case "name"->stringValue(()->dev);default->null;});
  static SettableIntegerValue selectedIndex=mock(SettableIntegerValue.class,(p,m,a)->"get".equals(m.getName())?pageNum:null);
  static CursorRemoteControlsPage page=mock(CursorRemoteControlsPage.class,(p,m,a)->switch(m.getName()){
    case "selectedPageIndex"->selectedIndex;
    case "getParameter"->{int i=(Integer)a[0];
      SettableRangedValue value=mock(SettableRangedValue.class,(obj,meth,args)->switch(meth.getName()){
         case "displayedValue"->stringValue(()->display);
         case "addValueObserver"->{callbacks[i]=(DoubleValueChangedCallback)args[0];yield null;}
         default->null;});
      yield mock(RemoteControl.class,(obj,meth,args)->switch(meth.getName()){case "name"->label;case "value"->value;default->null;});
    }
    default->null;});
  static MidiIn midi=mock(MidiIn.class,(p,m,a)->{if(m.getName().equals("setMidiCallback"))throw new AssertionError("raw MIDI callback must not be registered");return null;});
  public static void main(String[] args)throws Exception {
    test(EncoderFeedback.describe("ANA 2 / Perform",true).equals("ANA 2 / Perform"),"baseline no touch");
    EncoderFeedback.attach(midi,device,page);
    for(int i=0;i<8;i++)test(callbacks[i]!=null,"value observer registered #"+i);
    test(interested>=16,"names and values interested");
    callbacks[0].valueChanged(0.25);
    test(EncoderFeedback.describe("ANA 2 / Perform",true).equals("ANA 2 / Perform"),"initial value suppressed");
    callbacks[0].valueChanged(0.26);
    test(EncoderFeedback.describe("ANA 2 / Perform",false).equals("ANA 2 / Perform"),"non-INST hidden");
    test(EncoderFeedback.describe("ANA 2 / Perform",true).startsWith("K1"),"feedback for first knob");
    callbacks[7].valueChanged(0.50);
    test(EncoderFeedback.describe("ANA 2 / Perform",true).startsWith("K1"),"last knob first value ignored");
    callbacks[7].valueChanged(0.51);
    test(EncoderFeedback.describe("ANA 2 / Perform",true).startsWith("K8"),"feedback for last knob");
    test(EncoderFeedback.format(2,"A very long name for a synth parameter","-33.1 dB").length()<=22,"value lengths limited");
    test(EncoderFeedback.format(2,"A very long name for a synth parameter","-33.1 dB").contains("-33.1 dB"),"values preserved");
    pageNum=2;
    test(EncoderFeedback.describe("ANA 2 / Osc",true).equals("ANA 2 / Osc"),"stale remote page hidden");
    callbacks[0].valueChanged(0.26);
    test(EncoderFeedback.describe("ANA 2 / Osc",true).equals("ANA 2 / Osc"),"first value on new page ignored");
    callbacks[0].valueChanged(0.33);
    test(EncoderFeedback.describe("ANA 2 / Osc",true).startsWith("K1"),"new page changes recognized");
    dev="New device";
    test(EncoderFeedback.describe("New device / Osc",true).equals("New device / Osc"),"stale device hidden");
    alive=false;
    test(EncoderFeedback.describe("New device / Osc",true).equals("New device / Osc"),"deleted device hidden");
    alive=true;
    callbacks[0].valueChanged(0.35);
    test(EncoderFeedback.describe("New device / Osc",true).equals("New device / Osc"),"new device first value ignored");
    callbacks[0].valueChanged(0.36);
    test(EncoderFeedback.describe("New device / Osc",true).startsWith("K1"),"new device change shown");
    test(EncoderFeedback.format(0,"Tuning","\u221212.5 cents").contains("-12.5 cents"),"Unicode minus retained as ASCII minus");
    test(EncoderFeedback.format(1,"Attack","150 \u00b5s").contains("150 us"),"micro unit preserved");
    test(EncoderFeedback.format(2,"Angle","90\u00b0").contains("90deg"),"degree unit preserved");
    test(EncoderFeedback.format(3,"Temp","\u22125\u00b0C").contains("-5degC"),"negative temperature retains sign and unit");
    test(EncoderFeedback.format(4,"Gain","-12.0 dB").contains("-12.0 dB"),"ASCII negative unmodified");
    test(EncoderFeedback.format(5,"Rate","40 ms").equals("K6 Rate: 40 ms"),"previous short ASCII formatting unchanged");
    test(EncoderFeedback.format(6,"Multiplier","2\u00d7").contains("2x"),"multiply symbol preserved");
    test(EncoderFeedback.format(7,"Threshold","\u221e").contains("inf"),"infinity symbol conveyed");
    test(EncoderFeedback.format(0,"Big value", "\u221212345.6\u00a0Hz").length()<=22,"ASCII normalisation cannot overflow screen line");
    Thread.sleep(1510);
    test(EncoderFeedback.describe("New device / Osc",true).equals("New device / Osc"),"feedback automatically expires");
    System.out.println("v1.1.18 passed "+passed+" parameter-observer tests");
  }
}
