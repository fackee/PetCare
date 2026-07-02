package zjx.freelancer.petcare.controller;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import zjx.freelancer.petcare.dto.ApiResponse;
import zjx.freelancer.petcare.dto.RealtimeActivity;
import zjx.freelancer.petcare.entity.ActivityType;

import java.time.LocalDateTime;

/**
 * 宠物控制器
 * 处理宠物相关的HTTP请求
 */
@Path("/api/notify")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NotificationController {
    
    /**
     * 实时活动通知
     * @return 用户的宠物
     */
    @GET()
    @Path("/activity")
    @RolesAllowed("user")
    public ApiResponse<RealtimeActivity> realtimeActivity() {
        RealtimeActivity realtimeActivity = new RealtimeActivity();
        realtimeActivity.setId(0L);
        realtimeActivity.setActivityType(ActivityType.SLEEPING.name());
        realtimeActivity.setActivityName(ActivityType.SLEEPING.getDescription());
        realtimeActivity.setTitle("主人你在干嘛？");
        realtimeActivity.setGreeting("工作辛苦了噢，虽然我在家睡了好几个小时了，哈哈哈😂");
        realtimeActivity.setActivityTime(LocalDateTime.now());
        return ApiResponse.success(realtimeActivity);
    }
}
