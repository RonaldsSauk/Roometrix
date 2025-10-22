package be.kdg.programming3.int3t15.domain;

import be.kdg.programming3.int3t15.domain.Enums.AlertType;

public class Alert {
    private int alertID;
    private AlertType alertType;

    public Alert(int alertID, AlertType alertType) {
        this.alertID = alertID;
        this.alertType = alertType;
    }

    public int getAlertID() {
        return alertID;
    }

    public AlertType getAlertType() {
        return alertType;
    }
}
