package zjx.freelancer.petcare.service.stream;

import lombok.extern.slf4j.Slf4j;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.enterprise.inject.Instance;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 帧分析过滤链
 * 按照优先级顺序执行过滤器，只有前面的过滤器通过后才执行后面的过滤器
 */
@ApplicationScoped
@Slf4j
public class FrameAnalysisChain {
    
    @Inject
    Instance<FrameFilter> filters;
    
    private List<FrameFilter> filterChain;
    
    /**
     * 初始化过滤链
     */
    public void initialize() {
        if (filterChain == null) {
            filterChain = new ArrayList<>();
            filters.stream()
                .filter(FrameFilter::isEnabled)
                .sorted(Comparator.comparingInt(FrameFilter::getPriority))
                .forEach(filterChain::add);
            
            log.info("Frame analysis chain initialized with {} filters", filterChain.size());
            filterChain.forEach(filter -> 
                log.debug("Filter registered: {} (priority: {})", filter.getName(), filter.getPriority())
            );
        }
    }
    
    /**
     * 执行过滤链
     * @param context 帧分析上下文
     * @return true表示通过所有过滤器，false表示被某个过滤器拒绝
     */
    public boolean process(FrameAnalysisContext context) {
        if (filterChain == null) {
            initialize();
        }
        
        if (filterChain.isEmpty()) {
            log.warn("No filters in chain, frame passed by default");
            return true;
        }
        
        for (FrameFilter filter : filterChain) {
            if (!filter.isEnabled()) {
                log.debug("Filter {} is disabled, skipping", filter.getName());
                continue;
            }
            
            try {
                boolean passed = filter.filter(context);
                
                if (!passed) {
                    context.reject(filter.getName(), "Filter rejected the frame");
                    log.debug("Frame rejected by filter: {} (frame: {})", 
                        filter.getName(), context.getFrameNumber());
                    return false;
                }
                
                log.trace("Frame passed filter: {} (frame: {})", 
                    filter.getName(), context.getFrameNumber());
                    
            } catch (Exception e) {
                log.error("Error executing filter {}: {}", filter.getName(), e.getMessage(), e);
                context.reject(filter.getName(), "Filter error: " + e.getMessage());
                return false;
            }
        }
        
        log.trace("Frame passed all filters (frame: {})", context.getFrameNumber());
        return true;
    }
    
    /**
     * 获取过滤链中的所有过滤器
     */
    public List<FrameFilter> getFilters() {
        if (filterChain == null) {
            initialize();
        }
        return new ArrayList<>(filterChain);
    }
}

