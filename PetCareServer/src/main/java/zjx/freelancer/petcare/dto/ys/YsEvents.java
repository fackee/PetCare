package zjx.freelancer.petcare.dto.ys;

/**
 * YsEvents 类描述
 *
 * @author zhujianxin04
 * @date 2025/12/2
 */
public interface YsEvents {
    /* 告警消息,包含人体感应事件、紧急遥控按钮事件、移动侦测报警、婴儿啼哭等多种报警类型。附录萤石设备告警消息 */
    String ALARM = "ys.alarm";

    /* 上下线消息,包含设备上线、下线的消息内容。 */
    String ONOFFLINE = "ys.onoffline";

    /* ISAPI 上行消息,主要是用于透传控制海康品牌设备。 */
    String ISAPI = "ys.open.isapi";

    /* 呼叫消息,类似与微信视频通话，微信是两个手机之间进行视频通话，HC 是设备与手 机之间进行；在 iOS 中使用的 VOIP 链路来实现的。 */
    String CALLING = "ys.calling";

    /* 托管设备变更消息,托管进入的设备发生变更的相关消息（包含设备完成托管或解除托管、ALL 托管的用户完成添加或删除操作、托管的设备设备名称修改、托管的通道名 修改、托管的设备或通道在线状态改变、托管的设备通道布撤防状态改变、 托管的通道加密状态改变、托管的通道云存储状态改变）。 */
    String RAM = "ys.open.ram";

    /* 国标告警消息,国标设备接入后产生的告警消息。 */
    String IOT = "ys.iot";

    /* 云录制消息,开通云录制服务后产生的消息。 */
    String CLOUD = "ys.open.cloud";

    /* NVR通道设备上下线消息,NVR通道设备上下线消息。 */
    String DEVICE_SLAVES = "ys.device.slaves";
}
