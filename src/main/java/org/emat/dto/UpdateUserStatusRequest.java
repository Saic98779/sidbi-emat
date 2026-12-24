package org.emat.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** DTO for enabling or disabling a user. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserStatusRequest {

    /** True to enable, false to disable. Boxed so that a missing value can be rejected. */
    private Boolean active;
}
