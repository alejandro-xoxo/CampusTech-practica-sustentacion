package cp.campus.campustech.dto;

import cp.campus.campustech.model.WorkshopStatus;
import jakarta.validation.constraints.NotNull;

public class WorkshopStatusRequest {

    @NotNull
    private WorkshopStatus status;

    public WorkshopStatus getStatus() { return status; }
    public void setStatus(WorkshopStatus status) { this.status = status; }
}
