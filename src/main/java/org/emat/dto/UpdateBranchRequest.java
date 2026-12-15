package org.emat.dto;

import java.util.List;
import org.emat.dto.serializer.PiiIdDecryptDeserializer;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;
import lombok.Data;
import org.emat.dto.serializer.PiiStringDecryptDeserializer;
import org.emat.dto.serializer.PiiStringEncryptSerializer;

@Data
public class UpdateBranchRequest {

    private String branchName;

    private String city;

    private String district;

    private String state;

    private String address;

    @JsonSerialize(using = PiiStringEncryptSerializer.class)
        @JsonDeserialize(using = PiiStringDecryptDeserializer.class)
    private String contactNo;
    // A branch / SDE can be mapped to many Regional Offices
    @JsonSerialize(contentUsing = PiiIdEncryptSerializer.class)
    @JsonDeserialize(contentUsing = PiiIdDecryptDeserializer.class)
    private List<Long> regionalOfficeIds;
}
