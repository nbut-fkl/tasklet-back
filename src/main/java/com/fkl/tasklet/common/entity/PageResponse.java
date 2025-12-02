package com.fkl.tasklet.common.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PageResponse<T> {
    List<T> dataList;
    private Long total;
    private Long pageNum;
    private Long pageSize;

    public static PageResponse buildEmpty() {
        PageResponse response = new PageResponse();
        response.setDataList(new ArrayList());
        response.setTotal(0L);

        return response;
    }
}
