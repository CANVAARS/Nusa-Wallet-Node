package org.nux.node;
import android.app.*; import android.content.*; import android.os.*; import android.webkit.*; import android.util.Base64;
import java.io.*; import java.util.*; import org.json.JSONArray;
public class Main extends Activity {
  static String err=""; WebView w;
  public void onCreate(Bundle s){ super.onCreate(s); w=new WebView(this);
    w.getSettings().setJavaScriptEnabled(true); w.getSettings().setDomStorageEnabled(true);
    w.setWebChromeClient(new WebChromeClient()); w.addJavascriptInterface(new Bridge(),"N");
    setContentView(w); w.loadUrl("file:///android_asset/index.html"); checkUpdate(false); }
  int build(){ try{ return getPackageManager().getPackageInfo(getPackageName(),0).versionCode; }catch(Exception e){ return 0; } }
  /* "v1.2.3" -> 10203, rumus yang sama dengan versionCode di workflow */
  static int kode(String tag){ String[] p=tag.replaceFirst("^[vV]","").split("-")[0].split("\\."); int k=0;
    for(int i=0;i<3;i++) k=k*100+(i<p.length?Integer.parseInt(p[i]):0); return k; }
  void msg(final String m){ runOnUiThread(new Runnable(){public void run(){
    if(!isFinishing()) new android.app.AlertDialog.Builder(Main.this).setMessage(m).setPositiveButton("OK",null).show(); }}); }
  void checkUpdate(final boolean manual){ new Thread(new Runnable(){public void run(){
    try{ BufferedReader a=new BufferedReader(new InputStreamReader(getAssets().open("repo.txt"))); String repo=a.readLine().trim(); a.close();
      java.net.HttpURLConnection h=(java.net.HttpURLConnection)new java.net.URL("https://api.github.com/repos/"+repo+"/releases/latest").openConnection();
      h.setConnectTimeout(15000); h.setReadTimeout(15000); h.setRequestProperty("User-Agent","NusaWalletNode");
      if(h.getResponseCode()!=200) throw new IOException("GitHub HTTP "+h.getResponseCode());
      ByteArrayOutputStream o=new ByteArrayOutputStream(); copy(h.getInputStream(),o);
      org.json.JSONObject j=new org.json.JSONObject(o.toString("UTF-8")); final String tag=j.getString("tag_name"); String url="";
      JSONArray as=j.getJSONArray("assets"); for(int i=0;i<as.length();i++){ String u=as.getJSONObject(i).getString("browser_download_url"); if(u.endsWith(".apk")) url=u; }
      if(kode(tag)<=build()||!url.startsWith("https://github.com/")){ if(manual) msg("Aplikasi sudah versi terbaru"); return; }
      final String link=url;
      runOnUiThread(new Runnable(){public void run(){ if(isFinishing()) return;
        new android.app.AlertDialog.Builder(Main.this).setMessage("Update tersedia: "+tag+"\nPasang menimpa aplikasi ini, jangan uninstall.")
          .setPositiveButton("Unduh",new android.content.DialogInterface.OnClickListener(){public void onClick(android.content.DialogInterface d,int x){
            try{ startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(link))); }catch(Exception e){ msg("Browser tidak ditemukan"); } }})
          .setNegativeButton("Nanti",null).show(); }});
    }catch(Exception e){ if(manual) msg("Gagal cek update: "+e.getMessage()); } }}).start(); }
  static String read(File f,int max){ try{ RandomAccessFile r=new RandomAccessFile(f,"r"); byte[] b=new byte[(int)Math.min(max,r.length())]; r.seek(r.length()-b.length); r.readFully(b); r.close(); return new String(b,"UTF-8"); }catch(Exception e){ return ""; } }
  void reply(final int id,final int code,String out){ final String b=Base64.encodeToString(out.getBytes(),Base64.NO_WRAP);
    runOnUiThread(new Runnable(){public void run(){ w.evaluateJavascript("cb("+id+","+code+",'"+b+"')",null); }}); }
  void pick(Intent i,int code){ i.addCategory(Intent.CATEGORY_OPENABLE); i.setType(code==2?"text/plain":"*/*"); startActivityForResult(i,code); }
  static void copy(InputStream i,OutputStream o) throws IOException { byte[] b=new byte[8192]; int n; while((n=i.read(b))>0) o.write(b,0,n); i.close(); o.close(); }
  protected void onActivityResult(final int req,int res,Intent d){ if(res!=RESULT_OK||d==null) return; final android.net.Uri u=d.getData();
    new Thread(new Runnable(){public void run(){ File f=new File(getCacheDir(),"w-"+System.currentTimeMillis()+".txt");
      try{ if(req==1) copy(getContentResolver().openInputStream(u),new FileOutputStream(f));
        List<String> c=Node.cmd(Main.this,"libnusacoincli.so"); c.add("-rpcclienttimeout=0"); c.add(req==1?"importwallet":"dumpwallet"); c.add(f.getPath());
        java.lang.Process p=Node.pb(c).start(); BufferedReader in=new BufferedReader(new InputStreamReader(p.getInputStream())); StringBuilder r=new StringBuilder(); String x;
        while((x=in.readLine())!=null) r.append(x).append('\n');
        int k=p.waitFor(); if(k==0&&req==2) copy(new FileInputStream(f),getContentResolver().openOutputStream(u));
        reply(0,k,r.toString().trim()); }catch(Exception e){ reply(0,-1,e.toString()); } finally{ f.delete(); } }}).start(); }
  static long walk(File root,File f,List<String[]> l){ File[] k=f.listFiles(); long t=0;
    if(k!=null){ for(File c:k) t+=walk(root,c,l); } else if(f.isFile()){ t=f.length(); l.add(new String[]{f.getPath().substring(root.getPath().length()),""+t}); } return t; }
  class Bridge {
    @JavascriptInterface public String version(){ try{ return getPackageManager().getPackageInfo(getPackageName(),0).versionName; }catch(Exception e){ return ""; } }
    @JavascriptInterface public void update(){ checkUpdate(true); }
    @JavascriptInterface public String usage(){ File root=getFilesDir().getParentFile(); List<String[]> l=new ArrayList<String[]>(); long t=walk(root,root,l);
      File x=getExternalFilesDir(null); if(x!=null) t+=walk(x,x,l);
      Collections.sort(l,new Comparator<String[]>(){public int compare(String[] a,String[] b){ return Long.valueOf(b[1]).compareTo(Long.valueOf(a[1])); }});
      StringBuilder s=new StringBuilder("Total: "+t/1000000+" MB\n"); for(int i=0;i<Math.min(12,l.size());i++) s.append(Long.parseLong(l.get(i)[1])/1000000).append(" MB  ").append(l.get(i)[0]).append('\n'); return s.toString(); }
    @JavascriptInterface public void start(){ startService(new Intent(Main.this,Node.class)); }
    @JavascriptInterface public void stopped(){ stopService(new Intent(Main.this,Node.class)); }
    @JavascriptInterface public String log(){ return read(new File(getFilesDir(),"data/debug.log"),6000)+read(new File(getFilesDir(),"start.log"),2000); }
    @JavascriptInterface public void backup(){ pick(new Intent(Intent.ACTION_CREATE_DOCUMENT).putExtra(Intent.EXTRA_TITLE,"cadangan-nux-"+System.currentTimeMillis()+".txt"),2); }
    @JavascriptInterface public void restore(){ pick(new Intent(Intent.ACTION_GET_CONTENT),1); }
    @JavascriptInterface public void copy(String t){ ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("nux",t)); }
    @JavascriptInterface public void cli(final int id,final String json){ new Thread(new Runnable(){public void run(){
      try{ List<String> c=Node.cmd(Main.this,"libnusacoincli.so"); JSONArray a=new JSONArray(json); for(int i=0;i<a.length();i++) c.add(a.getString(i));
        java.lang.Process p=Node.pb(c).start(); BufferedReader in=new BufferedReader(new InputStreamReader(p.getInputStream())); StringBuilder r=new StringBuilder(); String x;
        while((x=in.readLine())!=null) r.append(x).append('\n');
        reply(id,p.waitFor(),r.toString().trim()); }catch(Exception e){ reply(id,-1,e+" "+err); } }}).start(); }
  }
}
