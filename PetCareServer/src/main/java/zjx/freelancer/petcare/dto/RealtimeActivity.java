package zjx.freelancer.petcare.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * RealtimeActivity 实时活动通知
 *
 * @author zhujianxin04
 * @date 2025/12/21
 */
@Data
public class RealtimeActivity {

    private Long id;

    private String activityType;

    private String activityName;

    private String title;

    private String greeting;

    private LocalDateTime activityTime;
}
