package mmroles;

public enum Role {
    MURDERER("Murderer", 0xFF5555),
    DETECTIVE("Detective", 0x5599FF),
    INNOCENT("Innocent", 0x55FF55);

    public final String label;
    public final int defaultColor;

    Role(String label, int defaultColor) {
        this.label = label;
        this.defaultColor = defaultColor;
    }
}
