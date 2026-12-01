package id.nusmatika.dakon;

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
        @Override public boolean isUnlocked(int stage){return stage==0 || stage==1&&(completed&1)!=0;}
        @Override public boolean isCompleted(int stage){return (completed&(1<<stage))!=0;}
        @Override public boolean hasSession(int stage){return (sessions&(1<<stage))!=0;}
        @Override public boolean isSessionComplete(int stage){return (finished&(1<<stage))!=0;}
        @Override public String progressTitle(int stage){return "saved-stage-"+stage;}
        @Override public void restartSession(int stage){restarted|=1<<stage;sessions|=1<<stage;finished&=~(1<<stage);}
    }
    public static void main(String[] arguments) {
        Stages phases=new Stages();
        GeometryLevelStore map=new GeometryLevelStore(phases);
        verify(map.isUnlocked(0)&&!map.isUnlocked(1),"Only Level 1 is playable");
        verify(!map.hasSession(0)&&!map.isCompleted(0),"Fresh Level1 starts blank");
        phases.completed=1;phases.sessions=1;phases.finished=1;
        verify(!map.isCompleted(0),"Niteni alone does not finish Level1");
        verify(map.hasSession(0)&&!map.isSessionComplete(0),"Phase progress belongs within Level1");
        phases.completed=7;phases.sessions=7;phases.finished=7;
        verify(map.isCompleted(0)&&map.isSessionComplete(0),"Niteni plus Nirokke completes Level1");
        verify(!map.isUnlocked(1)&&map.currentLevel()==0,"Level2 stays unavailable even after old Nambahi completion");
        map.restartSession(1);
        verify(phases.restarted==0,"Cannot restart unpublished Level2");
        map.restartSession(0);
        verify(phases.restarted==3&&phases.completed==7,"Replay resets only two active phases and retains earned progress");
        verify((phases.finished&4)!=0,"Previously saved Nambahi work is not erased");
        verify(map.progressTitle(0).contains("Niteni")&&map.progressTitle(0).contains("Nirokke"),"Map names both phases inside Level1");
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
