package com.marketingkit.linkgo.admin.vo.common;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

/**
 * Paginated data
 *
 * @dateTime 2025/04/10 17:52
 */
@Setter
@Getter
@NoArgsConstructor
@Schema(description = "Paginated data")
public class PageResultReturn<T> implements Serializable {

    @Schema(description = "Current page")
    private long current;
    @Schema(description = "Total records")
    private long total;
    @Schema(description = "Page size")
    private long size;
    @Schema(description = "Result set")
    private List<T> records;

/*    //Encapsulate paginated data into PageResult
    public static <T> PageResultReturn setPageResult(Page<T> page) {
        PageResultReturn pageResultReturn = new PageResultReturn();
        BeanUtils.copyProperties(page, pageResultReturn);
        return pageResultReturn;
    }*/


}
