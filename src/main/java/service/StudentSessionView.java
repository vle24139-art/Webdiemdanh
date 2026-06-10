package service;

import java.util.Date;

public class StudentSessionView {
    private final String sessionName;
    private final long sessionIndex;
    private final String displayStatus;
    private final Date attendanceTime;

    public StudentSessionView(String sessionName, long sessionIndex, String displayStatus, Date attendanceTime) {
        this.sessionName = sessionName;
        this.sessionIndex = sessionIndex;
        this.displayStatus = displayStatus;
        this.attendanceTime = attendanceTime;
    }

    public String getSessionName() {
        return sessionName;
    }

    public long getSessionIndex() {
        return sessionIndex;
    }

    public String getDisplayStatus() {
        return displayStatus;
    }

    public Date getAttendanceTime() {
        return attendanceTime;
    }
}
