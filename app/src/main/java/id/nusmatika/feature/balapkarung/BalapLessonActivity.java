package id.nusmatika.feature.balapkarung;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.karakter.BimaMapView;
import id.nusmatika.core.karakter.LessonCharacter;
import id.nusmatika.R;
import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.template.HintSheet;
import id.nusmatika.core.template.LessonPage;
import id.nusmatika.core.template.LessonVoice;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.GameAudio;
import id.nusmatika.core.ui.GameStyle;
import id.nusmatika.core.ui.LevelCelebration;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import java.util.function.Consumer;

/** Isian, satuan, suara, dan keyboard yang sama untuk semua level Balap Karung. */
abstract class BalapLessonActivity extends Activity implements BalapCanvas.Host {
    BalapLearningStore store;
    BalapCanvas game;
    LessonCharacter.Artwork character;
    private BimaMapView bima;
    EditText answer;
    UnitButton unit;
    LessonVoice voice;
    /** Lapisan bening di atas tombol utama selama panduan Niteni, atau null. */
    View tutorialTarget;
    private HintSheet hints;
    private FrameLayout safe;
    private EditText working;
    private float answerTop;
    private boolean updating;

    abstract boolean levelComplete();
    /** Samakan isian dan suara dengan keadaan pelajaran. */
    abstract void refreshLesson();
    abstract void save();
    abstract String selectedUnit();
    abstract void selectUnit(String unit);
    abstract void answerChanged(String text);

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        store = new BalapLearningStore(this);
        character = LessonCharacter.BIMA.load(this);
    }

    final EditText createWorking(Consumer<String> changed){
        working=new GameUi(this).input(false);
        working.setFilters(new InputFilter[]{new InputFilter.LengthFilter(300)});
        working.setContentDescription("Caramu menghitung. Boleh dikosongkan.");
        working.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        prepare(working,changed);
        return working;
    }
    final void open(BalapCanvas canvas,float answerTop){
        game=canvas;this.answerTop=answerTop;
        game.setId(R.id.balap_canvas);
        voice=new LessonVoice(this, game::invalidate);
        hints=new HintSheet(this, character);
        bima = new BimaMapView(this);
        DakonArtwork unitArt=new DakonArtwork(this);
        unit=new UnitButton(this,unitArt);
        GameAudio.onClick(unit,()->{
            hideKeyboard();
            UnitMenu.show(unit,unitArt,TebakJuaraSession.UNITS,selectedUnit(),label->{
                selectUnit(label);save();refresh();game.onEdited();
            });
        });
        answer=new GameUi(this).input(true);
        answer.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        answer.setImeOptions(EditorInfo.IME_ACTION_DONE|EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        answer.setHint("Jawaban");
        prepare(answer,this::answerChanged);
        answer.setOnEditorActionListener((v,action,event)->{if(action==EditorInfo.IME_ACTION_DONE){hideKeyboard();game.focusAction();return true;}return false;});
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);scroll.setBackgroundColor(AppTheme.background());
        scroll.addView(new GameLayout(this),new ScrollView.LayoutParams(-1,-2));
        safe=new FrameLayout(this);safe.setBackgroundColor(AppTheme.background());
        safe.addView(scroll, LessonPage.columnParams(this));
        AppTheme.applyWindow(this);
        safe.setOnApplyWindowInsetsListener((v,insets)->{
            if(Build.VERSION.SDK_INT>=30){
                android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                android.graphics.Insets ime=insets.getInsets(WindowInsets.Type.ime());v.setPadding(bars.left,bars.top,bars.right,Math.max(bars.bottom,ime.bottom));
            }else v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets;
        });
        setContentView(safe);safe.requestApplyInsets();refresh();game.requestFocus();
    }
    private void prepare(EditText field,Consumer<String> changed){
        field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        field.addTextChangedListener(new TextWatcher(){
            @Override public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            @Override public void onTextChanged(CharSequence s,int start,int before,int count){if(!updating){changed.accept(s.toString());save();game.onEdited();}}
            @Override public void afterTextChanged(Editable text){}
        });
    }
    private final class GameLayout extends FrameLayout{
        GameLayout(Context context){super(context);addView(game);addView(bima);if(working!=null)addView(working);addView(answer);addView(unit);if(tutorialTarget!=null)addView(tutorialTarget);}
        @Override protected void onMeasure(int widthSpec,int heightSpec){
            int w=MeasureSpec.getSize(widthSpec);float s=w/360f;int h=Math.max(Math.round(740*s),MeasureSpec.getSize(heightSpec));
            setMeasuredDimension(w,h);game.measure(MeasureSpec.makeMeasureSpec(w,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(h,MeasureSpec.EXACTLY));
            int width = Math.round(BalapCanvas.GUIDE_WIDTH * s);
            bima.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(Math.round(width / BimaMapView.ASPECT), MeasureSpec.EXACTLY));
            unit.measure(MeasureSpec.makeMeasureSpec(Math.round(UnitButton.WIDTH*s),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Math.round(UnitButton.HEIGHT*s),MeasureSpec.EXACTLY));
            answer.measure(MeasureSpec.makeMeasureSpec(Math.round(236*s),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Math.round(54*s),MeasureSpec.EXACTLY));
            answer.setTextSize(TypedValue.COMPLEX_UNIT_PX,GameStyle.NUMBER*s);answer.setPadding(Math.round(16*s),0,Math.round(4*s),0);
            if(working==null)return;
            working.measure(MeasureSpec.makeMeasureSpec(Math.round(328*s),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Math.round(182*s),MeasureSpec.EXACTLY));
            working.setTextSize(TypedValue.COMPLEX_UNIT_PX,GameStyle.WRITING*s);int pad=Math.round(14*s);working.setPadding(pad,pad,pad,pad);
        }
        @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
            game.layout(0,0,r-l,b-t);float s=(r-l)/360f;
            int x = Math.round(BalapCanvas.GUIDE_LEFT * s);
            int y = Math.round(BalapCanvas.GUIDE_CENTER_Y * s - bima.getMeasuredHeight() / 2f);
            bima.layout(x, y, x + bima.getMeasuredWidth(), y + bima.getMeasuredHeight());
            unit.layout(Math.round(246*s),Math.round((answerTop+4)*s),Math.round(339*s),Math.round((answerTop+50)*s));
            answer.layout(Math.round(16*s),Math.round(answerTop*s),Math.round(252*s),Math.round((answerTop+54)*s));
            if(working!=null)working.layout(Math.round(16*s),Math.round(352*s),Math.round(344*s),Math.round(534*s));
            if(tutorialTarget==null||tutorialTarget.getVisibility()!=View.VISIBLE)return;
            Rect box=game.actionBounds();
            tutorialTarget.measure(MeasureSpec.makeMeasureSpec(box.width(),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(box.height(),MeasureSpec.EXACTLY));
            tutorialTarget.layout(box.left,box.top,box.right,box.bottom);
        }
    }
    private void refresh(){
        if(levelComplete()&&safe!=null){
            game.setRunning(false);
            bima.pause();
            voice.pause();
            LevelCelebration.show(safe,this::onExit);
            return;
        }
        updating=true;refreshLesson();updating=false;
        unit.setText(selectedUnit().isEmpty()?"Satuan":selectedUnit());
        unit.setContentDescription(selectedUnit().isEmpty()?"Pilih satuan":"Satuan: "+selectedUnit());
        game.invalidate();
    }
    static void show(EditText field,String text){
        if(!field.getText().toString().equals(text)){field.setText(text);field.setSelection(field.length());}
    }
    private void openMap(){startActivity(new Intent(this,BalapKarungMapActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP));finish();}
    private void hideKeyboard(){
        if(answer==null)return;((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(answer.getWindowToken(),0);
        answer.clearFocus();if(working!=null)working.clearFocus();game.requestFocus();
    }
    @Override public void onSessionChanged(){hideKeyboard();refresh();save();}
    @Override public void onRequestInput(boolean isWorking){
        EditText target=isWorking?working:answer;
        if(target==null||target.getVisibility()!=View.VISIBLE)return;
        target.requestFocus();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(target,InputMethodManager.SHOW_IMPLICIT);
    }
    @Override public void onHint(){
        hideKeyboard();
        BalapKarungSession.Quantity hidden=game.hintQuantity();
        if(hidden==null)return;
        voice.say(BalapKarungSession.triangleInstruction(hidden));
        hints.show(new JkwHintView(this,hidden),this::refresh);
    }
    /** Level yang masih terkunci atau tidak dikenal kembali ke jalur. */
    final void leave(){openMap();}
    @Override public void onExit(){hideKeyboard();save();openMap();}
    @Override public boolean isSoundEnabled(){return voice != null && voice.enabled();}
    @Override public void onSoundToggle(){voice.toggle();game.invalidate();}
    @Override public void playTap(boolean correct){GameAudio.answer(correct);}
    @Override public boolean isReducedMotion(){try{return Settings.Global.getFloat(getContentResolver(),Settings.Global.ANIMATOR_DURATION_SCALE,1f)==0;}catch(RuntimeException ignored){return false;}}
    @Override protected void onResume(){super.onResume();if(game!=null&&!levelComplete()){game.setRunning(true);bima.resume(isReducedMotion());}if(voice!=null&&!levelComplete())voice.resume();}
    @Override protected void onPause(){if(voice!=null)voice.pause();if(game!=null){save();game.setRunning(false);bima.pause();}super.onPause();}
    @Override protected void onDestroy(){if(voice!=null)voice.release();if(hints!=null)hints.release();if(bima!=null)bima.releaseArtwork();super.onDestroy();}
}
