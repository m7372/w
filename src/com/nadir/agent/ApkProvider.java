package com.nadir.agent;
import android.content.*;import android.content.pm.*;import android.database.Cursor;import android.net.Uri;import android.os.*;import android.webkit.MimeTypeMap;import java.io.*;
public class ApkProvider extends ContentProvider {
 static final String AUTHORITY="com.nadir.agent.files";
 @Override public boolean onCreate(){return true;}
 private File resolve(Uri u)throws FileNotFoundException{String n=u.getLastPathSegment();if(n==null||n.contains("..")||n.contains("/"))throw new FileNotFoundException();File f=new File(new File(getContext().getFilesDir(),"install"),n).getAbsoluteFile();if(!f.getParentFile().equals(new File(getContext().getFilesDir(),"install").getAbsoluteFile())||!f.isFile())throw new FileNotFoundException();return f;}
 @Override public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{return ParcelFileDescriptor.open(resolve(u),ParcelFileDescriptor.MODE_READ_ONLY);}
 @Override public String getType(Uri u){return "application/vnd.android.package-archive";} @Override public Cursor query(Uri u,String[] p,String s,String[] a,String o){return null;} @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();} @Override public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();} @Override public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
}
