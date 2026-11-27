package com.presonus.compat;

import java.lang.reflect.*;
import java.util.*;
import com.bitwig.extension.controller.api.*;

/** Offline source-build regression checks using API interfaces, not hardware. */
public final class SourceRegression {
    private static int passed;
    private static void test(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
    }
    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T)Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler);
    }
    private static String hex(byte[] data) {
        StringBuilder sb = new StringBuilder();
        for (byte b: data) sb.append(String.format("%02X",b & 0xff));
        return sb.toString();
    }
    private static void testEditorLabels() {
        String[] labels={"NOTE UP","NOTE DN","COPY","NUDGE <","NUDGE >","DEL 2X"};
        int[] slots={0,1,2,11,12,13};
        for (int i=0;i<6;i++) {
            byte[] packet=EditorFeatures.labelPacket(i);
            String h=hex(packet);
            test(h.startsWith("F00001062212"), "Editor prefix " + i);
            test((packet[6]&255)==slots[i], "Editor slot " + i);
            test(h.contains(hex(labels[i].getBytes(java.nio.charset.StandardCharsets.US_ASCII))), "Editor title " + i);
            test(packet[packet.length-1]==(byte)0xf7, "Editor terminator " + i);
        }
    }
    private static void testZoom() {
        test(AdaptiveJog.beatStepForZoom(.3)==16.0, "zoom far");
        test(AdaptiveJog.beatStepForZoom(.04)==4.0, "zoom normal");
        test(AdaptiveJog.beatStepForZoom(.015)==1.0, "zoom close");
        test(AdaptiveJog.beatStepForZoom(.001)==.25, "zoom very close");
        test(AdaptiveJog.nextPosition(8.0, 1,4)==12.0, "forward bar");
        test(AdaptiveJog.nextPosition(8.0,-1,4)==4.0, "backward bar");
        test(AdaptiveJog.nextPosition(0.0,-1,4)==0.0, "no negative position");
    }
    private static void testOutputDedup() {
        List<String> sent=new ArrayList<>();
        MidiOut physical=proxy(MidiOut.class,(p,m,a)->{
            if (m.getName().equals("sendSysex") || m.getName().equals("sendSysexBytes")) {
                sent.add(a[0] instanceof byte[] ? hex((byte[]) a[0]) : String.valueOf(a[0]));
            }
            if (m.getName().equals("sendMidi")) sent.add("MIDI:"+a[0]+":"+a[1]+":"+a[2]);
            return null;
        });
        ControllerHost host=proxy(ControllerHost.class,(p,m,a)->null);
        MidiOut out=SafeMidiOut.wrap(physical,host);
        byte[] screen=EditorFeatures.labelPacket(2);
        out.sendSysex(screen);
        out.sendSysex(screen);
        test(sent.size()==1,"unchanged screen text is only sent once");
        out.sendSysex("F0000106221300F7");
        out.sendSysex(screen);
        test(sent.size()==3, "display reset invalidates cache");
        SafeMidiOut.beginShutdown(out);
        out.sendSysex(screen);
        test(sent.size()==3,"shutdown suppresses text");
        out.sendMidi(143,0,0);
        test(sent.size()==4,"shutdown sends native mode restore");
    }
    private static void testRemotePages() {
        final int[] index={1};
        String[] names={"Osc", "Perform", "FX"};
        CursorRemoteControlsPage page=proxy(CursorRemoteControlsPage.class,(p,m,a)->switch(m.getName()) {
          case "selectedPageIndex" -> proxy(SettableIntegerValue.class,(obj,meth,args)->meth.getName().equals("get")?index[0]:null);
          case "pageNames" -> proxy(StringArrayValue.class,(obj,meth,args)->meth.getName().equals("get")?names:null);
          default -> null;
        });
        RemotePageDisplay.bind(page);
        test(RemotePageDisplay.describe("ANA 2",true).contains("Perform"),"remote page name shown");
        test(RemotePageDisplay.describe("ANA 2",false).equals("ANA 2"),"other modes original name");
        index[0]=2;
        test(RemotePageDisplay.describe("ANA 2",true).contains("FX"),"remote page change reflected");
    }
    public static void main(String[] args) {
        testEditorLabels(); testZoom(); testOutputDedup();testRemotePages();
        test(new com.presonus.AtomSQExtensionDefinition().getRequiredAPIVersion()==21,"matching API minimum");
        test(new com.presonus.AtomSQExtensionDefinition().getVersion().equals("1.1.19-rc1"),"release candidate version");
        final List<String> editPopups=new ArrayList<>();
        MidiOut editOut=proxy(MidiOut.class,(obj,meth,args2)->null);
        ControllerHost editHost=proxy(ControllerHost.class,(obj,meth,args2)->{
          if (meth.getName().equals("showPopupNotification")) editPopups.add(String.valueOf(args2[0]));
          return null;
        });
        EditorFeatures.show(editOut,editHost);
        test(editPopups.isEmpty(),"no obsolete editor-mode notification");
        String[] coreClasses={"com.presonus.AtomSQExtension", "com.presonus.handler.DisplayMode",
          "com.presonus.compat.EncoderFeedback$1", "com.presonus.compat.SafeMidiOut",
          "com.presonus.compat.EditorFeatures", "com.presonus.compat.AdaptiveJog",
          "com.presonus.compat.InstDeleteRecovery", "com.presonus.compat.RemotePageNavigation"};
        for (String name:coreClasses) {
            try { Class.forName(name, false, SourceRegression.class.getClassLoader()); test(true,"packaged class " +name); }
            catch(ClassNotFoundException ex) { throw new AssertionError("Missing packaged class: " +name,ex); }
        }
        System.out.println("SourceRegression passed " + passed + " tests");
    }
}
