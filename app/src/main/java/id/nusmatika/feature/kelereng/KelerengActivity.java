package id.nusmatika.feature.kelereng;

import id.nusmatika.core.karakter.BaraTutor;
import id.nusmatika.core.ui.GameAudio;

import id.nusmatika.core.template.AnswerField;
import id.nusmatika.core.template.Choices;
import id.nusmatika.core.template.GameUi;
import id.nusmatika.core.template.HintButton;
import id.nusmatika.core.template.HintSheet;
import id.nusmatika.core.template.LessonPage;
import id.nusmatika.core.template.LessonVoice;
import id.nusmatika.core.template.NiteniPopup;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.TextView;

// contoh pemakaian template
public final class KelerengActivity extends Activity implements KelerengBoard.Listener {
    private static final int TEAL=0xff176b71;
    private static final String[] OBSERVE={"Kenali kelereng","Ke mana arahnya?","Baca sudutnya"};
    private KelerengLesson lesson;
    private KelerengStore store;
    private LessonPage page;
    private NiteniPopup tutorial;
    private LessonVoice voice;
    private GameUi ui;
    private KelerengBoard board;
    private KelerengGuide guide;
    private HintButton hint;
    private HintSheet hints;
    private boolean demonstrated;
    private Choices kinds, sectors;
    private AnswerField degrees, reason;
    private String note="";
    private boolean celebrating;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        store=new KelerengStore(this);
        int level=getIntent().getIntExtra("level",0);
        if(!store.isUnlocked(level)){finish();return;}
        lesson=store.load(level);
        page=new LessonPage(this,"Kembali ke jalur",this::finish);
        if(level==0 && !lesson.finished)tutorial=new NiteniPopup(this,page);
        ui=page.ui;
        voice=new LessonVoice(this, state!=null && state.getBoolean("guide"), null);
        board=new KelerengBoard(this,ui.bold,lesson,this);
        hint=new HintButton(this,this::showHint);hints=new HintSheet(this);
        if(lesson.finished)celebrate();else render(true);
    }
    private void render(boolean toTop){
        if(celebrating)return;
        if(lesson.guided()){renderGuide(toTop);return;}
        page.clear(toTop);
        degrees=null;reason=null;kinds=null;sectors=null;
        KelerengLesson.Step s=lesson.current();
        String stage=KelerengLesson.STAGES[lesson.level];
        String counter=(lesson.level==2?(lesson.worksheet()?"LKPD ":"Tantangan "):"")+(lesson.page+1)+"/"+lesson.steps.length;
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
                    "Pada jejak "+(lesson.level==2?"Bima":"Raka")+", sudut A = "+lesson.given()+"°. Sentuh salah satu sudut yang berpelurus dengan A.";
        }else{
            title=lesson.level==2?"Buat sudutmu sendiri":"Bidik dan ukur";
            if(!s.hit)instruction=lesson.level==2?"Pilih posisi awal. Geser bidikan biru, lalu sentil sampai mengenai merah.":
                    "Sentuh atau geser ke arah kelereng merah, lalu tekan Sentil.";
            else if(s.ruler==0 && lesson.measuring())instruction="Pasang pusat busur di titik awal jejak merah.";
            else if(s.ruler==1)instruction="Sejajarkan tanda 0° pada busur dengan garis acuan ke kanan.";
            else instruction="Ukur dari garis 0° ke jejak merah. Berapa besar sudutnya?";
        }
        if(!lesson.hintText().isEmpty())page.addHeaderAction(hint);
        page.addHeaderAction(voice.speaker(ui));
        // Angka baru di level terakhir belum punya rekaman.
        voice.guide(lesson.level==3 && lesson.worksheet()?"":instruction);
        page.title(stage+" · "+counter,title);
        if(lesson.level!=0)page.instruction(instruction);
        page.add(board,12);board.sync();
        if(lesson.level==0)addNarration(instruction);
        if(lesson.level==0 && lesson.page==1 && s.hit){
            page.add(ui.button("Ulangi sentilan",()->{
                if(board.playing())return;
                s.hit=false;render(false);fire();
            }),7);
        }
        if(lesson.level==0 && lesson.page==2){
            TextView result=ui.text("50°  ·  Sudut lancip",21,true);result.setTextColor(TEAL);page.add(result,13);
            page.add(ui.text("Jejaknya berhenti sebelum tanda 90° pada busur.",16,false),4);
        }
        if(lesson.level>0 && !lesson.worksheet() && !s.correct && !retryBesideMeasure()){
            if(!s.hit){
                View aim=ui.button("Bidik pusat",()->{
                    if(board.playing())return;
                    s.aim=s.station;aimChanged();board.invalidate();
                });
                page.add(lesson.level==2?ui.row(aim,ui.button("Pindah posisi",this::moveStation)):aim,7);
            }else{
                View again=ui.button("Bidik ulang",this::resetShot);
                page.add(lesson.level==2 && s.ruler<2?ui.row(again,
                        ui.button(s.ruler==0?"Pasang busur":"Sejajarkan 0°",this::placeRuler)):again,7);
            }
        }
        if(lesson.worksheet()){
            sectors=ui.choices(4,this::selectSector,"A","B","C","D");
            for(int i=0;i<4;i++)sectors.describe(i,"Daerah "+(char)('A'+i));
            sectors.select(s.sector);sectors.lock(s.correct);
            page.add(sectors,7);
        }
        if(lesson.worksheet() || (lesson.level>0 && s.hit && (lesson.level==2 || s.ruler==2))) {
            addAnswers();
        }
        setFooter();
        page.progress((lesson.page+stepProgress())/lesson.steps.length);
    }

    /** Nirokke: bidikan digeser, busur dipasang lewat tombol, lalu sudut dan jenisnya dipilih. Tanpa mengetik. */
    private void renderGuide(boolean toTop){
        page.clear(toTop);
        KelerengLesson.Step s=lesson.current();
        KelerengLesson.Guide step=lesson.guide();
        int degree=lesson.expected();
        String text,spoken="";
        switch(step){
            // Kalimat "spoken" sudah punya rekaman.
            case AIM:text="Geser bulatan hijau ke kelereng merah.";
                spoken="Sentuh atau geser ke arah kelereng merah, lalu tekan Sentil.";break;
            case SHOOT:text="Bidikannya pas! Sekarang tekan Sentil.";break;
            case PLACE:text=spoken="Pasang pusat busur di titik awal jejak merah.";break;
            case ALIGN:text=spoken="Sejajarkan tanda 0° pada busur dengan garis acuan ke kanan.";break;
            case READ:text=spoken="Ukur dari garis 0° ke jejak merah. Berapa besar sudutnya?";break;
            case KIND:text="Sudut "+degree+"° termasuk jenis apa?";break;
            default:text="Hebat, sudutnya sudah terukur!";
        }
        page.addHeaderAction(voice.speaker(ui));
        voice.guide(spoken);
        page.title(KelerengLesson.STAGES[lesson.level]+" · "+(lesson.page+1)+"/"+lesson.steps.length,"Bidik dan ukur");
        if(guide==null)guide=new KelerengGuide(this,ui);
        guide.say(text,s.correct?BaraTutor.CHEER:note.isEmpty()?BaraTutor.LISTEN:BaraTutor.PUZZLED);
        page.add(guide,6);
        page.add(board,8);board.sync();
        if(step==KelerengLesson.Guide.READ){
            int[] values=lesson.degreeChoices();
            page.add(ui.choices(3,index->answered(lesson.chooseDegrees(values[index])),
                    values[0]+"°",values[1]+"°",values[2]+"°"),12);
        }else if(step==KelerengLesson.Guide.KIND){
            page.add(ui.choices(3,index->answered(lesson.chooseKind(index+1)),
                    KelerengLesson.KINDS[1],KelerengLesson.KINDS[2],KelerengLesson.KINDS[3]),12);
        }
        setFooter();
        page.progress((lesson.page+stepProgress())/lesson.steps.length);
        // Gerakannya diperagakan sekali di ronde pertama; selanjutnya lewat tombol.
        if(lesson.page==0 && step==KelerengLesson.Guide.AIM && !demonstrated){
            demonstrated=true;board.postDelayed(board::demonstrate,450);
        }
    }
    private void answered(String error){
        if(celebrating)return;
        note=error;GameAudio.answer(error.isEmpty());save();render(false);
    }
    @Override public void guideAimed(){
        lesson.guideAimed();note="";GameAudio.tap();save();render(false);
    }
    @Override public void guideMissed(boolean moved){
        note=moved?"Belum pas. Geser sampai tepat di kelereng merah.":"Tahan, lalu geser mengikuti panah hijau.";
        render(false);
    }

    private void addNarration(String words){
        TextView caption=ui.text(words,16,false);page.add(caption,12);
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
                spans.setSpan(new android.text.style.ForegroundColorSpan(GameUi.INK),0,n,0);
                caption.setText(spans);
                if(n<words.length())caption.postDelayed(this,27);
            }
        });
    }
    private void showHint(){
        if(celebrating || board.playing())return;
        page.hideKeyboard();
        hints.show(lesson.hintText(),hint::requestFocus);
    }
    private float stepProgress(){
        KelerengLesson.Step s=lesson.current();
        if(s.correct || (lesson.level==0 && lesson.page==2))return 1;
        if(lesson.level==0)return s.hit?.64f:0;
        if(lesson.worksheet())return s.sector>=0?.3f:0;
        if(lesson.guided() && lesson.guide()==KelerengLesson.Guide.KIND)return .75f;
        if(lesson.guided() && lesson.guide()==KelerengLesson.Guide.SHOOT)return .15f;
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
        degrees=ui.number("Besar sudut","0–180","°").describe("Besar sudut dalam derajat")
                .fill(s.answer).lock(s.correct).onChange(value->{s.answer=value;forgetNote();});
        if(retryBesideMeasure())degrees.beside(ui.button("Bidik ulang",this::resetShot));
        page.add(degrees,15);
        page.add(ui.label("Jenis sudut"),16);
        kinds=ui.choices(3,index->{s.kind=index;note="";setFooter();save();},KelerengLesson.KINDS);
        kinds.select(s.kind);kinds.lock(s.correct);
        page.add(kinds,8);
        reason=(lesson.worksheet()?ui.reason("Penjelasanmu","Bagaimana kamu mendapat jawabannya?")
                :ui.reason("Alasanmu","Mengapa kamu memilih jenis sudut itu?"))
                .fill(s.reason).lock(s.correct).onChange(value->{s.reason=value;forgetNote();});
        page.add(reason,16);
    }
    private void forgetNote(){if(!note.isEmpty()){note="";setFooter();}}
    private void setFooter(){
        KelerengLesson.Step s=lesson.current();
        if(tutorial!=null){
            page.clearMessage();
            if(board.playing()){
                tutorial.clear();
                page.primary("Amati sentilan",()->{});
                page.primaryEnabled(false);
                return;
            }
            // Beri waktu untuk mengikuti jejak dan mengulang sentilan sebelum busur muncul.
            long delay=lesson.page==0?0:lesson.page==2?2000:s.hit?2800:1200;
            tutorial.offer(lesson.niteniStep(),this::primary,delay);
            return;
        }
        boolean last=lesson.page==lesson.steps.length-1;
        String action;
        if(lesson.guided())action=guideAction(last);
        else if(s.correct)action=last?"Selesai":"Lanjut";
        else if(lesson.worksheet())action="Periksa";
        else if(!s.hit)action="Sentil";
        else if(lesson.needsRuler())action=s.ruler==0?"Pasang busur":"Sejajarkan 0°";
        else action="Periksa";
        page.primary(action,this::primary);page.primaryBusy(board.playing());
        if(lesson.guided())page.primaryEnabled(s.correct || !board.playing() && !action.equals("Lanjut"));
        if(s.correct)page.correct("Tepat!  "+lesson.expected()+"° · "+KelerengLesson.KINDS[KelerengLesson.kind(lesson.expected())]);
        else if(note.isEmpty())page.clearMessage();
        else page.wrong(note);
    }

    /** Tombol Nirokke; "Lanjut" baru menyala setelah rondenya benar. */
    private String guideAction(boolean last){
        switch(lesson.guide()){
            case AIM:return ValueAnimator.areAnimatorsEnabled()?"Lihat gerakan":"Lanjut";
            case SHOOT:return "Sentil";
            case PLACE:return "Pasang busur";
            case ALIGN:return "Sejajarkan 0°";
            case DONE:return last?"Selesai":"Lanjut";
            default:return "Lanjut";
        }
    }
    private void primary(){
        if(celebrating || board.playing())return;
        KelerengLesson.Step s=lesson.current();
        if(lesson.level==0){
            if(lesson.page==1 && !s.hit){fire();return;}
            advance();return;
        }
        if(s.correct){advance();return;}
        if(lesson.guided()){
            if(lesson.guide()==KelerengLesson.Guide.SHOOT)fire();
            else if(lesson.guide()==KelerengLesson.Guide.AIM)board.demonstrate();
            else placeRuler();
            return;
        }
        if(!lesson.worksheet() && !s.hit){fire();return;}
        if(lesson.needsRuler()){placeRuler();return;}
        String error=lesson.check();page.hideKeyboard();
        GameAudio.answer(error.isEmpty());
        if(!error.isEmpty()){
            note=error;setFooter();
            if(lesson.worksheet() && (s.sector<0 || (lesson.opposite()?s.sector!=2:s.sector!=1 && s.sector!=3)))
                page.scrollTo(board);
            else if(degrees!=null && s.answer.trim().isEmpty()) page.scrollTo(degrees);
            else if(reason!=null && s.reason.trim().isEmpty()) page.scrollTo(reason);
            return;
        }
        s.correct=true;note="";save();render(false);
    }
    private void fire(){note="";board.fire(ValueAnimator.areAnimatorsEnabled());setFooter();}
    private void advance(){
        page.hideKeyboard();lesson.next();note="";save();
        if(lesson.finished)celebrate();else render(true);
    }
    private void celebrate(){
        celebrating=true;voice.pause();page.celebrate(this::finish);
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
        lesson.current().sector=index;note="";save();board.sync();sectors.select(index);setFooter();
    }
    private void save(){if(lesson!=null)store.save(lesson);}
    @Override protected void onSaveInstanceState(Bundle b){save();if(voice!=null)b.putBoolean("guide",voice.enabled());super.onSaveInstanceState(b);}
    @Override protected void onResume(){
        super.onResume();
        if(tutorial!=null&&!celebrating)tutorial.resume();
        if(voice!=null&&!celebrating)voice.resume();
    }
    @Override protected void onPause(){
        if(tutorial!=null)tutorial.pause();
        if(voice!=null)voice.pause();
        if(board!=null)board.finishMotion();
        save();super.onPause();
    }
    @Override protected void onDestroy(){
        if(tutorial!=null)tutorial.clear();
        if(voice!=null)voice.release();
        if(hints!=null)hints.release();
        super.onDestroy();
    }
}
