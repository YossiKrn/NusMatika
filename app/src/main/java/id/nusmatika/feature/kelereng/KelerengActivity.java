package id.nusmatika.feature.kelereng;

import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.LessonProgressFill;
import id.nusmatika.core.ui.LevelCelebration;
import id.nusmatika.core.ui.ThemeColor;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

public final class KelerengActivity extends Activity implements KelerengBoard.Listener {
    private static final int INK=0xff383d3c, MUTED=0xff606967;
    private static final int TEAL=0xff176b71, WHITE=Color.WHITE, LINE=0xffe5e5e5;
    private static final String[] OBSERVE={"Kenali kelereng","Ke mana arahnya?","Baca sudutnya"};
    private KelerengLesson lesson;
    private KelerengStore store;
    private FrameLayout safe;
    private LinearLayout body;
    private ScrollView scroll;
    private Button main;
    private TextView feedback;
    private KelerengBoard board;
    private Track track;
    private Typeface regular, bold;
    private final Button[] kinds=new Button[5], sectors=new Button[4];
    private EditText degrees, reason;
    private TextView degreesLabel;
    private String note="";
    private boolean celebrating;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        store=new KelerengStore(this);
        int level=getIntent().getIntExtra("level",0);
        if(!store.isUnlocked(level)){finish();return;}
        lesson=store.load(level);
        regular=new Typeface.Builder(getAssets(),"fonts/Nunito.ttf").setFontVariationSettings("'wght' 700").build();
        bold=new Typeface.Builder(getAssets(),"fonts/Nunito.ttf").setFontVariationSettings("'wght' 850").build();
        buildScreen();
        if(lesson.finished)celebrate();else render(true);
    }
    private int dp(float n){return Math.round(getResources().getDisplayMetrics().density*n);}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);return r;}

    private void buildScreen(){
        safe=new FrameLayout(this);safe.setBackgroundColor(WHITE);
        LinearLayout column=vertical();
        safe.addView(column,new FrameLayout.LayoutParams(-1,-1));
        getWindow().setStatusBarColor(WHITE);getWindow().setNavigationBarColor(WHITE);
        if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                |View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                |View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        safe.setOnApplyWindowInsetsListener((v,i)->{
            if(Build.VERSION.SDK_INT>=30){
                android.graphics.Insets bars=i.getInsets(WindowInsets.Type.systemBars()
                        |WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                v.setPadding(bars.left,bars.top,bars.right,bars.bottom);
            }else v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                    i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        LinearLayout bar=row();bar.setPadding(dp(4),0,dp(16),0);
        column.addView(bar,new LinearLayout.LayoutParams(-1,dp(54)));
        Button close=button("×",()->finish());
        close.setContentDescription("Kembali ke jalur");close.setTextSize(32);
        close.setTextColor(0xff858c88);close.setBackgroundColor(Color.TRANSPARENT);
        bar.addView(close,new LinearLayout.LayoutParams(dp(52),-1));
        track=new Track();bar.addView(track,new LinearLayout.LayoutParams(0,dp(24),1));
        scroll=new ScrollView(this);scroll.setFillViewport(true);
        scroll.setVerticalFadingEdgeEnabled(true);scroll.setFadingEdgeLength(dp(8));
        scroll.addOnLayoutChangeListener((v,l,t,r,b,oldL,oldT,oldR,oldB)->{
            if(b-t!=oldB-oldT)revealReason();
        });
        column.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        body=vertical();body.setPadding(dp(16),dp(5),dp(16),dp(16));
        body.setFocusableInTouchMode(true);
        scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
        board=new KelerengBoard(this,bold,lesson,this);
        LinearLayout footer=vertical();footer.setPadding(dp(16),dp(5),dp(16),dp(12));
        column.addView(footer,new LinearLayout.LayoutParams(-1,-2));
        feedback=text("",15,false);
        feedback.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        feedback.setPadding(dp(3),0,dp(3),dp(7));footer.addView(feedback);
        main=button("",this::primary);
        main.setMinHeight(dp(55));main.setTextSize(17);main.setTypeface(bold);
        main.setTextColor(INK);
        LayerDrawable raised=new LayerDrawable(new Drawable[]{shape(ThemeColor.current().edge,0,15),shape(ThemeColor.current().face,0,15)});
        raised.setLayerInset(1,0,0,0,dp(4));
        main.setBackground(new RippleDrawable(ColorStateList.valueOf(0x24000000),raised,null));
        footer.addView(main,new LinearLayout.LayoutParams(-1,-2));
        setContentView(safe);safe.requestApplyInsets();
    }

    private final class Track extends View{
        final LessonProgressFill fill=new LessonProgressFill();
        final DakonArtwork art=new DakonArtwork(KelerengActivity.this,bold);
        float target;long until;
        Track(){super(KelerengActivity.this);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
        void update(float v){if(v!=target){target=v;until=SystemClock.uptimeMillis()+490;}invalidate();}
        @Override protected void onDraw(Canvas c){
            float unit=getResources().getDisplayMetrics().density, width=getWidth()/unit;
            c.save();c.translate(0,(getHeight()-14*unit)/2);c.scale(unit,unit);c.translate(-56,-20);
            long time=SystemClock.uptimeMillis();
            boolean reduced=!ValueAnimator.areAnimatorsEnabled();
            fill.draw(c,art,width,width*target,time,reduced);c.restore();
            if(!reduced && time<until)postInvalidateOnAnimation();
        }
    }

    private GradientDrawable shape(int color,int edge,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));
        if(edge!=0)d.setStroke(dp(2),edge);return d;
    }
    private TextView text(String value,float size,boolean heavy){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(INK);
        t.setIncludeFontPadding(false);t.setTypeface(heavy?bold:regular);
        return t;
    }
    /** Tombol putih timbul untuk alat dan pilihan jawaban. */
    private Button option(String title,Runnable action){
        Button b=setUp(new RaisedButton(this),title,action);
        b.setMinHeight(dp(50));b.setMinimumHeight(dp(50));
        b.setPadding(dp(5),dp(6),dp(5),dp(6+RaisedButton.LIP));
        // Saat huruf HP dibesarkan, tulisan mengecil agar tetap satu baris.
        b.setMaxLines(1);
        b.setAutoSizeTextTypeUniformWithConfiguration(8,14,1,TypedValue.COMPLEX_UNIT_SP);return b;
    }
    private Button button(String title,Runnable action){return setUp(new Button(this),title,action);}
    private Button setUp(Button b,String title,Runnable action){
        b.setText(title);b.setAllCaps(false);b.setMinWidth(0);
        b.setMinimumWidth(0);b.setMinHeight(dp(44));b.setMinimumHeight(dp(44));
        b.setTextSize(14);b.setTypeface(bold);b.setIncludeFontPadding(false);b.setGravity(Gravity.CENTER);
        b.setTextColor(INK);b.setPadding(dp(5),dp(6),dp(5),dp(6));b.setStateListAnimator(null);
        b.setOnClickListener(v->action.run());return b;
    }
    private void add(View v,int gap){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.topMargin=dp(gap);body.addView(v,lp);
    }
    private void cell(LinearLayout r,Button b){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
        if(r.getChildCount()>0)lp.leftMargin=dp(8);r.addView(b,lp);
    }

    private void render(boolean toTop){
        if(celebrating)return;
        int oldY=scroll.getScrollY();
        body.removeAllViews();degrees=null;degreesLabel=null;reason=null;
        java.util.Arrays.fill(kinds,null);java.util.Arrays.fill(sectors,null);
        KelerengLesson.Step s=lesson.current();
        String stage=KelerengLesson.STAGES[lesson.level];
        String counter=(lesson.level==2?(lesson.worksheet()?"LKPD ":"Tantangan "):"")+(lesson.page+1)+"/"+lesson.steps.length;
        TextView eyebrow=text(stage+" · "+counter,14,true);eyebrow.setTextColor(MUTED);add(eyebrow,0);
        String title,instruction;
        if(lesson.level==0){
            title=OBSERVE[lesson.page];
            if(lesson.page==0)instruction="Biru untuk menyentil. Merah adalah sasaran di tengah lingkaran.";
            else if(lesson.page==1)instruction=s.hit?"Jejak merah menunjukkan arah sasaran setelah terkena sentilan.":
                    "Garis biru menunjukkan arah sentilan. Ikuti garis merah sampai tanda bulat untuk melihat di mana sasaran akan berhenti.";
            else instruction="Mulai dari 0° di kanan. Ikuti busur sampai ke jejak merah.";
        }else if(lesson.worksheet()){
            title=lesson.opposite()?"Sudut bertolak belakang":"Sudut berpelurus";
            instruction=lesson.opposite()?"Jejak kelereng berpotongan. Sudut A = "+lesson.given()+"°. Sentuh sudut yang bertolak belakang dengan A.":
                    "Pada jejak Bima, sudut A = 65°. Sentuh salah satu sudut yang berpelurus dengan A.";
        }else{
            title=lesson.level==2?"Buat sudutmu sendiri":"Bidik dan ukur";
            if(!s.hit)instruction=lesson.level==2?"Pilih posisi awal. Geser bidikan biru, lalu sentil sampai mengenai merah.":
                    "Sentuh atau geser ke arah kelereng merah, lalu tekan Sentil.";
            else if(s.ruler==0 && lesson.level==1)instruction="Pasang pusat busur di titik awal jejak merah.";
            else if(s.ruler==1)instruction="Sejajarkan tanda 0° pada busur dengan garis acuan ke kanan.";
            else instruction="Ukur dari garis 0° ke jejak merah. Berapa besar sudutnya?";
        }
        add(text(title,26,true),4);
        if(lesson.level!=0)add(text(instruction,16,false),5);
        add(board,12);board.sync();
        if(lesson.level==0)addNarration(instruction);
        if(lesson.level==0 && lesson.page==1 && s.hit){
            add(option("Ulangi sentilan",()->{
                if(board.playing())return;
                s.hit=false;render(false);fire();
            }),7);
        }
        if(lesson.level==0 && lesson.page==2){
            TextView result=text("50°  ·  Sudut lancip",21,true);result.setTextColor(TEAL);add(result,13);
            add(text("Jejaknya berhenti sebelum tanda 90° pada busur.",16,false),4);
        }
        if(lesson.level>0 && !lesson.worksheet() && !s.correct && !retryBesideMeasure()){
            LinearLayout tools=row();add(tools,7);
            if(!s.hit){
                cell(tools,option("Bidik pusat",()->{
                    if(board.playing())return;
                    s.aim=s.station;aimChanged();board.invalidate();
                }));
                if(lesson.level==2)cell(tools,option("Pindah posisi",this::moveStation));
            }else{
                cell(tools,option("Bidik ulang",this::resetShot));
                if(lesson.level==2 && s.ruler<2)
                    cell(tools,option(s.ruler==0?"Pasang busur":"Sejajarkan 0°",this::placeRuler));
            }
        }
        if(lesson.worksheet()){
            LinearLayout choices=row();add(choices,7);
            for(int i=0;i<4;i++){
                final int index=i;Button b=option(String.valueOf((char)('A'+i)),()->selectSector(index));
                b.setContentDescription("Daerah "+(char)('A'+i));b.setEnabled(!s.correct);
                sectors[i]=b;cell(choices,b);
            }
        }
        if(lesson.worksheet() || (lesson.level>0 && s.hit && (lesson.level==2 || s.ruler==2))) {
            addAnswers();
        }
        updateChoices();setFooter();
        track.update((lesson.page+stepProgress())/lesson.steps.length);
        body.requestFocus();
        scroll.post(()->scroll.scrollTo(0,toTop?0:oldY));
    }

    private void addNarration(String words){
        TextView caption=text(words,16,false);add(caption,12);
        if(!ValueAnimator.areAnimatorsEnabled() || ((android.view.accessibility.AccessibilityManager)
                getSystemService(ACCESSIBILITY_SERVICE)).isTouchExplorationEnabled())return;
        caption.setContentDescription(words);
        caption.setTextColor(Color.TRANSPARENT);
        caption.post(new Runnable(){
            final long start=SystemClock.uptimeMillis();
            public void run(){
                if(!caption.isAttachedToWindow())return;
                int n=(int)Math.min(words.length(),(SystemClock.uptimeMillis()-start)/27+1);
                android.text.SpannableString spans=new android.text.SpannableString(words);
                spans.setSpan(new android.text.style.ForegroundColorSpan(INK),0,n,0);
                caption.setText(spans);
                if(n<words.length())caption.postDelayed(this,27);
            }
        });
    }
    private float stepProgress(){
        KelerengLesson.Step s=lesson.current();
        if(s.correct || (lesson.level==0 && lesson.page==2))return 1;
        if(lesson.level==0)return s.hit?.64f:0;
        if(lesson.worksheet())return s.sector>=0?.3f:0;
        return s.hit?.30f+.10f*s.ruler:0;
    }
    private boolean retryBesideMeasure(){
        KelerengLesson.Step s=lesson.current();
        return !lesson.worksheet() && s.hit && s.ruler==2 && !s.correct;
    }
    private void resetShot(){
        if(board.playing())return;
        lesson.current().resetShot();note="";save();render(true);
    }
    private void addAnswers(){
        KelerengLesson.Step s=lesson.current();
        degreesLabel=text("Besar sudut",17,true);add(degreesLabel,15);
        degrees=input(s.answer,true);degreesLabel.setLabelFor(degrees.getId());
        FrameLayout box=new FrameLayout(this);
        box.addView(degrees,new FrameLayout.LayoutParams(-1,-2));
        // Tanda derajat hanya digambar di atas kotak; sentuhannya tetap sampai ke kotak.
        TextView unit=text("°",22,true);
        unit.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams corner=new FrameLayout.LayoutParams(-2,-2,Gravity.END|Gravity.CENTER_VERTICAL);
        corner.setMarginEnd(dp(18));box.addView(unit,corner);
        LinearLayout number=row();number.addView(box,new LinearLayout.LayoutParams(0,-2,1));
        if(retryBesideMeasure()){
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(104),-1);
            lp.leftMargin=dp(8);number.addView(option("Bidik ulang",this::resetShot),lp);
        }
        add(number,8);
        add(text("Jenis sudut",17,true),16);
        LinearLayout choiceRow=null;
        for(int i=0;i<KelerengLesson.KINDS.length;i++){
            if(i==0 || i==3){choiceRow=row();add(choiceRow,8);}
            final int index=i;
            Button b=option(KelerengLesson.KINDS[i],()->{
                s.kind=index;note="";updateChoices();setFooter();save();
            });
            kinds[i]=b;b.setEnabled(!s.correct);cell(choiceRow,b);
        }
        TextView reasonLabel=text(lesson.worksheet()?"Penjelasanmu":"Alasanmu",17,true);
        add(reasonLabel,16);reason=input(s.reason,false);reasonLabel.setLabelFor(reason.getId());add(reason,8);
        reason.setOnFocusChangeListener((v,focused)->{if(focused)revealReason();});
        reason.addOnLayoutChangeListener((v,l,t,r,b,oldL,oldT,oldR,oldB)->{
            if(b-t!=oldB-oldT)revealReason();
        });
    }
    private void revealReason(){
        final EditText field=reason;
        if(field==null || !field.hasFocus())return;
        scroll.post(()->{
            if(field!=reason || !field.hasFocus() || field.getHeight()+dp(12)>scroll.getHeight())return;
            int needed=field.getBottom()+dp(12)-scroll.getHeight();
            if(needed>scroll.getScrollY())scroll.scrollTo(0,needed);
        });
    }
    private EditText input(String initial,boolean numeric){
        KelerengLesson.Step entry=lesson.current();
        EditText e=new EditText(this);e.setId(View.generateViewId());
        e.setTextSize(numeric?19:16);e.setTypeface(numeric?bold:regular);
        e.setTextColor(INK);e.setHintTextColor(0xff6f6f6f);
        e.setBackground(shape(0xfff7f7f7,LINE,15));e.setPadding(dp(16),dp(numeric?8:13),dp(numeric?40:16),dp(numeric?8:13));
        e.setMinHeight(dp(numeric?54:76));e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(numeric?3:600)});
        e.setInputType(numeric?InputType.TYPE_CLASS_NUMBER:
                InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        if(numeric){e.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);e.setSingleLine(true);e.setImeOptions(EditorInfo.IME_ACTION_NEXT);}
        else {e.setGravity(Gravity.TOP|Gravity.START);e.setMaxLines(6);}
        e.setHint(numeric?"0–180":lesson.worksheet()?"Bagaimana kamu mendapat jawabannya?":"Mengapa kamu memilih jenis sudut itu?");
        e.setContentDescription(numeric?"Besar sudut dalam derajat":lesson.worksheet()?"Penjelasanmu":"Alasanmu");
        e.setText(initial);e.setEnabled(!entry.correct);
        e.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence t,int st,int count,int after){}
            public void onTextChanged(CharSequence t,int start,int before,int count){
                if(numeric)entry.answer=t.toString();else entry.reason=t.toString();
                if(!numeric)revealReason();
                if(!note.isEmpty()){note="";setFooter();}
            }
            public void afterTextChanged(Editable text){}
        });
        return e;
    }
    private void updateChoices(){
        KelerengLesson.Step s=lesson.current();
        for(int i=0;i<kinds.length;i++)if(kinds[i]!=null)kinds[i].setSelected(s.kind==i);
        for(int i=0;i<sectors.length;i++)if(sectors[i]!=null)sectors[i].setSelected(s.sector==i);
    }
    private void setFooter(){
        KelerengLesson.Step s=lesson.current();
        boolean last=lesson.page==lesson.steps.length-1;
        String action;
        if(lesson.level==0)action=lesson.page==1 && !s.hit?"Lihat sentilan":last?"Selesai":"Lanjut";
        else if(s.correct)action=last?"Selesai":"Lanjut";
        else if(lesson.worksheet())action="Periksa";
        else if(!s.hit)action="Sentil";
        else if(lesson.level==1 && s.ruler<2)action=s.ruler==0?"Pasang busur":"Sejajarkan 0°";
        else action="Periksa";
        main.setText(action);main.setEnabled(!board.playing());
        main.setAlpha(main.isEnabled()?1f:.65f);
        feedback.setText(s.correct?"Tepat!  "+lesson.expected()+"° · "+KelerengLesson.KINDS[KelerengLesson.kind(lesson.expected())]:note);
        feedback.setTextColor(s.correct?0xff36730e:0xff864820);
        feedback.setVisibility(feedback.length()>0?View.VISIBLE:View.GONE);
    }

    private void primary(){
        if(celebrating || board.playing())return;
        KelerengLesson.Step s=lesson.current();
        if(lesson.level==0){
            if(lesson.page==1 && !s.hit){fire();return;}
            advance();return;
        }
        if(s.correct){advance();return;}
        if(!lesson.worksheet() && !s.hit){fire();return;}
        if(lesson.level==1 && s.ruler<2){placeRuler();return;}
        String error=lesson.check();hideKeyboard();
        if(!error.isEmpty()){
            note=error;setFooter();
            if(lesson.worksheet() && (s.sector<0 || (lesson.opposite()?s.sector!=2:s.sector!=1 && s.sector!=3)))
                scroll.smoothScrollTo(0,board.getTop());
            else if(degrees!=null && s.answer.trim().isEmpty()) scroll.smoothScrollTo(0,degreesLabel.getTop());
            else if(reason!=null && s.reason.trim().isEmpty()) scroll.smoothScrollTo(0,reason.getTop());
            return;
        }
        s.correct=true;note="";save();render(false);
    }
    private void fire(){note="";board.fire(ValueAnimator.areAnimatorsEnabled());setFooter();}
    private void advance(){
        hideKeyboard();lesson.next();note="";save();
        if(lesson.finished)celebrate();else render(true);
    }
    private void celebrate(){
        celebrating=true;LevelCelebration.show(safe,bold,this::finish);
    }
    private void moveStation(){
        if(board.playing()||lesson.current().hit)return;
        KelerengLesson.Step s=lesson.current();int i=0;
        while(i<KelerengLesson.STATIONS.length && KelerengLesson.STATIONS[i]!=s.station)i++;
        s.station=KelerengLesson.STATIONS[(i+1)%KelerengLesson.STATIONS.length];s.aim=s.station+15;
        note="";save();board.sync();setFooter();
    }
    @Override public void aimChanged(){
        if(board.playing())return;
        note="";save();setFooter();board.invalidate();
    }
    @Override public void shotEnded(boolean hit){
        lesson.current().hit=hit;
        note=hit?"":"Belum kena. Geser bidikan ke tengah kelereng merah.";
        save();render(false);
    }
    @Override public void placeRuler(){
        KelerengLesson.Step s=lesson.current();
        if(board.playing() || !s.hit || s.correct || s.ruler>=2)return;
        if(s.ruler==1 && ValueAnimator.areAnimatorsEnabled()){
            board.alignRuler(this::advanceRuler);setFooter();
        }else advanceRuler();
    }
    private void advanceRuler(){
        lesson.current().ruler++;note="";save();render(false);
    }
    @Override public void selectSector(int index){
        if(lesson.current().correct || !lesson.worksheet())return;
        lesson.current().sector=index;note="";save();board.sync();updateChoices();setFooter();
    }
    private void save(){if(lesson!=null)store.save(lesson);}
    private void hideKeyboard(){
        if(getCurrentFocus()!=null)((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(getCurrentFocus().getWindowToken(),0);
    }
    @Override protected void onSaveInstanceState(Bundle b){save();super.onSaveInstanceState(b);}
    @Override protected void onPause(){if(board!=null)board.finishMotion();save();super.onPause();}
}
