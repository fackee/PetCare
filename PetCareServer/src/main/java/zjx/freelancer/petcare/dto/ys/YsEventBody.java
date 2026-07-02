package zjx.freelancer.petcare.dto.ys;

import java.util.List;

import lombok.Data;

/**
 * EventBody 类描述
 *
 * @author zhujianxin04
 * @date 2025/12/2
 */
@Data
public class YsEventBody {
    /* 设备序列号 */
    private String devSerial;
    /* 设备通道号 */
    private Integer channel;
    /* 设备通道类型 */
    private Integer channelType;
    /* 告警类型 */
    private String alarmType;
    /* 告警ID */
    private String alarmId;
    /* 告警关联ID */
    private String relationId;
    /* 告警位置信息 */
    private String location;
    /* 告警描述 */
    private String describe;
    /* 告警时间 */
    private String alarmTime;
    /* 自定义协议类型 */
    private String customType;
    /* 请求时间 */
    private Long requestTime;
    /* 告警通道名称 */
    private String channelName;
    /* 设备加密密码 */
    private String checksum;
    /* 图片加密类型 */
    private Integer crypt;
    /* 报警自定义信息 */
    private String customInfo;
    /* 设备端的智能识别信息 */
    private String intelligentData;

    /* 告警图片列表 */
    private List<WarningPicture> warningPictures;


    public static class WarningPicture {
        /* 告警图片短地址 */
        private String shortUrl;
        /* 平台生成的告警Id */
        private String id;
        /* 告警图片URL */
        private String url;
    }
}
