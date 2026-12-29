package id.nusmatika.core.template;

/** Satu nama aksi dipakai pada petunjuk, tombol pesan, dan tombol halaman. */
public final class NiteniStep {
    public final String button;
    public final String purpose;

    public NiteniStep(String button, String purpose) {
        this.button = button;
        this.purpose = purpose;
    }

    public String instruction() { return "Ketuk “" + button + "”."; }
}
