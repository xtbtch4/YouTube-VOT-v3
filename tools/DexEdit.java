// Local changes by Codex, 2026-10-06. GPL-3.0-or-later.
import java.util.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.builder.*;
import com.android.tools.smali.dexlib2.builder.instruction.*;
import com.android.tools.smali.dexlib2.immutable.*;
import com.android.tools.smali.dexlib2.immutable.reference.*;
import com.android.tools.smali.dexlib2.writer.pool.*;
public class DexEdit {
 static final String P="Lapp/morphe/extension/youtube/patches/yandexvot/";
 static int changes=0;
 static ImmutableFieldReference bool(boolean value){return new ImmutableFieldReference("Ljava/lang/Boolean;",value?"TRUE":"FALSE","Ljava/lang/Boolean;");}
 static ImmutableMethodReference ref(String cls,String name,List<String> params,String ret){return new ImmutableMethodReference(cls,name,params,ret);}
 static Method edit(Method m){
  if(m.getImplementation()==null)return m;
  var body=new MutableMethodImplementation(m.getImplementation());
  String cls=m.getDefiningClass();
  if(cls.equals(P+"YandexVoiceOverTranslationPatch;")&&m.getName().equals("pauseAudio")){
   body.addInstruction(0,new BuilderInstruction35c(Opcode.INVOKE_STATIC,0,0,0,0,0,0,ref(P+"YandexVotOriginalVolumePatch;","clearAudioMultiplier",List.of(),"V")));changes++;System.out.println("Stop volume enforcement on pause");
  }
  if(cls.endsWith("/YandexVotOAuthPreference;")&&m.getName().equals("showAuthMethodDialog")){
   body=new MutableMethodImplementation(2);
   body.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL,1,1,0,0,0,0,ref("Landroid/preference/Preference;","getContext",List.of(),"Landroid/content/Context;")));
   body.addInstruction(new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT,0));
   body.addInstruction(new BuilderInstruction35c(Opcode.INVOKE_DIRECT,2,1,0,0,0,0,ref(cls,"showManualTokenDialog",List.of("Landroid/content/Context;"),"V")));
   body.addInstruction(new BuilderInstruction10x(Opcode.RETURN_VOID));changes++;System.out.println("Manual token entry only");
  }
  if(cls.endsWith("/theme/ThemePatch;")&&m.getName().equals("setSplashAnimationLottie")){
   int viewReg=body.getRegisterCount()-2;
   if(viewReg<3)throw new IllegalStateException("Insufficient splash registers");
   // Paint only the splash view and its ancestors. Content colors stay controlled by YouTube.
   body.addInstruction(0,new BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16,0,viewReg));
   body.addInstruction(1,new BuilderInstruction31i(Opcode.CONST,1,0xff101010));
   body.addInstruction(2,new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL,2,0,1,0,0,0,ref("Landroid/view/View;","setBackgroundColor",List.of("I"),"V")));
   body.addInstruction(3,new BuilderInstruction35c(Opcode.INVOKE_VIRTUAL,1,0,0,0,0,0,ref("Landroid/view/View;","getParent",List.of(),"Landroid/view/ViewParent;")));
   body.addInstruction(4,new BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT,2));
   body.addInstruction(5,new BuilderInstruction22c(Opcode.INSTANCE_OF,0,2,new ImmutableTypeReference("Landroid/view/View;")));
   body.addInstruction(6,new BuilderInstruction10x(Opcode.NOP));
   body.addInstruction(7,new BuilderInstruction21c(Opcode.CHECK_CAST,2,new ImmutableTypeReference("Landroid/view/View;")));
   body.addInstruction(8,new BuilderInstruction12x(Opcode.MOVE_OBJECT,0,2));
   body.addInstruction(9,new BuilderInstruction10x(Opcode.NOP));
   var original=body.newLabelForIndex(10);var loop=body.newLabelForIndex(2);
   body.replaceInstruction(6,new BuilderInstruction21t(Opcode.IF_EQZ,0,original));
   body.replaceInstruction(9,new BuilderInstruction10t(Opcode.GOTO,loop));
   changes++;System.out.println("Dark splash view ancestors");
  }
  if(m.getName().equals("<clinit>")&&(cls.endsWith("/Settings;")||cls.endsWith("/YandexVotSettings;")||cls.endsWith("/SharedYouTubeSettings;"))){
   Set<String> keys=Set.of("morphe_hide_shorts_button","morphe_tap_to_seek","morphe_slide_to_seek","morphe_yandex_vot_enabled","morphe_external_downloader","morphe_external_downloader_action_button");
   for(int i=0;i<body.getInstructions().size();i++){
    var ins=body.getInstructions().get(i);
    if(!(ins instanceof ReferenceInstruction r)||!(r.getReference() instanceof StringReference s)||!keys.contains(s.getString()))continue;
    String key=s.getString();int j=i+1;
    for(;j<body.getInstructions().size()&&j<i+12;j++){
     var q=body.getInstructions().get(j);
     if(q instanceof ReferenceInstruction rr && rr.getReference() instanceof MethodReference mr && mr.getDefiningClass().endsWith("/BooleanSetting;")&&mr.getName().equals("<init>"))break;
    }
    if(j>=i+12||j>=body.getInstructions().size())throw new IllegalStateException("Constructor not found: "+key);
    var call=(FiveRegisterInstruction)body.getInstructions().get(j);
    int reg=call.getRegisterE();
    // Restore FALSE after the constructor so other defaults that share this register are preserved.
    body.addInstruction(j,new BuilderInstruction21c(Opcode.SGET_OBJECT,reg,bool(true)));
    body.addInstruction(j+2,new BuilderInstruction21c(Opcode.SGET_OBJECT,reg,bool(false)));
    changes++;System.out.println("Default enabled: "+key);i=j+2;
   }
  }
  if(cls.endsWith("/Settings;")&&m.getName().equals("<clinit>")){
   Map<String,String> sponsor=Map.of("morphe_sb_sponsor","skip-once","morphe_sb_selfpromo","manual-skip");
   Map<String,String> swipe=Map.of("morphe_swipe_left_zone","BRIGHTNESS","morphe_swipe_right_zone","VOLUME");
   String enumType="Lapp/morphe/extension/youtube/swipecontrols/SwipeControlsConfigurationProvider$SwipeZoneAction;";
   for(int i=0;i<body.getInstructions().size();i++){
    var ins=body.getInstructions().get(i);
    if(!(ins instanceof ReferenceInstruction r)||!(r.getReference() instanceof StringReference s))continue;
    String key=s.getString();if(!sponsor.containsKey(key)&&!swipe.containsKey(key))continue;
    int j=i+1;
    while(j<body.getInstructions().size()&&j<i+12){
     var q=body.getInstructions().get(j);
     if(q instanceof ReferenceInstruction rr&&rr.getReference() instanceof MethodReference mr&&mr.getName().equals("<init>")&&(mr.getDefiningClass().endsWith("/StringSetting;")||mr.getDefiningClass().endsWith("/EnumSetting;")))break;
     j++;
    }
    if(j>=i+12||j>=body.getInstructions().size())throw new IllegalStateException("Missing constructor: "+key);
    int reg=((FiveRegisterInstruction)body.getInstructions().get(j)).getRegisterE();
    if(sponsor.containsKey(key)){
     body.addInstruction(j,new BuilderInstruction21c(Opcode.CONST_STRING,reg,new ImmutableStringReference("skip")));
     body.addInstruction(j+2,new BuilderInstruction21c(Opcode.CONST_STRING,reg,new ImmutableStringReference(sponsor.get(key))));
    }else{
     body.addInstruction(j,new BuilderInstruction21c(Opcode.SGET_OBJECT,reg,new ImmutableFieldReference(enumType,swipe.get(key),enumType)));
     body.addInstruction(j+2,new BuilderInstruction21c(Opcode.SGET_OBJECT,reg,new ImmutableFieldReference(enumType,"OFF",enumType)));
    }
    changes++;System.out.println("Default configured: "+key);i=j+2;
   }
  }
  return new ImmutableMethod(cls,m.getName(),m.getParameters(),m.getReturnType(),m.getAccessFlags(),m.getAnnotations(),m.getHiddenApiRestrictions(),body);
 }
 public static void main(String[] args)throws Exception{
  var dex=DexFileFactory.loadDexFile(args[0],Opcodes.getDefault());var classes=new ArrayList<ClassDef>();
  for(var c:dex.getClasses()){
   var methods=new ArrayList<Method>();for(var m:c.getMethods())methods.add(edit(m));
   classes.add(new ImmutableClassDef(c.getType(),c.getAccessFlags(),c.getSuperclass(),c.getInterfaces(),c.getSourceFile(),c.getAnnotations(),c.getFields(),methods));
  }
  int expected=Integer.parseInt(args[2]);if(changes!=expected)throw new IllegalStateException("Expected "+expected+" edits, got "+changes);
  DexPool.writeTo(args[1],new ImmutableDexFile(dex.getOpcodes(),classes));
  if(DexFileFactory.loadDexFile(args[1],dex.getOpcodes()).getClasses().size()!=classes.size())throw new IllegalStateException("Incomplete DEX write");
 }
}
