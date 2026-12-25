package id.nusmatika.core.data;

import id.nusmatika.feature.engklek.EngklekNet;
import id.nusmatika.feature.engklek.EngklekSession;
import id.nusmatika.feature.petakumpet.PetakUmpetCatalog;
import id.nusmatika.feature.petakumpet.PetakUmpetHiding;

/** Level-map contract and hiding geometry independent from Android rendering. */
public final class GeometryCourseTest {
    private static int checks;
    private static void verify(boolean value,String message) {
        checks++;
        if(!value) throw new AssertionError(message);
    }
    private static final class Stages implements LearningPathStore {
        int completed, sessions, finished, restarted;
        @Override public int currentLevel(){return 0;}
        @Override public boolean isUnlocked(int stage){return stage>=0 && stage<4 && (completed & ((1<<stage)-1))==((1<<stage)-1);}
        @Override public boolean isCompleted(int stage){return (completed&(1<<stage))!=0;}
        @Override public boolean hasSession(int stage){return (sessions&(1<<stage))!=0;}
        @Override public boolean isSessionComplete(int stage){return (finished&(1<<stage))!=0;}
        @Override public String progressTitle(int stage){return "saved-stage-"+stage;}
        @Override public void restartSession(int stage){restarted|=1<<stage;sessions|=1<<stage;finished&=~(1<<stage);}
    }
    public static void main(String[] arguments) {
        Stages phases=new Stages();
        GeometryLevelStore map=new GeometryLevelStore(phases);
        verify(LearningPathProgress.NODE_COUNT==3,"Preparation plus two numbered level slots");
        verify(map.isUnlocked(0)&&!map.isUnlocked(1)&&!map.isUnlocked(2),"Only preparation starts unlocked");
        verify(!map.isUnlocked(-1)&&!map.isUnlocked(3),"No invalid map node is playable");
        verify(!map.hasSession(0)&&!map.isCompleted(0),"Fresh preparation starts blank");
        verify(map.lessonStage(0)==-1&&map.lessonStage(1)==2&&map.lessonStage(2)==-1,
                "Geometry Level 1 maps to existing Nambahi, not Nirokke");
        phases.completed=1;phases.sessions=1;phases.finished=1;
        verify(!map.isCompleted(0)&&!map.isUnlocked(1),"Niteni alone does not unlock Level 1");
        verify(map.hasSession(0)&&!map.isSessionComplete(0),"Phase progress remains in preparation");
        phases.completed=3;phases.sessions=3;phases.finished=3;
        verify(map.isCompleted(0)&&map.isSessionComplete(0),"Niteni plus Nirokke completes preparation");
        verify(map.isUnlocked(1)&&map.currentLevel()==1,"Preparation unlocks Nambahi Level 1");
        verify(!map.isUnlocked(2),"Unpublished Level 2 stays locked");
        phases.completed=7;phases.sessions=7;phases.finished=7;
        verify(map.isCompleted(1)&&map.isSessionComplete(1),"Old Nambahi progress appears on Level 1");
        verify(!map.isUnlocked(2)&&!map.isCompleted(2),"Old progress cannot unlock unpublished content");
        map.restartSession(2);
        verify(phases.restarted==0,"Cannot restart unpublished Level 2");
        map.restartSession(0);
        verify(phases.restarted==3&&phases.completed==7,"Preparation replay retains earned progress");
        verify((phases.finished&4)!=0,"Preparation replay retains Nambahi work");
        verify(map.isUnlocked(1)&&map.isCompleted(0),"Replay does not re-lock Level 1");
        verify(map.progressTitle(0).contains("Niteni")&&map.progressTitle(0).contains("Nirokke"),
                "Preparation names both learning stages");
        phases.restarted=0;phases.finished=7;
        map.restartSession(1);
        verify(phases.restarted==4&&phases.finished==3,"Level 1 replay does not reset preparation");
        verify(phases.completed==7,"Level 1 replay preserves earned flags");
        Stages dakon=new Stages();
        LearningPathProgress dakonMap=new LearningPathProgress(dakon,2);
        verify(dakonMap.lessonStage(1)==2&&dakonMap.lessonStage(2)==3,"Dakon retains both existing Nambahi sets");
        dakon.completed=3;dakon.sessions=3;dakon.finished=3;
        verify(dakonMap.isUnlocked(1)&&!dakonMap.isUnlocked(2)&&dakonMap.currentLevel()==1,
                "Dakon Level 2 requires Level 1");
        dakon.completed=7;dakon.sessions=7;dakon.finished=7;
        verify(dakonMap.isUnlocked(2)&&dakonMap.currentLevel()==2,"Dakon second Nambahi opens as Level 2");
        dakon.completed=15;dakon.sessions=15;dakon.finished=15;
        verify(dakonMap.isCompleted(2)&&dakonMap.currentLevel()==2,"Completed Dakon course keeps final level current");
        dakonMap.restartSession(1);
        verify(dakon.restarted==4&&dakon.finished==11&&dakon.completed==15,
                "Dakon Level 1 replay leaves Level 2 and preparation intact");
        dakonMap.restartSession(2);
        verify(dakon.restarted==12&&dakon.finished==3,"Dakon Level 2 replay touches only its own session");
        for(int stage=0;stage<2;stage++)for(int item=0;item<PetakUmpetCatalog.ITEM_COUNT;item++) {
            PetakUmpetCatalog.Bounds full=PetakUmpetCatalog.sceneBounds(stage,item);
            PetakUmpetCatalog.Bounds peek=PetakUmpetHiding.visible(stage,item);
            verify(peek.left>=full.left&&peek.top>=full.top&&peek.right<=full.right&&peek.bottom<=full.bottom,
                    "Visible fragment lies inside the solid");
            float ratio=(peek.right-peek.left)*(peek.bottom-peek.top)/((full.right-full.left)*(full.bottom-full.top));
            verify(ratio>.1f&&ratio<.5f,"Object is partly hidden with a usable visible fragment");
            verify(full.contains(peek.centerX(),peek.centerY()),"Touch target centers on the visible part");
            PetakUmpetCatalog.Bounds other=PetakUmpetCatalog.sceneBounds(1-stage,item);
            verify(Math.hypot(full.centerX()-other.centerX(),full.centerY()-other.centerY())>45,
                    "Every object has a substantially different Nirokke location");
        }
        for(int task=4;task<6;task++) {
            EngklekSession session=new EngklekSession(1);
            // Current snapshot format retained for compatibility with the installed app.
            session=EngklekSession.restore(1,"EN1|1|"+task+"|0|0|0|0|-1|-1|");
            long before=session.selected();session.toggle(EngklekNet.index(1,1));
            verify(session.selected()==before&&!session.canSelect(),"Closed solid must open before hopping");
            session.openReference();
            session=EngklekSession.restore(1,session.encode());
            verify(session.canSelect(),"Opened-edge state survives process death");
        }
        System.out.println("PASS GeometryCourseTest: "+checks+" checks");
    }
}
