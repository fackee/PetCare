package zjx.freelancer.petcare.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;

/**
 * 授权设备实体类
 * 管理用户授权的摄像头设备
 */
@Entity
@Table(name = "authorized_devices")
@DynamicUpdate
@DynamicInsert
public class AuthorizedDevice extends PanacheEntity {

    @NotBlank(message = "用户ID不能为空")
    @Column(name = "user_identity", nullable = false)
    public String userIdentity;

    @NotBlank(message = "链路ID不能为空")
    @Column(name = "trace_id", nullable = false, unique = true)
    public String traceId;

    @Column(name = "device_brand")
    public String deviceBrand;

    @Column(name = "device_serial")
    public String deviceSerial;

    @Column(name = "device_name")
    public String deviceName;

    @Column(name = "channel_no")
    public Integer channelNo;

    @Column(name = "device_trust_id")
    public String deviceTrustId;

    @Column(name = "stream_id")
    public Long streamId;

    @Column(name = "rtmp_stream_url")
    public String rtmpStreamUrl;

    @Column(name = "gmt_create")
    public LocalDateTime gmtCreate;

    @Column(name = "gmt_modified")
    public LocalDateTime gmtModified;

    /**
     * 根据链路ID查找授权设备
     *
     * @param traceId 链路ID
     * @return 授权设备记录
     */
    public static AuthorizedDevice findByTraceId(String traceId) {
        return find("traceId = ?1", traceId).firstResult();
    }

    /**
     * 查找最大的链路ID（数字形式）
     * 由于traceId是字符串类型但存储数字，需要转换为数字后取最大值
     *
     * @return 最大的链路ID，如果没有记录则返回0
     */
    public static Long findMaxTraceId() {
        try {
            // 使用原生SQL查询，将字符串转换为数字后取最大值
            Object result = getEntityManager()
                    .createNativeQuery("SELECT MAX(CAST(trace_id AS UNSIGNED)) FROM authorized_devices")
                    .getSingleResult();
            
            if (result != null) {
                if (result instanceof Number) {
                    return ((Number) result).longValue();
                } else if (result instanceof String) {
                    return Long.parseLong((String) result);
                }
            }
            return 0L;
        } catch (Exception e) {
            // 如果查询失败（例如表不存在或没有数据），返回0
            return 0L;
        }
    }

    /**
     * 根据用户ID查找授权设备列表
     *
     * @param userIdentity 用户ID
     * @return 授权设备列表
     */
    public static java.util.List<AuthorizedDevice> findByUserIdentity(String userIdentity) {
        return find("userIdentity = ?1", userIdentity).list();
    }

    /**
     * 根据设备序列号和用户ID查找授权设备
     *
     * @param userIdentity 用户ID
     * @param deviceSerial 设备序列号
     * @return 授权设备记录
     */
    public static AuthorizedDevice findByUserIdentityAndDeviceSerial(String userIdentity, String deviceSerial) {
        return find("userIdentity = ?1 and deviceSerial = ?2", userIdentity, deviceSerial).firstResult();
    }
}

