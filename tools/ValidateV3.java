import java.io.*;
import java.util.*;
import com.reandroid.apk.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
public class ValidateV3 {
 public static void main(String[] a)throws Exception{
  int styles=0,defaults=0,hooks=0;boolean darkAnimation=false;
  try(var m=ApkModule.loadApkFile(new File(a[0]))){
   var framework=m.initializeAndroidFramework(36).getTableBlock();
   int splash=framework.getResource("android","attr","windowSplashScreenBackground").getResourceId();
   int bg=framework.getResource("android","attr","windowBackground").getResourceId();
   if(m.getAndroidManifest().getTargetSdkVersion()!=36)throw new IllegalStateException("Wrong SDK");
   for(String name:List.of("Theme.YouTube.Home","Theme.YouTube.Launcher.Cairo"))for(var e:m.getTableBlock().getLocalResource(m.getTableBlock().pickOne(),"style",name)){
    int matching=0;for(var v:e.getResValueMapArray().listItems())if((v.getNameId()==splash||v.getNameId()==bg)&&v.getData()==0xff101010)matching++;
    if(matching!=2)throw new IllegalStateException("Missing dark startup colors");styles++;
   }
  }
  var dexes=DexFileFactory.loadDexContainer(new File(a[0]),Opcodes.getDefault());
  for(String entry:dexes.getDexEntryNames())for(var c:dexes.getEntry(entry).getDexFile().getClasses())for(var m:c.getMethods()){
   if(m.getImplementation()==null)continue;var code=new ArrayList<Instruction>();m.getImplementation().getInstructions().forEach(code::add);
   for(int j=0;j<code.size();j++){
    var i=code.get(j);
    if(i instanceof ReferenceInstruction r&&r.getReference().toString().contains("/DownloadsPatch;->inAppDownloadButtonOnClick")&&!c.getType().startsWith("Lapp/morphe/"))hooks++;
    if(c.getType().endsWith("/theme/ThemePatch;")&&m.getName().equals("setSplashAnimationLottie")&&i instanceof WideLiteralInstruction q&&q.getWideLiteral()==(int)0xff101010)darkAnimation=true;
    if(c.getType().endsWith("/SharedYouTubeSettings;")&&m.getName().equals("<clinit>")&&i instanceof ReferenceInstruction r&&r.getReference() instanceof StringReference s&&Set.of("morphe_external_downloader","morphe_external_downloader_action_button").contains(s.getString())){
     boolean yes=false;for(int k=j+1;k<Math.min(j+12,code.size());k++){var next=code.get(k);if(next instanceof ReferenceInstruction rr&&rr.getReference() instanceof FieldReference f&&f.getDefiningClass().equals("Ljava/lang/Boolean;")&&f.getName().equals("TRUE"))yes=true;if(next.getOpcode()==Opcode.INVOKE_DIRECT)break;}
     if(!yes)throw new IllegalStateException("External downloads disabled");defaults++;
    }
   }
  }
  if(styles!=3||defaults!=2||hooks<1||!darkAnimation)throw new IllegalStateException("V3 incomplete");
  System.out.println("dark_startup_configs="+styles+" external_download_defaults="+defaults+" download_hooks="+hooks+" dark_animation="+darkAnimation);
 }
}
