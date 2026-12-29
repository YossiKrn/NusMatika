package id.nusmatika.feature.balapkarung;

import id.nusmatika.core.karakter.BaraTutor;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

/** Niteni dan soal cerita Nambahi. Nirokke dan balapan Nambahi ada di {@link TebakJuaraActivity}. */
public final class BalapKarungActivity extends BalapLessonActivity {
    private BalapKarungSession session;
    /** Balapan untuk diamati di akhir Niteni. */
    private final TebakJuaraSession race=TebakJuaraSession.watch();
    private EditText working;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        int level=getIntent().getIntExtra("level",-1);
        if(!store.isUnlocked(level)){leave();return;}
        if(level==BalapKarungSession.NIROKKE){startActivity(new Intent(this,TebakJuaraActivity.class));finish();return;}
        if(level==BalapKarungSession.NAMBAHI&&store.needsTypedRace()){
            startActivity(new Intent(this,TebakJuaraActivity.class).putExtra("level",level));finish();return;
        }
        session=store.loadSession(level);
        working=createWorking(text->session.setWorking(text));
        open(new BalapKarungView(this,session,race,new BaraTutor(this),this),605);
    }
    @Override void refreshLesson(){
        voice.guide(session.isTriangleTutorial() ? session.triangleInstruction()
                : session.getStage()==BalapKarungSession.NITENI ? race.getPhase()==TebakJuaraSession.Phase.READY ? "Ketuk Mulai. Lihat siapa yang sampai duluan." : ""
                : session.getQuestion().story);
        int exercise=session.getStage()==BalapKarungSession.NAMBAHI?View.VISIBLE:View.GONE;
        answer.setVisibility(exercise);working.setVisibility(exercise);unit.setVisibility(exercise);
        answer.setContentDescription("Jawaban "+(session.getQuestion().unknown==BalapKarungSession.Quantity.DISTANCE?"jarak":session.getQuestion().unknown==BalapKarungSession.Quantity.SPEED?"kecepatan":"waktu"));
        show(answer,session.getAnswer());show(working,session.getWorking());
        game.setContentDescription(session.isTriangleTutorial()?"Niteni. "+session.triangleTitle()+". "+(session.isTriangleLineIntro()?"":session.getQuestion().story+" ")+session.triangleInstruction()+" "+session.triangleCalculation()
                :session.getStage()==BalapKarungSession.NAMBAHI?session.getQuestion().story:"Balap Karung");
    }
    @Override boolean levelComplete(){return session!=null&&session.isLevelComplete();}
    @Override void save(){if(session!=null)store.saveSession(session);}
    @Override String selectedUnit(){return session.selectedUnit;}
    @Override void selectUnit(String unit){session.selectUnit(unit);}
    @Override void answerChanged(String text){session.setAnswer(text);}
}
