// Local modified startup resources, Codex 2026-10-08. GPL-3.0-or-later.
import java.io.*;
import com.reandroid.apk.*;
import com.reandroid.arsc.value.*;
import com.reandroid.arsc.model.*;
import app.morphe.patcher.apk.ApkUtils;
public class DarkSplash {
 static final int COLOR=0xff101010;
 static void setColor(Entry e,int attr){
  e.ensureComplex(true);var map=e.getResValueMapArray();ResValueMap item=null;
  for(var v:map.listItems())if(v.getNameId()==attr){item=v;break;}
  if(item==null){item=map.createNext();item.setNameId(attr);}
  item.setValueType(ValueType.COLOR_ARGB8);item.setData(COLOR);
  e.getResTableMapEntry().sortIfStyle();e.getResTableMapEntry().refresh();
 }
 public static void main(String[] a)throws Exception{
  File aligned=new File(a[1]+".aligned.apk");int count=0;
  try(var m=ApkModule.loadApkFile(new File(a[0]))){
   var framework=m.initializeAndroidFramework(36).getTableBlock();
   int splash=framework.getResource("android","attr","windowSplashScreenBackground").getResourceId();
   int background=framework.getResource("android","attr","windowBackground").getResourceId();
   var pkg=m.getTableBlock().pickOne();
   for(String style:new String[]{"Theme.YouTube.Home","Theme.YouTube.Launcher.Cairo"}){
    var r=m.getTableBlock().getLocalResource(pkg,"style",style);
    if(r==null||!r.isDefined())throw new IllegalStateException("Missing startup style "+style);
    for(var e:r){setColor(e,splash);setColor(e,background);count++;System.out.println("Dark startup style "+style+" "+e.getResConfig());}
   }
   m.getTableBlock().refreshFull();
   ApkUtils.INSTANCE.writeAlignedApk$morphe_patcher(m,aligned);
  }
  ApkUtils.INSTANCE.signApk(aligned,new File(a[1]),"Morphe",new ApkUtils.KeyStoreDetails(new File(a[2]),"","Morphe","Morphe"),28);
  if(!aligned.delete())throw new IOException("Cannot delete aligned intermediate");
  System.out.println("dark_splash_configs="+count);
 }
}
