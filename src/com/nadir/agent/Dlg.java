package com.nadir.agent;
import android.app.*; import android.content.*; import android.widget.*;
final class Dlg {
 interface OnPick{void picked(int index);} interface OnText{void entered(String value);}
 static void choose(Activity a,String title,String[] names,String[] subs,int selected,OnPick cb){new AlertDialog.Builder(a).setTitle(title).setSingleChoiceItems(names,selected,(d,w)->{d.dismiss();if(cb!=null)cb.picked(w);}).setNegativeButton("إلغاء",null).show();}
 static void input(Activity a,String title,String hint,String value,boolean multi,OnText cb){EditText e=new EditText(a);e.setHint(hint);e.setText(value==null?"":value);if(multi){e.setMinLines(3);e.setGravity( android.view.Gravity.TOP);}new AlertDialog.Builder(a).setTitle(title).setView(e).setNegativeButton("إلغاء",null).setPositiveButton("حفظ",(d,w)->{if(cb!=null)cb.entered(e.getText().toString());}).show();}
 static void confirm(Activity a,String title,String msg,Runnable yes){new AlertDialog.Builder(a).setTitle(title).setMessage(msg).setNegativeButton("إلغاء",null).setPositiveButton("تأكيد",(d,w)->{if(yes!=null)yes.run();}).show();}
 static void custom(Activity a,android.view.View v){new AlertDialog.Builder(a).setView(v).setPositiveButton("إغلاق",null).show();}
}
