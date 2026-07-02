package zjx.freelancer.petcare.dto.ys;

import lombok.Data;

@Data
public class YsResponse<T> {
    private String code;
    private String message;
    private String msg;
    private Meta meta;
    private T data;
    private PageInfo page;  


    /**
     * 分页信息
     * @author zjx
     * @date 2025-11-30
     */
    @Data
    public static class PageInfo {
        private Integer total;
        private Integer page;
        private Integer size;
    }

        /**
     * 分页信息
     * @author zjx
     * @date 2025-11-30
     */
    @Data
    public static class Meta {
        private Integer code;
        private String message;
        private Object moreInfo;
    }
}
