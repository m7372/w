package com.nadir.agent;

import android.app.*;import android.os.*;import android.view.*;import android.widget.*;import android.content.*;
import org.json.*;import java.util.concurrent.*;

public class MainActivity extends Activity {
    Store store; FrameLayout frame; LinearLayout shell,nav; int page=0; GitHub github; Tools tools;
    private ExecutorService io=Executors.newSingleThreadExecutor();
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(Theme.BG);getWindow().setNavigationBarColor(Theme.BG);store=new Store(this);github=new GitHub(store);tools=new Tools(this,store);frame=new FrameLayout(this);shell=Ui.vbox(this);frame.addView(shell);setContentView(frame);showPage(store.onboarded()?0:3);}
    void showPage(int p){page=p;shell.removeAllViews();View content;if(p==3){content=new OnboardingScreen(this,store,this).root;}else if(p==1){content=new WorkspaceScreen(this,store,github).root;}else if(p==2){content=new SettingsScreen(this,store,this).root;}else{content=chatView();}shell.addView(content,new LinearLayout.LayoutParams(-1,0,1));if(p!=3){nav=Ui.hbox(this);nav.setGravity(Gravity.CENTER);nav.setPadding(8,8,8,8);String[] labels={"المحادثة","المشاريع","الإعدادات"};for(int i=0;i<3;i++){final int x=i;TextView t=Ui.text(this,labels[i],13,Theme.TEXT,Ui.bold(this));t.setGravity(Gravity.CENTER);t.setPadding(12,12,12,12);t.setOnClickListener(v->showPage(x));nav.addView(t,new LinearLayout.LayoutParams(0,-2,1));}shell.addView(nav);}}
    private View chatView(){
        LinearLayout c=Ui.vbox(this);c.setPadding(18,18,18,18);TextView title=Ui.title(this,"وكيل Alameeere",24);c.addView(title);
        TextView status=Ui.text(this,"محادثة مباشرة عبر مزود الذكاء الاصطناعي المحدد في الإعدادات.",13,Theme.TEXT2,Ui.regular(this));c.addView(status);
        ScrollView scroll=new ScrollView(this);LinearLayout transcript=Ui.vbox(this);scroll.addView(transcript);c.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        EditText prompt=new EditText(this);prompt.setHint("اكتب رسالتك...");prompt.setTextColor(Theme.TEXT);prompt.setMinLines(2);prompt.setMaxLines(5);c.addView(prompt);
        Button send=new Button(this);send.setText("إرسال إلى الوكيل");c.addView(send);
        send.setOnClickListener(v->{String q=prompt.getText().toString().trim();if(q.isEmpty())return;prompt.setText("");append(transcript,"أنت",q);Run.begin(this,q);Agent.LIVE=true;send.setEnabled(false);status.setText("جارٍ الاتصال بمزود الذكاء الاصطناعي…");io.execute(()->{String answer=chat(q);runOnUiThread(()->{send.setEnabled(true);Agent.LIVE=false;Run.finish(this,!answer.startsWith("تعذر")&&!answer.startsWith("خطأ"),answer);status.setText(answer.startsWith("تعذر")?"تعذر إكمال الطلب":"اكتمل الرد");append(transcript,"Alameeere",answer);scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));});});});return c;
    }
    private void append(LinearLayout box,String who,String text){TextView t=Ui.text(this,who+"\n"+text,14,Theme.TEXT,Ui.regular(this));t.setPadding(10,14,10,14);box.addView(t);}
    private String chat(String user){
        try {
            String base=store.fastBase(); String model=store.fastModel();
            JSONArray messages=new JSONArray();
            messages.put(new JSONObject().put("role","system").put("content",store.systemPrompt()+"\nعند الحاجة لتنفيذ عمل برمجي استخدم الأدوات المتاحة عبر tool_calls. نفّذ الأدوات بالتتابع، اقرأ نتائجها، ولا تدّع نجاح البناء إلا إذا أكدت نتيجة GitHub Actions ذلك."));
            JSONArray saved=new JSONArray(store.history()); for(int hi=0;hi<saved.length();hi++){JSONObject hm=saved.optJSONObject(hi);if(hm!=null && !"system".equals(hm.optString("role")))messages.put(hm);}
            messages.put(new JSONObject().put("role","user").put("content",user));
            JSONArray schemas=tools.schemas();
            for(int turn=0;turn<8;turn++){
                JSONObject body=new JSONObject(); body.put("model",model); body.put("temperature",store.temp());
                body.put("messages",messages); body.put("tools",schemas); body.put("tool_choice","auto");
                JSONObject headers=new JSONObject().put("Content-Type","application/json").put("Accept","application/json");
                if(!store.apiKey().isEmpty())headers.put("Authorization","Bearer "+store.apiKey());
                JSONObject response=NadirNet.http("POST",base+"/chat/completions",headers.toString(),body.toString());
                int code=response.optInt("status",0);
                if(code<200||code>=300)return "تعذر الاتصال (HTTP "+code+"): "+response.optString("body",response.optString("error","خطأ شبكة"));
                JSONObject data=new JSONObject(response.optString("body","{}")); JSONArray choices=data.optJSONArray("choices");
                if(choices==null||choices.length()==0)return "وصل رد فارغ من مزود الذكاء الاصطناعي.";
                JSONObject message=choices.getJSONObject(0).optJSONObject("message"); if(message==null)return "استجابة غير صالحة من مزود الذكاء الاصطناعي.";
                JSONArray calls=message.optJSONArray("tool_calls");
                if(calls==null||calls.length()==0){String answer=message.optString("content","");messages.put(new JSONObject().put("role","assistant").put("content",answer));trimHistory(messages);store.setHistory(messages.toString());return answer.isEmpty()?"وصل رد بدون محتوى نصي.":answer;}
                messages.put(message);
                for(int i=0;i<calls.length();i++){
                    JSONObject call=calls.optJSONObject(i); if(call==null)continue;
                    JSONObject fn=call.optJSONObject("function"); if(fn==null)continue;
                    String name=fn.optString("name",""); JSONObject args;
                    try{args=new JSONObject(fn.optString("arguments","{}"));}catch(Exception bad){args=new JSONObject();}
                    Run.checkpoint(this,"تنفيذ الأداة: "+name);
                    String result=tools.run(name,args);
                    messages.put(new JSONObject().put("role","tool").put("tool_call_id",call.optString("id")).put("content",result));
                }
            }
            return "توقفت دورة الأدوات بعد 8 خطوات حمايةً من التكرار. أرسل متابعة لإكمال المهمة.";
        } catch(Throwable e){return "تعذر تنفيذ الطلب: "+String.valueOf(e.getMessage());}
    }
    private void trimHistory(JSONArray a){while(a.length()>30)a.remove(0);}
    void onboardingDone(){showPage(0);} @Override public void onBackPressed(){if(page!=0)showPage(0);else super.onBackPressed();}
    @Override protected void onDestroy(){super.onDestroy();if(isFinishing())io.shutdown();}
}
