import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import java.io.*;
import java.security.*;
import com.android.apksig.*;
public class Inspect {
 public static void main(String[] a)throws Exception {
  if(a[0].equals("verify")) { var r=new ApkVerifier.Builder(new File(a[1])).setMaxCheckedPlatformVersion(36).build().verify(); System.out.println("verified="+r.isVerified()+" v2="+r.isVerifiedUsingV2Scheme()+" v3="+r.isVerifiedUsingV3Scheme()+" errors="+r.getErrors()); for(var c:r.getSignerCertificates()) System.out.println("certificate="+java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(c.getEncoded()))); if(!r.isVerified())throw new Exception("Invalid signature"); return; }
  var d=DexFileFactory.loadDexFile(a[0],Opcodes.getDefault());
  for(var c:d.getClasses()) if(c.getType().endsWith(a[1]+";"))for(var m:c.getMethods())if(a.length<3||m.getName().equals(a[2])) { System.out.println(c.getType()+" "+m.getName());if(m.getImplementation()==null)continue; int idx=0;for(var i:m.getImplementation().getInstructions()){System.out.print((idx++)+" "+i.getOpcode()); if(i instanceof OneRegisterInstruction q)System.out.print(" v"+q.getRegisterA());if(i instanceof FiveRegisterInstruction q)System.out.print(" regs "+q.getRegisterC()+","+q.getRegisterD()+","+q.getRegisterE()+","+q.getRegisterF()+","+q.getRegisterG());if(i instanceof ReferenceInstruction q)System.out.print(" "+q.getReference());if(i instanceof WideLiteralInstruction q)System.out.print(" lit="+q.getWideLiteral());System.out.println();} }
 }
}
