package com.wemakeprice.escrow.common.dto.admin;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@EqualsAndHashCode
public class CommonAdminTarget {
    private ManageKey manageKey;
    private TargetType targetType;
    private List<String> values;
}
