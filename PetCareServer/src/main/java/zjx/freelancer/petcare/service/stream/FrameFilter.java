package zjx.freelancer.petcare.service.stream;

/**
 * 帧过滤器接口
 * 实现此接口来创建自定义的帧分析策略
 * 过滤链模式：只有当前过滤器通过后，才会执行下一个过滤器
 */
public interface FrameFilter {
    
    /**
     * 过滤器名称
     */
    String getName();
    
    /**
     * 过滤器优先级，数字越小优先级越高
     * 优先级高的过滤器会先执行
     */
    default int getPriority() {
        return 100;
    }
    
    /**
     * 过滤帧
     * @param context 帧分析上下文
     * @return true表示通过，false表示拒绝
     */
    boolean filter(FrameAnalysisContext context);
    
    /**
     * 是否启用此过滤器
     */
    default boolean isEnabled() {
        return true;
    }
}

