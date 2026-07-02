package zjx.freelancer.petcare.utils;

import org.apache.commons.lang3.RandomUtils;

public class IdGenerator {

    public static final Long MAX_YS_TRACEABILITY = 9999999L;
    

    /**
    * 萤石云trace_id格式为: traceability为1到7位数字
    */
    public static String generateYsTraceId() {
        return String.valueOf(RandomUtils.secure().randomInt(1, 9999999));
    }
}
