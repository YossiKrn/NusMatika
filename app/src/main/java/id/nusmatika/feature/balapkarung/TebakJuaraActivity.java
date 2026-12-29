package id.nusmatika.feature.balapkarung;

import id.nusmatika.core.karakter.BaraTutor;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

/** Tebak juaranya: dipandu di Nirokke, dan dikerjakan sendiri di awal Nambahi. */
public final class TebakJuaraActivity extends BalapLessonActivity {
    private TebakJuaraSession session;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        boolean typed=getIntent().getIntExtra("level",BalapKarungSession.NIROKKE)==BalapKarungSession.NAMBAHI;
        if(!store.isUnlocked(typed?BalapKarungSession.NAMBAHI:BalapKarungSession.NIROKKE)){leave();return;}
        session=typed?store.loadTypedRace():store.loadRace();
        open(new TebakJuaraView(this,session,new BaraTutor(this),this),RaceTrack.NAMES_TOP);
    }
    @Override void refreshLesson(){
        TebakJuaraSession.Phase phase=session.getPhase();
        boolean answering=phase==TebakJuaraSession.Phase.ANSWER,field=session.isTyped()&&phase!=TebakJuaraSession.Phase.PICK;
        // Hanya kalimat yang sudah punya rekaman; langkah lain ada di layar.
        // Nambahi tidak dibacakan rumusnya, karena rumus itu isi petunjuk.
        voice.guide(phase==TebakJuaraSession.Phase.COLLECT?BalapKarungSession.triangleInstruction(session.unknown())
                :phase==TebakJuaraSession.Phase.CHOOSE?session.question().spokenFormula():"");
        answer.setVisibility(field?View.VISIBLE:View.GONE);unit.setVisibility(field?View.VISIBLE:View.GONE);
        answer.setEnabled(answering);unit.setEnabled(answering);
        show(answer,session.getAnswer());
        if(field)answer.setContentDescription(session.prompt());
        game.setContentDescription(session.isTyped()?"Nambahi, soal "+(session.getRound()+1)+" dari 6. "+session.title()
                :"Nirokke, ronde "+(session.getRound()+1)+" dari 3. "+session.title());
    }
    /** Setelah tiga balapan, Nambahi berlanjut ke soal cerita. */
    @Override public void onSessionChanged(){
        super.onSessionChanged();
        if(!session.isTyped()||!session.isComplete()||isFinishing())return;
        startActivity(new Intent(this,BalapKarungActivity.class).putExtra("level",BalapKarungSession.NAMBAHI),
                ActivityOptions.makeCustomAnimation(this,android.R.anim.fade_in,android.R.anim.fade_out).toBundle());
        finish();
    }
    @Override boolean levelComplete(){return session!=null&&!session.isTyped()&&session.isComplete();}
    @Override void save(){if(session!=null)store.saveRace(session);}
    @Override String selectedUnit(){return session.getUnit();}
    @Override void selectUnit(String unit){session.selectUnit(unit);}
    @Override void answerChanged(String text){session.setAnswer(text);}
}
