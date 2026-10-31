import java.io.*;
import com.reandroid.apk.*;
import com.reandroid.arsc.chunk.xml.*;
public class SplashInspect {
 public static void main(String[] a)throws Exception{
 try(var m=ApkModule.loadApkFile(new File(a[0]))){
  var x=m.getAndroidManifest();var app=x.getApplicationElement();System.out.println(app);System.out.println("MAIN "+x.getMainActivity());
  var nodes=app.getElements();while(nodes.hasNext()){var e=(ResXmlElement)nodes.next();if(!e.getName().startsWith("activity"))continue;if(e.toString().contains("HomeActivity"))System.out.println("HOME "+e);var attrs=e.getAttributes();while(attrs.hasNext()){var q=attrs.next();if(q.getName().equals("theme")){var r=m.getTableBlock().getResource(q.getData());System.out.println(e+" STYLE="+r);for(var entry:r)System.out.println(entry.getResConfig()+" "+entry.getResTableMapEntry());}}}
  var framework=m.initializeAndroidFramework(36);System.out.println("ATTR "+framework.getTableBlock().getResource("android","attr","windowSplashScreenBackground"));
  var appattrs=app.getAttributes();while(appattrs.hasNext()){var q=appattrs.next();if(q.getName().equals("theme")){var r=m.getTableBlock().getResource(q.getData());System.out.println("APP STYLE="+r);for(var entry:r)System.out.println(entry.getResConfig()+" "+entry.getResTableMapEntry());}}
 }
 }
}
