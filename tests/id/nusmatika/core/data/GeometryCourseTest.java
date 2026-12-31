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
        @Override public boolean isUnlocked(int stage){return stage>=0 && stage<6 && (completed & ((1<<stage)-1))==((1<<stage)-1);}
        @Override public boolean isCompleted(int stage){return (completed&(1<<stage))!=0;}
        @Override public boolean hasSession(int stage){return (sessions&(1<<stage))!=0;}
        @Override public boolean isSessionComplete(int stage){return (finished&(1<<stage))!=0;}
        @Override public String progressTitle(int stage){return "saved-stage-"+stage;}
        @Override public void restartSession(int stage){restarted|=1<<stage;sessions|=1<<stage;finished&=~(1<<stage);}
    }
    private static void checkMapActions(int count) {
        Stages levels = new Stages();
        verify("Mulai".equals(levels.mapAction(0)), "A new player starts on the first node");
        verify("Terkunci".equals(levels.mapAction(1)), "No action on a locked node");
        for (int i = 0; i < count; i++) {
            String label = i == 0 ? "Mulai" : "Lanjut";
            verify(label.equals(levels.mapAction(i)), "Action as soon as level " + i + " unlocks");
            levels.sessions |= 1 << i;
            verify(label.equals(levels.mapAction(i)), "Opening a level alone must not change its action");
            levels.completed |= 1 << i;
            levels.finished |= 1 << i;
            verify("Ulangi".equals(levels.mapAction(i)), "Replay completed level " + i);
        }
        int last = count - 1;
        levels.sessions = 0;
        verify("Ulangi".equals(levels.mapAction(last)), "Completion survives a missing snapshot");
        levels.restartSession(last);
        verify("Lanjut".equals(levels.mapAction(last)), "Resume an unfinished replay without losing work");
    }
    public static void main(String[] arguments) {
        checkMapActions(3);
        checkMapActions(4);
        verify(GeometryLevelStore.MISSION_COUNT == 4, "Four geometry missions");
        for (boolean petak : new boolean[]{true,false}) {
            Stages phases = new Stages();
            GeometryLevelStore map = petak ? GeometryLevelStore.petakUmpet(phases) : GeometryLevelStore.engklek(phases);
            verify(map.isUnlocked(0) && !map.isUnlocked(1) && !map.isUnlocked(2) && !map.isUnlocked(3),
                    "Only Niteni starts unlocked");
            verify(!map.isUnlocked(-1) && !map.isUnlocked(4) && map.lessonStage(4) == -1,
                    "No invalid mission is playable");
            verify(!map.hasSession(0) && !map.isCompleted(0), "Fresh Niteni starts blank");
            int[] nodes = petak ? new int[]{0,1,2,2,3,3} : new int[]{0,1,2,3};
            for (int stage=0; stage<nodes.length; stage++) {
                int node = nodes[stage];
                verify(map.currentLevel() == node && map.isUnlocked(node), "Current mission opens in order");
                verify((node == 0 ? "Mulai" : "Lanjut").equals(map.mapAction(node)), "Action follows mission, not snapshot");
                verify(map.lessonStage(node) == stage, "Resume existing stored stage " + stage);
                verify(!map.isUnlocked(node+1), "No skipping missions");
                if (petak) {
                    String expected = node == 0 ? "Niteni" : node == 1 ? "Nirokke" : "Nambahi";
                    verify(PetakUmpetCatalog.levelTitle(stage).equals(expected), "Only 3N names in lesson headers");
                }
                phases.sessions |= 1<<stage;
                verify(map.hasSession(node) && !map.isSessionComplete(node)
                        && map.progressTitle(node).equals("saved-stage-" + stage), "Resume exact activity");
                phases.completed |= 1<<stage;
                phases.finished |= 1<<stage;
                boolean ends = stage+1 == nodes.length || node != nodes[stage+1];
                verify(map.isCompleted(node) == ends && map.isSessionComplete(node) == ends,
                        "Finish the entire mission before unlocking the next");
                if (!ends) verify(map.hasSession(node), "First shape finished, resume the second");
            }
            int all = phases.completed;
            verify(map.currentLevel()==3 && map.isCompleted(3), "End of path remains playable");
            verify("Ulangi".equals(map.mapAction(3)), "Finish both shapes before replaying final mission");
            map.restartSession(4);
            verify(phases.restarted == 0, "No replay of missing missions");
            map.restartSession(2);
            int replay = petak ? 12 : 4;
            verify(phases.restarted == replay && phases.completed == all && phases.finished == (all & ~replay),
                    "Replay touches only the selected Nambahi");
            verify(map.lessonStage(2)==2 && !map.isSessionComplete(2) && map.isUnlocked(3),
                    "Replay starts on first question and preserves later unlocks");
            phases.finished |= 4;
            if (petak) verify(map.lessonStage(2)==3, "Resume second shape during replay");
            map.restartSession(0);
            verify(phases.restarted == (replay | 1) && map.isSessionComplete(1),
                    "Replaying Niteni leaves Nirokke alone");
        }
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
