package id.nusmatika.core.template;

/** Arahkan anak ke tulisan tombol atau langsung ke benda di papan. */
public final class NiteniStep {
    public final String button;
    public final String purpose;
    private final boolean object;

    public NiteniStep(String button, String purpose) {
        this(button, purpose, false);
    }

    private NiteniStep(String button, String purpose, boolean object) {
        this.button = button;
        this.purpose = purpose;
        this.object = object;
    }

    public static NiteniStep object(String name, String purpose) {
        return new NiteniStep(name, purpose, true);
    }

    public String instruction() { return object ? "Ketuk " + button + "." : "Ketuk “" + button + "”."; }
}
