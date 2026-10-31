import java.util.*;
import java.io.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
public class Validate {
 public static void main(String[] a)throws Exception {
  var dexes=DexFileFactory.loadDexContainer(new File(a[0]),Opcodes.getDefault());var types=new HashSet<String>();boolean pause=false,manual=false,registration=false;int defaults=0;
  for(String entry:dexes.getDexEntryNames())for(var c:dexes.getEntry(entry).getDexFile().getClasses()){
   if(!types.add(c.getType()))throw new IllegalStateException("Duplicate "+c.getType());
   for(var m:c.getMethods()){
    if(m.getImplementation()==null)continue;
    var ins=new ArrayList<Instruction>();m.getImplementation().getInstructions().forEach(ins::add);
    if(c.getType().endsWith("/YandexVoiceOverTranslationPatch;")&&m.getName().equals("pauseAudio")) {
     pause=ins.getFirst() instanceof ReferenceInstruction r&&r.getReference().toString().contains("clearAudioMultiplier");
    }
    if(c.getType().endsWith("/YandexVotOAuthPreference;")&&m.getName().equals("showAuthMethodDialog")){
     manual=ins.stream().anyMatch(i->i instanceof ReferenceInstruction r&&r.getReference().toString().contains("showManualTokenDialog"))&&!ins.stream().anyMatch(i->i instanceof ReferenceInstruction r&&r.getReference().toString().contains("openWebViewAuth"));
    }
    if(c.getType().endsWith("/AddOnManager;")&&m.getName().equals("registerAddOns"))registration=ins.stream().anyMatch(i->i instanceof ReferenceInstruction r&&r.getReference().toString().contains("YandexVotAddOn;->register"));
    if(m.getName().equals("<clinit>")&&(c.getType().endsWith("/Settings;")||c.getType().endsWith("/YandexVotSettings;"))){
     for(int j=0;j<ins.size();j++)if(ins.get(j) instanceof ReferenceInstruction r&&r.getReference() instanceof StringReference s&&Set.of("morphe_hide_shorts_button","morphe_tap_to_seek","morphe_slide_to_seek","morphe_yandex_vot_enabled").contains(s.getString())){
      boolean found=false;for(int k=j+1;k<Math.min(j+10,ins.size());k++){var i=ins.get(k);if(i instanceof ReferenceInstruction q&&q.getReference() instanceof FieldReference f&&f.getDefiningClass().equals("Ljava/lang/Boolean;")&&f.getName().equals("TRUE"))found=true;if(i.getOpcode()==Opcode.INVOKE_DIRECT)break;}
      if(!found)throw new IllegalStateException("Default missing "+s.getString());defaults++;
     }
    }
   }
  }
  if(!(pause&&manual&&registration&&defaults==4))throw new IllegalStateException("Missing changes");
  System.out.println("classes="+types.size()+" duplicate_classes=0 pause_fix="+pause+" manual_token="+manual+" addon_registration="+registration+" changed_defaults="+defaults);
 }
}
