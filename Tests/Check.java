package com.example.expensetracker;
import android.app.*;
import android.content.*;
import android.os.*;
import android.util.Log;
import android.widget.*;
import android.view.*;

public class Check extends Instrumentation {
    volatile Activity current;
    MainActivity main;
    HistoryActivity history;
    boolean second;
    public void onCreate(Bundle b) {super.onCreate(b);second="2".equals(b.getString("phase"));start();}
    public void callActivityOnResume(Activity a){super.callActivityOnResume(a);current=a;}
    void test(boolean ok,String msg){if(!ok)throw new AssertionError(msg);Log.i("Lab3","PASS "+msg);}
    void add(String name,String value,int kind){
        ((EditText)main.findViewById(R.id.titleInput)).setText(name);
        ((EditText)main.findViewById(R.id.amountInput)).setText(value);
        ((Spinner)main.findViewById(R.id.typeSpinner)).setSelection(kind);
        main.findViewById(R.id.addButton).performClick();
    }
    void balance(String expected){
        String text=((TextView)main.findViewById(R.id.balanceText)).getText().toString();
        test(text.replaceAll("[^0-9,-]","").equals(expected),text);
    }
    void pause(int ms){waitForIdleSync(); SystemClock.sleep(ms);}
    LinearLayout list(){return history.findViewById(R.id.transactionsContainer);}
    String first(){return ((TextView)((LinearLayout)list().getChildAt(0)).getChildAt(0)).getText().toString();}
    void search(String text){((EditText)history.findViewById(R.id.editSearch)).setText(text);}
    void mode(int i){((Spinner)history.findViewById(R.id.spinnerFilter)).setSelection(i);}
    void back(){runOnMainSync(()->current.onBackPressed());pause(1200);}
    void menu(int id){
        runOnMainSync(()->{
            PopupMenu popup=new PopupMenu(current,current.getWindow().getDecorView());
            current.onCreateOptionsMenu(popup.getMenu());
            current.onOptionsItemSelected(popup.getMenu().findItem(id));
        });pause(1700);
    }
    public void onStart(){
        main=(MainActivity)startActivitySync(getTargetContext().getPackageManager().getLaunchIntentForPackage("com.example.expensetracker"));
        pause(800);
        runOnMainSync(()->{
            if(!second){
                add(" ","12",0);
                test(((EditText)main.findViewById(R.id.titleInput)).getError()!=null,"blank name");
                for(String v:new String[]{"0","-2","10,123"}){
                    add("Тест",v,0);
                    test(main.db.getAllTransactions(false).size()==0 && ((EditText)main.findViewById(R.id.amountInput)).getError()!=null,"reject "+v);
                }
                add("Зарплата","25000",1);add("Продукты","1250,50",0);
                add("Интернет","600.00",0);add("Возврат покупки","300",1);
            }
            balance("23449,50");
            test(main.db.getAllTransactions(false).size()==4 && main.db.total("INCOME")==2530000 && main.db.total("EXPENSE")==185050,second?"restart":"four records");
        });
        if(!second){pause(8200);finish(-1,new Bundle());return;}
        pause(3500);
        runOnMainSync(()->main.findViewById(R.id.buttonHistory).performClick());pause(1800);
        history=(HistoryActivity)current;
        runOnMainSync(()->test(list().getChildCount()==4 && first().startsWith("Возврат"),"newest first"));pause(3400);
        menu(R.id.menuSettings);
        runOnMainSync(()->{test(current instanceof SettingsActivity,"menu settings");current.findViewById(R.id.oldFirst).performClick();});pause(4200);
        back();
        runOnMainSync(()->{test(current==history && first().startsWith("Зарплата"),"oldest first");});pause(3600);
        runOnMainSync(()->mode(1));pause(650);
        runOnMainSync(()->{test(list().getChildCount()==2 && first().startsWith("Зарплата"),"incomes");mode(2);});pause(900);
        runOnMainSync(()->{test(list().getChildCount()==2 && first().startsWith("Продукты"),"expenses");search("интернет");});pause(3500);
        runOnMainSync(()->{
            test(list().getChildCount()==1 && first().startsWith("Интернет"),"search");
            search("книги");
            test(((TextView)list().getChildAt(0)).getText().toString().equals("Операции не найдены"),"no matches");
            search("интернет");
            ((LinearLayout)list().getChildAt(0)).getChildAt(1).performClick();
        });pause(3500);
        runOnMainSync(()->history.confirmation.getButton(-1).performClick());pause(700);
        runOnMainSync(()->test(history.db.getAllTransactions(true).size()==3,"delete"));back();
        runOnMainSync(()->{balance("24049,50");main.findViewById(R.id.buttonSettings).performClick();});pause(1700);
        test(current instanceof SettingsActivity,"settings button");
        menu(R.id.menuHistory);test(current instanceof HistoryActivity,"menu history");
        menu(R.id.menuHome);test(current instanceof MainActivity,"menu home");
        back();test(current instanceof HistoryActivity,"back");
        finish(-1,new Bundle());
    }
}
