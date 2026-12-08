package com.nadir.agent;
import org.json.*; import java.io.*; import java.net.*; import android.util.Base64; import java.util.zip.*;
final class GitHub {
 static String errText(Throwable t){
   if(t==null)return "خطأ غير معروف";
   String m=t.getMessage();
   if(m==null||m.trim().isEmpty())m=t.getClass().getSimpleName();
   return m;
 }
 private final Store s; GitHub(Store st){s=st;}
 private JSONObject req(String method,String path,JSONObject body)throws Exception{String token=s.token();if(token.isEmpty())throw new Exception("اربط حساب GitHub أولاً");HttpURLConnection c=(HttpURLConnection)new URL("https://api.github.com"+path).openConnection();c.setRequestMethod(method);c.setConnectTimeout(15000);c.setReadTimeout(30000);c.setRequestProperty("Authorization","Bearer "+token);c.setRequestProperty("Accept","application/vnd.github+json");c.setRequestProperty("X-GitHub-Api-Version","2022-11-28");if(body!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");c.getOutputStream().write(body.toString().getBytes("UTF-8"));}InputStream in=c.getResponseCode()<400?c.getInputStream():c.getErrorStream();ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] x=new byte[8192];int n;while((n=in.read(x))>0)b.write(x,0,n);String t=new String(b.toByteArray(),"UTF-8");if(c.getResponseCode()>=400)throw new Exception("GitHub HTTP "+c.getResponseCode()+": "+t);return t.startsWith("[")?new JSONObject().put("items",new JSONArray(t)):new JSONObject(t);}
 JSONObject me()throws Exception{return req("GET","/user",null);} JSONArray repos(int n)throws Exception{return req("GET","/user/repos?per_page="+n+"&sort=updated",null).optJSONArray("items");}
 JSONArray contents(String repo,String path,String ref)throws Exception{String p="/repos/"+repo+"/contents/"+enc(path)+(ref.isEmpty()?"":"?ref="+enc(ref));return req("GET",p,null).optJSONArray("items");}
 String readText(String repo,String path,String ref)throws Exception{JSONObject o=req("GET","/repos/"+repo+"/contents/"+enc(path),null);return new String(Base64.decode(o.optString("content","").replaceAll("\\s",""),Base64.DEFAULT),"UTF-8");}
 JSONArray runs(String repo,int n)throws Exception{JSONArray a=req("GET","/repos/"+repo+"/actions/runs?per_page="+n,null).optJSONArray("workflow_runs");return a==null?new JSONArray():a;}
 JSONObject run(String repo,long id)throws Exception{return req("GET","/repos/"+repo+"/actions/runs/"+id,null);} JSONArray jobs(String repo,long id)throws Exception{JSONArray a=req("GET","/repos/"+repo+"/actions/runs/"+id+"/jobs",null).optJSONArray("jobs");return a==null?new JSONArray():a;} JSONArray artifacts(String repo,long id)throws Exception{JSONArray a=req("GET","/repos/"+repo+"/actions/runs/"+id+"/artifacts",null).optJSONArray("artifacts");return a==null?new JSONArray():a;}
 String downloadArtifact(File dir,String repo,long artifactId,String name)throws Exception{
   JSONObject meta=req("GET","/repos/"+repo+"/actions/artifacts/"+artifactId,null);
   if(meta.optBoolean("expired",false))throw new Exception("انتهت صلاحية Artifact");
   String api="https://api.github.com/repos/"+repo+"/actions/artifacts/"+artifactId+"/zip";
   Net.Bin redirect=Net.fetch(api,s.token(),false);
   if(redirect.status<300||redirect.status>=400||redirect.location==null)throw new Exception("تعذر الحصول على رابط التنزيل (HTTP "+redirect.status+")");
   Net.Bin file=Net.fetch(redirect.location,"",true);if(file.status<200||file.status>=300)throw new Exception("فشل تنزيل Artifact (HTTP "+file.status+")");
   if(!dir.exists()&&!dir.mkdirs())throw new Exception("تعذر إنشاء مجلد التنزيل");
   String safe=(name==null||name.isEmpty()?"artifact-"+artifactId:name).replaceAll("[^A-Za-z0-9._-]","_");
   File out=new File(dir,safe.endsWith(".zip")?safe:safe+".zip");Net.save(file.data,out);
   File extract=new File(dir,"artifact-"+artifactId); if(!extract.exists()&&!extract.mkdirs())throw new Exception("تعذر إنشاء مجلد استخراج Artifact");
   ZipInputStream zis=new ZipInputStream(new FileInputStream(out)); ZipEntry ze; File apk=null; byte[] buf=new byte[16384];
   while((ze=zis.getNextEntry())!=null){String entry=ze.getName(); if(entry.startsWith("/")||entry.contains(".."))continue; File dest=new File(extract,entry); if(!dest.getCanonicalPath().startsWith(extract.getCanonicalPath()+File.separator))continue; if(ze.isDirectory()){dest.mkdirs();continue;} File parent=dest.getParentFile();if(parent!=null)parent.mkdirs();FileOutputStream fos=new FileOutputStream(dest);int n;while((n=zis.read(buf))>0)fos.write(buf,0,n);fos.close();if(dest.getName().toLowerCase().endsWith(".apk"))apk=dest; }
   zis.close(); return apk!=null?apk.getAbsolutePath():out.getAbsolutePath();
 }
 String logText(String repo,long runId,int limit)throws Exception{
   String url="https://api.github.com/repos/"+repo+"/actions/runs/"+runId+"/logs";
   Net.Bin b=Net.fetch(url,s.token(),true);if(b.status<200||b.status>=300)throw new Exception("تعذر تنزيل سجلات التشغيل (HTTP "+b.status+")");
   StringBuilder out=new StringBuilder("سجلات التشغيل #").append(runId).append("\n");
   ZipInputStream zin=new ZipInputStream(new java.io.ByteArrayInputStream(b.data)); ZipEntry e; byte[] buf=new byte[8192]; int total=0; int max=Math.max(1000,Math.min(limit,30000));
   while((e=zin.getNextEntry())!=null && total<max){ if(e.isDirectory())continue; out.append("\n===== ").append(e.getName()).append(" =====\n"); int n; while((n=zin.read(buf))>0 && total<max){int take=Math.min(n,max-total);out.append(new String(buf,0,take,"UTF-8"));total+=take;} }
   zin.close(); if(total==0)return "تم تنزيل سجلات التشغيل لكن لم يُعثر على نص قابل للعرض."; return out.toString();
 }


 String repo(String requested){return requested==null||requested.trim().isEmpty()?s.repo():requested.trim();}
 JSONObject createRepo(String name,String description,boolean priv)throws Exception{JSONObject b=new JSONObject();b.put("name",name);b.put("description",description);b.put("private",priv);return req("POST","/user/repos",b);}
 JSONObject writeFile(String repo,String path,String content,String message,String branch)throws Exception{String sha="";try{sha=req("GET","/repos/"+repo+"/contents/"+enc(path),null).optString("sha","");}catch(Exception ignored){} JSONObject b=new JSONObject();b.put("message",message==null||message.isEmpty()?"Update "+path:message);b.put("content",Base64.encodeToString(content.getBytes("UTF-8"),Base64.NO_WRAP));if(!sha.isEmpty())b.put("sha",sha);if(branch!=null&&!branch.isEmpty())b.put("branch",branch);return req("PUT","/repos/"+repo+"/contents/"+enc(path),b);}
 void deleteFile(String repo,String path,String message,String branch)throws Exception{JSONObject old=req("GET","/repos/"+repo+"/contents/"+enc(path),null);JSONObject b=new JSONObject();b.put("message",message==null||message.isEmpty()?"Delete "+path:message);b.put("sha",old.optString("sha"));if(branch!=null&&!branch.isEmpty())b.put("branch",branch);req("DELETE","/repos/"+repo+"/contents/"+enc(path),b);}
 JSONArray workflows(String repo)throws Exception{return req("GET","/repos/"+repo+"/actions/workflows",null).optJSONArray("items");}
 void dispatch(String repo,String workflow,String ref,JSONObject inputs)throws Exception{JSONObject b=new JSONObject();b.put("ref",ref==null||ref.isEmpty()?"main":ref);if(inputs!=null)b.put("inputs",inputs);req("POST","/repos/"+repo+"/actions/workflows/"+enc(workflow)+"/dispatches",b);}
 private static String enc(String x)throws Exception{return java.net.URLEncoder.encode(x,"UTF-8").replace("+","%20");}
}
