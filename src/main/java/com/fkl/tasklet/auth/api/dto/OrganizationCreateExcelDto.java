package com.fkl.tasklet.auth.api.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrganizationCreateExcelDto {
    @ExcelProperty(value = "管理员账户用户名")
    private String username;

    @ExcelProperty(value = "管理员账户密码")
    private String password;

    @ExcelProperty(value = "组织名称")
    private String name;

    @ExcelProperty(value = "组织编码")
    private String code;
}
