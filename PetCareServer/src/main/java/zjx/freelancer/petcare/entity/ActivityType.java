package zjx.freelancer.petcare.entity;

import lombok.Getter;

/**
 * ActivityType 活动类型
 *
 * @author zhujianxin04
 * @date 2025/12/21
 */
public enum ActivityType {

    EATING("进食"),
    SLEEPING("睡觉"),
    TOILET("上厕所"),
    PLAYING("玩耍"),
    DRINKING("喝水"),
    WATCHING_OUTSIDE("看窗外");

    @Getter
    private final String description;

    ActivityType(String description) {
        this.description = description;
    }
}
