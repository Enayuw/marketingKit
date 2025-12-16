package com.marketingkit.linkgo.domain.linkrule.enums;

import lombok.Getter;

@Getter
public enum RuleStatusEnum {

    NORMAL(0, "Normal"),
    IS_DELETE(1, "Invalid");


    RuleStatusEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }


    private int value;

    private String desc;

}
