package zjx.freelancer.petcare.dto.ys;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class YsDeviceInfo {
    @JsonProperty("deviceSerial")
    private String deviceSerial;
    
    @JsonProperty("deviceName")
    private String deviceName;

    @JsonProperty("model")
    private String model;
    
    @JsonProperty("cameraName")
    private String cameraName;
    
    @JsonProperty("channelNo")
    private Integer channelNo;
    
    @JsonProperty("customName")
    private String customName;
    
    @JsonProperty("deviceTrustId")
    private String deviceTrustId;
    
    @JsonProperty("status")
    private Integer status;

    @JsonProperty("defence")
    private Integer defence;

    @JsonProperty("isEncrypt")
    private Integer isEncrypt;

    @JsonProperty("alarmSoundMode")
    private Integer alarmSoundMode;

    @JsonProperty("offlineNotify")
    private Integer offlineNotify;

    @JsonProperty("category")
    private String category;

    @JsonProperty("netType")
    private String netType;

    @JsonProperty("signal")
    private String signal;

    @JsonProperty("isAdd")
    private Integer isAdd;
}
