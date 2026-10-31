import java.io.*;
import java.util.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
public class ValidateAdded {
 public static void main(String[] a)throws Exception{
  var dexes=DexFileFactory.loadDexContainer(new File(a[0]),Opcodes.getDefault());
  int background=0,sbTime=0,sbId=0,ads=0,activity=0,defaults=0;
  Map<String,String> expected=Map.of("morphe_sb_sponsor","skip","morphe_sb_selfpromo","skip","morphe_swipe_left_zone","BRIGHTNESS","morphe_swipe_right_zone","VOLUME");
  for(String entry:dexes.getDexEntryNames())for(var c:dexes.getEntry(entry).getDexFile().getClasses()){
   if(c.getSuperclass()!=null&&c.getSuperclass().endsWith("/SwipeControlsHostActivity;"))activity++;
   for(var m:c.getMethods()){
    if(m.getImplementation()==null)continue;
    var code=new ArrayList<Instruction>();m.getImplementation().getInstructions().forEach(code::add);
    for(int j=0;j<code.size();j++){
     var i=code.get(j);if(!(i instanceof ReferenceInstruction r))continue;
     if(r.getReference() instanceof MethodReference f){
      String ref=f.toString();
      if(ref.contains("/BackgroundPlaybackPatch;->isBackgroundPlaybackAllowed"))background++;
      if(ref.contains("/SegmentPlaybackController;->setVideoTime"))sbTime++;
      if(ref.contains("/SegmentPlaybackController;->setCurrentVideoId"))sbId++;
      if(!c.getType().startsWith("Lapp/morphe/")&&ref.contains("/AdsFilter;->hideVideoAds"))ads++;
     }
     if(c.getType().endsWith("/settings/Settings;")&&m.getName().equals("<clinit>")&&r.getReference() instanceof StringReference s&&expected.containsKey(s.getString())){
      int k=j+1;while(k<code.size()&&k<j+12&&code.get(k).getOpcode()!=Opcode.INVOKE_DIRECT)k++;
      if(k==code.size()||k==j+12)throw new IllegalStateException("Missing constructor");
      var call=(FiveRegisterInstruction)code.get(k);var p=code.get(k-1);
      if(!(p instanceof OneRegisterInstruction register)||register.getRegisterA()!=call.getRegisterE()||!(p instanceof ReferenceInstruction rr))throw new IllegalStateException("Wrong default register");
      String value=rr.getReference() instanceof StringReference ss?ss.getString():((FieldReference)rr.getReference()).getName();
      if(!expected.get(s.getString()).equals(value))throw new IllegalStateException("Wrong default for "+s.getString());defaults++;
     }
    }
   }
  }
  if(background==0||sbTime==0||sbId==0||ads==0||activity!=1||defaults!=4)throw new IllegalStateException("Required hooks missing: "+background+","+sbTime+","+sbId+","+ads+","+activity+","+defaults);
  System.out.println("background_hooks="+background+" sponsorblock_time_hooks="+sbTime+" sponsorblock_video_hooks="+sbId+" video_ad_hooks="+ads+" swipe_activity="+activity+" added_defaults="+defaults);
 }
}
