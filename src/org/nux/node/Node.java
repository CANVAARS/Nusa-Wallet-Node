package org.nux.node;
import android.app.*; import android.content.*; import android.os.*;
import java.io.*; import java.net.InetAddress; import java.util.*;
public class Node extends Service {
  static java.lang.Process p; PowerManager.WakeLock wl;
  static List<String> cmd(Context c,String bin){ File d=new File(c.getFilesDir(),"data"); d.mkdirs();
    return new ArrayList<String>(Arrays.asList(c.getApplicationInfo().nativeLibraryDir+"/"+bin,"-datadir="+d)); }
  static ProcessBuilder pb(List<String> a){ ProcessBuilder b=new ProcessBuilder(a).redirectErrorStream(true);
    b.environment().put("GLIBC_TUNABLES","glibc.pthread.rseq=0"); return b; }
  public IBinder onBind(Intent i){return null;}
  public int onStartCommand(Intent i,int f,int id){
    startForeground(1,new Notification.Builder(this).setSmallIcon(android.R.drawable.stat_notify_sync).setContentTitle("Nusacoin Node berjalan").build());
    trim(getFilesDir()); watch();
    if(wl==null){ wl=((PowerManager)getSystemService(POWER_SERVICE)).newWakeLock(1,"nux"); wl.acquire(); }
    new Thread(new Runnable(){ public void run(){ launch(); }}).start();
    return START_STICKY; }
  static volatile boolean trimming;
  static void trim(File d){ for(String n:new String[]{"data/debug.log","start.log"}){ File f=new File(d,n);
    if(f.length()>5000000) try{ RandomAccessFile r=new RandomAccessFile(f,"rw"); r.setLength(0); r.close(); }catch(Exception e){} } }
  void watch(){ if(trimming) return; trimming=true; final File d=getFilesDir();
    new Thread(new Runnable(){ public void run(){ while(true){ trim(d); try{ Thread.sleep(30000); }catch(Exception e){ return; } } }}).start(); }
  synchronized void launch(){
    if(p!=null) try{ p.exitValue(); }catch(IllegalThreadStateException e){ return; }
    List<String> a=cmd(this,"libnusacoind.so"); a.add("-server"); a.add("-fallbackfee=0.0001"); a.add("-dbcache=100"); a.add("-printtoconsole=0");
    for(String s:new String[]{"seed.nusachain.org","seednx.taobot.org","seedns.taobot.org"})
      try{ for(InetAddress n:InetAddress.getAllByName(s)) a.add("-addnode="+n.getHostAddress()); }catch(Exception e){}
    try{ p=pb(a).redirectOutput(ProcessBuilder.Redirect.appendTo(new File(getFilesDir(),"start.log"))).start(); }catch(Exception e){ Main.err=e.toString(); }
  }
  public void onDestroy(){ if(wl!=null) wl.release(); }
}
