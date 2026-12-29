package id.nusmatika.feature.dakon;

import id.nusmatika.core.ui.GameAudio;

import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.template.LessonVoice;
import id.nusmatika.core.template.NiteniPopup;
import id.nusmatika.core.template.NiteniStep;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.GameStyle;
import id.nusmatika.core.ui.LevelCelebration;
import id.nusmatika.core.ui.MainButton;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Hosts each independent Dakon level with real Android inputs and accessible tools. */
public final class DakonLearningActivity extends Activity implements DakonLearningView.Host {
    private FrameLayout safe;
    private DakonLearningSession session;
    private DakonLearningStore store;
    private DakonLearningView game;
    private ScrollView scroll;
    private GameLayout content;
    private EditText answer,working;
    private Button back,hint;
    private MainButton primary;
    private Dialog hintDialog;
    private final ToolButton[] tools=new ToolButton[5];
    private GameUi ui;
    private LessonVoice voice;
    private Button speaker;
    private boolean updating;
    private NiteniPopup tutorial;
    private Button holeTarget;
    private View introTarget;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        int level=getIntent().getIntExtra("level",-1);
        store=new DakonLearningStore(this);
        if(level<0||level>3||!store.isUnlocked(level)){
            Toast.makeText(this,"Selesaikan level sebelumnya dulu.",Toast.LENGTH_SHORT).show();finish();return;
        }
        session=store.loadSession(level);
        ui=new GameUi(this);
        voice=new LessonVoice(this,state!=null&&state.getBoolean("guide"),null);
        speaker=voice.speaker(ui);
        game=new DakonLearningView(this,session,this);
        if(level==0){
            tutorial=new NiteniPopup(this);
            // Lubang tetap digambar oleh papan. Tombol bening memberi sasaran ketuk dan fokus.
            holeTarget=createButton("");
            holeTarget.setBackgroundColor(Color.TRANSPARENT);
            game.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            game.setFocusable(false);
        }
        answer=createInput(false);working=createInput(true);
        back=createButton("×");back.setContentDescription("Simpan dan kembali ke jalur");back.setTextColor(GameStyle.CLOSE);
        back.setBackgroundColor(Color.TRANSPARENT);GameAudio.onClick(back,this::exit);
        ToolButton help=new ToolButton(this,DakonToolIcons.HELP);help.style(0xFFE6D8F5,0xFFF7F0FF);hint=help;hint.setContentDescription("Buka bantuan untuk soal ini");
        hint.setTooltipText("Bantuan");GameAudio.onClick(hint,this::showHint);
        primary=new MainButton(this,"",this::performPrimary);
        int[] toolKinds={DakonSession.BLUE,DakonSession.CORAL,DakonLearningSession.PURPLE,DakonSession.REMOVE,DakonLearningSession.UNDO};
        for(int index=0;index<tools.length;index++){
            final int tool=toolKinds[index];
            tools[index]=new ToolButton(this,tool);
            if(tutorial==null)GameAudio.onClick(tools[index],()->useTool(tool));
        }
        content=new GameLayout(this);
        scroll=tutorial==null?new ScrollView(this):new IntroScroll(this);
        scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);scroll.setBackgroundColor(Color.WHITE);
        scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
        safe=new FrameLayout(this);safe.setBackgroundColor(Color.WHITE);
        safe.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                |View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        safe.setOnApplyWindowInsetsListener((v,insets)->{
            if(Build.VERSION.SDK_INT>=30){
                android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                android.graphics.Insets keyboard=insets.getInsets(WindowInsets.Type.ime());
                v.setPadding(bars.left,bars.top,bars.right,Math.max(bars.bottom,keyboard.bottom));
            }else v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets;
        });
        setContentView(safe);safe.requestApplyInsets();refresh();game.requestFocus();
    }

    private Button createButton(String text){
        Button button=new Button(this);button.setText(text);button.setAllCaps(false);button.setTypeface(ui.bold);
        button.setTextColor(DakonArtwork.INK);button.setGravity(Gravity.CENTER);button.setMinHeight(0);button.setMinimumHeight(0);
        button.setMinWidth(0);button.setMinimumWidth(0);button.setPadding(0,0,0,0);
        button.setStateListAnimator(null);return button;
    }

    private EditText createInput(boolean isWorking){
        EditText field=ui.input(!isWorking);field.setId(isWorking?2101:2102);
        field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);field.setSaveEnabled(false);
        field.setSelectAllOnFocus(false);
        if(isWorking){
            field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(1000)});
            field.setHint("Tulis atau hitung di sini");field.setContentDescription("Caramu. Boleh dikosongkan.");
            field.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        }else{
            field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});field.setHint("Jawaban");
            field.setImeOptions(EditorInfo.IME_ACTION_DONE|EditorInfo.IME_FLAG_NO_EXTRACT_UI);
            field.setOnEditorActionListener((v,action,event)->{
                if(action==EditorInfo.IME_ACTION_DONE){hideKeyboard();primary.requestFocus();return true;}return false;
            });
        }
        field.addTextChangedListener(new TextWatcher(){
            @Override public void beforeTextChanged(CharSequence text,int start,int count,int after){}
            @Override public void onTextChanged(CharSequence text,int start,int before,int count){
                if(updating||session==null)return;
                if(isWorking)session.setWorking(text.toString());else session.setAnswer(text.toString());
                save();refresh();
            }
            @Override public void afterTextChanged(Editable text){}
        });
        field.setOnFocusChangeListener((v,focused)->{
            if(focused&&scroll!=null)scroll.postDelayed(()->{
                if(v.hasFocus())scroll.smoothScrollTo(0,Math.max(0,v.getTop()-Math.round(72*game.designScale())));
            },250);
        });
        return field;
    }

    private GradientDrawable background(int fill,int border,float radius){
        GradientDrawable drawable=new GradientDrawable();drawable.setColor(fill);drawable.setCornerRadius(radius);
        drawable.setStroke(Math.max(1,Math.round(2*getResources().getDisplayMetrics().density)),border);return drawable;
    }

    private void showHint(){
        if(!session.canShowHint()||hintDialog!=null||isFinishing()||isDestroyed())return;
        float density=getResources().getDisplayMetrics().density;
        Dialog dialog=new Dialog(this);hintDialog=dialog;
        dialog.setOnDismissListener(ignored->{
            if(hintDialog!=dialog)return;
            hintDialog=null;
            voice.guide(session.instruction());
            if(!isFinishing()&&!isDestroyed())hint.requestFocus();
        });
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
        int padding=Math.round(24*density);panel.setPadding(padding,padding,padding,padding);
        panel.setBackground(background(Color.WHITE,0xFFE5E5E5,24*density));
        panel.addView(ui.text("Bantuan",23,true),new LinearLayout.LayoutParams(-1,-2));
        TextView message=ui.text(session.hintText(),17,false);
        voice.say(session.hintText());
        message.setLineSpacing(4*density,1f);
        LinearLayout.LayoutParams messageLayout=new LinearLayout.LayoutParams(-1,-2);
        messageLayout.topMargin=Math.round(14*density);messageLayout.bottomMargin=Math.round(24*density);
        panel.addView(message,messageLayout);
        panel.addView(new MainButton(this,"Tutup",dialog::dismiss),new LinearLayout.LayoutParams(-1,-2));
        ScrollView helpScroll=new ScrollView(this);helpScroll.setFillViewport(false);
        helpScroll.setVerticalScrollBarEnabled(false);
        helpScroll.addView(panel,new ScrollView.LayoutParams(-1,-2));
        dialog.setContentView(helpScroll);dialog.setCanceledOnTouchOutside(true);
        Window window=dialog.getWindow();
        if(window!=null){
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams params=window.getAttributes();params.dimAmount=.24f;window.setAttributes(params);
        }
        dialog.show();
        if(window!=null)window.setLayout(Math.min(Math.round(328*density),getResources().getDisplayMetrics().widthPixels-Math.round(32*density)),WindowManager.LayoutParams.WRAP_CONTENT);
    }

    private void refresh(){
        if (session != null && session.isComplete() && safe != null) {
            if(tutorial!=null)tutorial.clear();
            game.setRunning(false);
            voice.pause();
            store.markComplete(session.getLevel());
            LevelCelebration.show(safe,this::exit);
            return;
        }

        if(session==null||game==null)return;
        voice.guide(session.instruction());
        boolean board=game.boardVisible();
        for(int index=0;index<tools.length;index++){
            ToolButton button=tools[index];int tool=button.tool;
            boolean seed=tool==DakonSession.BLUE||tool==DakonSession.CORAL||tool==DakonLearningSession.PURPLE;
            button.setVisibility(board&&(tool!=DakonLearningSession.PURPLE||game.threeOperandTools())?View.VISIBLE:View.GONE);
            button.setText(seed?session.seedLabel(tool):tool==DakonSession.REMOVE?"Hapus":"Urungkan");
            boolean seedEnabled=session.getLevel()>=2||session.getTool()==tool||session.highlightTool()==tool;
            boolean enabled=tool==DakonSession.REMOVE?session.canRemove():tool==DakonLearningSession.UNDO?session.canUndo():board&&seedEnabled;
            button.setEnabled(enabled);button.setAlpha(enabled?1f:.38f);
            boolean selected=(seed||tool==DakonSession.REMOVE)&&session.getTool()==tool;
            int color=tool==DakonSession.CORAL?DakonArtwork.CORAL:tool==DakonLearningSession.PURPLE?DakonArtwork.PURPLE:DakonArtwork.BLUE;
            int border=selected?color:session.highlightTool()==button.tool?DakonArtwork.GREEN:GameStyle.LINE;
            button.setSelected(selected);
            button.setContentDescription(button.getText()+(selected?", dipilih":"")+(session.highlightTool()==button.tool?", gunakan sekarang":""));
            button.style(border,selected?(tool==DakonSession.CORAL?0xFFFFE8E8:tool==DakonLearningSession.PURPLE?0xFFF0E4FD:0xFFDDF4FF):Color.WHITE);
        }
        hint.setVisibility(session.canShowHint()?View.VISIBLE:View.GONE);
        boolean input=session.isAnswerVisible()&&!session.isComplete();
        answer.setVisibility(input?View.VISIBLE:View.GONE);
        working.setVisibility(session.isWorksheet()&&!session.isComplete()?View.VISIBLE:View.GONE);
        answer.setContentDescription("Jawaban"+(session.answerUnit().isEmpty()?"":" dalam "+session.answerUnit()));
        updating=true;
        updateText(answer,session.getAnswer());updateText(working,session.getWorking());updating=false;
        primary.setText(session.isComplete()?"Kembali ke jalur":session.primaryLabel());
        primary.ready(session.isComplete()||session.primaryEnabled());
        game.setContentDescription(session.isComplete()?session.title()+" selesai. Kembali ke jalur."
                :session.title()+". "+session.progressText()+". "+session.instruction()+". "+session.prompt());
        if(tutorial!=null)showIntro();
        content.requestLayout();game.invalidate();
    }

    private void useTool(int tool){
        boolean changed=tool==DakonLearningSession.UNDO?game.undo():session.selectTool(tool);
        if(changed)onBoardChanged();
    }

    private void showIntro(){
        NiteniStep step=session.introPrompt();
        int hole=session.highlightHole(),tool=session.highlightTool();
        holeTarget.setVisibility(hole>0?View.VISIBLE:View.GONE);
        if(hole>0){
            holeTarget.setContentDescription(step.button);
            introTarget=holeTarget;
            tutorial.offer(holeTarget,step,()->game.tap(hole),120);
            return;
        }
        // Tunggu biji selesai jatuh atau terangkat sebelum menyorot tindakan berikutnya.
        long delay=isReducedMotion()?0:SeedMotion.MILLIS+220;
        for(ToolButton button:tools)if(button.tool==tool){
            introTarget=button;
            tutorial.offer(button,step,()->useTool(tool),tool==DakonSession.BLUE?120:delay);
            return;
        }
        introTarget=primary;
        tutorial.offer(primary,step,this::performPrimary,delay);
    }

    private void updateText(EditText field,String value){
        if(!field.getText().toString().equals(value)){field.setText(value);field.setSelection(field.length());}
    }
    private void save(){if(store!=null&&session!=null)store.saveSession(session);}
    private void hideKeyboard(){
        if(answer==null)return;
        ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(answer.getWindowToken(),0);
        answer.clearFocus();working.clearFocus();game.requestFocus();
    }
    private void exit(){hideKeyboard();save();finish();}
    private void performPrimary(){
        if(session.isComplete()){exit();return;}
        if(!session.primaryEnabled())return;
        hideKeyboard();
        String previousPage=session.progressText()+"|"+session.prompt();
        if(session.primaryAction()){
            if(session.isComplete() || !session.feedback().isEmpty())
                GameAudio.answer(session.isComplete() || session.isFeedbackCorrect());
            save();refresh();
            if(!session.feedback().isEmpty())game.announceForAccessibility(session.feedback());
            boolean nextPage=session.isComplete()||!previousPage.equals(session.progressText()+"|"+session.prompt());
            scroll.post(()->scroll.smoothScrollTo(0,nextPage?0:Math.max(0,Math.round((game.feedbackTop()-180)*game.designScale()))));
        }
    }
    @Override public void onBoardChanged(){
        if(!session.feedback().isEmpty())GameAudio.answer(session.isFeedbackCorrect());
        else if(tutorial==null)GameAudio.tap();
        save();refresh();
    }
    @Override public boolean isReducedMotion(){
        try{return Settings.Global.getFloat(getContentResolver(),Settings.Global.ANIMATOR_DURATION_SCALE,1f)==0f;}
        catch(RuntimeException error){return false;}
    }
    @Override public void onBackPressed(){exit();}
    @Override protected void onSaveInstanceState(Bundle b){if(voice!=null)b.putBoolean("guide",voice.enabled());super.onSaveInstanceState(b);}
    @Override protected void onResume(){
        super.onResume();
        if(game!=null&&!session.isComplete())game.setRunning(true);
        if(voice!=null&&!session.isComplete())voice.resume();
        if(tutorial!=null)tutorial.resume();
    }
    @Override protected void onPause(){
        if(tutorial!=null)tutorial.pause();
        if(voice!=null)voice.pause();save();if(game!=null)game.setRunning(false);super.onPause();
    }
    @Override protected void onDestroy(){
        if(tutorial!=null)tutorial.clear();
        if(voice!=null)voice.release();
        if(hintDialog!=null){Dialog dialog=hintDialog;hintDialog=null;dialog.dismiss();}
        if(game!=null)game.release();super.onDestroy();
    }

    /** Pada layar pendek, tampilkan sasaran secara utuh sebelum sorotan diukur. */
    private final class IntroScroll extends ScrollView {
        IntroScroll(Context context){super(context);}
        @Override public boolean onInterceptTouchEvent(MotionEvent event){return false;}
        @Override public boolean onTouchEvent(MotionEvent event){return false;}
        @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
            super.onLayout(changed,l,t,r,b);
            if(introTarget!=null)scrollTo(0,Math.max(0,introTarget.getBottom()+ui.dp(20)-getHeight()));
        }
    }

    private final class GameLayout extends FrameLayout {
        GameLayout(Context context){
            super(context);addView(game);addView(back);addView(hint);addView(speaker);
            if(holeTarget!=null)addView(holeTarget);
            for(ToolButton tool:tools)addView(tool);
            addView(working);addView(answer);addView(primary);
            setFocusable(false);
        }
        private void measureAt(View view,float width,float height,float scale){
            view.measure(MeasureSpec.makeMeasureSpec(Math.round(width*scale),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(Math.round(height*scale),MeasureSpec.EXACTLY));
        }
        @Override protected void onMeasure(int widthSpec,int heightSpec){
            int width=MeasureSpec.getSize(widthSpec);float scale=width/360f;
            int height=Math.max(Math.round(game.minimumHeight()*scale),MeasureSpec.getSize(heightSpec));
            setMeasuredDimension(width,height);measureAt(game,360,height/scale,scale);
            measureAt(back,48,48,scale);back.setTextSize(TypedValue.COMPLEX_UNIT_PX,30*scale);
            measureAt(hint,44,44,scale);
            measureAt(speaker,48,48,scale);
            if(holeTarget!=null)measureAt(holeTarget,50,66,scale);
            speaker.setPadding(Math.round(24*scale)-ui.dp(12),0,0,ui.dp(GameStyle.LIP));
            boolean three=game.threeOperandTools();
            for(ToolButton tool:tools){
                boolean action=tool.tool==DakonSession.REMOVE||tool.tool==DakonLearningSession.UNDO;
                measureAt(tool,three?(action?160:104):76,three&&action?54:68,scale);
                tool.setTextSize(TypedValue.COMPLEX_UNIT_PX,(three?11:10)*scale);
                tool.setPadding(0,Math.round((three&&action?24:29)*scale),0,Math.round((4+GameStyle.LIP)*scale));
            }
            primary.scale(scale);measureAt(primary,328,MainButton.HEIGHT,scale);
            measureAt(working,328,130,scale);measureAt(answer,session.answerUnit().isEmpty()?328:228,54,scale);
            answer.setTextSize(TypedValue.COMPLEX_UNIT_PX,GameStyle.NUMBER*scale);answer.setPadding(Math.round(14*scale),0,Math.round(14*scale),0);
            working.setTextSize(TypedValue.COMPLEX_UNIT_PX,GameStyle.WRITING*scale);int pad=Math.round(13*scale);working.setPadding(pad,pad,pad,pad);
        }
        private void place(View view,float x,float y,float width,float height,float scale){
            view.layout(Math.round(x*scale),Math.round(y*scale),Math.round((x+width)*scale),Math.round((y+height)*scale));
        }
        @Override protected void onLayout(boolean changed,int left,int top,int right,int bottom){
            float scale=(right-left)/360f;game.layout(0,0,right-left,bottom-top);
            place(back,4,3,48,48,scale);
            place(speaker,305,3,48,48,scale);
            int hole=session.highlightHole();
            if(holeTarget!=null&&hole>0)
                place(holeTarget,BoardGeometry.centerX(hole)-25,BoardGeometry.centerY(hole)-24,50,66,scale);
            place(hint,300,55,44,44,scale);
            if(game.threeOperandTools()){
                for(int i=0;i<3;i++) place(tools[i],16+i*112,534,104,68,scale);
                for(int i=3;i<tools.length;i++) place(tools[i],16+(i-3)*168,610,160,54,scale);
            }else{
                int slot=0;for(ToolButton tool:tools)if(tool.tool!=DakonLearningSession.PURPLE){place(tool,16+slot*84,534,76,68,scale);slot++;}
            }
            place(working,16,game.workingTop(),328,130,scale);
            place(answer,16,game.answerTop(),session.answerUnit().isEmpty()?328:228,54,scale);
            place(primary,16,game.actionTop((bottom-top)/scale),328,MainButton.HEIGHT,scale);
        }
    }

    /** These remain native Buttons, with the same seed silhouettes as the board. */
    private final class ToolButton extends Button {
        private final int tool;
        private final DakonArtwork art;
        private final DakonToolIcons icons=new DakonToolIcons();
        private int face=GameStyle.LINE,paper=Color.WHITE;
        ToolButton(Context context,int tool){
            super(context);this.tool=tool;art=new DakonArtwork(context);setBackgroundColor(Color.TRANSPARENT);
            setLayerType(View.LAYER_TYPE_SOFTWARE,null);
            setAllCaps(false);setTypeface(ui.bold);setTextColor(GameStyle.INK);setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
            setMinWidth(0);setMinimumWidth(0);setMinHeight(0);setMinimumHeight(0);setStateListAnimator(null);setMaxLines(2);
        }
        // garis dan isi tombol
        void style(int face,int paper){this.face=face;this.paper=paper;invalidate();}
        @Override protected void drawableStateChanged(){super.drawableStateChanged();invalidate();}
        @Override protected void onDraw(Canvas canvas){
            float scale=game.designScale();if(scale<=0){super.onDraw(canvas);return;}
            float down=isPressed()?GameStyle.LIP-1:0;
            canvas.save();canvas.scale(scale,scale);
            GameStyle.raised(canvas,art.paint,0,0,getWidth()/scale,getHeight()/scale,down,2,face,face==GameStyle.LINE?face:GameStyle.darker(face),paper);
            canvas.translate(0,down);
            boolean seed=tool==DakonSession.BLUE||tool==DakonSession.CORAL||tool==DakonLearningSession.PURPLE;
            boolean help=tool==DakonToolIcons.HELP;
            float x=getWidth()/scale/2,y=help?(getHeight()/scale-GameStyle.LIP)/2:game.threeOperandTools()&&!seed?15:19;
            if(seed)art.seed(canvas,x,y,tool,12);
            else icons.draw(canvas,art,tool,x,y);
            if(!help&&session.highlightTool()==tool){
                art.stroke(0xFF3C8A00,1.8f);canvas.drawLine(x,3,x,8,art.paint);canvas.drawLine(x-3,5,x,8,art.paint);canvas.drawLine(x+3,5,x,8,art.paint);
            }
            canvas.restore();canvas.save();canvas.translate(0,down*scale);super.onDraw(canvas);canvas.restore();
        }
    }
}
