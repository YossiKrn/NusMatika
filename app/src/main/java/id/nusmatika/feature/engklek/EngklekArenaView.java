package id.nusmatika.feature.engklek;

import android.content.Context;
import android.graphics.Path;
import android.view.View;
import android.widget.FrameLayout;

/** Satu arena berganti dari papan ke lipatan dan kembali ke papan, tanpa dua contoh terpisah. */
public final class EngklekArenaView extends FrameLayout implements EngklekFoldView.Host {
    public interface Host extends EngklekBoardView.Host {
        void onArenaFoldFinished(boolean closed, boolean reference);
    }
    final EngklekBoardView board;
    final EngklekFoldView folded;
    private final Host host;
    private EngklekSession session;
    private int taskKey = -1;
    private long lastMask = -1;
    private boolean showingFold, reference;

    public EngklekArenaView(Context context) { this(context, new Host() {
        @Override public void onCellSelected(int cell) { }
        @Override public void onArenaFoldFinished(boolean closed, boolean reference) { }
    }); }
    public EngklekArenaView(Context context, Host host) {
        super(context);
        this.host = host;
        board = new EngklekBoardView(context, host);
        folded = new EngklekFoldView(context, this);
        addView(board);
        addView(folded);
    }

    void configure(EngklekSession next) {
        session = next;
        int key = next.level() * 100 + next.taskIndex();
        boolean taskChanged = key != taskKey;
        boolean selectionChanged = lastMask != next.selected();
        taskKey = key;
        lastMask = next.selected();
        board.configure(next.task().cuboid, next.selected(), next.task().initial,
                next.canSelect() && !next.passed());
        if (taskChanged) {
            stop();
            board.clearHop();
            reference = next.isDecomposition() && !next.referenceOpened();
            showingFold = reference || next.level() == 0 || next.passed();
        } else if (selectionChanged) {
            showingFold = reference = false;
        }
        long pattern = reference ? next.task().reference : next.selected();
        folded.setPattern(pattern, next.task().cuboid, reference || next.observingClosed()
                || next.level() == 1 && next.passed());
        folded.showState = next.level() != 0 || next.passed() && !folded.closed();
        updateVisibility();
        requestLayout();
    }

    void reset(EngklekSession session) { taskKey = -1; configure(session); }
    boolean showingReference() { return reference; }
    boolean showingFold() { return showingFold; }
    boolean closed() { return folded.closed(); }
    boolean moving() { return folded.moving(); }
    /** Saat Niteni, pola terbuka maupun bangun tertutup digambar oleh tampilan lipatan. */
    boolean tutorialShape(Path out) {
        out.rewind();
        if (session == null || session.level() != 0 || !showingFold || !folded.tutorialShape(out)) return false;
        out.offset(folded.getLeft(), folded.getTop());
        return true;
    }

    void beginHopping() {
        reference = showingFold = false;
        folded.setPattern(session.selected(), session.task().cuboid, false);
        updateVisibility();
    }
    void animate(boolean closed) {
        showingFold = true;
        folded.setPattern(reference ? session.task().reference : session.selected(),
                session.task().cuboid, !closed);
        updateVisibility();
        folded.animateFold(closed);
    }
    @Override public void onFoldFinished(boolean closed) {
        if (!closed && !reference && session.level() != 0) showingFold = false;
        updateVisibility();
        host.onArenaFoldFinished(closed, reference);
    }
    void stop() { folded.stop(); board.stopHop(); }
    private void updateVisibility() {
        board.setVisibility(showingFold ? View.INVISIBLE : View.VISIBLE);
        folded.setVisibility(showingFold ? View.VISIBLE : View.INVISIBLE);
    }
    @Override protected void onMeasure(int widthSpec,int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        board.measure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));
        int height = session != null && session.level() == 0
                ? Math.min(Math.round(width * .88f), EngklekUi.dp(getContext(), 360))
                : Math.max(board.getMeasuredHeight(),EngklekUi.dp(getContext(),280));
        folded.measure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(height,MeasureSpec.EXACTLY));
        setMeasuredDimension(width,height);
    }
    @Override protected void onLayout(boolean changed,int left,int top,int right,int bottom) {
        board.layout(0,0,right-left,board.getMeasuredHeight());
        folded.layout(0,0,right-left,bottom-top);
    }
    @Override protected void onDetachedFromWindow() { stop(); super.onDetachedFromWindow(); }
}
