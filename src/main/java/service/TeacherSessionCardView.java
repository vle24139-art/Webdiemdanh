package service;

public class TeacherSessionCardView {
    private final String id;
    private final String sessionName;
    private final int sessionIndex;
    private final String qrCodeValue;
    private final String displayDate;
    private final String displayTime;
    private final boolean pending;
    private final boolean open;
    private final boolean completed;

    public TeacherSessionCardView(String id, String sessionName, int sessionIndex, String qrCodeValue,
                                  String displayDate, String displayTime, boolean pending, boolean open,
                                  boolean completed) {
        this.id = id;
        this.sessionName = sessionName;
        this.sessionIndex = sessionIndex;
        this.qrCodeValue = qrCodeValue;
        this.displayDate = displayDate;
        this.displayTime = displayTime;
        this.pending = pending;
        this.open = open;
        this.completed = completed;
    }

    public String getId() {
        return id;
    }

    public String getSessionName() {
        return sessionName;
    }

    public int getSessionIndex() {
        return sessionIndex;
    }

    public String getQrCodeValue() {
        return qrCodeValue;
    }

    public String getDisplayDate() {
        return displayDate;
    }

    public String getDisplayTime() {
        return displayTime;
    }

    public boolean isPending() {
        return pending;
    }

    public boolean isOpen() {
        return open;
    }

    public boolean isCompleted() {
        return completed;
    }
}
